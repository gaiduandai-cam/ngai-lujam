package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ReaderPaperMode
import com.example.data.model.ReaderSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.readerDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ngai_lujam_reader_prefs"
)

class ReaderPreferences(private val context: Context) {

    private object Keys {
        val FONT_SIZE_SP = floatPreferencesKey("font_size_sp")
        val PAPER_MODE = stringPreferencesKey("paper_mode")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
    }

    val settings: Flow<ReaderSettings> = context.readerDataStore.data.map { prefs ->
        val modeName = prefs[Keys.PAPER_MODE] ?: ReaderPaperMode.IVORY.name
        val mode = ReaderPaperMode.entries.firstOrNull { it.name == modeName }
            ?: ReaderPaperMode.IVORY
        ReaderSettings(
            fontSizeSp = (prefs[Keys.FONT_SIZE_SP] ?: 18f).coerceIn(14f, 28f),
            paperMode = mode,
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true
        )
    }

    suspend fun setFontSize(sizeSp: Float) {
        context.readerDataStore.edit { prefs ->
            prefs[Keys.FONT_SIZE_SP] = sizeSp.coerceIn(14f, 28f)
        }
    }

    suspend fun setPaperMode(mode: ReaderPaperMode) {
        context.readerDataStore.edit { prefs ->
            prefs[Keys.PAPER_MODE] = mode.name
        }
    }

    suspend fun setKeepScreenOn(enabled: Boolean) {
        context.readerDataStore.edit { prefs ->
            prefs[Keys.KEEP_SCREEN_ON] = enabled
        }
    }
}
