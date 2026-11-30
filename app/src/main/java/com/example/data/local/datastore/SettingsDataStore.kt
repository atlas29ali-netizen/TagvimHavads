package com.example.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AppSettings
import com.example.domain.model.FontScaleOption
import com.example.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "havadeth_settings")

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val USE_PERSIAN_DIGITS = booleanPreferencesKey("use_persian_digits")
        val FONT_SCALE = stringPreferencesKey("font_scale")
        val BIRTHDAY_REMINDER = booleanPreferencesKey("birthday_reminder")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val NOTES_REMINDER = booleanPreferencesKey("notes_reminder")
    }

    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE] ?: ThemeMode.DARK.key),
            usePersianDigits = prefs[Keys.USE_PERSIAN_DIGITS] ?: true,
            fontScale = FontScaleOption.fromKey(prefs[Keys.FONT_SCALE] ?: FontScaleOption.NORMAL.key),
            birthdayReminderEnabled = prefs[Keys.BIRTHDAY_REMINDER] ?: false,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 9,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 0,
            notesReminderEnabled = prefs[Keys.NOTES_REMINDER] ?: false
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { it[Keys.THEME_MODE] = mode.key }
    }

    suspend fun setUsePersianDigits(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.USE_PERSIAN_DIGITS] = enabled }
    }

    suspend fun setFontScale(option: FontScaleOption) {
        context.settingsDataStore.edit { it[Keys.FONT_SCALE] = option.key }
    }

    suspend fun setBirthdayReminderEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.BIRTHDAY_REMINDER] = enabled }
    }

    suspend fun setReminderTime(hour: Int, minute: Int) {
        context.settingsDataStore.edit {
            it[Keys.REMINDER_HOUR] = hour.coerceIn(0, 23)
            it[Keys.REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setNotesReminderEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.NOTES_REMINDER] = enabled }
    }
}
