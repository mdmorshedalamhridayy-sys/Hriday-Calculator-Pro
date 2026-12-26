package com.example.tools

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Construction
import androidx.compose.material.icons.outlined.FormatPaint
import androidx.compose.material.icons.outlined.GridView
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.sqrt

fun constructionTools(): List<CalculatorTool> = listOf(
    CalculatorTool(
        "brick_calc", ToolCategory.CONSTRUCTION, "Brick Calculator", "ইট ক্যালকুলেটর",
        "Bricks, cement & sand for a masonry wall", "দেয়াল নির্মাণে প্রয়োজনীয় ইটের সংখ্যা",
        Icons.Outlined.Construction,
        listOf(
            numField("len", "Wall Length (ft)", "দেয়ালের দৈর্ঘ্য", "20", "ft"),
            numField("ht", "Wall Height (ft)", "দেয়ালের উচ্চতা", "10", "ft"),
            selectField("thick", "Wall Thickness", "দেয়ালের পুরুত্ব", listOf("5 inch (Single)", "10 inch (Double)")),
            numField("waste", "Wastage %", "অপচয় %", "5", "%")
        )
    ) { m ->
        val area = m.num("len") * m.num("ht")
        val perSqFt = if (m.str("thick").startsWith("10")) 10.0 else 5.0
        val baseBricks = area * perSqFt
        val total = ceil(baseBricks * (1 + m.num("waste") / 100.0))
        ToolResult("Bricks Needed", "প্রয়োজনীয় ইট", "${fmt(total, 0)} pcs", listOf(ResultRow("Wall Area", "দেয়ালের এলাকা", "${fmt(area, 1)} sqft"), ResultRow("Est. Cement Bags", "আনুমানিক সিমেন্ট", "${fmt(total / 250.0, 1)} bags", true), ResultRow("Est. Sand (cft)", "আনুমানিক বালি", "${fmt(total * 0.02, 1)} cft")), "5″ wall ≈ 5 bricks/sqft • 10″ wall ≈ 10 bricks/sqft")
    },
    CalculatorTool(
        "concrete_slab", ToolCategory.CONSTRUCTION, "Concrete Slab Vol", "ঢালাই / কংক্রিট হিসাব",
        "Volume & cement/sand/aggregate bags for slab", "ছাদ ঢালাইয়ে সিমেন্ট, বালি ও খোয়া",
        Icons.Outlined.Construction,
        listOf(
            numField("len", "Length (ft)", "দৈর্ঘ্য", "30"),
            numField("wid", "Width (ft)", "প্রস্থ", "20"),
            numField("thick", "Thickness (inch)", "পুরুত্ব (ইঞ্চি)", "5")
        )
    ) { m ->
        val wetCft = m.num("len") * m.num("wid") * (m.num("thick") / 12.0)
        val dryCft = wetCft * 1.54
        // 1 : 1.5 : 3 (M20) ratio -> sum 5.5
        val cementBags = ceil((dryCft * 1.0 / 5.5) / 1.25)
        val sandCft = dryCft * 1.5 / 5.5
        val aggCft = dryCft * 3.0 / 5.5
        ToolResult("Cement Bags (50kg)", "সিমেন্ট বস্তা", "${fmt(cementBags, 0)} bags", listOf(ResultRow("Sand (বালি)", "বালি", "${fmt(sandCft, 1)} cft", true), ResultRow("Stone / Aggregate", "পাথর/খোয়া", "${fmt(aggCft, 1)} cft", true), ResultRow("Dry Volume", "শুকনো আয়তন", "${fmt(dryCft, 1)} cft")), "M20 mix 1:1.5:3 • Dry = Wet × 1.54")
    },
    CalculatorTool(
        "paint_calc", ToolCategory.CONSTRUCTION, "Paint Calculator", "রঙ (Paint) ক্যালকুলেটর",
        "Liters needed for walls with coats & doors off", "দেয়ালের রঙ ও কোট অনুযায়ী পরিমাণ",
        Icons.Outlined.FormatPaint,
        listOf(
            numField("area", "Total Wall Area (sqft)", "মোট দেয়ালের মাপ", "1200"),
            numField("openings", "Doors/Windows (sqft)", "দরজা/জানালা বাদ", "150"),
            intField("coats", "Number of Coats", "কোট সংখ্যা", "2"),
            numField("cov", "Coverage (sqft/L)", "কভারেজ (sqft/L)", "110")
        )
    ) { m ->
        val net = (m.num("area") - m.num("openings")).coerceAtLeast(0.0)
        val liters = (net * m.intVal("coats", 2)) / m.num("cov", 110.0).coerceAtLeast(1.0)
        ToolResult("Paint Required", "প্রয়োজনীয় রঙ", "${fmt(liters, 2)} L", listOf(ResultRow("Net Paintable Area", "নিট এলাকা", "${fmt(net, 0)} sqft", true), ResultRow("4L Cans Needed", "৪ লিটার ক্যান", "${ceil(liters / 4.0).toInt()} cans")), "(Net Area × Coats) / Coverage")
    },
    CalculatorTool(
        "tile_calc", ToolCategory.CONSTRUCTION, "Tile Calculator", "টাইলস ক্যালকুলেটর",
        "Count floor/wall tiles with wastage buffer", "ঘরের মেঝে/দেয়ালের টাইলসের সংখ্যা",
        Icons.Outlined.GridView,
        listOf(
            numField("roomL", "Room Length (ft)", "ঘরের দৈর্ঘ্য", "14"),
            numField("roomW", "Room Width (ft)", "ঘরের প্রস্থ", "12"),
            numField("tileL", "Tile Length (inch)", "টাইলস দৈর্ঘ্য (ইঞ্চি)", "24"),
            numField("tileW", "Tile Width (inch)", "টাইলস প্রস্থ (ইঞ্চি)", "24"),
            numField("waste", "Wastage %", "অপচয় %", "10", "%")
        )
    ) { m ->
        val roomSqft = m.num("roomL") * m.num("roomW")
        val tileSqft = (m.num("tileL") * m.num("tileW")) / 144.0
        val count = ceil((roomSqft / tileSqft.coerceAtLeast(0.01)) * (1 + m.num("waste") / 100.0))
        ToolResult("Tiles Needed", "প্রয়োজনীয় টাইলস", "${fmt(count, 0)} pcs", listOf(ResultRow("Room Area", "মেঝের মাপ", "${fmt(roomSqft, 1)} sqft", true), ResultRow("Tile Area", "প্রতি টাইলস", "${fmt(tileSqft, 2)} sqft")), "Room SqFt ÷ Tile SqFt × (1 + waste%)")
    },
    CalculatorTool(
        "mix_ratio_calc", ToolCategory.CONSTRUCTION, "Concrete Mix Ratio", "মসলা/মিক্স অনুপাত",
        "Custom ratio 1:2:4 or 1:1.5:3 material split", "যেকোনো অনুপাতে সিমেন্ট, বালি ও খোয়া",
        Icons.Outlined.Construction,
        listOf(
            numField("vol", "Wet Volume (cft)", "আয়তন (cft)", "100"),
            numField("c", "Cement Part", "সিমেন্ট অংশ", "1"),
            numField("s", "Sand Part", "বালি অংশ", "2"),
            numField("a", "Aggregate Part", "খোয়া অংশ", "4")
        )
    ) { m ->
        val dry = m.num("vol") * 1.54
        val sum = (m.num("c") + m.num("s") + m.num("a")).coerceAtLeast(1.0)
        val cVol = dry * m.num("c") / sum
        ToolResult("Cement Bags", "সিমেন্ট বস্তা", "${ceil(cVol / 1.25).toInt()} bags", listOf(ResultRow("Sand", "বালি", "${fmt(dry * m.num("s") / sum, 1)} cft", true), ResultRow("Aggregate", "খোয়া", "${fmt(dry * m.num("a") / sum, 1)} cft")), "1 bag cement = 1.25 cft")
    },
    CalculatorTool(
        "rebar_weight", ToolCategory.CONSTRUCTION, "Steel Rod / Rebar Wt", "রডের ওজন হিসাব",
        "Weight of deformed steel bars (D²/162 kg/m)", "মিলিমিটার রডের ওজন (D²/162 সূত্র)",
        Icons.Outlined.Construction,
        listOf(
            selectField("dia", "Bar Diameter", "রডের ব্যাস", listOf("8 mm", "10 mm", "12 mm", "16 mm", "20 mm", "25 mm"), "12 mm"),
            numField("lenFt", "Length per Rod (ft)", "দৈর্ঘ্য (ফুট)", "40"),
            intField("count", "No. of Rods", "রডের সংখ্যা", "20")
        )
    ) { m ->
        val d = m.str("dia").substringBefore(" ").toDoubleOrNull() ?: 12.0
        val kgPerM = (d * d) / 162.2
        val lenM = m.num("lenFt") * 0.3048
        val totalKg = kgPerM * lenM * m.intVal("count", 1)
        ToolResult("Total Steel Weight", "মোট রডের ওজন", "${fmt(totalKg, 2)} kg", listOf(ResultRow("Per Rod", "প্রতি রড", "${fmt(kgPerM * lenM, 2)} kg", true), ResultRow("Metric Tons", "টন", "${fmt(totalKg / 1000.0, 3)} t")), "Weight/m = D² / 162.2 kg")
    },
    CalculatorTool(
        "roof_slope", ToolCategory.CONSTRUCTION, "Roof Slope & Area", "ছাদের ঢাল ও ক্ষেত্রফল",
        "Calculate pitch angle, rafter length & surface", "ছাদের ঢাল কোণ ও প্রকৃত ক্ষেত্রফল",
        Icons.Outlined.Construction,
        listOf(numField("run", "Horizontal Run (ft)", "অনুভূমিক দূরত্ব", "15"), numField("rise", "Vertical Rise (ft)", "উচ্চতা", "5"), numField("len", "Roof Length (ft)", "দৈর্ঘ্য", "30"))
    ) { m ->
        val rafter = sqrt(m.num("run") * m.num("run") + m.num("rise") * m.num("rise"))
        val deg = Math.toDegrees(kotlin.math.atan2(m.num("rise"), m.num("run").coerceAtLeast(0.01)))
        ToolResult("Slope Angle", "ঢাল কোণ", "${fmt(deg, 1)}°", listOf(ResultRow("Rafter Length", "ঢালু দৈর্ঘ্য", "${fmt(rafter, 2)} ft", true), ResultRow("Sloped Area", "ক্ষেত্রফল", "${fmt(rafter * m.num("len"), 1)} sqft")), "Rafter = √(Rise² + Run²)")
    },
    CalculatorTool(
        "plaster_calc", ToolCategory.CONSTRUCTION, "Plaster Material Est.", "প্লাস্টারের হিসাব",
        "Cement & sand needed for wall plastering", "দেয়াল প্লাস্টারে সিমেন্ট ও বালি",
        Icons.Outlined.FormatPaint,
        listOf(numField("area", "Wall Area (sqft)", "দেয়ালের মাপ", "500"), numField("mm", "Thickness (mm)", "পুরুত্ব (মিমি)", "12"))
    ) { m ->
        val areaSqm = m.num("area") / 10.7639
        val dry = areaSqm * (m.num("mm") / 1000.0) * 1.33 * 35.3147 // dry in cft
        val cementBags = ceil((dry * 1.0 / 5.0) / 1.25) // 1:4
        ToolResult("Cement Bags", "সিমেন্ট বস্তা", "${fmt(cementBags, 0)} bags", listOf(ResultRow("Sand (1:4 mix)", "বালি", "${fmt(dry * 4.0 / 5.0, 1)} cft", true)), "1:4 mortar mix with 33% dry factor")
    },
    CalculatorTool(
        "flooring_cost", ToolCategory.CONSTRUCTION, "Flooring Cost Est.", "ফ্লোরিং খরচ",
        "Material + labor cost per square foot", "মেঝের টাইলস/মার্বেল ও মজুরি খরচ",
        Icons.Outlined.GridView,
        listOf(numField("area", "Floor Area (sqft)", "ক্ষেত্রফল", "1000"), numField("mat", "Material / sqft", "উপকরণ / বর্গফুট", "120", "৳"), numField("labor", "Labor / sqft", "মজুরি / বর্গফুট", "40", "৳"))
    ) { m ->
        val tot = m.num("area") * (m.num("mat") + m.num("labor"))
        ToolResult("Total Flooring Cost", "মোট খরচ", bdt(tot, 0), listOf(ResultRow("Material", "উপকরণ", bdt(m.num("area") * m.num("mat"), 0)), ResultRow("Labor", "মজুরি", bdt(m.num("area") * m.num("labor"), 0))), "Area × (Material + Labor)")
    },
    CalculatorTool(
        "plywood_sheets", ToolCategory.CONSTRUCTION, "Plywood Board Count", "প্লাইউড বোর্ড হিসাব",
        "Number of 8×4 ft sheets to cover an area", "৮×৪ ফুটের কতটি বোর্ড লাগবে",
        Icons.Outlined.GridView,
        listOf(numField("area", "Area to Cover (sqft)", "এলাকা (বর্গফুট)", "300"), numField("waste", "Wastage %", "অপচয় %", "10", "%"))
    ) { m ->
        val sheets = ceil((m.num("area") / 32.0) * (1 + m.num("waste") / 100.0))
        ToolResult("8×4 Sheets Needed", "বোর্ড সংখ্যা", "${fmt(sheets, 0)} sheets", emptyList(), "1 standard sheet = 32 sqft")
    },
    CalculatorTool(
        "staircase_calc", ToolCategory.CONSTRUCTION, "Staircase Steps", "সিঁড়ির ধাপ হিসাব",
        "Optimal risers, treads & run length", "সিঁড়ির ধাপ সংখ্যা ও দৈর্ঘ্য",
        Icons.Outlined.Construction,
        listOf(numField("height", "Floor Height (inch)", "মেঝের উচ্চতা (ইঞ্চি)", "120"), numField("riser", "Target Riser (inch)", "ধাপের উচ্চতা", "6.5"), numField("tread", "Tread Depth (inch)", "পায়ের জায়গা", "10"))
    ) { m ->
        val steps = ceil(m.num("height") / m.num("riser", 6.5).coerceAtLeast(1.0)).toInt()
        val actualRiser = m.num("height") / steps
        ToolResult("Total Risers (Steps)", "মোট ধাপ", "$steps steps", listOf(ResultRow("Actual Riser", "প্রকৃত উচ্চতা", "${fmt(actualRiser, 2)} in", true), ResultRow("Total Run Length", "মোট দৈর্ঘ্য", "${fmt((steps - 1) * m.num("tread") / 12.0, 2)} ft")), "Steps = ceil(Height / Riser)")
    },
    CalculatorTool(
        "ac_tonnage", ToolCategory.CONSTRUCTION, "AC Tonnage Estimator", "এসির টন হিসাব",
        "Recommended cooling capacity for room size", "ঘরের আয়তন অনুযায়ী এসির টন",
        Icons.Outlined.Construction,
        listOf(numField("area", "Room Area (sqft)", "ঘরের মাপ (বর্গফুট)", "180"), selectField("sun", "Sun / Top Floor", "রোদ / ছাদ", listOf("Normal Floor", "Top Floor / Hot West")))
    ) { m ->
        val mult = if (m.str("sun").startsWith("Top")) 1.2 else 1.0
        val btu = m.num("area") * 65.0 * mult
        val tons = btu / 12000.0
        val rec = when {
            tons <= 1.1 -> "1.0 Ton"
            tons <= 1.6 -> "1.5 Ton"
            tons <= 2.1 -> "2.0 Ton"
            else -> "${fmt(ceil(tons * 2) / 2, 1)} Ton"
        }
        ToolResult("Recommended AC", "প্রস্তাবিত এসি", rec, listOf(ResultRow("Cooling Load", "কুলিং লোড", "${fmt(btu, 0)} BTU/hr", true)), "1 Ton = 12,000 BTU/hr")
    },
    CalculatorTool(
        "solar_sizing", ToolCategory.CONSTRUCTION, "Solar Panel Sizing", "সোলার প্যানেল হিসাব",
        "Estimate kW array & battery capacity needed", "বিদ্যুৎ খরচ অনুযায়ী সোলার ক্ষমতা",
        Icons.Outlined.Construction,
        listOf(numField("kwhDay", "Daily Usage (kWh)", "দৈনিক ইউনিট", "8"), numField("sunHrs", "Peak Sun Hours", "রোদের ঘণ্টা", "4.5"))
    ) { m ->
        val kw = (m.num("kwhDay") / m.num("sunHrs", 4.5).coerceAtLeast(1.0)) * 1.25
        val panels = ceil((kw * 1000.0) / 550.0).toInt()
        ToolResult("Recommended System", "সোলার সিস্টেম", "${fmt(kw, 2)} kW", listOf(ResultRow("550W Panels Needed", "প্যানেল সংখ্যা", "$panels pcs", true)), "kW = (kWh / SunHrs) × 1.25 loss factor")
    },
    CalculatorTool(
        "water_tank_vol", ToolCategory.CONSTRUCTION, "Water Tank Capacity", "পানির ট্যাংকের ধারণক্ষমতা",
        "Calculate liters for rectangular or cylindrical tank", "ট্যাংকে কত লিটার পানি ধরবে",
        Icons.Outlined.Construction,
        listOf(
            selectField("shape", "Tank Shape", "আকৃতি", listOf("Rectangular", "Cylindrical")),
            numField("a", "Length / Diameter (ft)", "দৈর্ঘ্য / ব্যাস (ফুট)", "5"),
            numField("b", "Width (ft, if Rect)", "প্রস্থ (ফুট)", "4"),
            numField("h", "Water Depth (ft)", "পানির গভীরতা (ফুট)", "4")
        )
    ) { m ->
        val cft = if (m.str("shape").startsWith("Rect")) m.num("a") * m.num("b") * m.num("h") else PI * (m.num("a") / 2.0) * (m.num("a") / 2.0) * m.num("h")
        val liters = cft * 28.3168
        ToolResult("Tank Capacity", "ধারণক্ষমতা", "${fmt(liters, 0)} Liters", listOf(ResultRow("Cubic Feet", "ঘনফুট", "${fmt(cft, 2)} cft", true), ResultRow("US Gallons", "গ্যালন", fmt(liters / 3.7854, 0))), "1 cft = 28.3168 Liters")
    },
    CalculatorTool(
        "curtain_fabric", ToolCategory.CONSTRUCTION, "Curtain Fabric Est.", "পর্দার কাপড় হিসাব",
        "Yards / meters of fabric for pleated curtains", "জানালার পর্দার কাপড়ের পরিমাণ",
        Icons.Outlined.FormatPaint,
        listOf(numField("winW", "Window Width (ft)", "জানালার প্রস্থ", "6"), numField("winH", "Drop Height (ft)", "উচ্চতা", "7"), numField("fullness", "Pleat Fullness (×)", "কুঁচির গুণিতক", "2"))
    ) { m ->
        val fabricW = m.num("winW") * m.num("fullness")
        val panels = ceil(fabricW / 4.5) // 54-inch width
        val totalFt = panels * (m.num("winH") + 0.75)
        ToolResult("Total Fabric", "মোট কাপড়", "${fmt(totalFt / 3.0, 2)} yds", listOf(ResultRow("Meters", "মিটার", "${fmt(totalFt * 0.3048, 2)} m", true), ResultRow("54″ Panels", "প্যানেল", "${panels.toInt()} pcs")), "Fullness × Width split into 54″ panels")
    },
    CalculatorTool(
        "wallpaper_rolls", ToolCategory.CONSTRUCTION, "Wallpaper Roll Est.", "ওয়ালপেপার রোল হিসাব",
        "Standard rolls needed for a room wall", "দেয়ালের জন্য ওয়ালপেপার রোল সংখ্যা",
        Icons.Outlined.FormatPaint,
        listOf(numField("area", "Wall Area (sqft)", "দেয়ালের মাপ", "240"), numField("rollCov", "Roll Coverage (sqft)", "রোল কভারেজ", "57"))
    ) { m ->
        val rolls = ceil((m.num("area") / m.num("rollCov", 57.0).coerceAtLeast(1.0)) * 1.1)
        ToolResult("Rolls Needed", "রোল সংখ্যা", "${fmt(rolls, 0)} rolls", emptyList(), "Includes 10% pattern matching waste")
    }
)
