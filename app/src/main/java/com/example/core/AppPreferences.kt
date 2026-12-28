package com.example.core

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "future_map_prefs")

class AppPreferences(private val context: Context) {
    companion object {
        private val KEY_LANGUAGE = stringPreferencesKey("language")
        private val KEY_GUEST_MODE = booleanPreferencesKey("guest_mode")
        private val KEY_HAPTICS = booleanPreferencesKey("haptics_enabled")
        private val KEY_REMINDERS = booleanPreferencesKey("daily_reminders")
        private val KEY_GLOW_EFFECTS = booleanPreferencesKey("glow_effects")
        private val KEY_AUTO_SAVE = booleanPreferencesKey("auto_save")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        val langCode = prefs[KEY_LANGUAGE] ?: AppLanguage.ENGLISH.code
        AppSettings(
            language = AppLanguage.fromCode(langCode),
            guestMode = prefs[KEY_GUEST_MODE] ?: false,
            hapticsEnabled = prefs[KEY_HAPTICS] ?: true,
            remindersEnabled = prefs[KEY_REMINDERS] ?: true,
            glowEffectsEnabled = prefs[KEY_GLOW_EFFECTS] ?: true,
            autoSaveEnabled = prefs[KEY_AUTO_SAVE] ?: true
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { prefs -> prefs[KEY_LANGUAGE] = language.code }
    }

    suspend fun setGuestMode(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[KEY_GUEST_MODE] = enabled }
    }

    suspend fun setHaptics(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[KEY_HAPTICS] = enabled }
    }

    suspend fun setReminders(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[KEY_REMINDERS] = enabled }
    }

    suspend fun setGlowEffects(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[KEY_GLOW_EFFECTS] = enabled }
    }

    suspend fun setAutoSave(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[KEY_AUTO_SAVE] = enabled }
    }
}
