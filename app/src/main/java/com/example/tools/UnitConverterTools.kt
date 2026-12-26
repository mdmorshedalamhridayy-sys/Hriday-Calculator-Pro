package com.example.tools

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DataUsage
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Thermostat

private fun factorConverter(
    id: String,
    nameEn: String,
    nameBn: String,
    descEn: String,
    descBn: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    units: Map<String, Double>,
    defaultFrom: String,
    defaultTo: String,
    defaultVal: String = "1",
    keywords: List<String> = emptyList()
): CalculatorTool = CalculatorTool(
    id = id,
    category = ToolCategory.CONVERTERS,
    nameEn = nameEn,
    nameBn = nameBn,
    descEn = descEn,
    descBn = descBn,
    icon = icon,
    fields = listOf(
        numField("val", "Value", "মান", defaultVal),
        selectField("from", "From Unit", "হতে", units.keys.toList(), defaultFrom),
        selectField("to", "To Unit", "তে", units.keys.toList(), defaultTo)
    ),
    keywords = keywords
) { m ->
    val v = m.num("val")
    val fromF = units[m.str("from", defaultFrom)] ?: 1.0
    val toUnit = m.str("to", defaultTo)
    val toF = units[toUnit] ?: 1.0
    val base = v * fromF
    val converted = base / toF
    val quickRows = units.entries.filter { it.key != m.str("from") && it.key != toUnit }.take(5).map { (label, factor) ->
        ResultRow(label, label, fmt(base / factor, 5))
    }
    ToolResult(toUnit, toUnit, fmt(converted, 6), quickRows, "Exact linear SI factor conversion")
}

fun unitConverterTools(): List<CalculatorTool> = listOf(
    factorConverter(
        "conv_length", "Length Converter", "দৈর্ঘ্য রূপান্তর",
        "Meters, km, miles, feet, inches, yards & হাত", "মিটার, কিমি, মাইল, ফুট, ইঞ্চি ও গজ",
        Icons.Outlined.Straighten,
        linkedMapOf("Meter (m)" to 1.0, "Kilometer (km)" to 1000.0, "Centimeter (cm)" to 0.01, "Millimeter (mm)" to 0.001, "Mile (mi)" to 1609.344, "Yard (yd)" to 0.9144, "Foot (ft)" to 0.3048, "Inch (in)" to 0.0254, "Nautical Mile" to 1852.0, "Hat (হাত - 18 in)" to 0.4572),
        "Meter (m)", "Foot (ft)", "10", listOf("distance", "height", "cm", "inch")
    ),
    factorConverter(
        "conv_weight", "Weight & Mass", "ওজন ও ভর রূপান্তর",
        "kg, gram, lb, oz, ton, maund (মণ) & seer", "কেজি, গ্রাম, পাউন্ড, টন, মণ ও সের",
        Icons.Outlined.SwapHoriz,
        linkedMapOf("Kilogram (kg)" to 1.0, "Gram (g)" to 0.001, "Milligram (mg)" to 1e-6, "Metric Ton (t)" to 1000.0, "Pound (lb)" to 0.45359237, "Ounce (oz)" to 0.0283495, "Maund (মণ)" to 37.324, "BD 40kg Maund" to 40.0, "Stone (st)" to 6.35029),
        "Kilogram (kg)", "Pound (lb)", "10", listOf("mass", "lbs", "mon", "gram")
    ),
    CalculatorTool(
        "conv_temp", ToolCategory.CONVERTERS, "Temperature Converter", "তাপমাত্রা রূপান্তর",
        "Celsius, Fahrenheit, Kelvin & Rankine", "সেলসিয়াস, ফারেনহাইট ও কেলভিন",
        Icons.Outlined.Thermostat,
        listOf(
            numField("val", "Temperature", "তাপমাত্রা", "37"),
            selectField("from", "From", "হতে", listOf("Celsius (°C)", "Fahrenheit (°F)", "Kelvin (K)", "Rankine (°R)"))
        )
    ) { m ->
        val v = m.num("val")
        val c = when {
            m.str("from").startsWith("Fahr") -> (v - 32) * 5 / 9
            m.str("from").startsWith("Kelv") -> v - 273.15
            m.str("from").startsWith("Rank") -> (v - 491.67) * 5 / 9
            else -> v
        }
        ToolResult("Fahrenheit (°F)", "ফারেনহাইট", "${fmt(c * 9 / 5 + 32, 2)} °F", listOf(ResultRow("Celsius (°C)", "সেলসিয়াস", "${fmt(c, 2)} °C", true), ResultRow("Kelvin (K)", "কেলভিন", "${fmt(c + 273.15, 2)} K"), ResultRow("Rankine (°R)", "র‍্যাংকিন", "${fmt((c + 273.15) * 9 / 5, 2)} °R")), "°F = °C × 9/5 + 32")
    },
    factorConverter(
        "conv_area", "Area Converter", "ক্ষেত্রফল রূপান্তর",
        "Sq meter, sqft, acre, hectare, decimal & katha", "বর্গমিটার, বর্গফুট, একর ও হেক্টর",
        Icons.Outlined.Straighten,
        linkedMapOf("Sq Meter (m²)" to 1.0, "Sq Foot (ft²)" to 0.09290304, "Sq Yard (yd²)" to 0.83612736, "Sq Kilometer (km²)" to 1e6, "Sq Mile (mi²)" to 2589988.11, "Acre" to 4046.85642, "Hectare" to 10000.0, "Decimal (BD)" to 40.4685642, "Katha (BD)" to 66.8901888),
        "Sq Meter (m²)", "Sq Foot (ft²)", "100"
    ),
    factorConverter(
        "conv_volume", "Volume & Liquid", "আয়তন ও তরল",
        "Liter, mL, gallon, cubic meter, cft & pint", "লিটার, মিলিলিটার, গ্যালন ও ঘনফুট",
        Icons.Outlined.SwapHoriz,
        linkedMapOf("Liter (L)" to 1.0, "Milliliter (mL)" to 0.001, "Cubic Meter (m³)" to 1000.0, "Cubic Foot (cft)" to 28.3168466, "US Gallon" to 3.7854118, "UK Gallon" to 4.54609, "US Quart" to 0.946353, "US Pint" to 0.473176, "US Cup" to 0.236588),
        "Liter (L)", "US Gallon", "20"
    ),
    factorConverter(
        "conv_speed", "Speed Converter", "গতি রূপান্তর",
        "km/h, mph, m/s, knots & Mach", "কিমি/ঘণ্টা, মাইল/ঘণ্টা, মিটার/সেকেন্ড ও নট",
        Icons.Outlined.Speed,
        linkedMapOf("km/h" to 0.2777778, "m/s" to 1.0, "mph" to 0.44704, "Knot" to 0.514444, "ft/s" to 0.3048, "Mach (sea level)" to 340.29),
        "km/h", "mph", "100"
    ),
    factorConverter(
        "conv_time", "Time Converter", "সময় রূপান্তর",
        "Seconds, minutes, hours, days, weeks & years", "সেকেন্ড, মিনিট, ঘণ্টা, দিন, সপ্তাহ ও বছর",
        Icons.Outlined.SwapHoriz,
        linkedMapOf("Second (s)" to 1.0, "Millisecond (ms)" to 0.001, "Minute (min)" to 60.0, "Hour (hr)" to 3600.0, "Day (d)" to 86400.0, "Week (wk)" to 604800.0, "Month (30d)" to 2592000.0, "Year (365d)" to 31536000.0),
        "Hour (hr)", "Minute (min)", "2.5"
    ),
    factorConverter(
        "conv_data", "Data Storage", "ডেটা স্টোরেজ রূপান্তর",
        "Bits, Bytes, KB, MB, GB, TB & PB (binary 1024)", "বিট, বাইট, KB, MB, GB, TB ও PB",
        Icons.Outlined.DataUsage,
        linkedMapOf("Byte (B)" to 1.0, "Bit (b)" to 0.125, "Kilobyte (KB)" to 1024.0, "Megabyte (MB)" to 1048576.0, "Gigabyte (GB)" to 1073741824.0, "Terabyte (TB)" to 1099511627776.0, "Petabyte (PB)" to 1125899906842624.0, "Megabit (Mb)" to 131072.0),
        "Gigabyte (GB)", "Megabyte (MB)", "16", listOf("mbps", "storage", "binary")
    ),
    factorConverter(
        "conv_energy", "Energy Converter", "শক্তি রূপান্তর",
        "Joule, kJ, calorie, kcal, kWh & BTU", "জুল, ক্যালোরি, kWh ও BTU",
        Icons.Outlined.SwapHoriz,
        linkedMapOf("Joule (J)" to 1.0, "Kilojoule (kJ)" to 1000.0, "Calorie (cal)" to 4.184, "Kilocalorie (kcal)" to 4184.0, "Watt-hour (Wh)" to 3600.0, "Kilowatt-hour (kWh)" to 3600000.0, "BTU" to 1055.056, "Foot-pound" to 1.35582),
        "Kilowatt-hour (kWh)", "Kilocalorie (kcal)", "1"
    ),
    factorConverter(
        "conv_power", "Power Converter", "ক্ষমতা রূপান্তর",
        "Watt, kW, MW, Horsepower & BTU/hr", "ওয়াট, কিলোওয়াট ও হর্সপাওয়ার",
        Icons.Outlined.Speed,
        linkedMapOf("Watt (W)" to 1.0, "Kilowatt (kW)" to 1000.0, "Megawatt (MW)" to 1e6, "Horsepower (HP)" to 745.6999, "Metric HP (PS)" to 735.4988, "BTU/hr" to 0.293071),
        "Horsepower (HP)", "Kilowatt (kW)", "5"
    ),
    factorConverter(
        "conv_pressure", "Pressure Converter", "চাপ রূপান্তর",
        "Pascal, bar, atm, PSI, mmHg & kPa", "পাস্কাল, বার, এটিএম, পিএসআই ও mmHg",
        Icons.Outlined.Speed,
        linkedMapOf("Pascal (Pa)" to 1.0, "Kilopascal (kPa)" to 1000.0, "Bar" to 100000.0, "PSI" to 6894.757, "Atmosphere (atm)" to 101325.0, "mmHg / Torr" to 133.3224),
        "PSI", "Bar", "32"
    ),
    factorConverter(
        "conv_freq", "Frequency Converter", "কম্পাঙ্ক (Frequency)",
        "Hz, kHz, MHz, GHz & RPM", "হার্টজ, কিলোহার্টজ, মেগাহার্টজ ও RPM",
        Icons.Outlined.Speed,
        linkedMapOf("Hertz (Hz)" to 1.0, "Kilohertz (kHz)" to 1000.0, "Megahertz (MHz)" to 1e6, "Gigahertz (GHz)" to 1e9, "RPM" to (1.0 / 60.0)),
        "Megahertz (MHz)", "Kilohertz (kHz)", "100"
    ),
    factorConverter(
        "conv_angle", "Angle Converter", "কোণ রূপান্তর",
        "Degree, Radian, Gradian & Turn", "ডিগ্রি, রেডিয়ান ও গ্রেডিয়ান",
        Icons.Outlined.Straighten,
        linkedMapOf("Degree (°)" to 1.0, "Radian (rad)" to (180.0 / kotlin.math.PI), "Gradian (gon)" to 0.9, "Turn (rev)" to 360.0, "Arcminute (')" to (1.0 / 60.0)),
        "Degree (°)", "Radian (rad)", "180"
    ),
    factorConverter(
        "conv_force", "Force Converter", "বল (Force) রূপান্তর",
        "Newton, kN, pound-force & kg-force", "নিউটন, কিলোননিউটন ও কেজি-ফোর্স",
        Icons.Outlined.SwapHoriz,
        linkedMapOf("Newton (N)" to 1.0, "Kilonewton (kN)" to 1000.0, "kg-force (kgf)" to 9.80665, "Pound-force (lbf)" to 4.448222, "Dyne" to 1e-5),
        "kg-force (kgf)", "Newton (N)", "10"
    ),
    CalculatorTool(
        "conv_fuel_econ", ToolCategory.CONVERTERS, "Fuel Economy", "জ্বালানি দক্ষতা",
        "Convert km/L, MPG (US/UK) & L/100km", "কিমি/লিটার, এমপিজি ও লিটার/১০০ কিমি",
        Icons.Outlined.Speed,
        listOf(
            numField("val", "Value", "মান", "15"),
            selectField("from", "From", "হতে", listOf("km/L", "MPG (US)", "MPG (UK)", "L/100km"))
        )
    ) { m ->
        val v = m.num("val")
        if (v <= 0) return@CalculatorTool err("Value must be > 0")
        val kmL = when (m.str("from")) {
            "MPG (US)" -> v * 0.425144
            "MPG (UK)" -> v * 0.354006
            "L/100km" -> 100.0 / v
            else -> v
        }
        ToolResult("km per Liter", "কিমি / লিটার", "${fmt(kmL, 2)} km/L", listOf(ResultRow("MPG (US)", "MPG (US)", fmt(kmL / 0.425144, 2), true), ResultRow("MPG (UK)", "MPG (UK)", fmt(kmL / 0.354006, 2)), ResultRow("L/100km", "লিটার/১০০কিমি", fmt(100.0 / kmL, 2))), "1 km/L = 2.352 MPG (US)")
    },
    factorConverter(
        "conv_density", "Density Converter", "ঘনত্ব রূপান্তর",
        "kg/m³, g/cm³ & lb/ft³", "কেজি/মি³, গ্রাম/সেমি³ ও পাউন্ড/ফুট³",
        Icons.Outlined.SwapHoriz,
        linkedMapOf("kg/m³" to 1.0, "g/cm³" to 1000.0, "kg/L" to 1000.0, "lb/ft³" to 16.01846, "lb/in³" to 27679.9),
        "g/cm³", "kg/m³", "1"
    ),
    factorConverter(
        "conv_torque", "Torque Converter", "টর্ক রূপান্তর",
        "N·m, kgf·m, lbf·ft & lbf·in", "নিউটন-মিটার ও পাউন্ড-ফুট",
        Icons.Outlined.Speed,
        linkedMapOf("N·m" to 1.0, "kgf·m" to 9.80665, "lbf·ft" to 1.355818, "lbf·in" to 0.112985),
        "lbf·ft", "N·m", "50"
    ),
    factorConverter(
        "conv_cooking", "Cooking Measures", "রান্নার পরিমাপ",
        "Cup, Tbsp, Tsp, mL, Fl Oz & Liter", "কাপ, টেবিল চামচ, চা চামচ ও মিলিলিটার",
        Icons.Outlined.SwapHoriz,
        linkedMapOf("Cup (US)" to 236.588, "Tablespoon (tbsp)" to 14.7868, "Teaspoon (tsp)" to 4.92892, "Milliliter (mL)" to 1.0, "Fluid Ounce (fl oz)" to 29.5735, "Liter (L)" to 1000.0),
        "Cup (US)", "Milliliter (mL)", "2"
    )
)
