package com.example.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DualDateInfo(
    val gregorianEn: String,
    val gregorianBn: String,
    val bengaliDateEn: String,
    val bengaliDateBn: String
)

object BengaliDateUtils {

    private val BN_MONTHS_EN = arrayOf(
        "Boishakh", "Jyoishtho", "Asharh", "Shrabon", "Bhadro", "Ashwin",
        "Kartik", "Agrahayon", "Poush", "Magh", "Falgun", "Chaitra"
    )
    private val BN_MONTHS_BN = arrayOf(
        "বৈশাখ", "জ্যৈষ্ঠ", "আষাঢ়", "শ্রাবণ", "ভাদ্র", "আশ্বিন",
        "কার্তিক", "অগ্রহায়ণ", "পৌষ", "মাঘ", "ফাল্গুন", "চৈত্র"
    )
    private val EN_MONTHS_BN = arrayOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )

    // Revised Bangladesh Bengali Calendar (effective 2019 onward)
    fun todayDualDate(date: Date = Date()): DualDateInfo {
        val cal = Calendar.getInstance().apply { time = date }
        val gYear = cal.get(Calendar.YEAR)
        val gMonth = cal.get(Calendar.MONTH) // 0-11
        val gDay = cal.get(Calendar.DAY_OF_MONTH)

        val isLeap = (gYear % 4 == 0 && gYear % 100 != 0) || (gYear % 400 == 0)

        // Start of Boishakh is April 14
        val bnYear = if (gMonth > Calendar.APRIL || (gMonth == Calendar.APRIL && gDay >= 14)) {
            gYear - 593
        } else {
            gYear - 594
        }

        val startOfBoishakh = Calendar.getInstance().apply {
            clear()
            set(if (bnYear == gYear - 593) gYear else gYear - 1, Calendar.APRIL, 14)
        }
        val currentMid = Calendar.getInstance().apply {
            clear()
            set(gYear, gMonth, gDay)
        }
        val daysDiff = ((currentMid.timeInMillis - startOfBoishakh.timeInMillis) / 86_400_000L).toInt()

        // Month lengths: first 6 months = 31 days, next 5 = 30 days (Falgun 30 in leap year else 29), Chaitra = 30
        val falgunDays = if (isLeap && bnYear != gYear - 593 || (isLeap && gMonth < Calendar.APRIL)) 30 else 29
        val monthLengths = intArrayOf(31, 31, 31, 31, 31, 31, 30, 30, 30, 30, falgunDays, 30)

        var rem = daysDiff.coerceAtLeast(0)
        var mIndex = 0
        while (mIndex < 11 && rem >= monthLengths[mIndex]) {
            rem -= monthLengths[mIndex]
            mIndex++
        }
        val bDay = rem + 1

        val gregEn = SimpleDateFormat("EEE, dd MMM yyyy", Locale.ENGLISH).format(date)
        val gregBn = NumberFormatter.toBengaliDigits("$gDay ${EN_MONTHS_BN[gMonth]} $gYear")
        val bnEn = "$bDay ${BN_MONTHS_EN[mIndex]} $bnYear"
        val bnBn = NumberFormatter.toBengaliDigits("$bDay ${BN_MONTHS_BN[mIndex]} $bnYear বঙ্গাব্দ")

        return DualDateInfo(
            gregorianEn = gregEn,
            gregorianBn = gregBn,
            bengaliDateEn = bnEn,
            bengaliDateBn = bnBn
        )
    }
}
