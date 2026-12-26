package com.example.utils

import com.example.settings.AppLanguage

data class UiText(val en: String, val bn: String) {
    fun get(lang: AppLanguage): String = if (lang == AppLanguage.BN) bn else en
}

object AppStrings {
    val appName = UiText("Hriday Calculator Pro", "হৃদয় ক্যালকুলেটর প্রো")
    val poweredBy = UiText("Powered by Hriday Studio", "পাওয়ার্ড বাই হৃদয় স্টুডিও")
    val navHome = UiText("Home", "হোম")
    val navCalc = UiText("Calc", "ক্যালক")
    val navTools = UiText("Tools", "টুলস")
    val navHistory = UiText("History", "হিস্ট্রি")
    val navSettings = UiText("Settings", "সেটিংস")

    val searchTools = UiText("Search 170+ calculators...", "১৭০+ ক্যালকুলেটর খুঁজুন...")
    val searchHistory = UiText("Search history...", "হিস্ট্রি খুঁজুন...")
    val favorites = UiText("Favorites", "পছন্দের টুলস")
    val bdSpecialHub = UiText("Bangladesh Hub", "বাংলাদেশ হাব")
    val allTools = UiText("All Tools", "সব টুলস")
    val recentCalculations = UiText("Recent Calculations", "সাম্প্রতিক হিসাব")
    val quickActions = UiText("Quick Actions", "দ্রুত শুরু")
    val basicCalc = UiText("Basic", "বেসিক")
    val scientificCalc = UiText("Scientific", "সায়েন্টিফিক")
    val calculationsToday = UiText("Today", "আজ")
    val totalCalcs = UiText("Total Calcs", "মোট হিসাব")
    val toolsUsed = UiText("Tools Used", "ব্যবহৃত টুল")
    val availableTools = UiText("Tools", "টুল সংখ্যা")
    val calculate = UiText("Calculate", "হিসাব করুন")
    val reset = UiText("Reset", "রিসেট")
    val copy = UiText("Copy", "কপি")
    val paste = UiText("Paste", "পেস্ট")
    val share = UiText("Share", "শেয়ার")
    val save = UiText("Save", "সংরক্ষণ")
    val copied = UiText("Copied to clipboard", "ক্লিপবোর্ডে কপি হয়েছে")
    val savedHistory = UiText("Saved to history", "হিস্ট্রিতে সংরক্ষিত")
    val formula = UiText("Formula / Method", "সূত্র / পদ্ধতি")
    val breakdown = UiText("Breakdown", "বিস্তারিত হিসাব")
    val noHistory = UiText("No calculations saved yet", "এখনো কোনো হিসাব সংরক্ষিত নেই")
    val noFavorites = UiText("Star any tool to pin it here", "যেকোনো টুল স্টার করলে এখানে দেখাবে")
    val exportTxt = UiText("Export TXT", "TXT এক্সপোর্ট")
    val exportPdf = UiText("Export PDF", "PDF এক্সপোর্ট")
    val clearAll = UiText("Clear", "মুছুন")
    val aboutStudio = UiText("About Hriday Studio", "হৃদয় স্টুডিও সম্পর্কে")
    val appearance = UiText("Appearance & Theme", "থিম ও ডিজাইন")
    val languageSection = UiText("Language & Digits", "ভাষা ও সংখ্যা")
    val calculatorPrefs = UiText("Calculator Preferences", "ক্যালকুলেটর সেটিংস")
    val securitySection = UiText("App Lock Security", "অ্যাপ লক নিরাপত্তা")
    val dataSection = UiText("Backup & Restore", "ব্যাকআপ ও রিস্টোর")
    val adsSection = UiText("Ads & Privacy", "বিজ্ঞাপন ও প্রাইভেসি")
    val unlockApp = UiText("Enter PIN to Unlock", "আনলক করতে পিন দিন")
    val wrongPin = UiText("Incorrect PIN. Try again.", "ভুল পিন। আবার চেষ্টা করুন।")
}
