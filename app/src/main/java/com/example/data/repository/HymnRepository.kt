package com.example.data.repository

import com.example.data.local.HymnDao
import com.example.data.local.HymnEntity
import com.example.data.local.SeedHymns
import com.example.data.model.ReaderPaperMode
import com.example.data.model.ReaderSettings
import com.example.data.preferences.ReaderPreferences
import kotlinx.coroutines.flow.Flow

class HymnRepository(
    private val hymnDao: HymnDao,
    private val readerPreferences: ReaderPreferences
) {
    val allHymns: Flow<List<HymnEntity>> = hymnDao.observeAllHymns()
    val favorites: Flow<List<HymnEntity>> = hymnDao.observeFavorites()
    val setlist: Flow<List<HymnEntity>> = hymnDao.observeSetlist()
    val recentlyOpened: Flow<List<HymnEntity>> = hymnDao.observeRecentlyOpened()
    val readerSettings: Flow<ReaderSettings> = readerPreferences.settings

    fun observeHymn(id: Int): Flow<HymnEntity?> = hymnDao.observeHymnById(id)

    suspend fun ensureSeeded() {
        if (hymnDao.getCount() == 0) {
            hymnDao.insertAll(SeedHymns.initialCatalog())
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
