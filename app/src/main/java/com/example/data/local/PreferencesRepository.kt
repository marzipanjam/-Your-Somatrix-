package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.CsvPreset
import com.example.ui.theme.Colorway
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.somatrixDataStore by preferencesDataStore(name = "somatrix_prefs")

data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val colorway: Colorway = Colorway.RED_MATRIX,
    val darkMode: Boolean = true,
    val oledTrueBlack: Boolean = false,
    val brainFogDyslexiaMode: Boolean = false,
    val reducedMotion: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val oneHandedMode: Boolean = false,
    val use24HourTime: Boolean = false,
    // Optional custom check-in times
    val morningCheckInEnabled: Boolean = true,
    val afternoonCheckInEnabled: Boolean = true,
    val eveningCheckInEnabled: Boolean = true,
    val nightTrackerEnabled: Boolean = false, // Optional 11 PM – 2 AM overnight bridge
    val morningTimeMinutes: Int = 8 * 60 + 30,
    val afternoonTimeMinutes: Int = 14 * 60,
    val eveningTimeMinutes: Int = 20 * 60 + 30,
    val nightTimeMinutes: Int = 23 * 60 + 30,
    val remindersEnabled: Boolean = false,
    // All trackers toggleable
    val quickLogEnabled: Boolean = true,
    val calendarEnabled: Boolean = true,
    val sleepTrackerEnabled: Boolean = true,
    val stabilityTrackerEnabled: Boolean = true,
    val biometricsEnabled: Boolean = true,
    val symptomsTriggersEnabled: Boolean = true,
    val notesEnabled: Boolean = true,
    val moonPhaseEnabled: Boolean = true,
    val barometerEnabled: Boolean = true,
    val barometerOpenMeteoConsent: Boolean = false,
    val appLockEnabled: Boolean = false,
    val csvPreset: CsvPreset = CsvPreset.FULL_TELEMETRY,
    val lastBackupMillis: Long = 0L,
    val backupReminderDismissedUntilMillis: Long = 0L
) {
    val shouldShowBackupReminder: Boolean
        get() {
            val now = System.currentTimeMillis()
            if (now < backupReminderDismissedUntilMillis) return false
            val thirtyDaysMs = 30L * 24L * 60L * 60L * 1000L
            return lastBackupMillis == 0L || (now - lastBackupMillis) >= thirtyDaysMs
        }
}

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val COLORWAY = stringPreferencesKey("colorway")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val OLED_TRUE_BLACK = booleanPreferencesKey("oled_true_black")
        val BRAIN_FOG_DYSLEXIA = booleanPreferencesKey("brain_fog_dyslexia")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val ONE_HANDED_MODE = booleanPreferencesKey("one_handed_mode")
        val USE_24_HOUR_TIME = booleanPreferencesKey("use_24_hour_time")
        val MORNING_ENABLED = booleanPreferencesKey("morning_checkin_enabled")
        val AFTERNOON_ENABLED = booleanPreferencesKey("afternoon_checkin_enabled")
        val EVENING_ENABLED = booleanPreferencesKey("evening_checkin_enabled")
        val NIGHT_ENABLED = booleanPreferencesKey("night_tracker_enabled")
        val MORNING_MINUTES = intPreferencesKey("morning_time_minutes")
        val AFTERNOON_MINUTES = intPreferencesKey("afternoon_time_minutes")
        val EVENING_MINUTES = intPreferencesKey("evening_time_minutes")
        val NIGHT_MINUTES = intPreferencesKey("night_time_minutes")
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val QUICK_LOG_ENABLED = booleanPreferencesKey("quick_log_enabled")
        val CALENDAR_ENABLED = booleanPreferencesKey("calendar_enabled")
        val SLEEP_TRACKER_ENABLED = booleanPreferencesKey("sleep_tracker_enabled")
        val STABILITY_TRACKER_ENABLED = booleanPreferencesKey("stability_tracker_enabled")
        val BIOMETRICS_ENABLED = booleanPreferencesKey("biometrics_enabled")
        val SYMPTOMS_TRIGGERS_ENABLED = booleanPreferencesKey("symptoms_triggers_enabled")
        val NOTES_ENABLED = booleanPreferencesKey("notes_enabled")
        val MOON_PHASE_ENABLED = booleanPreferencesKey("moon_phase_enabled")
        val BAROMETER_ENABLED = booleanPreferencesKey("barometer_enabled")
        val BAROMETER_OPEN_METEO_CONSENT = booleanPreferencesKey("barometer_open_meteo_consent")
        val APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        val CSV_PRESET = stringPreferencesKey("csv_preset")
        val LAST_BACKUP_MILLIS = longPreferencesKey("last_backup_millis")
        val BACKUP_DISMISSED_UNTIL = longPreferencesKey("backup_dismissed_until")
    }

    val preferences: Flow<UserPreferences> = context.somatrixDataStore.data.map { p ->
        UserPreferences(
            onboardingCompleted = p[Keys.ONBOARDING_COMPLETED] ?: false,
            colorway = p[Keys.COLORWAY]?.let { runCatching { Colorway.valueOf(it) }.getOrNull() }
                ?: Colorway.RED_MATRIX,
            darkMode = p[Keys.DARK_MODE] ?: true,
            oledTrueBlack = p[Keys.OLED_TRUE_BLACK] ?: false,
            brainFogDyslexiaMode = p[Keys.BRAIN_FOG_DYSLEXIA] ?: false,
            reducedMotion = p[Keys.REDUCED_MOTION] ?: false,
            hapticsEnabled = p[Keys.HAPTICS_ENABLED] ?: true,
            oneHandedMode = p[Keys.ONE_HANDED_MODE] ?: false,
            use24HourTime = p[Keys.USE_24_HOUR_TIME] ?: false,
            morningCheckInEnabled = p[Keys.MORNING_ENABLED] ?: true,
            afternoonCheckInEnabled = p[Keys.AFTERNOON_ENABLED] ?: true,
            eveningCheckInEnabled = p[Keys.EVENING_ENABLED] ?: true,
            nightTrackerEnabled = p[Keys.NIGHT_ENABLED] ?: false,
            morningTimeMinutes = p[Keys.MORNING_MINUTES] ?: (8 * 60 + 30),
            afternoonTimeMinutes = p[Keys.AFTERNOON_MINUTES] ?: (14 * 60),
            eveningTimeMinutes = p[Keys.EVENING_MINUTES] ?: (20 * 60 + 30),
            nightTimeMinutes = p[Keys.NIGHT_MINUTES] ?: (23 * 60 + 30),
            remindersEnabled = p[Keys.REMINDERS_ENABLED] ?: false,
            quickLogEnabled = p[Keys.QUICK_LOG_ENABLED] ?: true,
            calendarEnabled = p[Keys.CALENDAR_ENABLED] ?: true,
            sleepTrackerEnabled = p[Keys.SLEEP_TRACKER_ENABLED] ?: true,
            stabilityTrackerEnabled = p[Keys.STABILITY_TRACKER_ENABLED] ?: true,
            biometricsEnabled = p[Keys.BIOMETRICS_ENABLED] ?: true,
            symptomsTriggersEnabled = p[Keys.SYMPTOMS_TRIGGERS_ENABLED] ?: true,
            notesEnabled = p[Keys.NOTES_ENABLED] ?: true,
            moonPhaseEnabled = p[Keys.MOON_PHASE_ENABLED] ?: true,
            barometerEnabled = p[Keys.BAROMETER_ENABLED] ?: true,
            barometerOpenMeteoConsent = p[Keys.BAROMETER_OPEN_METEO_CONSENT] ?: false,
            appLockEnabled = p[Keys.APP_LOCK_ENABLED] ?: false,
            csvPreset = p[Keys.CSV_PRESET]?.let { runCatching { CsvPreset.valueOf(it) }.getOrNull() }
                ?: CsvPreset.FULL_TELEMETRY,
            lastBackupMillis = p[Keys.LAST_BACKUP_MILLIS] ?: 0L,
            backupReminderDismissedUntilMillis = p[Keys.BACKUP_DISMISSED_UNTIL] ?: 0L
        )
    }

    suspend fun setOnboardingCompleted(done: Boolean) { context.somatrixDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = done } }
    suspend fun setColorway(colorway: Colorway) { context.somatrixDataStore.edit { it[Keys.COLORWAY] = colorway.name } }
    suspend fun setDarkMode(dark: Boolean) { context.somatrixDataStore.edit { it[Keys.DARK_MODE] = dark } }
    suspend fun setOledTrueBlack(enabled: Boolean) { context.somatrixDataStore.edit { it[Keys.OLED_TRUE_BLACK] = enabled } }
    suspend fun setBrainFogDyslexiaMode(enabled: Boolean) { context.somatrixDataStore.edit { it[Keys.BRAIN_FOG_DYSLEXIA] = enabled } }
    suspend fun setReducedMotion(enabled: Boolean) { context.somatrixDataStore.edit { it[Keys.REDUCED_MOTION] = enabled } }
    suspend fun setHapticsEnabled(enabled: Boolean) { context.somatrixDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled } }
    suspend fun setOneHandedMode(enabled: Boolean) { context.somatrixDataStore.edit { it[Keys.ONE_HANDED_MODE] = enabled } }
    suspend fun setUse24HourTime(enabled: Boolean) { context.somatrixDataStore.edit { it[Keys.USE_24_HOUR_TIME] = enabled } }

    suspend fun setMorningEnabled(enabled: Boolean) { context.somatrixDataStore.edit { it[Keys.MORNING_ENABLED] = enabled } }
    suspend fun setAfternoonEnabled(enabled: Boolean) { context.somatrixDataStore.edit { it[Keys.AFTERNOON_ENABLED] = enabled } }
    suspend fun setEveningEnabled(enabled: Boolean) { context.somatrixDataStore.edit { it[Keys.EVENING_ENABLED] = enabled } }
    suspend fun setNightTrackerEnabled(enabled: Boolean) { context.somatrixDataStore.edit { it[Keys.NIGHT_ENABLED] = enabled } }
    suspend fun setQuickLogEnabled(enabled: Boolean) { context.somatrixDataStore.edit { it[Keys.QUICK_LOG_ENABLED] = enabled } }
    suspend fun setCalendarEnabled(enabled: Boolean) { context.somatrixDataStore.edit { it[Keys.CALENDAR_ENABLED] = enabled } }
    suspend fun setSleepTrackerEnabled(enabled: Boolean) { context.somatrixDataStore.edit { it[Keys.SLEEP_TRACKER_ENABLED] = enabled } }
    suspend fun setStabilityTrackerEnabled(enabled: Boolean) { context.somatrixDataStore.edit { it[Keys.STABILITY_TRACKER_ENABLED] = enabled } }
    suspend fun setBiometricsEnabled(enabled: Boolean) { context.somatrixDataStore.edit { it[Keys.BIOMETRICS_ENABLED] = enabled } }
    suspend fun setSymptomsTriggersEnabled(enabled: Boolean) { context.somatrixDataStore.edit { it[Keys.SYMPTOMS_TRIGGERS_ENABLED] = enabled } }
    suspend fun setNotesEnabled(enabled: Boolean) { context.somatrixDataStore.edit { it[Keys.NOTES_ENABLED] = enabled } }

    suspend fun setCheckInTimes(morning: Int, afternoon: Int, evening: Int, night: Int) {
        context.somatrixDataStore.edit {
            it[Keys.MORNING_MINUTES] = morning
            it[Keys.AFTERNOON_MINUTES] = afternoon
            it[Keys.EVENING_MINUTES] = evening
            it[Keys.NIGHT_MINUTES] = night
        }
    }

    suspend fun setRemindersEnabled(enabled: Boolean) { context.somatrixDataStore.edit { it[Keys.REMINDERS_ENABLED] = enabled } }
    suspend fun setMoonPhaseEnabled(enabled: Boolean) { context.somatrixDataStore.edit { it[Keys.MOON_PHASE_ENABLED] = enabled } }
    suspend fun setBarometerEnabled(enabled: Boolean) { context.somatrixDataStore.edit { it[Keys.BAROMETER_ENABLED] = enabled } }
    suspend fun setBarometerOpenMeteoConsent(consented: Boolean) { context.somatrixDataStore.edit { it[Keys.BAROMETER_OPEN_METEO_CONSENT] = consented } }
    suspend fun setAppLockEnabled(enabled: Boolean) { context.somatrixDataStore.edit { it[Keys.APP_LOCK_ENABLED] = enabled } }
    suspend fun setCsvPreset(preset: CsvPreset) { context.somatrixDataStore.edit { it[Keys.CSV_PRESET] = preset.name } }

    suspend fun markBackupCompleted(millis: Long = System.currentTimeMillis()) {
        context.somatrixDataStore.edit {
            it[Keys.LAST_BACKUP_MILLIS] = millis
            it[Keys.BACKUP_DISMISSED_UNTIL] = millis + 30L * 24L * 60L * 60L * 1000L
        }
    }

    suspend fun snoozeBackupReminder(days: Int = 30) {
        val until = System.currentTimeMillis() + days.toLong() * 24L * 60L * 60L * 1000L
        context.somatrixDataStore.edit { it[Keys.BACKUP_DISMISSED_UNTIL] = until }
    }

    suspend fun dismissBackupReminderForeverForYear() {
        val until = System.currentTimeMillis() + 365L * 24L * 60L * 60L * 1000L
        context.somatrixDataStore.edit { it[Keys.BACKUP_DISMISSED_UNTIL] = until }
    }
}
