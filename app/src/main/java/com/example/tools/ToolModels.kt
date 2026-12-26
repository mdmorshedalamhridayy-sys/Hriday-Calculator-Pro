package com.example.tools

import androidx.compose.ui.graphics.vector.ImageVector
import com.example.utils.NumberFormatter

enum class ToolCategory(
    val id: String,
    val titleEn: String,
    val titleBn: String,
    val isBdFocused: Boolean = false
) {
    CORE_MATH("math", "Core & Math", "গণিত"),
    STATISTICS("stats", "Statistics", "পরিসংখ্যান"),
    FINANCE("finance", "Finance & Loan", "অর্থ ও ঋণ"),
    BUSINESS("business", "Business & Tax", "ব্যবসা ও কর"),
    BD_MONEY("bd_money", "Currency & BDT", "টাকা ও কারেন্সি", true),
    BD_LAND("bd_land", "BD Land", "জমি পরিমাপ", true),
    GOLD("gold", "Gold & Jewelry", "স্বর্ণ ও গহনা", true),
    CONSTRUCTION("construction", "Construction", "নির্মাণ কাজ"),
    CONVERTERS("converters", "Unit Converters", "একক রূপান্তর"),
    GEOMETRY("geometry", "Geometry", "জ্যামিতি"),
    DATE_EDU("date_edu", "Date & Study", "তারিখ ও শিক্ষা"),
    HEALTH_PHYSICS("health_physics", "Health & Physics", "স্বাস্থ্য ও পদার্থ")
}

sealed interface ToolInputType {
    data object Number : ToolInputType
    data object Integer : ToolInputType
    data object TextList : ToolInputType
    data object Date : ToolInputType
    data class Select(val options: List<String>) : ToolInputType
}

data class ToolInputField(
    val key: String,
    val labelEn: String,
    val labelBn: String,
    val defaultValue: String = "",
    val hintEn: String = "",
    val type: ToolInputType = ToolInputType.Number,
    val suffix: String = ""
)

data class ResultRow(
    val labelEn: String,
    val labelBn: String,
    val value: String,
    val highlight: Boolean = false
)

data class ToolResult(
    val primaryLabelEn: String,
    val primaryLabelBn: String,
    val primaryValue: String,
    val rows: List<ResultRow> = emptyList(),
    val formula: String = "",
    val error: String? = null
)

data class CalculatorTool(
    val id: String,
    val category: ToolCategory,
    val nameEn: String,
    val nameBn: String,
    val descEn: String,
    val descBn: String,
    val icon: ImageVector,
    val fields: List<ToolInputField>,
    val isBdSpecial: Boolean = category.isBdFocused,
    val keywords: List<String> = emptyList(),
    val compute: (Map<String, String>) -> ToolResult
)

internal fun Map<String, String>.num(key: String, fallback: Double = 0.0): Double =
    NumberFormatter.parseDouble(this[key] ?: "") ?: fallback

internal fun Map<String, String>.intVal(key: String, fallback: Int = 0): Int =
    (NumberFormatter.parseDouble(this[key] ?: "") ?: fallback.toDouble()).toInt()

internal fun Map<String, String>.str(key: String, fallback: String = ""): String =
    this[key]?.ifBlank { fallback } ?: fallback

internal fun Map<String, String>.numList(key: String): List<Double> =
    (this[key] ?: "").split(",", " ", "\n", ";")
        .mapNotNull { NumberFormatter.parseDouble(it) }

internal fun fmt(v: Double, prec: Int = 4): String =
    NumberFormatter.formatNumber(v, precision = prec, useBengali = false)

internal fun bdt(v: Double, decimals: Int = 2): String =
    NumberFormatter.formatBdt(v, decimals = decimals, useBengali = false)

internal fun err(msg: String): ToolResult = ToolResult(
    primaryLabelEn = "Validation Error",
    primaryLabelBn = "ত্রুটি",
    primaryValue = "—",
    error = msg
)

internal fun numField(
    key: String,
    en: String,
    bn: String,
    def: String,
    suffix: String = ""
) = ToolInputField(key, en, bn, def, type = ToolInputType.Number, suffix = suffix)

internal fun intField(
    key: String,
    en: String,
    bn: String,
    def: String,
    suffix: String = ""
) = ToolInputField(key, en, bn, def, type = ToolInputType.Integer, suffix = suffix)

internal fun selectField(
    key: String,
    en: String,
    bn: String,
    options: List<String>,
    def: String = options.first()
) = ToolInputField(key, en, bn, def, type = ToolInputType.Select(options))

internal fun textListField(
    key: String,
    en: String,
    bn: String,
    def: String,
    hint: String = "Comma separated"
) = ToolInputField(key, en, bn, def, hintEn = hint, type = ToolInputType.TextList)

internal fun dateField(
    key: String,
    en: String,
    bn: String,
    def: String
) = ToolInputField(key, en, bn, def, hintEn = "YYYY-MM-DD", type = ToolInputType.Date)
