package com.example.tools

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.BarChart
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.pow
import kotlin.math.sqrt

private fun statsMedian(sorted: List<Double>): Double {
    val n = sorted.size
    return if (n % 2 == 1) sorted[n / 2] else (sorted[n / 2 - 1] + sorted[n / 2]) / 2.0
}

private fun binomCoeff(n: Int, k: Int): Double {
    var r = 1.0
    for (i in 1..k.coerceAtMost(n - k)) r = r * (n - i + 1) / i
    return r
}

fun statisticsTools(): List<CalculatorTool> = listOf(
    CalculatorTool(
        "mean_median_mode", ToolCategory.STATISTICS, "Mean, Median & Mode", "গড়, মধ্যক ও প্রচুরক",
        "Central tendency summary of any dataset", "যেকোনো উপাত্তের গড়, মধ্যক, প্রচুরক ও পরিসর",
        Icons.Outlined.BarChart,
        listOf(textListField("data", "Numbers", "সংখ্যাগুলো", "12, 15, 18, 15, 22, 28, 15"))
    ) { m ->
        val nums = m.numList("data")
        if (nums.isEmpty()) return@CalculatorTool err("Enter at least one number")
        val sorted = nums.sorted()
        val mean = nums.average()
        val median = statsMedian(sorted)
        val counts = nums.groupingBy { it }.eachCount()
        val maxF = counts.values.maxOrNull() ?: 1
        val modes = if (maxF == 1) "No mode" else counts.filterValues { it == maxF }.keys.joinToString(", ") { fmt(it, 2) }
        ToolResult(
            "Mean (Average)", "গড়", fmt(mean, 4),
            listOf(
                ResultRow("Median", "মধ্যক", fmt(median, 4), true),
                ResultRow("Mode", "প্রচুরক", modes),
                ResultRow("Range", "পরিসর", fmt(sorted.last() - sorted.first(), 4)),
                ResultRow("Sum / Count", "যোগফল / সংখ্যা", "${fmt(nums.sum(), 2)} / ${nums.size}")
            ),
            "Mean = Σx / n"
        )
    },
    CalculatorTool(
        "std_dev", ToolCategory.STATISTICS, "Standard Deviation", "পরিমিত ব্যবধান ও ভেদাঙ্ক",
        "Sample & population variance and SD", "নমুনা ও সমগ্রক পরিমিত ব্যবধান",
        Icons.Outlined.Analytics,
        listOf(textListField("data", "Dataset", "উপাত্ত", "10, 12, 23, 23, 16, 23, 21, 16"))
    ) { m ->
        val nums = m.numList("data")
        if (nums.size < 2) return@CalculatorTool err("Enter at least 2 numbers")
        val mean = nums.average()
        val sq = nums.sumOf { (it - mean).pow(2) }
        val popVar = sq / nums.size
        val sampleVar = sq / (nums.size - 1)
        ToolResult(
            "Sample SD (s)", "নমুনা পরিমিত ব্যবধান", fmt(sqrt(sampleVar), 4),
            listOf(
                ResultRow("Population SD (σ)", "সমগ্রক পরিমিত ব্যবধান", fmt(sqrt(popVar), 4), true),
                ResultRow("Sample Variance (s²)", "নমুনা ভেদাঙ্ক", fmt(sampleVar, 4)),
                ResultRow("Population Variance", "সমগ্রক ভেদাঙ্ক", fmt(popVar, 4)),
                ResultRow("Mean", "গড়", fmt(mean, 4))
            ),
            "s = √(Σ(x - x̄)² / (n - 1))"
        )
    },
    CalculatorTool(
        "z_score", ToolCategory.STATISTICS, "Z-Score Calculator", "জেড-স্কোর ক্যালকুলেটর",
        "Standardized score from mean and SD", "গড় ও SD থেকে জেড-স্কোর",
        Icons.Outlined.Analytics,
        listOf(
            numField("x", "Value (x)", "মান (x)", "85"),
            numField("mean", "Mean (μ)", "গড় (μ)", "70"),
            numField("sd", "Std Dev (σ)", "পরিমিত ব্যবধান (σ)", "10")
        )
    ) { m ->
        val sd = m.num("sd")
        if (sd <= 0.0) return@CalculatorTool err("SD must be > 0")
        val z = (m.num("x") - m.num("mean")) / sd
        ToolResult("Z-Score", "জেড-স্কোর", fmt(z, 4), listOf(ResultRow("Position", "অবস্থান", if (z >= 0) "${fmt(z, 2)} SD above mean" else "${fmt(abs(z), 2)} SD below mean")), "z = (x - μ) / σ")
    },
    CalculatorTool(
        "probability_calc", ToolCategory.STATISTICS, "Probability Calculator", "সম্ভাবনা ক্যালকুলেটর",
        "Single, complement & independent events", "ঘটনার সম্ভাবনা ও বিপরীত সম্ভাবনা",
        Icons.Outlined.BarChart,
        listOf(
            numField("fav", "Favorable Outcomes", "অনুকূল ফলাফল", "3"),
            numField("total", "Total Outcomes", "মোট ফলাফল", "10"),
            intField("trials", "Repeated Trials", "পরীক্ষার সংখ্যা", "2")
        )
    ) { m ->
        val fav = m.num("fav"); val tot = m.num("total"); val t = m.intVal("trials", 1).coerceAtLeast(1)
        if (tot <= 0 || fav < 0 || fav > tot) return@CalculatorTool err("Require 0 ≤ favorable ≤ total")
        val p = fav / tot
        val pNot = 1 - p
        val pAtLeastOnce = 1 - pNot.pow(t)
        ToolResult(
            "Probability P(A)", "সম্ভাবনা P(A)", "${fmt(p * 100, 2)}%",
            listOf(
                ResultRow("Decimal", "দশমিক", fmt(p, 5)),
                ResultRow("Complement P(A')", "বিপরীত সম্ভাবনা", "${fmt(pNot * 100, 2)}%"),
                ResultRow("At least 1 in $t tries", "কমপক্ষে একবার ($t বারে)", "${fmt(pAtLeastOnce * 100, 2)}%", true)
            ),
            "P(A) = favorable / total"
        )
    },
    CalculatorTool(
        "weighted_avg", ToolCategory.STATISTICS, "Weighted Average", "ভারযুক্ত গড়",
        "Compute weighted mean from paired values", "মান ও গুরুত্ব অনুযায়ী ভারযুক্ত গড়",
        Icons.Outlined.Analytics,
        listOf(
            textListField("values", "Values", "মানসমূহ", "80, 90, 75, 88"),
            textListField("weights", "Weights", "গুরুত্ব / ওজন", "20, 30, 25, 25")
        )
    ) { m ->
        val vals = m.numList("values")
        val wts = m.numList("weights")
        if (vals.isEmpty() || vals.size != wts.size || wts.sum() == 0.0) return@CalculatorTool err("Provide equal counts of values and weights")
        val res = vals.zip(wts).sumOf { it.first * it.second } / wts.sum()
        ToolResult("Weighted Average", "ভারযুক্ত গড়", fmt(res, 4), listOf(ResultRow("Total Weight", "মোট গুরুত্ব", fmt(wts.sum(), 2))), "Σ(x·w) / Σw")
    },
    CalculatorTool(
        "pearson_corr", ToolCategory.STATISTICS, "Correlation (Pearson r)", "সহসম্বন্ধ (Pearson r)",
        "Measure linear strength between X and Y", "X ও Y এর রৈখিক সম্পর্ক",
        Icons.Outlined.Analytics,
        listOf(
            textListField("x", "X Values", "X মান", "1, 2, 3, 4, 5"),
            textListField("y", "Y Values", "Y মান", "2, 4, 5, 4, 5")
        )
    ) { m ->
        val x = m.numList("x"); val y = m.numList("y")
        if (x.size < 2 || x.size != y.size) return@CalculatorTool err("X and Y must have equal count ≥ 2")
        val mx = x.average(); val my = y.average()
        val num = x.zip(y).sumOf { (it.first - mx) * (it.second - my) }
        val den = sqrt(x.sumOf { (it - mx).pow(2) } * y.sumOf { (it - my).pow(2) })
        if (den == 0.0) return@CalculatorTool err("Variance cannot be zero")
        val r = num / den
        ToolResult("Pearson r", "সহসম্বন্ধ r", fmt(r, 4), listOf(ResultRow("R² (Determination)", "R² মান", fmt(r * r, 4), true)), "r = Σ(dx·dy) / √(Σdx²·Σdy²)")
    },
    CalculatorTool(
        "percent_error", ToolCategory.STATISTICS, "Percent Error", "শতাংশ ত্রুটি",
        "Compare measured vs theoretical value", "পরিমাপকৃত ও প্রকৃত মানের ত্রুটি %",
        Icons.Outlined.Analytics,
        listOf(
            numField("measured", "Measured Value", "পরিমাপকৃত মান", "9.6"),
            numField("exact", "Exact / True Value", "প্রকৃত মান", "9.81")
        )
    ) { m ->
        val meas = m.num("measured"); val exact = m.num("exact")
        if (exact == 0.0) return@CalculatorTool err("Exact value cannot be 0")
        val errPct = abs(meas - exact) / abs(exact) * 100.0
        ToolResult("Percent Error", "শতাংশ ত্রুটি", "${fmt(errPct, 3)}%", listOf(ResultRow("Absolute Error", "পরম ত্রুটি", fmt(abs(meas - exact), 4), true)), "|Measured - Exact| / |Exact| × 100")
    },
    CalculatorTool(
        "sample_size", ToolCategory.STATISTICS, "Survey Sample Size", "নমুনা আকার ক্যালকুলেটর",
        "Minimum sample size for margin of error", "জরিপের প্রয়োজনীয় নমুনা সংখ্যা",
        Icons.Outlined.BarChart,
        listOf(
            numField("pop", "Population (0 = ∞)", "মোট জনসংখ্যা", "10000"),
            selectField("conf", "Confidence Level", "আস্থা স্তর", listOf("90%", "95%", "99%"), "95%"),
            numField("moe", "Margin of Error (%)", "ত্রুটির মার্জিন (%)", "5", "%")
        )
    ) { m ->
        val z = when (m.str("conf")) {
            "90%" -> 1.645
            "99%" -> 2.576
            else -> 1.96
        }
        val e = (m.num("moe", 5.0) / 100.0).coerceAtLeast(0.001)
        val n0 = (z * z * 0.25) / (e * e)
        val pop = m.num("pop")
        val adj = if (pop > 0) n0 / (1 + (n0 - 1) / pop) else n0
        ToolResult("Required Sample", "প্রয়োজনীয় নমুনা", ceil(adj).toInt().toString(), listOf(ResultRow("Infinite Pop n₀", "অসীম জনসংখ্যা n₀", ceil(n0).toInt().toString())), "n = Z²p(1-p)/e² adjusted")
    },
    CalculatorTool(
        "cv_calc", ToolCategory.STATISTICS, "Coeff of Variation", "ব্যবধানাঙ্ক (CV%)",
        "Relative dispersion percentage", "আপেক্ষিক বিস্তার শতাংশ নির্ণয়",
        Icons.Outlined.Analytics,
        listOf(
            numField("sd", "Std Deviation", "পরিমিত ব্যবধান", "15"),
            numField("mean", "Mean", "গড়", "120")
        )
    ) { m ->
        val mean = m.num("mean")
        if (mean == 0.0) return@CalculatorTool err("Mean cannot be 0")
        val cv = (m.num("sd") / abs(mean)) * 100.0
        ToolResult("CV (%)", "ব্যবধানাঙ্ক", "${fmt(cv, 3)}%", emptyList(), "CV = (σ / |μ|) × 100")
    },
    CalculatorTool(
        "quartiles_iqr", ToolCategory.STATISTICS, "Quartiles & IQR", "চতুর্থক ও IQR",
        "Find Q1, Q2, Q3 and interquartile range", "Q1, Q2, Q3 ও আন্তঃচতুর্থক পরিসর",
        Icons.Outlined.BarChart,
        listOf(textListField("data", "Numbers", "উপাত্ত", "7, 15, 36, 39, 40, 41, 42, 43, 47, 49"))
    ) { m ->
        val sorted = m.numList("data").sorted()
        if (sorted.size < 4) return@CalculatorTool err("Enter at least 4 numbers")
        val mid = sorted.size / 2
        val q1 = statsMedian(sorted.subList(0, mid))
        val q2 = statsMedian(sorted)
        val q3 = statsMedian(sorted.subList(if (sorted.size % 2 == 0) mid else mid + 1, sorted.size))
        ToolResult("IQR (Q3 - Q1)", "আন্তঃচতুর্থক পরিসর", fmt(q3 - q1, 3), listOf(ResultRow("Q1 (25th)", "Q1", fmt(q1, 3), true), ResultRow("Q2 (Median)", "মধ্যক Q2", fmt(q2, 3)), ResultRow("Q3 (75th)", "Q3", fmt(q3, 3), true)), "IQR = Q3 - Q1")
    },
    CalculatorTool(
        "binomial_prob", ToolCategory.STATISTICS, "Binomial Probability", "দ্বিপদী সম্ভাবনা",
        "P(X = k) across n Bernoulli trials", "n বার চেষ্টায় k বার সফলতার সম্ভাবনা",
        Icons.Outlined.Analytics,
        listOf(
            intField("n", "Trials (n)", "চেষ্টা (n)", "10"),
            intField("k", "Successes (k)", "সাফল্য (k)", "4"),
            numField("p", "Success Prob (0-1)", "সাফল্যের হার (০-১)", "0.5")
        )
    ) { m ->
        val n = m.intVal("n"); val k = m.intVal("k"); val p = m.num("p")
        if (n < 1 || k < 0 || k > n || p < 0 || p > 1 || n > 100) return@CalculatorTool err("Invalid n, k, or p")
        val prob = binomCoeff(n, k) * p.pow(k) * (1 - p).pow(n - k)
        ToolResult("P(X = $k)", "সম্ভাবনা", "${fmt(prob * 100, 3)}%", listOf(ResultRow("Expected Mean (np)", "প্রত্যাশিত মান", fmt(n * p, 2)), ResultRow("Decimal", "দশমিক", fmt(prob, 5))), "C(n,k) pᵏ (1-p)^(n-k)")
    },
    CalculatorTool(
        "moving_avg", ToolCategory.STATISTICS, "Moving Average", "চলমান গড় (SMA)",
        "Simple moving average of recent k points", "সর্বশেষ k সংখ্যার চলমান গড়",
        Icons.Outlined.BarChart,
        listOf(
            textListField("data", "Series Values", "ধারাবাহিক মান", "100, 105, 102, 110, 115, 118, 121"),
            intField("k", "Window Size (k)", "উইন্ডো আকার", "3")
        )
    ) { m ->
        val data = m.numList("data"); val k = m.intVal("k", 3).coerceAtLeast(1)
        if (data.size < k) return@CalculatorTool err("Need at least $k values")
        val windows = data.windowed(k) { fmt(it.average(), 2) }
        ToolResult("Latest SMA-$k", "সর্বশেষ চলমান গড়", windows.last(), listOf(ResultRow("All Windows", "সব মান", windows.takeLast(6).joinToString(", "))), "SMA = mean of last k values")
    }
)
