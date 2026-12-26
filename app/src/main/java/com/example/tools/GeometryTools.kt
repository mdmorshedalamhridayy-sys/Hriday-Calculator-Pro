package com.example.tools

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.CropSquare
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

fun geometryTools(): List<CalculatorTool> = listOf(
    CalculatorTool(
        "geom_triangle", ToolCategory.GEOMETRY, "Triangle (SSS)", "ত্রিভুজ ক্যালকুলেটর",
        "Area, perimeter, angles & inradius from 3 sides", "তিন বাহু থেকে ক্ষেত্রফল, পরিসীমা ও কোণ",
        Icons.Outlined.Category,
        listOf(numField("a", "Side a", "বাহু a", "5"), numField("b", "Side b", "বাহু b", "6"), numField("c", "Side c", "বাহু c", "7"))
    ) { m ->
        val a = m.num("a"); val b = m.num("b"); val c = m.num("c")
        if (a + b <= c || a + c <= b || b + c <= a) return@CalculatorTool err("Invalid triangle sides")
        val s = (a + b + c) / 2.0
        val area = sqrt(s * (s - a) * (s - b) * (s - c))
        val angA = Math.toDegrees(kotlin.math.acos(((b * b + c * c - a * a) / (2 * b * c)).coerceIn(-1.0, 1.0)))
        val angB = Math.toDegrees(kotlin.math.acos(((a * a + c * c - b * b) / (2 * a * c)).coerceIn(-1.0, 1.0)))
        val angC = 180.0 - angA - angB
        ToolResult("Area", "ক্ষেত্রফল", fmt(area, 4), listOf(ResultRow("Perimeter", "পরিসীমা", fmt(a + b + c, 3)), ResultRow("Angles (A/B/C)", "কোণসমূহ", "${fmt(angA, 1)}° / ${fmt(angB, 1)}° / ${fmt(angC, 1)}°", true), ResultRow("Inradius", "অন্তর্ব্যাসার্ধ", fmt(area / s, 3))), "Heron's formula & Law of Cosines")
    },
    CalculatorTool(
        "geom_pythagoras", ToolCategory.GEOMETRY, "Right Triangle", "সমকোণী ত্রিভুজ",
        "Hypotenuse, area & angle from base & height", "পিথাগোরাস উপপাদ্যে অতিভুজ নির্ণয়",
        Icons.Outlined.Category,
        listOf(numField("a", "Base (a)", "ভূমি", "3"), numField("b", "Height (b)", "লম্ব", "4"))
    ) { m ->
        val a = m.num("a"); val b = m.num("b")
        val c = sqrt(a * a + b * b)
        val deg = Math.toDegrees(kotlin.math.atan2(b, a))
        ToolResult("Hypotenuse (c)", "অতিভুজ (c)", fmt(c, 4), listOf(ResultRow("Area", "ক্ষেত্রফল", fmt(0.5 * a * b, 4), true), ResultRow("Angle θ", "কোণ", "${fmt(deg, 2)}°")), "c = √(a² + b²)")
    },
    CalculatorTool(
        "geom_circle", ToolCategory.GEOMETRY, "Circle Calculator", "বৃত্ত ক্যালকুলেটর",
        "Area, circumference & diameter from radius", "ব্যাসার্ধ থেকে ক্ষেত্রফল ও পরিধি",
        Icons.Outlined.Circle,
        listOf(numField("r", "Radius (r)", "ব্যাসার্ধ", "7"))
    ) { m ->
        val r = m.num("r")
        ToolResult("Area (πr²)", "ক্ষেত্রফল", fmt(PI * r * r, 4), listOf(ResultRow("Circumference (2πr)", "পরিধি", fmt(2 * PI * r, 4), true), ResultRow("Diameter (2r)", "ব্যাস", fmt(2 * r, 4))), "A = πr², C = 2πr")
    },
    CalculatorTool(
        "geom_rect", ToolCategory.GEOMETRY, "Rectangle & Square", "আয়তক্ষেত্র ও বর্গ",
        "Area, perimeter & diagonal length", "ক্ষেত্রফল, পরিসীমা ও কর্ণ",
        Icons.Outlined.CropSquare,
        listOf(numField("l", "Length", "দৈর্ঘ্য", "12"), numField("w", "Width", "প্রস্থ", "8"))
    ) { m ->
        val l = m.num("l"); val w = m.num("w")
        ToolResult("Area", "ক্ষেত্রফল", fmt(l * w, 4), listOf(ResultRow("Perimeter", "পরিসীমা", fmt(2 * (l + w), 4)), ResultRow("Diagonal", "কর্ণ", fmt(sqrt(l * l + w * w), 4), true)), "d = √(L² + W²)")
    },
    CalculatorTool(
        "geom_trapezoid", ToolCategory.GEOMETRY, "Trapezoid Area", "ট্রাপিজিয়ামের ক্ষেত্রফল",
        "Area from two parallel bases and height", "সমান্তরাল দুই বাহু ও উচ্চতা থেকে ক্ষেত্রফল",
        Icons.Outlined.Category,
        listOf(numField("a", "Base 1 (a)", "ভূমি ১", "10"), numField("b", "Base 2 (b)", "ভূমি ২", "16"), numField("h", "Height (h)", "উচ্চতা", "8"))
    ) { m ->
        val area = 0.5 * (m.num("a") + m.num("b")) * m.num("h")
        ToolResult("Area", "ক্ষেত্রফল", fmt(area, 4), listOf(ResultRow("Midline", "মধ্যরেখা", fmt((m.num("a") + m.num("b")) / 2, 3))), "A = ½(a + b)h")
    },
    CalculatorTool(
        "geom_parallelogram", ToolCategory.GEOMETRY, "Parallelogram & Rhombus", "সামান্তরিক ও রম্বস",
        "Area from base × height and diagonals", "ক্ষেত্রফল ও পরিসীমা নির্ণয়",
        Icons.Outlined.CropSquare,
        listOf(numField("b", "Base / Diag 1", "ভূমি / কর্ণ ১", "10"), numField("h", "Height / Diag 2", "উচ্চতা / কর্ণ ২", "6"), selectField("type", "Shape", "আকৃতি", listOf("Parallelogram", "Rhombus (Diagonals)")))
    ) { m ->
        val b = m.num("b"); val h = m.num("h")
        val isRhomb = m.str("type").startsWith("Rhomb")
        val area = if (isRhomb) 0.5 * b * h else b * h
        val side = if (isRhomb) sqrt((b / 2).pow(2) + (h / 2).pow(2)) else 0.0
        ToolResult("Area", "ক্ষেত্রফল", fmt(area, 4), if (isRhomb) listOf(ResultRow("Side Length", "বাহুর দৈর্ঘ্য", fmt(side, 3), true), ResultRow("Perimeter", "পরিসীমা", fmt(4 * side, 3))) else emptyList(), if (isRhomb) "A = ½(d₁d₂)" else "A = b × h")
    },
    CalculatorTool(
        "geom_polygon", ToolCategory.GEOMETRY, "Regular Polygon", "সুষম বহুভুজ",
        "Area, perimeter & interior angle of n-gon", "সুষম বহুভুজের ক্ষেত্রফল ও অন্তঃস্থ কোণ",
        Icons.Outlined.Category,
        listOf(intField("n", "Number of Sides", "বাহুর সংখ্যা", "6"), numField("s", "Side Length", "বাহুর দৈর্ঘ্য", "5"))
    ) { m ->
        val n = m.intVal("n", 6).coerceAtLeast(3); val s = m.num("s")
        val area = (n * s * s) / (4 * tan(PI / n))
        val intAngle = (n - 2) * 180.0 / n
        ToolResult("Area", "ক্ষেত্রফল", fmt(area, 4), listOf(ResultRow("Perimeter", "পরিসীমা", fmt(n * s, 3)), ResultRow("Interior Angle", "অন্তঃস্থ কোণ", "${fmt(intAngle, 2)}°", true)), "A = ns² / (4 tan(π/n))")
    },
    CalculatorTool(
        "geom_cuboid", ToolCategory.GEOMETRY, "Cube & Cuboid", "ঘনক ও আয়তঘন",
        "Volume, surface area & space diagonal", "আয়তন, সমগ্রতলের ক্ষেত্রফল ও কর্ণ",
        Icons.Outlined.CropSquare,
        listOf(numField("l", "Length", "দৈর্ঘ্য", "5"), numField("w", "Width", "প্রস্থ", "4"), numField("h", "Height", "উচ্চতা", "3"))
    ) { m ->
        val l = m.num("l"); val w = m.num("w"); val h = m.num("h")
        ToolResult("Volume", "আয়তন", fmt(l * w * h, 4), listOf(ResultRow("Surface Area", "তলের ক্ষেত্রফল", fmt(2 * (l * w + w * h + h * l), 4), true), ResultRow("Space Diagonal", "কর্ণ", fmt(sqrt(l * l + w * w + h * h), 4))), "V = lwh • SA = 2(lw+wh+hl)")
    },
    CalculatorTool(
        "geom_cylinder", ToolCategory.GEOMETRY, "Cylinder Volume & SA", "বেলন / সিলিন্ডার",
        "Volume, curved & total surface area", "সিলিন্ডারের আয়তন ও বক্রতলের ক্ষেত্রফল",
        Icons.Outlined.Circle,
        listOf(numField("r", "Radius (r)", "ব্যাসার্ধ", "4"), numField("h", "Height (h)", "উচ্চতা", "10"))
    ) { m ->
        val r = m.num("r"); val h = m.num("h")
        ToolResult("Volume", "আয়তন", fmt(PI * r * r * h, 4), listOf(ResultRow("Total Surface Area", "মোট ক্ষেত্রফল", fmt(2 * PI * r * (r + h), 4), true), ResultRow("Curved Surface", "বক্রতল", fmt(2 * PI * r * h, 4))), "V = πr²h")
    },
    CalculatorTool(
        "geom_cone", ToolCategory.GEOMETRY, "Cone Calculator", "কোণক / শঙ্কু",
        "Volume, slant height & surface area", "কোণকের আয়তন ও হেলানো উচ্চতা",
        Icons.Outlined.Category,
        listOf(numField("r", "Radius (r)", "ব্যাসার্ধ", "3"), numField("h", "Height (h)", "উচ্চতা", "4"))
    ) { m ->
        val r = m.num("r"); val h = m.num("h"); val l = sqrt(r * r + h * h)
        ToolResult("Volume", "আয়তন", fmt(PI * r * r * h / 3.0, 4), listOf(ResultRow("Slant Height (l)", "হেলানো উচ্চতা", fmt(l, 4), true), ResultRow("Total Surface", "মোট তল", fmt(PI * r * (r + l), 4))), "V = ⅓πr²h")
    },
    CalculatorTool(
        "geom_sphere", ToolCategory.GEOMETRY, "Sphere & Hemisphere", "গোলক ও অর্ধগোলক",
        "Volume & surface area from radius", "গোলকের আয়তন ও পৃষ্ঠতলের ক্ষেত্রফল",
        Icons.Outlined.Circle,
        listOf(numField("r", "Radius (r)", "ব্যাসার্ধ", "6"))
    ) { m ->
        val r = m.num("r")
        val vol = (4.0 / 3.0) * PI * r.pow(3)
        ToolResult("Sphere Volume", "গোলকের আয়তন", fmt(vol, 4), listOf(ResultRow("Surface Area", "পৃষ্ঠতল", fmt(4 * PI * r * r, 4), true), ResultRow("Hemisphere Vol", "অর্ধগোলকের আয়তন", fmt(vol / 2, 4))), "V = (4/3)πr³")
    },
    CalculatorTool(
        "geom_distance_2d", ToolCategory.GEOMETRY, "2D Distance & Midpoint", "দুই বিন্দুর দূরত্ব",
        "Euclidean distance and midpoint between points", "কার্তেসীয় তলে দূরত্ব ও মধ্যবিন্দু",
        Icons.Outlined.Category,
        listOf(numField("x1", "x₁", "x₁", "1"), numField("y1", "y₁", "y₁", "2"), numField("x2", "x₂", "x₂", "7"), numField("y2", "y₂", "y₂", "10"))
    ) { m ->
        val x1 = m.num("x1"); val y1 = m.num("y1"); val x2 = m.num("x2"); val y2 = m.num("y2")
        val d = sqrt((x2 - x1).pow(2) + (y2 - y1).pow(2))
        ToolResult("Distance", "দূরত্ব", fmt(d, 4), listOf(ResultRow("Midpoint", "মধ্যবিন্দু", "(${fmt((x1 + x2) / 2, 2)}, ${fmt((y1 + y2) / 2, 2)})", true)), "√((x₂-x₁)² + (y₂-y₁)²)")
    },
    CalculatorTool(
        "geom_line_slope", ToolCategory.GEOMETRY, "Slope & Line Equation", "সরলরেখার ঢাল ও সমীকরণ",
        "Slope m, y-intercept b & equation y = mx + b", "ঢাল ও সরলরেখার সমীকরণ নির্ণয়",
        Icons.Outlined.Category,
        listOf(numField("x1", "x₁", "x₁", "0"), numField("y1", "y₁", "y₁", "3"), numField("x2", "x₂", "x₂", "4"), numField("y2", "y₂", "y₂", "11"))
    ) { m ->
        val dx = m.num("x2") - m.num("x1"); val dy = m.num("y2") - m.num("y1")
        if (dx == 0.0) return@CalculatorTool err("Vertical line (undefined slope)")
        val slope = dy / dx
        val b = m.num("y1") - slope * m.num("x1")
        ToolResult("Slope (m)", "ঢাল (m)", fmt(slope, 4), listOf(ResultRow("Equation", "সমীকরণ", "y = ${fmt(slope, 2)}x + ${fmt(b, 2)}", true)), "m = (y₂ - y₁) / (x₂ - x₁)")
    },
    CalculatorTool(
        "geom_sector_arc", ToolCategory.GEOMETRY, "Arc Length & Sector", "বৃত্তচাপ ও কলা ক্ষেত্রফল",
        "Arc length, chord & sector area by central angle", "বৃত্তচাপ, জ্যা ও বৃত্তকলার ক্ষেত্রফল",
        Icons.Outlined.Circle,
        listOf(numField("r", "Radius (r)", "ব্যাসার্ধ", "10"), numField("deg", "Central Angle (°)", "কেন্দ্রস্থ কোণ", "60"))
    ) { m ->
        val r = m.num("r"); val rad = Math.toRadians(m.num("deg"))
        ToolResult("Sector Area", "বৃত্তকলার ক্ষেত্রফল", fmt(0.5 * r * r * rad, 4), listOf(ResultRow("Arc Length", "বৃত্তচাপের দৈর্ঘ্য", fmt(r * rad, 4), true), ResultRow("Chord Length", "জ্যায়ের দৈর্ঘ্য", fmt(2 * r * sin(rad / 2), 4))), "Arc = rθ • Area = ½r²θ")
    }
)
