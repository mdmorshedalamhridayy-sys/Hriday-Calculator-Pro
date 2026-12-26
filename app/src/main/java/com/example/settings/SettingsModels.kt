package com.example.settings

enum class ThemeMode(val labelEn: String, val labelBn: String) {
    SYSTEM("System", "সিস্টেম"),
    DARK("Dark", "ডার্ক"),
    LIGHT("Light", "লাইট")
}

enum class AccentTheme(
    val labelEn: String,
    val labelBn: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val tertiaryHex: Long
) {
    PURPLE_CYAN("Purple + Cyan", "পার্পল + সায়ান", 0xFF8B5CF6, 0xFF06B6D4, 0xFFC084FC),
    ELECTRIC_BLUE("Indigo + Sky", "ইন্ডিগো + স্কাই", 0xFF6366F1, 0xFF38BDF8, 0xFF818CF8),
    EMERALD_TEAL("Emerald + Teal", "এমেরাল্ড + টিল", 0xFF10B981, 0xFF14B8A6, 0xFF34D399),
    SUNSET_AMBER("Amber + Rose", "অ্যাম্বার + রোজ", 0xFFF59E0B, 0xFFF43F5E, 0xFFFBBF24),
    VIOLET_PINK("Violet + Magenta", "ভায়োলেট + ম্যাজেন্টা", 0xFFA855F7, 0xFFEC4899, 0xFFD8B4FE)
}

enum class AppLanguage(val code: String, val label: String) {
    EN("en", "English"),
    BN("bn", "বাংলা")
}

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val accentTheme: AccentTheme = AccentTheme.PURPLE_CYAN,
    val language: AppLanguage = AppLanguage.EN,
    val useBengaliDigits: Boolean = false,
    val hapticEnabled: Boolean = true,
    val soundEnabled: Boolean = false,
    val decimalPrecision: Int = 6,
    val compactKeypad: Boolean = false,
    val scientificDefault: Boolean = false,
    val angleUnitDegrees: Boolean = true,
    val appLockEnabled: Boolean = false,
    val pinHash: String = "",
    val pinSalt: String = "",
    val lastExpression: String = "",
    val lastResult: String = "0",
    val adFreeUntilMillis: Long = 0L,
    val toolOpensSinceInterstitial: Int = 0,
    val lastInterstitialMillis: Long = 0L
) {
    val isAdFreeActive: Boolean
        get() = adFreeUntilMillis > System.currentTimeMillis()
}
