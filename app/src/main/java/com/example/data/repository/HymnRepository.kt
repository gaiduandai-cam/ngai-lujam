package com.example.data.repository

import android.content.Context
import com.example.data.local.HymnDao
import com.example.data.local.HymnEntity
import com.example.data.local.SeedHymns
import com.example.data.model.ReaderPaperMode
import com.example.data.model.ReaderSettings
import com.example.data.preferences.ReaderPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class HymnRepository(
    context: Context,
    private val hymnDao: HymnDao,
    private val readerPreferences: ReaderPreferences
) {
    private val appContext = context.applicationContext

    val allHymns: Flow<List<HymnEntity>> = hymnDao.observeAllHymns()
    val favorites: Flow<List<HymnEntity>> = hymnDao.observeFavorites()
    val setlist: Flow<List<HymnEntity>> = hymnDao.observeSetlist()
    val recentlyOpened: Flow<List<HymnEntity>> = hymnDao.observeRecentlyOpened()
    val readerSettings: Flow<ReaderSettings> = readerPreferences.settings

    fun observeHymn(id: Int): Flow<HymnEntity?> = hymnDao.observeHymnById(id)

    suspend fun ensureSeeded() {
        withContext(Dispatchers.IO) {
            val prefs = appContext.getSharedPreferences("lujam_catalog_prefs", Context.MODE_PRIVATE)
            val seededVersion = prefs.getInt("catalog_version", 0)
            val currentCount = hymnDao.getCount()

            if (currentCount == 0 || seededVersion < SeedHymns.CATALOG_VERSION) {
                hymnDao.deleteBundledHymns()
                hymnDao.insertAll(SeedHymns.loadCatalog(appContext))
                prefs.edit().putInt("catalog_version", SeedHymns.CATALOG_VERSION).apply()
            }
        }
    }

    suspend fun getHymnByNumber(number: Int): HymnEntity? = hymnDao.getHymnByNumber(number)

    suspend fun getHymnById(id: Int): HymnEntity? = hymnDao.getHymnById(id)

    suspend fun markOpened(id: Int) {
        hymnDao.markOpened(id, System.currentTimeMillis())
    }

    suspend fun toggleFavorite(id: Int, currentlyFavorite: Boolean) {
        hymnDao.updateFavorite(id, !currentlyFavorite)
    }

    suspend fun toggleSetlist(id: Int, currentlyInSetlist: Boolean) {
        if (currentlyInSetlist) {
            hymnDao.updateSetlist(id, inSetlist = false, order = 0)
        } else {
            val nextOrder = hymnDao.getMaxSetlistOrder() + 1
            hymnDao.updateSetlist(id, inSetlist = true, order = nextOrder)
        }
    }

    suspend fun clearSetlist() {
        hymnDao.clearSetlist()
    }

    suspend fun saveHymn(hymn: HymnEntity): Int {
        return if (hymn.id == 0) {
            hymnDao.insertHymn(hymn).toInt()
        } else {
            hymnDao.updateHymn(hymn)
            hymn.id
        }
    }

    suspend fun deleteHymn(id: Int) {
        hymnDao.deleteHymnById(id)
    }

    suspend fun updateFontSize(sizeSp: Float) = readerPreferences.setFontSize(sizeSp)
    suspend fun updatePaperMode(mode: ReaderPaperMode) = readerPreferences.setPaperMode(mode)
    suspend fun updateKeepScreenOn(enabled: Boolean) = readerPreferences.setKeepScreenOn(enabled)
}
