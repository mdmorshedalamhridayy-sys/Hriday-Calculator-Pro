package com.example.utils

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale
import kotlin.math.abs

object NumberFormatter {

    private val BENGALI_DIGITS = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    fun toBengaliDigits(input: String): String = buildString(input.length) {
        for (ch in input) {
            if (ch in '0'..'9') append(BENGALI_DIGITS[ch - '0']) else append(ch)
        }
    }

    fun toEnglishDigits(input: String): String = buildString(input.length) {
        for (ch in input) {
            val idx = BENGALI_DIGITS.indexOf(ch)
            if (idx >= 0) append(('0' + idx)) else append(ch)
        }
    }

    fun localize(text: String, useBengali: Boolean): String =
        if (useBengali) toBengaliDigits(text) else text

    fun parseDouble(raw: String): Double? {
        val cleaned = toEnglishDigits(raw)
            .replace(",", "")
            .replace("৳", "")
            .replace(" ", "")
            .trim()
        if (cleaned.isEmpty() || cleaned == "-" || cleaned == ".") return null
        return cleaned.toDoubleOrNull()?.takeIf { it.isFinite() }
    }

    fun formatNumber(
        value: Double,
        precision: Int = 6,
        useBengali: Boolean = false,
        useGrouping: Boolean = true,
        forceScientific: Boolean = false
    ): String {
        if (value.isNaN()) return "Error"
        if (!value.isFinite()) return if (value > 0) "∞" else "-∞"
        val normalized = if (abs(value) < 1e-12) 0.0 else value
        val absVal = abs(normalized)
        val raw = if (forceScientific || (absVal != 0.0 && (absVal >= 1e12 || absVal < 1e-6))) {
            String.format(Locale.US, "%.${precision.coerceIn(2, 8)}E", normalized)
                .replace(Regex("(\\.\\d*?)0+E"), "$1E")
                .replace(".E", "E")
        } else {
            val bd = BigDecimal.valueOf(normalized)
                .setScale(precision.coerceIn(0, 10), RoundingMode.HALF_UP)
                .stripTrailingZeros()
            val plain = if (bd.compareTo(BigDecimal.ZERO) == 0) "0" else bd.toPlainString()
            if (useGrouping) addStandardGrouping(plain) else plain
        }
        return localize(raw, useBengali)
    }

    fun formatBdt(
        amount: Double,
        decimals: Int = 2,
        useBengali: Boolean = false,
        includeSymbol: Boolean = true
    ): String {
        if (!amount.isFinite()) return "Error"
        val sign = if (amount < 0) "-" else ""
        val bd = BigDecimal.valueOf(abs(amount))
            .setScale(decimals.coerceIn(0, 4), RoundingMode.HALF_UP)
        val parts = bd.toPlainString().split(".")
        val intPart = addIndianLakhGrouping(parts[0])
        val fracPart = if (parts.size > 1 && decimals > 0) ".${parts[1]}" else ""
        val symbol = if (includeSymbol) "৳" else ""
        return localize("$sign$symbol$intPart$fracPart", useBengali)
    }

    private fun addStandardGrouping(plain: String): String {
        val sign = if (plain.startsWith("-")) "-" else ""
        val body = plain.removePrefix("-")
        val parts = body.split(".")
        val intPart = parts[0]
        val grouped = intPart.reversed().chunked(3).joinToString(",").reversed()
        return if (parts.size > 1) "$sign$grouped.${parts[1]}" else "$sign$grouped"
    }

    private fun addIndianLakhGrouping(digits: String): String {
        if (digits.length <= 3) return digits
        val lastThree = digits.takeLast(3)
        val remaining = digits.dropLast(3)
        val groupedRem = remaining.reversed().chunked(2).joinToString(",").reversed()
        return "$groupedRem,$lastThree"
    }
}
