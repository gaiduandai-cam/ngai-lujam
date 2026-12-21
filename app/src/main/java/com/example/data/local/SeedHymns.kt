package com.example.data.local

import android.content.Context
import org.json.JSONArray

object SeedHymns {
    const val CATALOG_ASSET_NAME = "ngai_luzaam_catalog.json"
    const val CATALOG_VERSION = 2

    fun loadCatalog(context: Context): List<HymnEntity> {
        val jsonText = context.assets.open(CATALOG_ASSET_NAME)
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }

        val array = JSONArray(jsonText)
        val result = ArrayList<HymnEntity>(array.length())

        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            result.add(
                HymnEntity(
                    number = obj.getInt("number"),
                    title = obj.getString("title"),
                    englishSubtitle = "",
                    categoryId = obj.getString("primaryCategoryId"),
                    categoriesCsv = obj.getString("categoriesCsv"),
                    versesText = obj.getString("versesText"),
                    chorusText = obj.optString("chorusText", ""),
                    tuneOrKey = obj.optString("tuneOrKey", "Ngai Luzaam"),
                    isUserCustom = false
                )
            )
        }
        return result
    }
}
