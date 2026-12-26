package com.example.tools

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CropSquare
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.Map
import kotlin.math.sqrt

// Standard Bangladesh Land Conversion Constants (exact sq ft base)
private const val SQFT_PER_DECIMAL = 435.6
private const val SQFT_PER_KATHA = 720.0
private const val SQFT_PER_BIGHA = 14400.0 // 20 katha (33.058 decimal)
private const val SQFT_PER_ACRE = 43560.0 // 100 decimal
private const val SQFT_PER_GONDA = 864.0
private const val SQFT_PER_HECTARE = 107639.104

private val LAND_UNITS = mapOf(
    "Decimal (শতাংশ)" to SQFT_PER_DECIMAL,
    "Katha (কাঠা)" to SQFT_PER_KATHA,
    "Bigha (বিঘা)" to SQFT_PER_BIGHA,
    "Acre (একর)" to SQFT_PER_ACRE,
    "Square Feet" to 1.0,
    "Square Meter" to 10.76391,
    "Gonda (গণ্ডা)" to SQFT_PER_GONDA,
    "Hectare (হেক্টর)" to SQFT_PER_HECTARE
)

fun landTools(): List<CalculatorTool> = listOf(
    CalculatorTool(
        "bd_land_converter", ToolCategory.BD_LAND, "BD Land Converter", "জমি পরিমাপ রূপান্তর",
        "Decimal, Katha, Bigha, Acre, SqFt & Gonda", "শতাংশ, কাঠা, বিঘা, একর ও বর্গফুট",
        Icons.Outlined.Landscape,
        listOf(
            numField("val", "Land Area", "জমির পরিমাণ", "5"),
            selectField("unit", "From Unit", "একক", LAND_UNITS.keys.toList(), "Katha (কাঠা)")
        ),
        keywords = listOf("shatak", "shotok", "shotangsho", "katha", "bigha", "acre")
    ) { m ->
        val sqft = m.num("val") * (LAND_UNITS[m.str("unit")] ?: 1.0)
        ToolResult(
            "In Decimal (শতাংশ)", "শতাংশ (Decimal)", "${fmt(sqft / SQFT_PER_DECIMAL, 4)} dec",
            listOf(
                ResultRow("Katha (কাঠা)", "কাঠা", fmt(sqft / SQFT_PER_KATHA, 4), true),
                ResultRow("Bigha (বিঘা)", "বিঘা", fmt(sqft / SQFT_PER_BIGHA, 4), true),
                ResultRow("Acre (একর)", "একর", fmt(sqft / SQFT_PER_ACRE, 5)),
                ResultRow("Square Feet", "বর্গফুট", fmt(sqft, 2)),
                ResultRow("Square Meter", "বর্গমিটার", fmt(sqft / 10.76391, 2)),
                ResultRow("Gonda (গণ্ডা)", "গণ্ডা", fmt(sqft / SQFT_PER_GONDA, 4))
            ),
            "1 Dec = 435.6 sqft • 1 Katha = 720 sqft • 1 Bigha = 20 Katha"
        )
    },
    CalculatorTool(
        "sqft_to_bd_land", ToolCategory.BD_LAND, "SqFt → Dec/Katha/Bigha", "বর্গফুট → শতাংশ/কাঠা",
        "Instant breakdown of square feet to BD units", "বর্গফুট থেকে শতাংশ, কাঠা ও বিঘা",
        Icons.Outlined.CropSquare,
        listOf(numField("sqft", "Area (Sq Ft)", "বর্গফুট", "3600", "sqft"))
    ) { m ->
        val s = m.num("sqft")
        ToolResult("Decimal (শতাংশ)", "শতাংশ", "${fmt(s / SQFT_PER_DECIMAL, 4)} dec", listOf(ResultRow("Katha", "কাঠা", fmt(s / SQFT_PER_KATHA, 4), true), ResultRow("Bigha", "বিঘা", fmt(s / SQFT_PER_BIGHA, 4)), ResultRow("Acre", "একর", fmt(s / SQFT_PER_ACRE, 5))), "SqFt ÷ 435.6 = Decimal")
    },
    CalculatorTool(
        "rect_plot_area", ToolCategory.BD_LAND, "Rectangular Plot Area", "আয়তাকার জমির ক্ষেত্রফল",
        "Calculate plot area from length × width (feet)", "দৈর্ঘ্য ও প্রস্থ থেকে জমির পরিমাণ",
        Icons.Outlined.CropSquare,
        listOf(
            numField("len", "Length (ft)", "দৈর্ঘ্য (ফুট)", "60", "ft"),
            numField("wid", "Width (ft)", "প্রস্থ (ফুট)", "45", "ft")
        )
    ) { m ->
        val sqft = m.num("len") * m.num("wid")
        ToolResult("Area in Decimal", "শতাংশে জমি", "${fmt(sqft / SQFT_PER_DECIMAL, 4)} dec", listOf(ResultRow("Square Feet", "বর্গফুট", fmt(sqft, 2)), ResultRow("Katha", "কাঠা", fmt(sqft / SQFT_PER_KATHA, 4), true), ResultRow("Perimeter", "পরিসীমা", "${fmt(2 * (m.num("len") + m.num("wid")), 2)} ft")), "Area = Length × Width")
    },
    CalculatorTool(
        "irregular_plot_area", ToolCategory.BD_LAND, "4-Side Irregular Plot", "৪ বাহু অসম জমি পরিমাপ",
        "Average opposite sides (Amin surveyor method)", "আমিন পদ্ধতিতে ৪ আইলের জমির হিসাব",
        Icons.Outlined.Map,
        listOf(
            numField("n", "North Side (ft)", "উত্তর আইল (ফুট)", "62"),
            numField("s", "South Side (ft)", "দক্ষিণ আইল (ফুট)", "58"),
            numField("e", "East Side (ft)", "পূর্ব আইল (ফুট)", "42"),
            numField("w", "West Side (ft)", "পশ্চিম আইল (ফুট)", "46")
        )
    ) { m ->
        val avgLen = (m.num("n") + m.num("s")) / 2.0
        val avgWid = (m.num("e") + m.num("w")) / 2.0
        val sqft = avgLen * avgWid
        ToolResult("Estimated Decimal", "শতাংশ (গড় পদ্ধতি)", "${fmt(sqft / SQFT_PER_DECIMAL, 4)} dec", listOf(ResultRow("Square Feet", "বর্গফুট", fmt(sqft, 2)), ResultRow("Katha", "কাঠা", fmt(sqft / SQFT_PER_KATHA, 4), true), ResultRow("Bigha", "বিঘা", fmt(sqft / SQFT_PER_BIGHA, 4))), "((N+S)/2) × ((E+W)/2)")
    },
    CalculatorTool(
        "land_price_calc", ToolCategory.BD_LAND, "Land Price Estimator", "জমির দাম হিসাব",
        "Total plot cost by Decimal, Katha or Bigha", "শতাংশ, কাঠা বা বিঘা প্রতি জমির মূল্য",
        Icons.Outlined.Landscape,
        listOf(
            numField("area", "Land Quantity", "জমির পরিমাণ", "5"),
            selectField("unit", "Unit", "একক", listOf("Decimal (শতাংশ)", "Katha (কাঠা)", "Bigha (বিঘা)")),
            numField("price", "Price per Unit", "একক প্রতি দাম", "850000", "৳")
        )
    ) { m ->
        val area = m.num("area"); val price = m.num("price")
        val total = area * price
        val sqft = area * (LAND_UNITS[m.str("unit")] ?: SQFT_PER_DECIMAL)
        ToolResult("Total Land Price", "মোট জমির দাম", bdt(total, 0), listOf(ResultRow("Price / Sq Ft", "প্রতি বর্গফুট", bdt(total / sqft.coerceAtLeast(1.0), 0)), ResultRow("Price / Decimal", "প্রতি শতাংশ", bdt(total / (sqft / SQFT_PER_DECIMAL).coerceAtLeast(0.01), 0), true)), "Total = Area × Unit Price")
    },
    CalculatorTool(
        "triangular_land", ToolCategory.BD_LAND, "Triangular Land (Heron)", "ত্রিভুজাকার জমি পরিমাপ",
        "Exact 3-side surveyor area using Heron's law", "তিন বাহু দিয়ে নিখুঁত জমির পরিমাণ",
        Icons.Outlined.Map,
        listOf(
            numField("a", "Side A (ft)", "বাহু A", "50"),
            numField("b", "Side B (ft)", "বাহু B", "60"),
            numField("c", "Side C (ft)", "বাহু C", "70")
        )
    ) { m ->
        val a = m.num("a"); val b = m.num("b"); val c = m.num("c")
        if (a + b <= c || a + c <= b || b + c <= a) return@CalculatorTool err("Sides do not form a valid triangle")
        val s = (a + b + c) / 2.0
        val sqft = sqrt(s * (s - a) * (s - b) * (s - c))
        ToolResult("Area in Decimal", "শতাংশে জমি", "${fmt(sqft / SQFT_PER_DECIMAL, 4)} dec", listOf(ResultRow("Square Feet", "বর্গফুট", fmt(sqft, 2)), ResultRow("Katha", "কাঠা", fmt(sqft / SQFT_PER_KATHA, 4), true)), "√(s(s-a)(s-b)(s-c))")
    },
    CalculatorTool(
        "gonda_kora_conv", ToolCategory.BD_LAND, "Gonda/Kora/Kranti", "গণ্ডা, কড়া, ক্রান্তি",
        "Traditional regional Bangladesh land units", "ঐতিহ্যবাহী গণ্ডা, কড়া ও ক্রান্তি হিসাব",
        Icons.Outlined.Landscape,
        listOf(
            numField("gonda", "Gonda (গণ্ডা)", "গণ্ডা", "2"),
            numField("kora", "Kora (কড়া)", "কড়া", "1"),
            numField("kranti", "Kranti (ক্রান্তি)", "ক্রান্তি", "0")
        )
    ) { m ->
        val totalGonda = m.num("gonda") + m.num("kora") / 4.0 + m.num("kranti") / 12.0
        val sqft = totalGonda * SQFT_PER_GONDA
        ToolResult("Square Feet", "বর্গফুট", "${fmt(sqft, 2)} sqft", listOf(ResultRow("Decimal", "শতাংশ", fmt(sqft / SQFT_PER_DECIMAL, 4), true), ResultRow("Katha", "কাঠা", fmt(sqft / SQFT_PER_KATHA, 4))), "1 Gonda = 4 Kora = 12 Kranti ≈ 864 sqft")
    },
    CalculatorTool(
        "hectare_acre_bigha", ToolCategory.BD_LAND, "Hectare ↔ Acre ↔ Bigha", "হেক্টর, একর ও বিঘা",
        "Large agricultural land unit conversion", "বড় কৃষি জমির একক রূপান্তর",
        Icons.Outlined.Map,
        listOf(numField("ha", "Hectares", "হেক্টর", "1"))
    ) { m ->
        val sqft = m.num("ha") * SQFT_PER_HECTARE
        ToolResult("Acres (একর)", "একর", "${fmt(sqft / SQFT_PER_ACRE, 4)} ac", listOf(ResultRow("Bigha (বিঘা)", "বিঘা", fmt(sqft / SQFT_PER_BIGHA, 3), true), ResultRow("Decimal (শতাংশ)", "শতাংশ", fmt(sqft / SQFT_PER_DECIMAL, 2))), "1 Hectare = 2.471 Acres")
    },
    CalculatorTool(
        "chain_link_conv", ToolCategory.BD_LAND, "Chain & Link Converter", "শিকল ও লিঙ্ক পরিমাপ",
        "Convert Gunter's chain (66 ft) & links to feet", "গান্টার শিকল ও লিঙ্ক থেকে ফুট",
        Icons.Outlined.Landscape,
        listOf(numField("chain", "Chains (66 ft)", "শিকল", "1"), numField("link", "Links (0.66 ft)", "লিঙ্ক", "50"))
    ) { m ->
        val ft = m.num("chain") * 66.0 + m.num("link") * 0.66
        ToolResult("Feet (ফুট)", "ফুট", "${fmt(ft, 2)} ft", listOf(ResultRow("Meters", "মিটার", "${fmt(ft * 0.3048, 2)} m", true), ResultRow("Yards (গজ)", "গজ", "${fmt(ft / 3.0, 2)} yd")), "1 Chain = 100 Links = 66 ft")
    },
    CalculatorTool(
        "plot_setback", ToolCategory.BD_LAND, "Buildable Plot Area", "ভবন নির্মাণযোগ্য এলাকা",
        "Subtract road & side setbacks from plot area", "রাস্তা ও চারপাশের ছাড় বাদে নির্মাণ এলাকা",
        Icons.Outlined.CropSquare,
        listOf(
            numField("len", "Plot Length (ft)", "দৈর্ঘ্য", "60"),
            numField("wid", "Plot Width (ft)", "প্রস্থ", "40"),
            numField("front", "Front Setback (ft)", "সামনের ছাড়", "6"),
            numField("side", "Each Side/Back (ft)", "পাশের ছাড়", "4")
        )
    ) { m ->
        val bl = (m.num("len") - m.num("front") - m.num("side")).coerceAtLeast(0.0)
        val bw = (m.num("wid") - 2 * m.num("side")).coerceAtLeast(0.0)
        val gross = m.num("len") * m.num("wid")
        val net = bl * bw
        ToolResult("Buildable Area", "নির্মাণযোগ্য এলাকা", "${fmt(net, 0)} sqft", listOf(ResultRow("Coverage %", "ব্যবহারযোগ্য %", "${fmt(net * 100 / gross.coerceAtLeast(1.0), 1)}%", true), ResultRow("Dimensions", "মাপ", "${fmt(bl, 1)} × ${fmt(bw, 1)} ft")), "(L-front-back) × (W-2×side)")
    },
    CalculatorTool(
        "fence_cost", ToolCategory.BD_LAND, "Boundary Fence Cost", "সীমানা বেড়ার খরচ",
        "Calculate total wire/wall perimeter cost", "জমির চারপাশে বেড়া বা দেয়ালের খরচ",
        Icons.Outlined.CropSquare,
        listOf(
            numField("len", "Length (ft)", "দৈর্ঘ্য", "80"),
            numField("wid", "Width (ft)", "প্রস্থ", "60"),
            numField("rate", "Cost per Running Ft", "প্রতি ফুট খরচ", "450", "৳")
        )
    ) { m ->
        val peri = 2 * (m.num("len") + m.num("wid"))
        ToolResult("Total Fence Cost", "মোট বেড়ার খরচ", bdt(peri * m.num("rate"), 0), listOf(ResultRow("Total Perimeter", "মোট পরিসীমা", "${fmt(peri, 1)} ft", true)), "Perimeter = 2(L + W)")
    },
    CalculatorTool(
        "land_reg_fee", ToolCategory.BD_LAND, "BD Land Reg Fee Est.", "জমি রেজিস্ট্রি খরচ",
        "Estimate stamp, gain tax, reg & local fees", "দলিল রেজিস্ট্রি, স্ট্যাম্প ও কর হিসাব",
        Icons.Outlined.Landscape,
        listOf(
            numField("deedValue", "Deed Value (BDT)", "দলিল মূল্য", "2000000", "৳"),
            numField("totalPct", "Combined Fee %", "মোট ফি %", "10.5", "%")
        )
    ) { m ->
        val dv = m.num("deedValue"); val pct = m.num("totalPct")
        val fee = dv * pct / 100.0
        ToolResult("Total Reg Cost", "মোট রেজিস্ট্রি খরচ", bdt(fee, 0), listOf(ResultRow("Stamp (est. 1.5%)", "স্ট্যাম্প", bdt(dv * 0.015, 0)), ResultRow("Registration (est. 1%)", "রেজিস্ট্রেশন ফি", bdt(dv * 0.01, 0)), ResultRow("Local/Gain/VAT", "স্থানীয় ও উৎস কর", bdt((fee - dv * 0.025).coerceAtLeast(0.0), 0), true)), "Deed Value × Combined % (verify local sub-registry rates)")
    }
)
