package com.example.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ConsumeParams
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SupportTier(
    val productId: String,
    val label: String,
    val fallbackPrice: String
)

val SUPPORT_TIERS = listOf(
    SupportTier(productId = "tip_200", label = "Small Support", fallbackPrice = "₹200"),
    SupportTier(productId = "tip_500", label = "Kind Support", fallbackPrice = "₹500"),
    SupportTier(productId = "tip_1000", label = "Warm Blessing", fallbackPrice = "₹1,000"),
    SupportTier(productId = "tip_2000", label = "Generous Support", fallbackPrice = "₹2,000")
)

data class SupportBillingState(
    val isConnecting: Boolean = false,
    val isConnected: Boolean = false,
    val products: Map<String, ProductDetails> = emptyMap(),
    val isPurchasing: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
    val thankYouMessage: String? = null
)

class PlayBillingManager(
    context: Context
) : PurchasesUpdatedListener {

    private val appContext = context.applicationContext

    private val _state = MutableStateFlow(SupportBillingState())
    val state: StateFlow<SupportBillingState> = _state.asStateFlow()

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build()
        )
        .build()

    fun connectAndLoadProducts() {
        if (billingClient.isReady) {
            querySupportProducts()
            queryExistingPurchases()
            return
        }
        if (_state.value.isConnecting) return

        _state.update {
            it.copy(
                isConnecting = true,
                errorMessage = null,
                statusMessage = null
            )
        }

        try {
            billingClient.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        _state.update {
                            it.copy(
                                isConnecting = false,
                                isConnected = true,
                                errorMessage = null
                            )
                        }
                        querySupportProducts()
                        queryExistingPurchases()
                    } else {
                        _state.update {
                            it.copy(
                                isConnecting = false,
                                isConnected = false,
                                statusMessage = "Google Play Billing is unavailable on this device right now. Once installed from Google Play, support options will load here."
                            )
                        }
                    }
                }

                override fun onBillingServiceDisconnected() {
                    _state.update {
                        it.copy(
                            isConnecting = false,
                            isConnected = false
                        )
                    }
                }
            })
        } catch (_: Exception) {
            _state.update {
                it.copy(
                    isConnecting = false,
                    isConnected = false,
                    statusMessage = "Google Play Billing is unavailable on this device right now. Once installed from Google Play, support options will load here."
                )
            }
        }
    }

    private fun querySupportProducts() {
        val productList = SUPPORT_TIERS.map { tier ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(tier.productId)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }

        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult, queryProductDetailsResult ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                val loaded = queryProductDetailsResult.productDetailsList
                    .associateBy { it.productId }
                _state.update {
                    it.copy(
                        products = loaded,
                        statusMessage = if (loaded.isEmpty()) {
                            "Support tiers will activate automatically once configured in Google Play Console (tip_200, tip_500, tip_1000, tip_2000)."
                        } else {
                            null
                        },
                        errorMessage = null
                    )
                }
            } else {
                _state.update {
                    it.copy(
                        errorMessage = "Could not load support options from Google Play (${billingResult.debugMessage.ifBlank { "error ${billingResult.responseCode}" }})."
                    )
                }
            }
        }
    }

    private fun queryExistingPurchases() {
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        billingClient.queryPurchasesAsync(params) { billingResult, purchases ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                purchases.forEach { purchase ->
                    if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                        consumePurchase(purchase, showThankYou = false)
                    }
                }
            }
        }
    }

    fun launchSupportPurchase(activity: Activity, productId: String) {
        val details = _state.value.products[productId]
        if (!billingClient.isReady || details == null) {
            _state.update {
                it.copy(
                    statusMessage = "Support checkout activates once this app is published on Google Play and products ($productId) are enabled in Play Console."
                )
            }
            return
        }

        val productParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
            .build()

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParams))
            .build()

        _state.update {
            it.copy(
                isPurchasing = true,
                errorMessage = null,
                thankYouMessage = null
            )
        }

        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            _state.update {
                it.copy(
                    isPurchasing = false,
                    errorMessage = "Could not open Google Play checkout. Please try again."
                )
            }
        }
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?
    ) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (purchases.isNullOrEmpty()) {
                    _state.update { it.copy(isPurchasing = false) }
                    return
                }
                purchases.forEach { purchase ->
                    when (purchase.purchaseState) {
                        Purchase.PurchaseState.PURCHASED -> consumePurchase(purchase, showThankYou = true)
                        Purchase.PurchaseState.PENDING -> _state.update {
                            it.copy(
                                isPurchasing = false,
                                statusMessage = "Your support payment is pending confirmation in Google Play."
                            )
                        }
                        else -> _state.update { it.copy(isPurchasing = false) }
                    }
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update {
                    it.copy(
                        isPurchasing = false,
                        statusMessage = "Support checkout canceled."
                    )
                }
            }
            else -> {
                _state.update {
                    it.copy(
                        isPurchasing = false,
                        errorMessage = "Payment could not be completed (${billingResult.debugMessage.ifBlank { "code ${billingResult.responseCode}" }})."
                    )
                }
            }
        }
    }

    private fun consumePurchase(purchase: Purchase, showThankYou: Boolean) {
        val consumeParams = ConsumeParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()

        billingClient.consumeAsync(consumeParams) { billingResult, _ ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                _state.update {
                    it.copy(
                        isPurchasing = false,
                        errorMessage = null,
                        statusMessage = null,
                        thankYouMessage = if (showThankYou) {
                            "Thank you so much for supporting Rongmei Online and Khristian Ngai Luzaam!"
                        } else {
                            it.thankYouMessage
                        }
                    )
                }
            } else {
                _state.update {
                    it.copy(
                        isPurchasing = false,
                        errorMessage = "Support received, but finishing confirmation failed. Google Play will retry automatically."
                    )
                }
            }
        }
    }

    fun clearThankYou() {
        _state.update { it.copy(thankYouMessage = null) }
    }

    fun endConnection() {
        if (billingClient.isReady) {
            billingClient.endConnection()
        }
    }
}
