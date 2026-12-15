package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HymnDao {
    @Query("SELECT * FROM hymns ORDER BY LOWER(title) ASC, number ASC, id ASC")
    fun observeAllHymns(): Flow<List<HymnEntity>>

    @Query("SELECT * FROM hymns WHERE isFavorite = 1 ORDER BY LOWER(title) ASC, number ASC, id ASC")
    fun observeFavorites(): Flow<List<HymnEntity>>

    @Query("SELECT * FROM hymns WHERE isInSetlist = 1 ORDER BY setlistOrder ASC, number ASC")
    fun observeSetlist(): Flow<List<HymnEntity>>

    @Query("SELECT * FROM hymns WHERE lastOpenedAt > 0 ORDER BY lastOpenedAt DESC LIMIT 8")
    fun observeRecentlyOpened(): Flow<List<HymnEntity>>

    @Query("SELECT * FROM hymns WHERE id = :id")
    fun observeHymnById(id: Int): Flow<HymnEntity?>

    @Query("SELECT * FROM hymns WHERE number = :number LIMIT 1")
    suspend fun getHymnByNumber(number: Int): HymnEntity?

    @Query("SELECT * FROM hymns WHERE id = :id LIMIT 1")
    suspend fun getHymnById(id: Int): HymnEntity?

    @Query("SELECT COUNT(*) FROM hymns")
    suspend fun getCount(): Int

    @Query("SELECT COALESCE(MAX(setlistOrder), 0) FROM hymns WHERE isInSetlist = 1")
    suspend fun getMaxSetlistOrder(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(hymns: List<HymnEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHymn(hymn: HymnEntity): Long

    @Update
    suspend fun updateHymn(hymn: HymnEntity)

    @Query("UPDATE hymns SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Int, isFavorite: Boolean)

    @Query("UPDATE hymns SET isInSetlist = :inSetlist, setlistOrder = :order WHERE id = :id")
    suspend fun updateSetlist(id: Int, inSetlist: Boolean, order: Int)

    @Query("UPDATE hymns SET isInSetlist = 0, setlistOrder = 0 WHERE isInSetlist = 1")
    suspend fun clearSetlist()

    @Query("UPDATE hymns SET lastOpenedAt = :timestamp WHERE id = :id")
    suspend fun markOpened(id: Int, timestamp: Long)

    @Query("DELETE FROM hymns WHERE id = :id")
    suspend fun deleteHymnById(id: Int)

    @Query("DELETE FROM hymns WHERE isUserCustom = 0")
    suspend fun deleteBundledHymns()
}
