package com.example.ui.navigation

object LujamRoutes {
    const val ROUTE_HYMNS = "hymns"
    const val ROUTE_INDEX = "index"
    const val ROUTE_FAVORITES = "favorites"
    const val ROUTE_SETLIST = "setlist"
    const val ROUTE_SUPPORT = "support"
    const val ROUTE_ABOUT = "about"
    const val ROUTE_READER = "reader/{hymnId}"
    const val ROUTE_EDITOR = "editor?hymnId={hymnId}&prefillNumber={prefillNumber}"

    fun reader(hymnId: Int): String = "reader/$hymnId"

    fun editor(hymnId: Int = -1, prefillNumber: Int = -1): String =
        "editor?hymnId=$hymnId&prefillNumber=$prefillNumber"
}
