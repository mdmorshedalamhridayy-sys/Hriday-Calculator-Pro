package com.example.tools

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.outlined.PhoneAndroid
import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sqrt

fun healthPhysicsTools(): List<CalculatorTool> = listOf(
    CalculatorTool(
        "bmi_calc", ToolCategory.HEALTH_PHYSICS, "BMI Calculator", "বিএমআই (BMI) ক্যালকুলেটর",
        "Body mass index & healthy weight classification", "ওজন ও উচ্চতা অনুযায়ী বিএমআই ও স্বাস্থ্য অবস্থা",
        Icons.Outlined.MonitorWeight,
        listOf(numField("wt", "Weight (kg)", "ওজন (কেজি)", "68"), numField("ht", "Height (cm)", "উচ্চতা (সেমি)", "172"))
    ) { m ->
        val hm = m.num("ht") / 100.0
        if (hm <= 0) return@CalculatorTool err("Height must be > 0")
        val bmi = m.num("wt") / (hm * hm)
        val cat = when {
            bmi < 18.5 -> "Underweight"
            bmi < 25.0 -> "Normal"
            bmi < 30.0 -> "Overweight"
            else -> "Obese"
        }
        val minW = 18.5 * hm * hm; val maxW = 24.9 * hm * hm
        ToolResult("BMI Score", "বিএমআই", fmt(bmi, 1), listOf(ResultRow("Category", "অবস্থা", cat, true), ResultRow("Healthy Weight Range", "স্বাভাবিক ওজন", "${fmt(minW, 1)} - ${fmt(maxW, 1)} kg")), "BMI = Weight(kg) / Height(m)²")
    },
    CalculatorTool(
        "bmr_calories", ToolCategory.HEALTH_PHYSICS, "BMR & Daily Calories", "ক্যালরি ও বিএমআর",
        "Mifflin-St Jeor metabolic rate & TDEE", "দৈনিক প্রয়োজনীয় ক্যালরি হিসাব",
        Icons.Outlined.FavoriteBorder,
        listOf(
            selectField("sex", "Sex", "লিঙ্গ", listOf("Male", "Female")),
            intField("age", "Age (yrs)", "বয়স", "25"),
            numField("wt", "Weight (kg)", "ওজন (কেজি)", "70"),
            numField("ht", "Height (cm)", "উচ্চতা (সেমি)", "172"),
            selectField("act", "Activity Level", "সক্রিয়তা", listOf("Sedentary (1.2)", "Light (1.375)", "Moderate (1.55)", "Active (1.725)"))
        )
    ) { m ->
        val base = 10 * m.num("wt") + 6.25 * m.num("ht") - 5 * m.intVal("age")
        val bmr = if (m.str("sex").startsWith("M")) base + 5 else base - 161
        val factor = when {
            m.str("act").contains("1.725") -> 1.725
            m.str("act").contains("1.55") -> 1.55
            m.str("act").contains("1.375") -> 1.375
            else -> 1.2
        }
        val tdee = bmr * factor
        ToolResult("Maintain Weight", "দৈনিক ক্যালরি", "${fmt(tdee, 0)} kcal", listOf(ResultRow("BMR (Rest)", "বিএমআর", "${fmt(bmr, 0)} kcal"), ResultRow("Fat Loss (-500)", "ওজন কমাতে", "${fmt(tdee - 500, 0)} kcal", true), ResultRow("Weight Gain (+350)", "ওজন বাড়াতে", "${fmt(tdee + 350, 0)} kcal")), "Mifflin-St Jeor equation")
    },
    CalculatorTool(
        "ideal_weight", ToolCategory.HEALTH_PHYSICS, "Ideal Body Weight", "আদর্শ ওজন নির্ণয়",
        "Devine formula ideal weight estimate", "উচ্চতা অনুযায়ী আদর্শ ওজন",
        Icons.Outlined.MonitorWeight,
        listOf(selectField("sex", "Sex", "লিঙ্গ", listOf("Male", "Female")), numField("ht", "Height (cm)", "উচ্চতা (সেমি)", "170"))
    ) { m ->
        val inches = m.num("ht") / 2.54
        val over5 = (inches - 60.0).coerceAtLeast(0.0)
        val ibw = if (m.str("sex").startsWith("M")) 50.0 + 2.3 * over5 else 45.5 + 2.3 * over5
        ToolResult("Ideal Weight", "আদর্শ ওজন", "${fmt(ibw, 1)} kg", listOf(ResultRow("In Pounds", "পাউন্ডে", "${fmt(ibw * 2.2046, 1)} lb")), "Devine formula")
    },
    CalculatorTool(
        "water_intake", ToolCategory.HEALTH_PHYSICS, "Daily Water Intake", "দৈনিক পানির চাহিদা",
        "Recommended hydration liters by weight", "ওজন ও পরিশ্রম অনুযায়ী দৈনিক পানি",
        Icons.Outlined.FavoriteBorder,
        listOf(numField("wt", "Weight (kg)", "ওজন (কেজি)", "68"), numField("exMin", "Exercise (min/day)", "ব্যায়াম (মিনিট)", "30"))
    ) { m ->
        val liters = m.num("wt") * 0.033 + (m.num("exMin") / 30.0) * 0.35
        ToolResult("Water Goal", "পানির চাহিদা", "${fmt(liters, 2)} L / day", listOf(ResultRow("250ml Glasses", "গ্লাস সংখ্যা", "${kotlin.math.ceil(liters * 4).toInt()} glasses", true)), "33 mL/kg + 350 mL per 30 min workout")
    },
    CalculatorTool(
        "body_fat_navy", ToolCategory.HEALTH_PHYSICS, "Body Fat % (Navy)", "শরীরের চর্বি (%)",
        "Estimate body fat using tape measurements", "ফিতা দিয়ে শরীরের চর্বির আনুমানিক হার",
        Icons.Outlined.MonitorWeight,
        listOf(numField("ht", "Height (cm)", "উচ্চতা (সেমি)", "172"), numField("neck", "Neck (cm)", "গলা (সেমি)", "38"), numField("waist", "Waist (cm)", "কোমর (সেমি)", "86"))
    ) { m ->
        val diff = (m.num("waist") - m.num("neck")).coerceAtLeast(1.0)
        val bf = (495.0 / (1.0324 - 0.19077 * log10(diff) + 0.15456 * log10(m.num("ht").coerceAtLeast(50.0))) - 450.0).coerceIn(2.0, 60.0)
        ToolResult("Est. Body Fat", "চর্বির হার", "${fmt(bf, 1)}%", emptyList(), "US Navy male circumference formula")
    },
    CalculatorTool(
        "heart_rate_zones", ToolCategory.HEALTH_PHYSICS, "Heart Rate Zones", "হার্ট রেট জোন",
        "Max HR, fat burn & cardio BPM targets", "বয়স অনুযায়ী হার্ট রেট ট্রেনিং জোন",
        Icons.Outlined.FavoriteBorder,
        listOf(intField("age", "Age (yrs)", "বয়স", "26"))
    ) { m ->
        val maxHr = (220 - m.intVal("age")).coerceAtLeast(100)
        ToolResult("Max Heart Rate", "সর্বোচ্চ হার্ট রেট", "$maxHr BPM", listOf(ResultRow("Fat Burn (60-70%)", "ফ্যাট বার্ন", "${(maxHr * 0.6).toInt()}-${(maxHr * 0.7).toInt()} BPM", true), ResultRow("Cardio (70-85%)", "কার্ডিও", "${(maxHr * 0.7).toInt()}-${(maxHr * 0.85).toInt()} BPM")), "Max HR = 220 - Age")
    },
    CalculatorTool(
        "ohms_law", ToolCategory.HEALTH_PHYSICS, "Ohm's Law & Power", "ওহমের সূত্র (V=IR)",
        "Calculate Voltage, Power & Resistance", "ভোল্টেজ, কারেন্ট, রোধ ও ওয়াট ক্ষমতা",
        Icons.Outlined.Bolt,
        listOf(numField("i", "Current (Amps)", "কারেন্ট (A)", "2.5"), numField("r", "Resistance (Ohms)", "রোধ (Ω)", "12"))
    ) { m ->
        val v = m.num("i") * m.num("r")
        val p = v * m.num("i")
        ToolResult("Voltage (V)", "ভোল্টেজ", "${fmt(v, 3)} V", listOf(ResultRow("Power (P = VI)", "ক্ষমতা", "${fmt(p, 3)} W", true)), "V = I × R • P = I²R")
    },
    CalculatorTool(
        "speed_dist_time", ToolCategory.HEALTH_PHYSICS, "Speed, Distance, Time", "গতি, দূরত্ব ও সময়",
        "Travel time and average pace calculator", "দূরত্ব ও গতি থেকে ভ্রমণের সময়",
        Icons.Outlined.DirectionsCar,
        listOf(numField("dist", "Distance (km)", "দূরত্ব (কিমি)", "250"), numField("speed", "Avg Speed (km/h)", "গড় গতি (কিমি/ঘণ্টা)", "65"))
    ) { m ->
        val spd = m.num("speed").coerceAtLeast(0.1)
        val hrs = m.num("dist") / spd
        val wholeH = hrs.toInt()
        val mins = ((hrs - wholeH) * 60).toInt()
        ToolResult("Travel Time", "ভ্রমণ সময়", "${wholeH}h ${mins}m", listOf(ResultRow("Decimal Hours", "ঘণ্টা", fmt(hrs, 2))), "Time = Distance / Speed")
    },
    CalculatorTool(
        "kinetic_potential", ToolCategory.HEALTH_PHYSICS, "Kinetic & Potential E", "গতিশক্তি ও বিভবশক্তি",
        "Physics mechanical energy in Joules", "ভর, বেগ ও উচ্চতা থেকে শক্তি (জুল)",
        Icons.Outlined.Bolt,
        listOf(numField("mass", "Mass (kg)", "ভর (কেজি)", "10"), numField("vel", "Velocity (m/s)", "বেগ (m/s)", "8"), numField("ht", "Height (m)", "উচ্চতা (মিটার)", "5"))
    ) { m ->
        val ke = 0.5 * m.num("mass") * m.num("vel").pow(2)
        val pe = m.num("mass") * 9.81 * m.num("ht")
        ToolResult("Total Energy", "মোট শক্তি", "${fmt(ke + pe, 2)} J", listOf(ResultRow("Kinetic (½mv²)", "গতিশক্তি", "${fmt(ke, 2)} J", true), ResultRow("Potential (mgh)", "বিভবশক্তি", "${fmt(pe, 2)} J")), "g = 9.81 m/s²")
    },
    CalculatorTool(
        "density_calc", ToolCategory.HEALTH_PHYSICS, "Density (ρ = m/V)", "ঘনত্ব নির্ণয়",
        "Find density from mass & volume + float check", "ভর ও আয়তন থেকে ঘনত্ব ও ভাসা যাচাই",
        Icons.Outlined.MonitorWeight,
        listOf(numField("mass", "Mass (g)", "ভর (গ্রাম)", "450"), numField("vol", "Volume (cm³)", "আয়তন (cm³)", "500"))
    ) { m ->
        val v = m.num("vol")
        if (v <= 0) return@CalculatorTool err("Volume must be > 0")
        val rho = m.num("mass") / v
        ToolResult("Density", "ঘনত্ব", "${fmt(rho, 3)} g/cm³", listOf(ResultRow("In kg/m³", "কেজি/মি³", fmt(rho * 1000, 1)), ResultRow("In Water", "পানিতে", if (rho < 1.0) "Floats" else "Sinks", true)), "ρ = m / V")
    },
    CalculatorTool(
        "fuel_trip_cost", ToolCategory.HEALTH_PHYSICS, "Fuel Trip Cost", "যাত্রার জ্বালানি খরচ",
        "Estimate petrol/octane/diesel needed & cost", "দূরত্ব অনুযায়ী তেলের খরচ হিসাব",
        Icons.Outlined.DirectionsCar,
        listOf(numField("dist", "Distance (km)", "দূরত্ব (কিমি)", "300"), numField("mileage", "Mileage (km/L)", "মাইলেজ (কিমি/লিটার)", "14"), numField("price", "Fuel Price / L", "তেলের দাম / লিটার", "125", "৳"))
    ) { m ->
        val liters = m.num("dist") / m.num("mileage", 14.0).coerceAtLeast(0.1)
        val cost = liters * m.num("price")
        ToolResult("Total Fuel Cost", "মোট তেলের খরচ", bdt(cost, 0), listOf(ResultRow("Fuel Needed", "প্রয়োজনীয় তেল", "${fmt(liters, 2)} L", true), ResultRow("Cost / km", "প্রতি কিমি খরচ", bdt(cost / m.num("dist", 1.0).coerceAtLeast(1.0), 2))), "(Distance / Mileage) × Price")
    },
    CalculatorTool(
        "screen_ppi", ToolCategory.HEALTH_PHYSICS, "Screen PPI & Aspect", "স্ক্রিন পিপিআই (PPI)",
        "Pixel density and physical dimensions of display", "ডিসপ্লে রেজোলিউশন থেকে PPI হিসাব",
        Icons.Outlined.PhoneAndroid,
        listOf(intField("w", "Width (px)", "প্রস্থ (px)", "1080"), intField("h", "Height (px)", "উচ্চতা (px)", "2400"), numField("diag", "Diagonal (inch)", "স্ক্রিন সাইজ (ইঞ্চি)", "6.67"))
    ) { m ->
        val w = m.intVal("w").toDouble(); val h = m.intVal("h").toDouble()
        val diagPx = sqrt(w * w + h * h)
        val ppi = diagPx / m.num("diag", 6.5).coerceAtLeast(0.5)
        ToolResult("Pixel Density", "পিপিআই", "${fmt(ppi, 1)} PPI", listOf(ResultRow("Aspect Ratio", "অনুপাত", "${fmt(abs(w / h.coerceAtLeast(1.0)), 2)} : 1")), "PPI = √(W² + H²) / Diagonal")
    }
)
