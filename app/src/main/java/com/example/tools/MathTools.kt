package com.example.tools

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Numbers
import androidx.compose.material.icons.outlined.Percent
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sqrt

private fun gcdLong(a: Long, b: Long): Long {
    var x = abs(a)
    var y = abs(b)
    while (y != 0L) {
        val t = x % y
        x = y
        y = t
    }
    return if (x == 0L) 1L else x
}

private fun factDouble(n: Int): Double {
    var r = 1.0
    for (i in 2..n) r *= i
    return r
}

fun mathTools(): List<CalculatorTool> = listOf(
    CalculatorTool(
        "fraction_calc", ToolCategory.CORE_MATH, "Fraction Calculator", "ভগ্নাংশ ক্যালকুলেটর",
        "Add, subtract, multiply & divide two fractions", "দুটি ভগ্নাংশের যোগ, বিয়োগ, গুণ ও ভাগ",
        Icons.Outlined.Functions,
        listOf(
            intField("n1", "Numerator 1", "লব ১", "3"),
            intField("d1", "Denominator 1", "হর ১", "4"),
            selectField("op", "Operation", "ক্রিয়া", listOf("+", "-", "×", "÷")),
            intField("n2", "Numerator 2", "লব ২", "2"),
            intField("d2", "Denominator 2", "হর ২", "5")
        )
    ) { m ->
        val n1 = m.intVal("n1").toLong()
        val d1 = m.intVal("d1", 1).toLong()
        val n2 = m.intVal("n2").toLong()
        val d2 = m.intVal("d2", 1).toLong()
        if (d1 == 0L || d2 == 0L) return@CalculatorTool err("Denominator cannot be 0")
        val op = m.str("op", "+")
        val (rn, rd) = when (op) {
            "+" -> (n1 * d2 + n2 * d1) to (d1 * d2)
            "-" -> (n1 * d2 - n2 * d1) to (d1 * d2)
            "×" -> (n1 * n2) to (d1 * d2)
            else -> {
                if (n2 == 0L) return@CalculatorTool err("Cannot divide by zero fraction")
                (n1 * d2) to (d1 * n2)
            }
        }
        val sign = if (rd < 0) -1L else 1L
        val g = gcdLong(rn, rd)
        val sn = (rn * sign) / g
        val sd = abs(rd) / g
        val dec = sn.toDouble() / sd.toDouble()
        ToolResult(
            "Simplified Fraction", "সরলীকৃত ভগ্নাংশ",
            if (sd == 1L) "$sn" else "$sn / $sd",
            listOf(
                ResultRow("Decimal", "দশমিক", fmt(dec, 6), true),
                ResultRow("Mixed Number", "মিশ্র ভগ্নাংশ", if (abs(sn) >= sd && sd > 1) "${sn / sd} ${abs(sn % sd)}/$sd" else "—"),
                ResultRow("Percentage", "শতাংশ", "${fmt(dec * 100, 4)}%")
            ),
            "$n1/$d1 $op $n2/$d2 reduced by GCD($g)"
        )
    },
    CalculatorTool(
        "ratio_calc", ToolCategory.CORE_MATH, "Ratio & Proportion", "অনুপাত ও সমানুপাত",
        "Simplify A:B and split any total in ratio", "অনুপাত সরলীকরণ ও মোট পরিমাণ বণ্টন",
        Icons.Outlined.GridOn,
        listOf(
            numField("a", "Value A", "মান A", "3"),
            numField("b", "Value B", "মান B", "5"),
            numField("total", "Total to Split", "বণ্টনের মোট পরিমাণ", "1600")
        )
    ) { m ->
        val a = m.num("a")
        val b = m.num("b")
        val total = m.num("total")
        if (a + b == 0.0) return@CalculatorTool err("A + B cannot be 0")
        val partA = total * a / (a + b)
        val partB = total * b / (a + b)
        val g = if (a == a.toLong().toDouble() && b == b.toLong().toDouble()) gcdLong(a.toLong(), b.toLong()).toDouble() else 1.0
        ToolResult(
            "Simplified Ratio", "সরল অনুপাত", "${fmt(a / g, 2)} : ${fmt(b / g, 2)}",
            listOf(
                ResultRow("Share A", "A এর অংশ", fmt(partA, 2), true),
                ResultRow("Share B", "B এর অংশ", fmt(partB, 2), true),
                ResultRow("A % of Total", "A এর শতাংশ", "${fmt(a * 100 / (a + b), 2)}%")
            ),
            "Share = Total × part / (A + B)"
        )
    },
    CalculatorTool(
        "quadratic_solver", ToolCategory.CORE_MATH, "Quadratic Equation", "দ্বিঘাত সমীকরণ সমাধান",
        "Solve ax² + bx + c = 0 with real/complex roots", "ax² + bx + c = 0 এর মূল নির্ণয়",
        Icons.Outlined.Functions,
        listOf(
            numField("a", "Coefficient a", "সহগ a", "1"),
            numField("b", "Coefficient b", "সহগ b", "-5"),
            numField("c", "Constant c", "ধ্রুবক c", "6")
        )
    ) { m ->
        val a = m.num("a")
        val b = m.num("b")
        val c = m.num("c")
        if (a == 0.0) return@CalculatorTool err("Coefficient a cannot be 0")
        val disc = b * b - 4 * a * c
        val vertexX = -b / (2 * a)
        val vertexY = a * vertexX * vertexX + b * vertexX + c
        val (primary, r1, r2) = if (disc > 0) {
            val x1 = (-b + sqrt(disc)) / (2 * a)
            val x2 = (-b - sqrt(disc)) / (2 * a)
            Triple("x₁=${fmt(x1, 4)}, x₂=${fmt(x2, 4)}", fmt(x1, 6), fmt(x2, 6))
        } else if (disc == 0.0) {
            val x = -b / (2 * a)
            Triple("x = ${fmt(x, 4)}", fmt(x, 6), fmt(x, 6))
        } else {
            val real = -b / (2 * a)
            val imag = sqrt(-disc) / (2 * a)
            Triple("${fmt(real, 3)} ± ${fmt(imag, 3)}i", "${fmt(real, 3)} + ${fmt(imag, 3)}i", "${fmt(real, 3)} - ${fmt(imag, 3)}i")
        }
        ToolResult(
            "Roots", "মূলসমূহ", primary,
            listOf(
                ResultRow("Root 1", "মূল ১", r1, true),
                ResultRow("Root 2", "মূল ২", r2),
                ResultRow("Discriminant (Δ)", "নিশ্চায়ক (Δ)", fmt(disc, 4)),
                ResultRow("Vertex (h, k)", "শীর্ষবিন্দু", "(${fmt(vertexX, 3)}, ${fmt(vertexY, 3)})")
            ),
            "x = (-b ± √(b² - 4ac)) / 2a"
        )
    },
    CalculatorTool(
        "linear_solver", ToolCategory.CORE_MATH, "Linear Equation", "সরল সমীকরণ সমাধান",
        "Solve ax + b = c for x", "ax + b = c থেকে x নির্ণয়",
        Icons.Outlined.Calculate,
        listOf(
            numField("a", "Coefficient a", "সহগ a", "4"),
            numField("b", "Constant b", "ধ্রুবক b", "7"),
            numField("c", "Right Side c", "ডানপক্ষ c", "23")
        )
    ) { m ->
        val a = m.num("a")
        val b = m.num("b")
        val c = m.num("c")
        if (a == 0.0) return@CalculatorTool err("a cannot be 0")
        val x = (c - b) / a
        ToolResult("Solution (x)", "সমাধান (x)", fmt(x, 6), listOf(ResultRow("Check ax + b", "যাচাই", fmt(a * x + b, 6))), "x = (c - b) / a")
    },
    CalculatorTool(
        "pct_of", ToolCategory.CORE_MATH, "Percentage Calculator", "শতাংশ ক্যালকুলেটর",
        "Find X% of Y and what % X is of Y", "Y এর X% এবং X, Y এর কত %",
        Icons.Outlined.Percent,
        listOf(
            numField("x", "Percent / Value X", "শতাংশ / মান X", "15", "%"),
            numField("y", "Base Value Y", "মূল মান Y", "2500")
        )
    ) { m ->
        val x = m.num("x")
        val y = m.num("y")
        val pOfY = (x / 100.0) * y
        val xIsPct = if (y != 0.0) (x / y) * 100.0 else 0.0
        ToolResult(
            "$x% of ${fmt(y, 2)}", "${fmt(y, 2)} এর $x%", fmt(pOfY, 4),
            listOf(
                ResultRow("Y + X%", "যোগফল (Y+X%)", fmt(y + pOfY, 4), true),
                ResultRow("Y - X%", "বিয়োগফল (Y-X%)", fmt(y - pOfY, 4)),
                ResultRow("X as % of Y", "X, Y এর কত %", "${fmt(xIsPct, 4)}%")
            ),
            "Result = (X / 100) × Y"
        )
    },
    CalculatorTool(
        "pct_change", ToolCategory.CORE_MATH, "Percentage Change", "শতাংশ পরিবর্তন",
        "Measure % increase or decrease between values", "দুটি মানের মধ্যে % বৃদ্ধি বা হ্রাস",
        Icons.Outlined.Percent,
        listOf(
            numField("old", "Original Value", "আগের মান", "1200"),
            numField("new", "New Value", "নতুন মান", "1560")
        )
    ) { m ->
        val oldV = m.num("old")
        val newV = m.num("new")
        if (oldV == 0.0) return@CalculatorTool err("Original value cannot be 0")
        val diff = newV - oldV
        val pct = (diff / abs(oldV)) * 100.0
        val label = if (diff >= 0) "Increase" else "Decrease"
        ToolResult(
            "Percentage $label", "শতাংশ পরিবর্তন", "${if (diff > 0) "+" else ""}${fmt(pct, 2)}%",
            listOf(
                ResultRow("Difference", "পার্থক্য", fmt(diff, 4), true),
                ResultRow("Multiplier", "গুণিতক", "${fmt(newV / oldV, 4)}×")
            ),
            "((New - Old) / |Old|) × 100"
        )
    },
    CalculatorTool(
        "reverse_pct", ToolCategory.CORE_MATH, "Reverse Percentage", "বিপরীত শতাংশ",
        "Find original value before % increase or cut", "শতাংশ যোগ/বাদ দেওয়ার আগের মান",
        Icons.Outlined.Percent,
        listOf(
            numField("final", "Final Value", "চূড়ান্ত মান", "1150"),
            numField("pct", "Change Percent", "শতাংশ", "15", "%"),
            selectField("mode", "Type", "ধরন", listOf("After Increase (+)", "After Decrease (-)"))
        )
    ) { m ->
        val f = m.num("final")
        val p = m.num("pct") / 100.0
        val isInc = m.str("mode").contains("Increase")
        val factor = if (isInc) 1 + p else 1 - p
        if (factor == 0.0) return@CalculatorTool err("Invalid percentage")
        val orig = f / factor
        ToolResult(
            "Original Value", "মূল মান", fmt(orig, 4),
            listOf(ResultRow("Change Amount", "পরিবর্তন", fmt(f - orig, 4), true)),
            "Original = Final / (1 ± p)"
        )
    },
    CalculatorTool(
        "lcm_gcd", ToolCategory.CORE_MATH, "LCM & GCD", "ল.সা.গু ও গ.সা.গু",
        "Least Common Multiple & Greatest Common Divisor", "সংখ্যাগুলোর ল.সা.গু ও গ.সা.গু নির্ণয়",
        Icons.Outlined.Numbers,
        listOf(textListField("nums", "Integers (comma separated)", "পূর্ণসংখ্যা তালিকা", "12, 18, 24"))
    ) { m ->
        val ints = m.numList("nums").map { abs(it.toLong()) }.filter { it > 0L }
        if (ints.isEmpty()) return@CalculatorTool err("Enter positive integers")
        val gcd = ints.reduce { a, b -> gcdLong(a, b) }
        val lcm = ints.reduce { a, b -> (a / gcdLong(a, b)) * b }
        ToolResult("LCM", "ল.সা.গু", lcm.toString(), listOf(ResultRow("GCD / HCF", "গ.সা.গু", gcd.toString(), true), ResultRow("Count", "সংখ্যা", ints.size.toString())), "LCM(a,b) = |a·b| / GCD(a,b)")
    },
    CalculatorTool(
        "prime_checker", ToolCategory.CORE_MATH, "Prime & Factorizer", "মৌলিক সংখ্যা ও উৎপাদক",
        "Check primality and list all prime factors", "মৌলিক সংখ্যা যাচাই ও উৎপাদক বিশ্লেষণ",
        Icons.Outlined.Numbers,
        listOf(intField("n", "Positive Integer", "ধনাত্মক পূর্ণসংখ্যা", "360"))
    ) { m ->
        val n = abs(m.intVal("n").toLong())
        if (n < 2L) return@CalculatorTool err("Enter integer ≥ 2")
        var temp = n
        val factors = mutableListOf<Long>()
        var d = 2L
        while (d * d <= temp) {
            while (temp % d == 0L) {
                factors.add(d)
                temp /= d
            }
            d += if (d == 2L) 1L else 2L
        }
        if (temp > 1L) factors.add(temp)
        val isPrime = factors.size == 1
        ToolResult(
            "Primality Test", "ফলাফল", if (isPrime) "PRIME" else "COMPOSITE",
            listOf(
                ResultRow("Prime Factors", "মৌলিক উৎপাদক", factors.joinToString(" × "), true),
                ResultRow("Total Prime Factors", "মোট উৎপাদক", factors.size.toString())
            ),
            "Trial division factorization"
        )
    },
    CalculatorTool(
        "perm_comb", ToolCategory.CORE_MATH, "Permutation & Combination", "বিন্যাস ও সমাবেশ (nPr / nCr)",
        "Calculate factorial, nPr, and nCr", "ফ্যাক্টোরিয়াল, বিন্যাস ও সমাবেশ",
        Icons.Outlined.Functions,
        listOf(
            intField("n", "Total Items (n)", "মোট সংখ্যা (n)", "10"),
            intField("r", "Selected Items (r)", "বাছাই সংখ্যা (r)", "3")
        )
    ) { m ->
        val n = m.intVal("n")
        val r = m.intVal("r")
        if (n < 0 || r < 0 || r > n || n > 170) return@CalculatorTool err("Require 0 ≤ r ≤ n ≤ 170")
        val nCr = factDouble(n) / (factDouble(r) * factDouble(n - r))
        val nPr = factDouble(n) / factDouble(n - r)
        ToolResult(
            "Combination (nCr)", "সমাবেশ (nCr)", fmt(nCr, 0),
            listOf(
                ResultRow("Permutation (nPr)", "বিন্যাস (nPr)", fmt(nPr, 0), true),
                ResultRow("Factorial (n!)", "ফ্যাক্টোরিয়াল (n!)", fmt(factDouble(n), 4))
            ),
            "nCr = n! / (r!(n-r)!), nPr = n! / (n-r)!"
        )
    },
    CalculatorTool(
        "log_calc", ToolCategory.CORE_MATH, "Logarithm Base Calc", "লগারিদম ক্যালকুলেটর",
        "Compute log_b(x), ln(x), and log10(x)", "যেকোনো ভিত্তির লগারিদম নির্ণয়",
        Icons.Outlined.Functions,
        listOf(
            numField("x", "Value (x)", "মান (x)", "1024"),
            numField("base", "Base (b)", "ভিত্তি (b)", "2")
        )
    ) { m ->
        val x = m.num("x")
        val b = m.num("base", 10.0)
        if (x <= 0 || b <= 0 || b == 1.0) return@CalculatorTool err("Require x > 0, base > 0, base ≠ 1")
        val res = ln(x) / ln(b)
        ToolResult(
            "log_${fmt(b, 2)}(${fmt(x, 2)})", "লগারিদম মান", fmt(res, 6),
            listOf(
                ResultRow("Natural Log ln(x)", "স্বাভাবিক লগ", fmt(ln(x), 6)),
                ResultRow("Common Log log₁₀(x)", "লগ ১০", fmt(ln(x) / ln(10.0), 6))
            ),
            "log_b(x) = ln(x) / ln(b)"
        )
    },
    CalculatorTool(
        "power_root", ToolCategory.CORE_MATH, "Power & Nth Root", "ঘাত ও এন-তম মূল",
        "Calculate x^n and n√x simultaneously", "x এর ঘাত ও এন-তম মূল",
        Icons.Outlined.Functions,
        listOf(
            numField("x", "Base / Number (x)", "সংখ্যা (x)", "64"),
            numField("n", "Power / Root (n)", "ঘাত / মূল (n)", "3")
        )
    ) { m ->
        val x = m.num("x")
        val n = m.num("n")
        if (n == 0.0) return@CalculatorTool err("n cannot be 0")
        val powVal = x.pow(n)
        val rootVal = if (x < 0 && n % 2.0 == 0.0) Double.NaN else if (x < 0) -(-x).pow(1.0 / n) else x.pow(1.0 / n)
        ToolResult(
            "Power (xⁿ)", "ঘাত (xⁿ)", fmt(powVal, 6),
            listOf(ResultRow("Nth Root (ⁿ√x)", "মূল (ⁿ√x)", if (rootVal.isNaN()) "Complex" else fmt(rootVal, 6), true)),
            "xⁿ and x^(1/n)"
        )
    },
    CalculatorTool(
        "modulo_calc", ToolCategory.CORE_MATH, "Modulo & Quotient", "ভাগশেষ ও ভাগফল",
        "Integer quotient, remainder & divisibility", "পূর্ণ ভাগফল ও ভাগশেষ নির্ণয়",
        Icons.Outlined.Calculate,
        listOf(
            numField("a", "Dividend (a)", "ভাজ্য (a)", "145"),
            numField("b", "Divisor (b)", "ভাজক (b)", "12")
        )
    ) { m ->
        val a = m.num("a")
        val b = m.num("b")
        if (b == 0.0) return@CalculatorTool err("Divisor cannot be 0")
        val q = kotlin.math.floor(a / b)
        val r = a - q * b
        ToolResult("Remainder (a mod b)", "ভাগশেষ", fmt(r, 4), listOf(ResultRow("Quotient", "ভাগফল", fmt(q, 0), true), ResultRow("Exact Division", "সঠিক ভাগ", fmt(a / b, 6))), "a = b × q + r")
    },
    CalculatorTool(
        "base_converter", ToolCategory.CORE_MATH, "Number Base Converter", "সংখ্যা পদ্ধতি রূপান্তর",
        "Convert Binary, Octal, Decimal & Hex", "বাইনারি, অক্টাল, ডেসিম্যাল ও হেক্স",
        Icons.Outlined.Numbers,
        listOf(
            ToolInputField("value", "Input Value", "মান", "255", type = ToolInputType.TextList),
            selectField("from", "Input Base", "ইনপুট পদ্ধতি", listOf("Decimal (10)", "Binary (2)", "Octal (8)", "Hex (16)"))
        )
    ) { m ->
        val raw = m.str("value").trim().uppercase()
        val radix = when {
            m.str("from").contains("2") -> 2
            m.str("from").contains("8") -> 8
            m.str("from").contains("16") -> 16
            else -> 10
        }
        val dec = raw.toLongOrNull(radix) ?: return@CalculatorTool err("Invalid base-$radix number")
        ToolResult(
            "Decimal", "দশমিক", dec.toString(),
            listOf(
                ResultRow("Binary (2)", "বাইনারি", dec.toString(2), true),
                ResultRow("Octal (8)", "অক্টাল", dec.toString(8)),
                ResultRow("Hexadecimal (16)", "হেক্সাডেসিম্যাল", dec.toString(16).uppercase())
            ),
            "Exact radix conversion"
        )
    },
    CalculatorTool(
        "ap_gp_series", ToolCategory.CORE_MATH, "AP & GP Series", "সমান্তর ও গুণোত্তর ধারা",
        "Find nth term and sum of progression", "ধারার n-তম পদ ও সমষ্টি",
        Icons.Outlined.Functions,
        listOf(
            selectField("kind", "Progression", "ধারার ধরন", listOf("Arithmetic (AP)", "Geometric (GP)")),
            numField("a", "First Term (a₁)", "প্রথম পদ", "5"),
            numField("dr", "Diff (d) or Ratio (r)", "সাধারণ অন্তর/অনুপাত", "3"),
            intField("n", "Terms (n)", "পদ সংখ্যা", "10")
        )
    ) { m ->
        val a = m.num("a")
        val dr = m.num("dr")
        val n = m.intVal("n", 1).coerceAtLeast(1)
        val isAp = m.str("kind").startsWith("A")
        val nth = if (isAp) a + (n - 1) * dr else a * dr.pow(n - 1)
        val sum = if (isAp) n * (2 * a + (n - 1) * dr) / 2.0 else if (dr == 1.0) a * n else a * (dr.pow(n) - 1) / (dr - 1)
        ToolResult("Sum of $n Terms", "সমষ্টি", fmt(sum, 4), listOf(ResultRow("Nth Term (aₙ)", "$n-তম পদ", fmt(nth, 4), true)), if (isAp) "Sₙ = n/2(2a+(n-1)d)" else "Sₙ = a(rⁿ-1)/(r-1)")
    },
    CalculatorTool(
        "matrix_2x2", ToolCategory.CORE_MATH, "2×2 Matrix Det & Inv", "২×২ ম্যাট্রিক্স নির্ণায়ক",
        "Compute determinant, trace & inverse matrix", "নির্ণায়ক, ট্রেস ও বিপরীত ম্যাট্রিক্স",
        Icons.Outlined.GridOn,
        listOf(
            numField("a", "a₁₁", "a₁₁", "4"),
            numField("b", "a₁₂", "a₁₂", "7"),
            numField("c", "a₂₁", "a₂₁", "2"),
            numField("d", "a₂₂", "a₂₂", "6")
        )
    ) { m ->
        val a = m.num("a"); val b = m.num("b"); val c = m.num("c"); val d = m.num("d")
        val det = a * d - b * c
        val trace = a + d
        val invText = if (det == 0.0) "Singular (No inverse)" else "[${fmt(d / det, 2)}, ${fmt(-b / det, 2)} ; ${fmt(-c / det, 2)}, ${fmt(a / det, 2)}]"
        ToolResult("Determinant", "নির্ণায়ক", fmt(det, 4), listOf(ResultRow("Trace", "ট্রেস", fmt(trace, 4)), ResultRow("Inverse A⁻¹", "বিপরীত ম্যাট্রিক্স", invText, true)), "det = ad - bc")
    }
)
