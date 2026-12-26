package com.example.tools

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.School
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.ceil

private fun parseIsoDate(str: String): Calendar? {
    return runCatching {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        val d = fmt.parse(str.trim()) ?: return null
        Calendar.getInstance().apply { time = d }
    }.getOrNull()
}

private fun formatIso(cal: Calendar): String =
    SimpleDateFormat("yyyy-MM-dd (EEE)", Locale.US).format(cal.time)

fun dateEduTools(): List<CalculatorTool> = listOf(
    CalculatorTool(
        "age_calc", ToolCategory.DATE_EDU, "Age Calculator", "বয়স ক্যালকুলেটর",
        "Exact age in years, months, days & next birthday", "বছর, মাস, দিন ও পরবর্তী জন্মদিন হিসাব",
        Icons.Outlined.Cake,
        listOf(
            dateField("dob", "Date of Birth", "জন্ম তারিখ", "2000-05-15"),
            dateField("target", "As of Date", "হিসাবের তারিখ", SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()))
        ),
        keywords = listOf("birthday", "boyosh", "dob")
    ) { m ->
        val b = parseIsoDate(m.str("dob")) ?: return@CalculatorTool err("Use YYYY-MM-DD format")
        val t = parseIsoDate(m.str("target")) ?: return@CalculatorTool err("Use YYYY-MM-DD format")
        if (b.after(t)) return@CalculatorTool err("Birth date cannot be after target date")
        var years = t.get(Calendar.YEAR) - b.get(Calendar.YEAR)
        var months = t.get(Calendar.MONTH) - b.get(Calendar.MONTH)
        var days = t.get(Calendar.DAY_OF_MONTH) - b.get(Calendar.DAY_OF_MONTH)
        if (days < 0) {
            months -= 1
            val prev = (t.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
            days += prev.getActualMaximum(Calendar.DAY_OF_MONTH)
        }
        if (months < 0) {
            years -= 1
            months += 12
        }
        val totalDays = TimeUnit.MILLISECONDS.toDays(t.timeInMillis - b.timeInMillis)
        val nextBd = (b.clone() as Calendar).apply { set(Calendar.YEAR, t.get(Calendar.YEAR)) }
        if (!nextBd.after(t)) nextBd.add(Calendar.YEAR, 1)
        val daysToBd = TimeUnit.MILLISECONDS.toDays(nextBd.timeInMillis - t.timeInMillis)
        ToolResult("Exact Age", "সঠিক বয়স", "$years Y, $months M, $days D", listOf(ResultRow("Total Days Lived", "মোট দিন", "$totalDays days", true), ResultRow("Total Weeks", "মোট সপ্তাহ", "${totalDays / 7} wks"), ResultRow("Next Birthday In", "পরবর্তী জন্মদিন", "$daysToBd days")), "Exact Gregorian calendar difference")
    },
    CalculatorTool(
        "date_diff", ToolCategory.DATE_EDU, "Date Difference", "দুই তারিখের পার্থক্য",
        "Days, weeks, months & hours between two dates", "দুটি তারিখের মধ্যে দিন, সপ্তাহ ও মাস",
        Icons.Outlined.CalendarMonth,
        listOf(dateField("d1", "Start Date", "শুরুর তারিখ", "2026-01-01"), dateField("d2", "End Date", "শেষের তারিখ", "2026-12-31"))
    ) { m ->
        val c1 = parseIsoDate(m.str("d1")) ?: return@CalculatorTool err("Use YYYY-MM-DD")
        val c2 = parseIsoDate(m.str("d2")) ?: return@CalculatorTool err("Use YYYY-MM-DD")
        val days = kotlin.math.abs(TimeUnit.MILLISECONDS.toDays(c2.timeInMillis - c1.timeInMillis))
        ToolResult("Total Days", "মোট দিন", "$days days", listOf(ResultRow("Weeks + Days", "সপ্তাহ ও দিন", "${days / 7} wks, ${days % 7} d", true), ResultRow("Approx Months", "আনুমানিক মাস", fmt(days / 30.4375, 1)), ResultRow("Total Hours", "মোট ঘণ্টা", "${days * 24} hrs")), "|Date₂ - Date₁|")
    },
    CalculatorTool(
        "add_days_date", ToolCategory.DATE_EDU, "Add / Subtract Days", "তারিখে দিন যোগ/বিয়োগ",
        "Find exact future or past date by days", "কোনো তারিখ থেকে দিন যোগ বা বাদ দিন",
        Icons.Outlined.CalendarMonth,
        listOf(dateField("start", "Start Date", "শুরুর তারিখ", "2026-12-25"), intField("days", "Days (+/-)", "দিন সংখ্যা", "90"))
    ) { m ->
        val c = parseIsoDate(m.str("start")) ?: return@CalculatorTool err("Use YYYY-MM-DD")
        c.add(Calendar.DAY_OF_YEAR, m.intVal("days"))
        ToolResult("Result Date", "প্রাপ্ত তারিখ", formatIso(c), emptyList(), "Calendar day offset")
    },
    CalculatorTool(
        "workdays_calc", ToolCategory.DATE_EDU, "Workdays Counter", "কর্মদিবস গণনা",
        "Count business days excluding weekend", "সাপ্তাহিক ছুটি বাদে কর্মদিবস গণনা",
        Icons.Outlined.CalendarMonth,
        listOf(
            dateField("d1", "Start Date", "শুরুর তারিখ", "2026-12-01"),
            dateField("d2", "End Date", "শেষের তারিখ", "2026-12-31"),
            selectField("weekend", "Weekend", "সাপ্তাহিক ছুটি", listOf("Fri & Sat (BD)", "Sat & Sun (Global)"))
        )
    ) { m ->
        val c1 = parseIsoDate(m.str("d1")) ?: return@CalculatorTool err("Use YYYY-MM-DD")
        val c2 = parseIsoDate(m.str("d2")) ?: return@CalculatorTool err("Use YYYY-MM-DD")
        if (c1.after(c2)) return@CalculatorTool err("Start must be before end")
        val isBd = m.str("weekend").startsWith("Fri")
        var work = 0; var off = 0
        val cur = c1.clone() as Calendar
        var guard = 0
        while (!cur.after(c2) && guard++ < 5000) {
            val dow = cur.get(Calendar.DAY_OF_WEEK)
            val isOff = if (isBd) (dow == Calendar.FRIDAY || dow == Calendar.SATURDAY) else (dow == Calendar.SATURDAY || dow == Calendar.SUNDAY)
            if (isOff) off++ else work++
            cur.add(Calendar.DAY_OF_YEAR, 1)
        }
        ToolResult("Working Days", "কর্মদিবস", "$work days", listOf(ResultRow("Weekend Days", "ছুটির দিন", "$off days", true)), "Excludes selected weekend pair")
    },
    CalculatorTool(
        "time_duration", ToolCategory.DATE_EDU, "Time Duration Calc", "সময়ের পার্থক্য",
        "Hours & minutes between two 24h timestamps", "দুটি সময়ের মধ্যবর্তী ঘণ্টা ও মিনিট",
        Icons.Outlined.Schedule,
        listOf(
            intField("h1", "Start Hour (0-23)", "শুরুর ঘণ্টা", "9"),
            intField("m1", "Start Min", "শুরুর মিনিট", "30"),
            intField("h2", "End Hour (0-23)", "শেষের ঘণ্টা", "17"),
            intField("m2", "End Min", "শেষের মিনিট", "45")
        )
    ) { m ->
        val s = m.intVal("h1") * 60 + m.intVal("m1")
        var e = m.intVal("h2") * 60 + m.intVal("m2")
        if (e < s) e += 1440
        val diff = e - s
        ToolResult("Duration", "মোট সময়", "${diff / 60}h ${diff % 60}m", listOf(ResultRow("Decimal Hours", "দশমিক ঘণ্টা", fmt(diff / 60.0, 2), true), ResultRow("Total Minutes", "মোট মিনিট", "$diff mins")), "Handles overnight shift wrap")
    },
    CalculatorTool(
        "timezone_offset", ToolCategory.DATE_EDU, "Time Zone Converter", "সময় অঞ্চল রূপান্তর",
        "Shift time from BST (GMT+6) to global zones", "বাংলাদেশ সময় থেকে বিশ্বের সময়",
        Icons.Outlined.Schedule,
        listOf(
            intField("hr", "Hour (0-23)", "ঘণ্টা", "20"),
            intField("min", "Minute", "মিনিট", "0"),
            numField("fromOff", "From UTC Offset", "হতে (UTC)", "6"),
            numField("toOff", "To UTC Offset", "তে (UTC)", "-5")
        )
    ) { m ->
        val srcMin = m.intVal("hr") * 60 + m.intVal("min")
        val shift = ((m.num("toOff") - m.num("fromOff")) * 60).toInt()
        val res = ((srcMin + shift) % 1440 + 1440) % 1440
        ToolResult("Converted Time", "রূপান্তরিত সময়", String.format(Locale.US, "%02d:%02d", res / 60, res % 60), listOf(ResultRow("Difference", "পার্থক্য", "${fmt(m.num("toOff") - m.num("fromOff"), 1)} hrs", true)), "Target = Source + (toUTC - fromUTC)")
    },
    CalculatorTool(
        "gpa_bd_ssc_hsc", ToolCategory.DATE_EDU, "BD GPA (5.0 Scale)", "জিপিএ (এসএসসি/এইচএসসি)",
        "Average marks across subjects into BD 5.0 GPA", "বাংলাদেশ ৫.০০ স্কেলে জিপিএ নির্ণয়",
        Icons.Outlined.School,
        listOf(textListField("marks", "Subject Marks (0-100)", "বিষয়ের নম্বর তালিকা", "84, 78, 91, 72, 66, 88")),
        isBdSpecial = true
    ) { m ->
        val marks = m.numList("marks")
        if (marks.isEmpty()) return@CalculatorTool err("Enter subject marks")
        val points = marks.map {
            when {
                it >= 80 -> 5.0; it >= 70 -> 4.0; it >= 60 -> 3.5
                it >= 50 -> 3.0; it >= 40 -> 2.0; it >= 33 -> 1.0; else -> 0.0
            }
        }
        val failed = points.any { it == 0.0 }
        val gpa = if (failed) 0.0 else points.average()
        val grade = when {
            gpa >= 5.0 -> "A+"; gpa >= 4.0 -> "A"; gpa >= 3.5 -> "A-"
            gpa >= 3.0 -> "B"; gpa >= 2.0 -> "C"; gpa >= 1.0 -> "D"; else -> "F"
        }
        ToolResult("GPA (Scale 5.0)", "জিপিএ (৫.০০)", fmt(gpa, 2), listOf(ResultRow("Letter Grade", "গ্রেড", grade, true), ResultRow("Average Mark", "গড় নম্বর", "${fmt(marks.average(), 1)}%"), ResultRow("Subjects", "বিষয়", "${marks.size}")), "BD NCTB 80+=5.0, 70+=4.0, 60+=3.5, 50+=3.0, 40+=2.0, 33+=1.0")
    },
    CalculatorTool(
        "cgpa_univ", ToolCategory.DATE_EDU, "University CGPA (4.0)", "সিজিপিএ (৪.০০ স্কেল)",
        "Credit-weighted cumulative GPA calculation", "ক্রেডিট অনুযায়ী সিজিপিএ হিসাব",
        Icons.Outlined.School,
        listOf(
            textListField("gpas", "Course Grade Points", "কোর্স জিপিএ তালিকা", "3.75, 3.50, 4.00, 3.25"),
            textListField("credits", "Course Credits", "ক্রেডিট তালিকা", "3, 3, 4, 2")
        )
    ) { m ->
        val g = m.numList("gpas"); val c = m.numList("credits")
        if (g.isEmpty() || g.size != c.size || c.sum() == 0.0) return@CalculatorTool err("Equal counts of GPA and credits needed")
        val cgpa = g.zip(c).sumOf { it.first * it.second } / c.sum()
        ToolResult("CGPA (Scale 4.0)", "সিজিপিএ", fmt(cgpa, 2), listOf(ResultRow("Total Credits", "মোট ক্রেডিট", fmt(c.sum(), 1), true)), "Σ(GP × Credit) / ΣCredit")
    },
    CalculatorTool(
        "pct_to_gpa", ToolCategory.DATE_EDU, "Percentage → GPA", "নম্বর % → জিপিএ",
        "Convert marks percentage into 4.0 & 5.0 scale", "শতাংশ নম্বরকে ৪.০ ও ৫.০ জিপিএ তে রূপান্তর",
        Icons.Outlined.School,
        listOf(numField("pct", "Marks Percentage", "প্রাপ্ত নম্বর %", "82", "%"))
    ) { m ->
        val p = m.num("pct").coerceIn(0.0, 100.0)
        val g4 = (p / 100.0) * 4.0
        val g5 = when { p >= 80 -> 5.0; p >= 70 -> 4.0; p >= 60 -> 3.5; p >= 50 -> 3.0; p >= 40 -> 2.0; p >= 33 -> 1.0; else -> 0.0 }
        ToolResult("BD Scale (5.0)", "জিপিএ (৫.০)", fmt(g5, 2), listOf(ResultRow("Linear 4.0 Scale", "৪.০ স্কেল", fmt(g4, 2), true)), "Proportional 4.0 & NCTB 5.0")
    },
    CalculatorTool(
        "attendance_calc", ToolCategory.DATE_EDU, "Attendance Tracker", "উপস্থিতি ক্যালকুলেটর",
        "Classes needed to hit 75% or safe skips left", "৭৫% উপস্থিতির জন্য আর কতটি ক্লাস লাগবে",
        Icons.Outlined.School,
        listOf(intField("attended", "Classes Attended", "উপস্থিত ক্লাস", "28"), intField("total", "Total Held", "মোট ক্লাস", "40"), numField("target", "Target %", "লক্ষ্য %", "75", "%"))
    ) { m ->
        val a = m.intVal("attended"); val t = m.intVal("total").coerceAtLeast(1)
        val req = m.num("target", 75.0) / 100.0
        val cur = a * 100.0 / t
        val status = if (a.toDouble() / t >= req) {
            val canSkip = kotlin.math.floor(a / req - t).toInt().coerceAtLeast(0)
            "Can skip $canSkip class(es)"
        } else {
            val need = ceil((req * t - a) / (1 - req).coerceAtLeast(0.01)).toInt().coerceAtLeast(0)
            "Attend next $need class(es)"
        }
        ToolResult("Current Attendance", "বর্তমান উপস্থিতি", "${fmt(cur, 1)}%", listOf(ResultRow("Action Needed", "করণীয়", status, true)), "Solve (a+x)/(t+x) ≥ target")
    },
    CalculatorTool(
        "exam_target_score", ToolCategory.DATE_EDU, "Exam Score Needed", "পরীক্ষায় কাঙ্ক্ষিত নম্বর",
        "Final exam marks required for target grade", "লক্ষ্য গ্রেড পেতে ফাইনালে কত নম্বর লাগবে",
        Icons.Outlined.School,
        listOf(numField("cur", "Current Score %", "বর্তমান স্কোর %", "72"), numField("finalWt", "Final Exam Weight %", "ফাইনালের গুরুত্ব %", "40"), numField("goal", "Goal Overall %", "লক্ষ্য স্কোর %", "80"))
    ) { m ->
        val w = (m.num("finalWt") / 100.0).coerceIn(0.01, 1.0)
        val need = (m.num("goal") - m.num("cur") * (1 - w)) / w
        ToolResult("Need on Final", "ফাইনালে প্রয়োজন", "${fmt(need, 1)}%", listOf(ResultRow("Achievable?", "সম্ভব?", if (need <= 100) "Yes" else "Over 100%", true)), "(Goal - Current×(1-w)) / w")
    },
    CalculatorTool(
        "study_planner", ToolCategory.DATE_EDU, "Study Time Planner", "পড়াশোনার রুটিন হিসাব",
        "Hours per day per subject before exam date", "পরীক্ষার আগে প্রতিদিন বিষয়ভিত্তিক সময়",
        Icons.Outlined.Schedule,
        listOf(intField("subjects", "Subjects", "বিষয় সংখ্যা", "6"), numField("hrsPerSub", "Hours / Subject", "প্রতি বিষয়ের ঘণ্টা", "18"), intField("days", "Days Left", "বাকি দিন", "20"))
    ) { m ->
        val total = m.intVal("subjects") * m.num("hrsPerSub")
        val perDay = total / m.intVal("days", 1).coerceAtLeast(1)
        ToolResult("Study Hours / Day", "দৈনিক পড়াশোনা", "${fmt(perDay, 2)} hrs/day", listOf(ResultRow("Total Hours", "মোট ঘণ্টা", "${fmt(total, 0)} hrs", true)), "Total / Days Remaining")
    },
    CalculatorTool(
        "typing_wpm", ToolCategory.DATE_EDU, "Typing Speed (WPM)", "টাইপিং স্পিড (WPM)",
        "Net words per minute & accuracy percentage", "প্রতি মিনিটে শব্দ সংখ্যা ও নির্ভুলতা",
        Icons.Outlined.School,
        listOf(intField("chars", "Total Characters", "মোট অক্ষর", "1250"), intField("errors", "Mistakes", "ভুল সংখ্যা", "12"), numField("mins", "Time (Minutes)", "সময় (মিনিট)", "5"))
    ) { m ->
        val gross = (m.intVal("chars") / 5.0) / m.num("mins", 1.0).coerceAtLeast(0.1)
        val net = (gross - m.intVal("errors") / m.num("mins", 1.0).coerceAtLeast(0.1)).coerceAtLeast(0.0)
        val acc = ((m.intVal("chars") - m.intVal("errors") * 5).coerceAtLeast(0) * 100.0 / m.intVal("chars").coerceAtLeast(1))
        ToolResult("Net Speed", "নিট গতি", "${fmt(net, 1)} WPM", listOf(ResultRow("Gross Speed", "মোট গতি", "${fmt(gross, 1)} WPM"), ResultRow("Accuracy", "নির্ভুলতা", "${fmt(acc, 1)}%", true)), "(Chars ÷ 5 - Errors) / Minutes")
    },
    CalculatorTool(
        "reading_time", ToolCategory.DATE_EDU, "Reading Time Est.", "পড়ার সময় হিসাব",
        "Time to finish any book or article by pages", "বই বা আর্টিকেল পড়তে মোট সময়",
        Icons.Outlined.School,
        listOf(intField("pages", "Pages", "পৃষ্ঠা সংখ্যা", "240"), numField("wordsPage", "Words / Page", "প্রতি পৃষ্ঠায় শব্দ", "280"), numField("wpm", "Reading Speed (WPM)", "গতি (WPM)", "220"))
    ) { m ->
        val mins = (m.intVal("pages") * m.num("wordsPage")) / m.num("wpm", 220.0).coerceAtLeast(1.0)
        ToolResult("Reading Time", "পড়ার সময়", "${(mins / 60).toInt()}h ${(mins % 60).toInt()}m", listOf(ResultRow("Total Words", "মোট শব্দ", fmt(m.intVal("pages") * m.num("wordsPage"), 0))), "Pages × Words / WPM")
    }
)
