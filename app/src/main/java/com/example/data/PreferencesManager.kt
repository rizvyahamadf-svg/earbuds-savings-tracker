package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

data class UserSettings(
    val oraimoTarget: Int = DEFAULT_ORAIMO_TARGET,
    val qcyTarget: Int = DEFAULT_QCY_TARGET,
    val dailySavingRate: Int = DEFAULT_DAILY_RATE,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
) {
    companion object {
        const val DEFAULT_ORAIMO_TARGET = 1800
        const val DEFAULT_QCY_TARGET = 2750
        const val DEFAULT_DAILY_RATE = 150
        val DAILY_RATE_OPTIONS = listOf(100, 150, 200)
    }
}

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "earbuds_savings_preferences"
)

class PreferencesManager(private val context: Context) {
    private object Keys {
        val ORAIMO_TARGET = intPreferencesKey("oraimo_target")
        val QCY_TARGET = intPreferencesKey("qcy_target")
        val DAILY_SAVING_RATE = intPreferencesKey("daily_saving_rate")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val settingsFlow: Flow<UserSettings> = context.settingsDataStore.data.map { prefs ->
        val savedRate = prefs[Keys.DAILY_SAVING_RATE] ?: UserSettings.DEFAULT_DAILY_RATE
        val validRate = if (savedRate in UserSettings.DAILY_RATE_OPTIONS) {
            savedRate
        } else {
            UserSettings.DEFAULT_DAILY_RATE
        }
        val themeMode = prefs[Keys.THEME_MODE]?.let { raw ->
            runCatching { ThemeMode.valueOf(raw) }.getOrNull()
        } ?: ThemeMode.SYSTEM

        UserSettings(
            oraimoTarget = (prefs[Keys.ORAIMO_TARGET] ?: UserSettings.DEFAULT_ORAIMO_TARGET)
                .coerceAtLeast(100),
            qcyTarget = (prefs[Keys.QCY_TARGET] ?: UserSettings.DEFAULT_QCY_TARGET)
                .coerceAtLeast(100),
            dailySavingRate = validRate,
            themeMode = themeMode,
        )
    }

    suspend fun updateOraimoTarget(amount: Int) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.ORAIMO_TARGET] = amount.coerceAtLeast(100)
        }
    }

    suspend fun updateQcyTarget(amount: Int) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.QCY_TARGET] = amount.coerceAtLeast(100)
        }
    }

    suspend fun updateDailyRate(rate: Int) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.DAILY_SAVING_RATE] = rate
        }
    }

    suspend fun updateThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }
}
