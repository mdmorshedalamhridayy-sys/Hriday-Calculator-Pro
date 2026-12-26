package com.example.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.security.MessageDigest
import java.security.SecureRandom
import android.util.Base64

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "hriday_calc_settings"
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_THEME = stringPreferencesKey("accent_theme")
        val LANGUAGE = stringPreferencesKey("language")
        val USE_BENGALI_DIGITS = booleanPreferencesKey("use_bengali_digits")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val DECIMAL_PRECISION = intPreferencesKey("decimal_precision")
        val COMPACT_KEYPAD = booleanPreferencesKey("compact_keypad")
        val SCIENTIFIC_DEFAULT = booleanPreferencesKey("scientific_default")
        val ANGLE_UNIT_DEGREES = booleanPreferencesKey("angle_unit_degrees")
        val APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_SALT = stringPreferencesKey("pin_salt")
        val LAST_EXPRESSION = stringPreferencesKey("last_expression")
        val LAST_RESULT = stringPreferencesKey("last_result")
        val AD_FREE_UNTIL = longPreferencesKey("ad_free_until")
        val TOOL_OPENS_SINCE_AD = intPreferencesKey("tool_opens_since_ad")
        val LAST_INTERSTITIAL_MS = longPreferencesKey("last_interstitial_ms")
    }

    val settingsFlow: Flow<UserSettings> = context.settingsDataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { prefs ->
            UserSettings(
                themeMode = prefs[Keys.THEME_MODE]?.let { name ->
                    runCatching { ThemeMode.valueOf(name) }.getOrNull()
                } ?: ThemeMode.DARK,
                accentTheme = prefs[Keys.ACCENT_THEME]?.let { name ->
                    runCatching { AccentTheme.valueOf(name) }.getOrNull()
                } ?: AccentTheme.PURPLE_CYAN,
                language = prefs[Keys.LANGUAGE]?.let { name ->
                    runCatching { AppLanguage.valueOf(name) }.getOrNull()
                } ?: AppLanguage.EN,
                useBengaliDigits = prefs[Keys.USE_BENGALI_DIGITS] ?: false,
                hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: false,
                decimalPrecision = (prefs[Keys.DECIMAL_PRECISION] ?: 6).coerceIn(2, 10),
                compactKeypad = prefs[Keys.COMPACT_KEYPAD] ?: false,
                scientificDefault = prefs[Keys.SCIENTIFIC_DEFAULT] ?: false,
                angleUnitDegrees = prefs[Keys.ANGLE_UNIT_DEGREES] ?: true,
                appLockEnabled = prefs[Keys.APP_LOCK_ENABLED] ?: false,
                pinHash = prefs[Keys.PIN_HASH] ?: "",
                pinSalt = prefs[Keys.PIN_SALT] ?: "",
                lastExpression = prefs[Keys.LAST_EXPRESSION] ?: "",
                lastResult = prefs[Keys.LAST_RESULT] ?: "0",
                adFreeUntilMillis = prefs[Keys.AD_FREE_UNTIL] ?: 0L,
                toolOpensSinceInterstitial = prefs[Keys.TOOL_OPENS_SINCE_AD] ?: 0,
                lastInterstitialMillis = prefs[Keys.LAST_INTERSTITIAL_MS] ?: 0L
            )
        }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAccentTheme(accent: AccentTheme) {
        context.settingsDataStore.edit { it[Keys.ACCENT_THEME] = accent.name }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.settingsDataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setUseBengaliDigits(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.USE_BENGALI_DIGITS] = enabled }
    }

    suspend fun setHapticEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.HAPTIC_ENABLED] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setDecimalPrecision(precision: Int) {
        context.settingsDataStore.edit { it[Keys.DECIMAL_PRECISION] = precision.coerceIn(2, 10) }
    }

    suspend fun setCompactKeypad(compact: Boolean) {
        context.settingsDataStore.edit { it[Keys.COMPACT_KEYPAD] = compact }
    }

    suspend fun setScientificDefault(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SCIENTIFIC_DEFAULT] = enabled }
    }

    suspend fun setAngleUnitDegrees(degrees: Boolean) {
        context.settingsDataStore.edit { it[Keys.ANGLE_UNIT_DEGREES] = degrees }
    }

    suspend fun saveLastCalculation(expression: String, result: String) {
        context.settingsDataStore.edit {
            it[Keys.LAST_EXPRESSION] = expression
            it[Keys.LAST_RESULT] = result
        }
    }

    suspend fun enableAppLock(pin: String) {
        val saltBytes = ByteArray(16)
        SecureRandom().nextBytes(saltBytes)
        val salt = Base64.encodeToString(saltBytes, Base64.NO_WRAP)
        val hash = hashPin(pin, salt)
        context.settingsDataStore.edit {
            it[Keys.APP_LOCK_ENABLED] = true
            it[Keys.PIN_SALT] = salt
            it[Keys.PIN_HASH] = hash
        }
    }

    suspend fun disableAppLock() {
        context.settingsDataStore.edit {
            it[Keys.APP_LOCK_ENABLED] = false
            it[Keys.PIN_SALT] = ""
            it[Keys.PIN_HASH] = ""
        }
    }

    fun verifyPin(pin: String, storedHash: String, storedSalt: String): Boolean {
        if (storedHash.isEmpty() || storedSalt.isEmpty()) return false
        return MessageDigest.isEqual(
            hashPin(pin, storedSalt).toByteArray(Charsets.UTF_8),
            storedHash.toByteArray(Charsets.UTF_8)
        )
    }

    suspend fun grantAdFreePass(hours: Long = 24L) {
        val until = System.currentTimeMillis() + hours * 60L * 60L * 1000L
        context.settingsDataStore.edit { it[Keys.AD_FREE_UNTIL] = until }
    }

    suspend fun incrementToolOpenCount(): Int {
        var newValue = 0
        context.settingsDataStore.edit { prefs ->
            val current = prefs[Keys.TOOL_OPENS_SINCE_AD] ?: 0
            newValue = current + 1
            prefs[Keys.TOOL_OPENS_SINCE_AD] = newValue
        }
        return newValue
    }

    suspend fun markInterstitialShown() {
        context.settingsDataStore.edit {
            it[Keys.TOOL_OPENS_SINCE_AD] = 0
            it[Keys.LAST_INTERSTITIAL_MS] = System.currentTimeMillis()
        }
    }

    private fun hashPin(pin: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest("$salt:$pin:hriday_studio".toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }
}
