package com.example.tools

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material.icons.outlined.Scale
import kotlin.math.cbrt

// Standard Bangladesh Gold Weight: 1 Bhori = 16 Ana = 96 Roti = 960 Point = 11.664 Grams
private const val GRAMS_PER_BHORI = 11.664

fun goldTools(): List<CalculatorTool> = listOf(
    CalculatorTool(
        "gold_unit_conv", ToolCategory.GOLD, "Bhori ↔ Ana ↔ Gram", "ভরি, আনা, রতি ও গ্রাম",
        "Convert Bhori, Ana, Roti, Point & Grams", "স্বর্ণের ওজন ভরি, আনা, রতি, পয়েন্ট ও গ্রাম",
        Icons.Outlined.Scale,
        listOf(
            numField("bhori", "Bhori (ভরি)", "ভরি", "1"),
            numField("ana", "Ana (আনা)", "আনা", "4"),
            numField("roti", "Roti (রতি)", "রতি", "3"),
            numField("point", "Point (পয়েন্ট)", "পয়েন্ট", "0")
        ),
        keywords = listOf("vori", "bhori", "aana", "ratti", "swarna", "gold")
    ) { m ->
        val totalBhori = m.num("bhori") + m.num("ana") / 16.0 + m.num("roti") / 96.0 + m.num("point") / 960.0
        val grams = totalBhori * GRAMS_PER_BHORI
        ToolResult(
            "Weight in Grams", "গ্রাম ওজন", "${fmt(grams, 3)} g",
            listOf(
                ResultRow("Total Bhori", "মোট ভরি", fmt(totalBhori, 4), true),
                ResultRow("Total Ana", "মোট আনা", fmt(totalBhori * 16.0, 3)),
                ResultRow("Total Roti", "মোট রতি", fmt(totalBhori * 96.0, 2)),
                ResultRow("Troy Ounce", "ট্রয় আউন্স", fmt(grams / 31.1035, 4))
            ),
            "1 Bhori = 16 Ana = 96 Roti = 960 Pt = 11.664 g"
        )
    },
    CalculatorTool(
        "gold_price_bd", ToolCategory.GOLD, "Gold Price Calc (BD)", "স্বর্ণের দাম ক্যালকুলেটর",
        "Calculate jewelry cost with making charge & VAT", "ভরি/আনা অনুযায়ী স্বর্ণের দাম, মজুরি ও ভ্যাট",
        Icons.Outlined.Diamond,
        listOf(
            numField("bhoriRate", "Price per Bhori", "প্রতি ভরি দাম", "145000", "৳"),
            numField("bhori", "Bhori", "ভরি", "1"),
            numField("ana", "Ana", "আনা", "2"),
            numField("roti", "Roti", "রতি", "0"),
            numField("making", "Making Charge / Bhori", "মজুরি / ভরি", "4500", "৳"),
            numField("vat", "VAT %", "ভ্যাট %", "5", "%")
        )
    ) { m ->
        val totalBhori = m.num("bhori") + m.num("ana") / 16.0 + m.num("roti") / 96.0
        val metalPrice = totalBhori * m.num("bhoriRate")
        val making = totalBhori * m.num("making")
        val vat = (metalPrice + making) * m.num("vat") / 100.0
        val total = metalPrice + making + vat
        ToolResult("Total Jewelry Price", "মোট গহনার মূল্য", bdt(total, 0), listOf(ResultRow("Gold Metal Value", "স্বর্ণের দাম", bdt(metalPrice, 0)), ResultRow("Making Charge", "মজুরি", bdt(making, 0)), ResultRow("VAT", "ভ্যাট", bdt(vat, 0)), ResultRow("Weight", "ওজন", "${fmt(totalBhori * GRAMS_PER_BHORI, 3)} g", true)), "Price = (Rate + Making) × Bhori × (1 + VAT)")
    },
    CalculatorTool(
        "silver_price_bd", ToolCategory.GOLD, "Silver Weight & Price", "রৌপ্যের ওজন ও দাম",
        "BD Silver (Rupa) jewelry price by Bhori/Ana", "ভরি ও আনা হিসেবে রৌপ্যের দাম",
        Icons.Outlined.Scale,
        listOf(
            numField("rate", "Price / Bhori", "প্রতি ভরি দাম", "2100", "৳"),
            numField("bhori", "Bhori", "ভরি", "2"),
            numField("ana", "Ana", "আনা", "8"),
            numField("making", "Total Making Charge", "মোট মজুরি", "500", "৳")
        )
    ) { m ->
        val b = m.num("bhori") + m.num("ana") / 16.0
        val valB = b * m.num("rate")
        ToolResult("Total Silver Cost", "মোট রৌপ্যের দাম", bdt(valB + m.num("making"), 0), listOf(ResultRow("Grams", "গ্রাম", "${fmt(b * GRAMS_PER_BHORI, 2)} g", true)), "Bhori × Rate + Making")
    },
    CalculatorTool(
        "karat_purity", ToolCategory.GOLD, "Karat Purity Converter", "ক্যারেট ও বিশুদ্ধতা",
        "Pure gold content in 24K, 22K, 21K, 18K & 14K", "২৪K, ২২K, ২১K ও ১৮K বিশুদ্ধ স্বর্ণের পরিমাণ",
        Icons.Outlined.Diamond,
        listOf(
            numField("grams", "Jewelry Weight (g)", "ওজন (গ্রাম)", "11.664"),
            selectField("karat", "Gold Karat", "ক্যারেট", listOf("22K (91.67%)", "21K (87.50%)", "18K (75.00%)", "14K (58.33%)", "24K (99.90%)"))
        )
    ) { m ->
        val g = m.num("grams")
        val purity = when {
            m.str("karat").startsWith("22") -> 22.0 / 24.0
            m.str("karat").startsWith("21") -> 21.0 / 24.0
            m.str("karat").startsWith("18") -> 18.0 / 24.0
            m.str("karat").startsWith("14") -> 14.0 / 24.0
            else -> 0.999
        }
        val pureG = g * purity
        ToolResult("Pure Gold Weight", "খাঁটি স্বর্ণের ওজন", "${fmt(pureG, 3)} g", listOf(ResultRow("Purity %", "বিশুদ্ধতা %", "${fmt(purity * 100, 2)}%", true), ResultRow("Alloy Metal", "খাদ ধাতু", "${fmt(g - pureG, 3)} g")), "Pure = Total × (Karat / 24)")
    },
    CalculatorTool(
        "grams_to_bhori", ToolCategory.GOLD, "Grams → Bhori/Ana/Roti", "গ্রাম → ভরি/আনা/রতি",
        "Decompose exact gram weight into BD units", "গ্রাম ওজনকে ভরি, আনা, রতি ও পয়েন্টে রূপান্তর",
        Icons.Outlined.Scale,
        listOf(numField("g", "Weight (Grams)", "ওজন (গ্রাম)", "20"))
    ) { m ->
        val totalB = m.num("g") / GRAMS_PER_BHORI
        val bh = totalB.toInt()
        val remAna = (totalB - bh) * 16.0
        val an = remAna.toInt()
        val remRoti = (remAna - an) * 6.0
        val rt = remRoti.toInt()
        val pt = ((remRoti - rt) * 10.0)
        ToolResult("BD Traditional Weight", "ভরি-আনা-রতি", "$bh ভরি $an আনা $rt রতি", listOf(ResultRow("Points", "পয়েন্ট", fmt(pt, 1)), ResultRow("Decimal Bhori", "দশমিক ভরি", fmt(totalB, 4), true)), "Grams ÷ 11.664")
    },
    CalculatorTool(
        "gold_exchange", ToolCategory.GOLD, "Old Gold Exchange", "পুরাতন স্বর্ণ বদল",
        "Net value after standard wastage deduction", "বাদ (Wastage) কেটে পুরাতন স্বর্ণের মূল্য",
        Icons.Outlined.Diamond,
        listOf(
            numField("bhori", "Old Gold (Bhori)", "ওজন (ভরি)", "1.5"),
            numField("rate", "Today Rate / Bhori", "আজকের দাম / ভরি", "145000", "৳"),
            numField("deduct", "Deduction %", "বাদ %", "15", "%")
        )
    ) { m ->
        val gross = m.num("bhori") * m.num("rate")
        val ded = gross * m.num("deduct") / 100.0
        ToolResult("Exchange Value", "বদল মূল্য", bdt(gross - ded, 0), listOf(ResultRow("Gross Value", "মোট মূল্য", bdt(gross, 0)), ResultRow("Deduction", "কর্তন", bdt(ded, 0), true)), "Net = Gross × (1 - Deduction%)")
    },
    CalculatorTool(
        "gold_making_split", ToolCategory.GOLD, "Making Charge & VAT", "মজুরি ও ভ্যাট বিশ্লেষণ",
        "Reverse-calculate gold vs making share of bill", "বিলের মধ্যে স্বর্ণ ও মজুরির অনুপাত",
        Icons.Outlined.Diamond,
        listOf(
            numField("bill", "Final Bill Paid", "মোট বিল", "160000", "৳"),
            numField("metal", "Metal Cost", "স্বর্ণের দাম", "145000", "৳"),
            numField("vat", "VAT %", "ভ্যাট %", "5", "%")
        )
    ) { m ->
        val preVat = m.num("bill") / (1 + m.num("vat") / 100.0)
        val making = (preVat - m.num("metal")).coerceAtLeast(0.0)
        ToolResult("Implied Making Charge", "আনুমানিক মজুরি", bdt(making, 0), listOf(ResultRow("VAT Portion", "ভ্যাট", bdt(m.num("bill") - preVat, 0), true)), "Making = Bill/(1+VAT) - Metal")
    },
    CalculatorTool(
        "ring_size_conv", ToolCategory.GOLD, "Ring Size Converter", "আংটির মাপ রূপান্তর",
        "Inner diameter (mm) to circumference & US size", "ব্যাস (মিমি) থেকে পরিধি ও US সাইজ",
        Icons.Outlined.Scale,
        listOf(numField("dia", "Inner Diameter (mm)", "ভেতরের ব্যাস (মিমি)", "17.3"))
    ) { m ->
        val d = m.num("dia")
        val circ = d * kotlin.math.PI
        val usSize = (d - 11.63) / 0.8128
        ToolResult("Approx US Size", "US সাইজ", fmt(usSize, 1), listOf(ResultRow("Circumference", "পরিধি", "${fmt(circ, 1)} mm", true)), "Circ = π × diameter")
    },
    CalculatorTool(
        "diamond_carat", ToolCategory.GOLD, "Diamond Carat Weight", "হীরার ক্যারেট ও ওজন",
        "Carat to grams, milligrams & approx mm size", "ক্যারেট থেকে মিলিগ্রাম ও আনুমানিক মাপ",
        Icons.Outlined.Diamond,
        listOf(numField("ct", "Carat Weight", "ক্যারেট", "1.0"))
    ) { m ->
        val ct = m.num("ct")
        val mg = ct * 200.0
        val mm = 6.5 * cbrt(ct.coerceAtLeast(0.01))
        ToolResult("Weight (mg)", "ওজন (মিগ্রা)", "${fmt(mg, 1)} mg", listOf(ResultRow("Grams", "গ্রাম", "${fmt(mg / 1000.0, 4)} g"), ResultRow("Approx Round Dia", "আনুমানিক ব্যাস", "${fmt(mm, 2)} mm", true)), "1 Carat = 200 mg")
    },
    CalculatorTool(
        "tola_gram_oz", ToolCategory.GOLD, "Tola ↔ Gram ↔ Ounce", "তোলা, গ্রাম ও আউন্স",
        "Standard bullion weight unit conversions", "তোলা, গ্রাম ও ট্রয় আউন্স রূপান্তর",
        Icons.Outlined.Scale,
        listOf(numField("tola", "Tola (তোলা)", "তোলা", "5"))
    ) { m ->
        val g = m.num("tola") * GRAMS_PER_BHORI
        ToolResult("Grams", "গ্রাম", "${fmt(g, 3)} g", listOf(ResultRow("Troy Ounces", "ট্রয় আউন্স", "${fmt(g / 31.1035, 4)} oz t", true), ResultRow("Kilograms", "কেজি", "${fmt(g / 1000.0, 4)} kg")), "1 Tola = 11.664 g")
    }
)
