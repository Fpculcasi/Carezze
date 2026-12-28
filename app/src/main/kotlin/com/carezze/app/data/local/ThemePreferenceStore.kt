package com.fpculcasi.carezze.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.fpculcasi.carezze.domain.model.ThemeMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.themeDataStore: DataStore<Preferences> by preferencesDataStore(name = "theme_preference")

private val THEME_MODE_KEY = stringPreferencesKey("theme_mode")

/** Preferenza tema locale al dispositivo (non sincronizzata): default [ThemeMode.SYSTEM]. */
@Singleton
class ThemePreferenceStore
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) {
        fun observeThemeMode(): Flow<ThemeMode> =
            context.themeDataStore.data.map { prefs -> parse(prefs[THEME_MODE_KEY]) }

        suspend fun setThemeMode(mode: ThemeMode) {
            context.themeDataStore.edit { prefs -> prefs[THEME_MODE_KEY] = mode.name }
        }

        companion object {
            /** Valori sconosciuti o assenti → [ThemeMode.SYSTEM]. */
            fun parse(value: String?): ThemeMode =
                ThemeMode.entries.firstOrNull { it.name == value } ?: ThemeMode.SYSTEM
        }
    }
