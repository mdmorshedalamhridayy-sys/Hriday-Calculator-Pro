package com.example.tools

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.ReceiptLong
import kotlin.math.sqrt

fun businessTools(): List<CalculatorTool> = listOf(
    CalculatorTool(
        "profit_loss", ToolCategory.BUSINESS, "Profit & Loss", "লাভ ও ক্ষতি ক্যালকুলেটর",
        "Net profit/loss, margin & markup %", "লাভ/ক্ষতি, মার্জিন ও মার্কআপ শতাংশ",
        Icons.Outlined.BusinessCenter,
        listOf(
            numField("cost", "Cost Price", "ক্রয়মূল্য", "1200", "৳"),
            numField("sell", "Selling Price", "বিক্রয়মূল্য", "1560", "৳"),
            intField("qty", "Quantity", "পরিমাণ", "10")
        )
    ) { m ->
        val cost = m.num("cost"); val sell = m.num("sell"); val qty = m.intVal("qty", 1).coerceAtLeast(1)
        val unitDiff = sell - cost
        val totalDiff = unitDiff * qty
        val markup = if (cost != 0.0) unitDiff * 100 / cost else 0.0
        val margin = if (sell != 0.0) unitDiff * 100 / sell else 0.0
        ToolResult(
            if (totalDiff >= 0) "Total Profit" else "Total Loss",
            if (totalDiff >= 0) "মোট লাভ" else "মোট ক্ষতি",
            bdt(totalDiff),
            listOf(
                ResultRow("Markup %", "মার্কআপ %", "${fmt(markup, 2)}%", true),
                ResultRow("Margin %", "মার্জিন %", "${fmt(margin, 2)}%"),
                ResultRow("Total Revenue", "মোট বিক্রয়", bdt(sell * qty))
            ),
            "Profit = (Selling - Cost) × Qty"
        )
    },
    CalculatorTool(
        "margin_markup", ToolCategory.BUSINESS, "Margin ↔ Markup", "মার্জিন ও মার্কআপ",
        "Find selling price from cost & target margin", "কাঙ্ক্ষিত মার্জিন অনুযায়ী বিক্রয়মূল্য",
        Icons.Outlined.BusinessCenter,
        listOf(
            numField("cost", "Unit Cost", "ক্রয়মূল্য", "800", "৳"),
            numField("margin", "Target Margin %", "লক্ষ্য মার্জিন %", "25", "%")
        )
    ) { m ->
        val cost = m.num("cost"); val mg = m.num("margin") / 100.0
        if (mg >= 1.0) return@CalculatorTool err("Margin must be < 100%")
        val sell = cost / (1 - mg)
        val markup = (sell - cost) / cost.coerceAtLeast(1e-9) * 100.0
        ToolResult("Selling Price", "বিক্রয়মূল্য", bdt(sell), listOf(ResultRow("Gross Profit", "মোট লাভ", bdt(sell - cost), true), ResultRow("Equivalent Markup", "সমতুল্য মার্কআপ", "${fmt(markup, 2)}%")), "Price = Cost / (1 - Margin)")
    },
    CalculatorTool(
        "discount_calc", ToolCategory.BUSINESS, "Discount Calculator", "ডিসকাউন্ট ক্যালকুলেটর",
        "Final payable price & money saved", "ছাড়ের পর মূল্য ও সাশ্রয়",
        Icons.Outlined.LocalOffer,
        listOf(
            numField("price", "Original Price", "আসল মূল্য", "2500", "৳"),
            numField("disc", "Discount", "ছাড়", "20", "%"),
            numField("tax", "VAT / Tax (Optional)", "ভ্যাট / ট্যাক্স", "0", "%")
        )
    ) { m ->
        val p = m.num("price"); val d = m.num("disc") / 100.0; val t = m.num("tax") / 100.0
        val saved = p * d
        val afterDisc = p - saved
        val taxAmt = afterDisc * t
        ToolResult("Final Price", "চূড়ান্ত মূল্য", bdt(afterDisc + taxAmt), listOf(ResultRow("You Save", "সাশ্রয়", bdt(saved), true), ResultRow("VAT / Tax", "ভ্যাট", bdt(taxAmt))), "Final = Price × (1 - d) × (1 + tax)")
    },
    CalculatorTool(
        "stacked_discount", ToolCategory.BUSINESS, "Stacked Discounts", "একাধিক ডিসকাউন্ট",
        "Combine two successive discounts", "পরপর দুটি ডিসকাউন্টের কার্যকর ছাড়",
        Icons.Outlined.LocalOffer,
        listOf(
            numField("price", "Price", "মূল্য", "4000", "৳"),
            numField("d1", "First Discount", "১ম ছাড়", "15", "%"),
            numField("d2", "Second Discount", "২য় ছাড়", "10", "%")
        )
    ) { m ->
        val p = m.num("price"); val d1 = m.num("d1") / 100.0; val d2 = m.num("d2") / 100.0
        val finalP = p * (1 - d1) * (1 - d2)
        val eff = (1 - (1 - d1) * (1 - d2)) * 100.0
        ToolResult("Final Price", "চূড়ান্ত মূল্য", bdt(finalP), listOf(ResultRow("Effective Discount", "কার্যকর ছাড়", "${fmt(eff, 2)}%", true), ResultRow("Total Saved", "মোট সাশ্রয়", bdt(p - finalP))), "Effective = 1 - (1-d₁)(1-d₂)")
    },
    CalculatorTool(
        "vat_calc", ToolCategory.BUSINESS, "VAT Calculator (BD 15%)", "ভ্যাট ক্যালকুলেটর (১৫%)",
        "Add or extract VAT including BD standard rates", "ভ্যাট যোগ বা মূল মূল্য থেকে ভ্যাট বের করুন",
        Icons.Outlined.ReceiptLong,
        listOf(
            numField("amt", "Amount", "টাকার পরিমাণ", "10000", "৳"),
            numField("rate", "VAT Rate", "ভ্যাট হার", "15", "%"),
            selectField("mode", "Mode", "ধরন", listOf("Add VAT", "Remove VAT (Inclusive)"))
        )
    ) { m ->
        val amt = m.num("amt"); val r = m.num("rate") / 100.0
        val isAdd = m.str("mode").startsWith("Add")
        val (base, vat, total) = if (isAdd) Triple(amt, amt * r, amt * (1 + r)) else {
            val b = amt / (1 + r)
            Triple(b, amt - b, amt)
        }
        ToolResult(if (isAdd) "Total with VAT" else "Base without VAT", "মূল ফলাফল", bdt(if (isAdd) total else base), listOf(ResultRow("VAT Amount", "ভ্যাটের পরিমাণ", bdt(vat), true), ResultRow("Net Amount", "ভ্যাট ছাড়া মূল্য", bdt(base)), ResultRow("Gross Amount", "ভ্যাটসহ মূল্য", bdt(total))), if (isAdd) "VAT = Amt × Rate" else "Base = Amt / (1 + Rate)")
    },
    CalculatorTool(
        "gst_calc", ToolCategory.BUSINESS, "GST Calculator", "জিএসটি ক্যালকুলেটর",
        "Split GST equally into CGST and SGST", "GST, CGST ও SGST বিভাজন",
        Icons.Outlined.ReceiptLong,
        listOf(
            numField("amt", "Amount", "মূল্য", "5000"),
            selectField("rate", "GST Slab", "হার", listOf("5%", "12%", "18%", "28%"), "18%"),
            selectField("mode", "Mode", "ধরন", listOf("Exclusive (Add)", "Inclusive (Remove)"))
        )
    ) { m ->
        val amt = m.num("amt"); val r = m.str("rate").removeSuffix("%").toDoubleOrNull()?.div(100.0) ?: 0.18
        val excl = m.str("mode").startsWith("Excl")
        val base = if (excl) amt else amt / (1 + r)
        val gst = base * r
        ToolResult("Total Amount", "মোট মূল্য", fmt(base + gst, 2), listOf(ResultRow("CGST", "CGST", fmt(gst / 2, 2)), ResultRow("SGST", "SGST", fmt(gst / 2, 2)), ResultRow("Total GST", "মোট GST", fmt(gst, 2), true)), "CGST = SGST = GST / 2")
    },
    CalculatorTool(
        "sales_tax", ToolCategory.BUSINESS, "Sales Tax", "বিক্রয় কর",
        "Calculate final invoice with sales tax", "বিক্রয় করসহ মোট বিল",
        Icons.Outlined.ReceiptLong,
        listOf(numField("amt", "Subtotal", "সাবটোটাল", "3200"), numField("tax", "Tax Rate", "কর হার", "7.5", "%"))
    ) { m ->
        val a = m.num("amt"); val t = a * m.num("tax") / 100.0
        ToolResult("Invoice Total", "মোট বিল", fmt(a + t, 2), listOf(ResultRow("Tax", "কর", fmt(t, 2), true)), "Total = Subtotal × (1 + tax%)")
    },
    CalculatorTool(
        "commission_calc", ToolCategory.BUSINESS, "Sales Commission", "বিক্রয় কমিশন",
        "Earnings from tiered percentage commission", "বিক্রয়ের ওপর কমিশন ও মোট আয়",
        Icons.Outlined.BusinessCenter,
        listOf(
            numField("sales", "Total Sales", "মোট বিক্রয়", "250000", "৳"),
            numField("rate", "Commission Rate", "কমিশনের হার", "5", "%"),
            numField("base", "Base Salary", "মূল বেতন", "15000", "৳")
        )
    ) { m ->
        val comm = m.num("sales") * m.num("rate") / 100.0
        val total = m.num("base") + comm
        ToolResult("Total Payout", "মোট প্রাপ্য", bdt(total), listOf(ResultRow("Commission Earned", "কমিশন", bdt(comm), true)), "Payout = Base + Sales × Rate%")
    },
    CalculatorTool(
        "salary_breakdown", ToolCategory.BUSINESS, "Salary Breakdown (BD)", "বেতন বিভাজন (বাংলাদেশ)",
        "Split Gross into Basic, HRA, Medical & Conv", "মূল বেতন, বাড়ি ভাড়া, চিকিৎসা ও যাতায়াত",
        Icons.Outlined.BusinessCenter,
        listOf(
            numField("gross", "Monthly Gross Salary", "মাসিক মোট বেতন", "45000", "৳"),
            numField("pf", "PF Deduction %", "প্রভিডেন্ট ফান্ড %", "5", "%")
        ),
        isBdSpecial = true
    ) { m ->
        val gross = m.num("gross")
        val basic = gross * 0.55
        val hra = gross * 0.275
        val med = gross * 0.10
        val conv = gross * 0.075
        val pf = basic * m.num("pf") / 100.0
        ToolResult("Net Take-Home", "নিট প্রাপ্য বেতন", bdt(gross - pf), listOf(ResultRow("Basic (55%)", "মূল বেতন", bdt(basic)), ResultRow("House Rent (27.5%)", "বাড়ি ভাড়া", bdt(hra)), ResultRow("Medical (10%)", "চিকিৎসা", bdt(med)), ResultRow("Conveyance (7.5%)", "যাতায়াত", bdt(conv)), ResultRow("PF Deduction", "পিএফ কর্তন", bdt(pf), true)), "BD corporate standard 55/27.5/10/7.5 split")
    },
    CalculatorTool(
        "overtime_calc", ToolCategory.BUSINESS, "Overtime Pay", "ওভারটাইম হিসাব",
        "Hourly rate and overtime multiplier payout", "ওভারটাইম ঘণ্টা অনুযায়ী প্রাপ্য টাকা",
        Icons.Outlined.BusinessCenter,
        listOf(
            numField("rate", "Regular Hourly Rate", "ঘণ্টা প্রতি মজুরি", "180", "৳"),
            numField("hours", "Overtime Hours", "ওভারটাইম ঘণ্টা", "16"),
            numField("mult", "Multiplier (1.5× / 2×)", "গুণিতক", "2")
        )
    ) { m ->
        val ot = m.num("rate") * m.num("hours") * m.num("mult")
        ToolResult("Overtime Earnings", "ওভারটাইম আয়", bdt(ot), listOf(ResultRow("OT Hourly Rate", "ওটি ঘণ্টা হার", bdt(m.num("rate") * m.num("mult")))), "OT = Rate × Hours × Multiplier")
    },
    CalculatorTool(
        "hourly_salary", ToolCategory.BUSINESS, "Hourly ↔ Annual Wage", "ঘণ্টা বনাম বার্ষিক আয়",
        "Convert hourly pay to weekly, monthly, yearly", "ঘণ্টা, সাপ্তাহিক, মাসিক ও বার্ষিক আয়",
        Icons.Outlined.BusinessCenter,
        listOf(
            numField("hourly", "Hourly Rate", "ঘণ্টা প্রতি", "250", "৳"),
            numField("hrsWeek", "Hours / Week", "সপ্তাহে ঘণ্টা", "40")
        )
    ) { m ->
        val wk = m.num("hourly") * m.num("hrsWeek")
        val yr = wk * 52
        ToolResult("Annual Salary", "বার্ষিক আয়", bdt(yr, 0), listOf(ResultRow("Monthly Avg", "মাসিক গড়", bdt(yr / 12, 0), true), ResultRow("Weekly", "সাপ্তাহিক", bdt(wk, 0))), "Annual = Hourly × Hrs/Wk × 52")
    },
    CalculatorTool(
        "bd_income_tax", ToolCategory.BUSINESS, "BD Income Tax Est.", "আয়কর হিসাব (বাংলাদেশ)",
        "Simplified NBR personal slab estimator", "বাংলাদেশ ব্যক্তিগত আয়কর আনুমানিক হিসাব",
        Icons.Outlined.ReceiptLong,
        listOf(
            numField("annual", "Annual Taxable Income", "বার্ষিক করযোগ্য আয়", "850000", "৳"),
            selectField("cat", "Taxpayer Category", "শ্রেণি", listOf("General (3.5L Free)", "Female / Senior (4L Free)"))
        ),
        isBdSpecial = true
    ) { m ->
        val inc = m.num("annual")
        val free = if (m.str("cat").startsWith("Female")) 400000.0 else 350000.0
        var rem = (inc - free).coerceAtLeast(0.0)
        var tax = 0.0
        val slabs = listOf(100000.0 to 0.05, 400000.0 to 0.10, 500000.0 to 0.15, 500000.0 to 0.20, Double.MAX_VALUE to 0.25)
        for ((limit, rate) in slabs) {
            if (rem <= 0) break
            val chunk = rem.coerceAtMost(limit)
            tax += chunk * rate
            rem -= chunk
        }
        ToolResult("Estimated Annual Tax", "বার্ষিক আনুমানিক কর", bdt(tax, 0), listOf(ResultRow("Monthly Equivalent", "মাসিক সমতুল্য", bdt(tax / 12, 0), true), ResultRow("Tax-Free Threshold", "করমুক্ত সীমা", bdt(free, 0)), ResultRow("Effective Rate", "কার্যকর কর হার", "${fmt(tax * 100 / inc.coerceAtLeast(1.0), 2)}%")), "Progressive slab estimator (confirm current Finance Act)")
    },
    CalculatorTool(
        "tip_split", ToolCategory.BUSINESS, "Tip & Bill Split", "টিপস ও বিল ভাগ",
        "Divide restaurant bill evenly with tip", "টিপসসহ গ্রুপের বিল সমান ভাগ",
        Icons.Outlined.ReceiptLong,
        listOf(
            numField("bill", "Bill Amount", "বিলের পরিমাণ", "3600", "৳"),
            numField("tip", "Tip %", "টিপস %", "10", "%"),
            intField("people", "People", "জনসংখ্যা", "4")
        )
    ) { m ->
        val bill = m.num("bill"); val tip = bill * m.num("tip") / 100.0
        val ppl = m.intVal("people", 1).coerceAtLeast(1)
        ToolResult("Per Person", "জনপ্রতি", bdt((bill + tip) / ppl), listOf(ResultRow("Total Tip", "মোট টিপস", bdt(tip)), ResultRow("Grand Total", "সর্বমোট বিল", bdt(bill + tip), true)), "(Bill + Tip) / People")
    },
    CalculatorTool(
        "unit_price_cmp", ToolCategory.BUSINESS, "Unit Price Compare", "একক মূল্য তুলনা",
        "Find which pack size gives better value", "কোন প্যাকেটে বেশি সাশ্রয় তুলনা করুন",
        Icons.Outlined.LocalOffer,
        listOf(
            numField("p1", "Pack A Price", "প্যাক A দাম", "180", "৳"),
            numField("q1", "Pack A Qty/Wt", "প্যাক A পরিমাণ", "500"),
            numField("p2", "Pack B Price", "প্যাক B দাম", "320", "৳"),
            numField("q2", "Pack B Qty/Wt", "প্যাক B পরিমাণ", "1000")
        )
    ) { m ->
        val u1 = m.num("p1") / m.num("q1", 1.0).coerceAtLeast(1e-9)
        val u2 = m.num("p2") / m.num("q2", 1.0).coerceAtLeast(1e-9)
        val better = if (u1 < u2) "Pack A is cheaper" else if (u2 < u1) "Pack B is cheaper" else "Equal value"
        val savePct = kotlin.math.abs(u1 - u2) * 100 / maxOf(u1, u2).coerceAtLeast(1e-9)
        ToolResult("Best Deal", "সেরা সাশ্রয়", better, listOf(ResultRow("Pack A / Unit", "প্যাক A একক দাম", fmt(u1, 4)), ResultRow("Pack B / Unit", "প্যাক B একক দাম", fmt(u2, 4)), ResultRow("Savings", "সাশ্রয়", "${fmt(savePct, 1)}%", true)), "Compare Price / Quantity")
    },
    CalculatorTool(
        "eoq_calc", ToolCategory.BUSINESS, "Inventory EOQ", "মজুদ ইওকিউ (EOQ)",
        "Economic order quantity for lowest stock cost", "সর্বোত্তম ক্রয় পরিমাণ নির্ণয়",
        Icons.Outlined.BusinessCenter,
        listOf(
            numField("demand", "Annual Demand", "বার্ষিক চাহিদা", "10000"),
            numField("orderCost", "Cost per Order", "প্রতি অর্ডার খরচ", "500", "৳"),
            numField("holdCost", "Holding Cost / Unit", "সংরক্ষণ খরচ / একক", "20", "৳")
        )
    ) { m ->
        val d = m.num("demand"); val s = m.num("orderCost"); val h = m.num("holdCost")
        if (h <= 0) return@CalculatorTool err("Holding cost must be > 0")
        val eoq = sqrt(2 * d * s / h)
        ToolResult("Optimal Order (EOQ)", "সেরা অর্ডার পরিমাণ", "${fmt(eoq, 0)} units", listOf(ResultRow("Orders / Year", "বছরে অর্ডার", fmt(d / eoq.coerceAtLeast(1.0), 1))), "√(2DS / H)")
    },
    CalculatorTool(
        "depreciation_sl", ToolCategory.BUSINESS, "Asset Depreciation", "সম্পদের অবচয়",
        "Straight-line yearly asset depreciation", "সরলরৈখিক বার্ষিক অবচয় হিসাব",
        Icons.Outlined.BusinessCenter,
        listOf(
            numField("cost", "Asset Cost", "ক্রয়মূল্য", "200000", "৳"),
            numField("salvage", "Salvage Value", "ভগ্নাবশেষ মূল্য", "20000", "৳"),
            numField("life", "Useful Life (Yrs)", "আয়ুষ্কাল (বছর)", "5")
        )
    ) { m ->
        val life = m.num("life").coerceAtLeast(0.1)
        val dep = (m.num("cost") - m.num("salvage")) / life
        ToolResult("Annual Depreciation", "বার্ষিক অবচয়", bdt(dep), listOf(ResultRow("Monthly", "মাসিক অবচয়", bdt(dep / 12)), ResultRow("Rate / Yr", "বার্ষিক হার", "${fmt(dep * 100 / m.num("cost", 1.0).coerceAtLeast(1.0), 2)}%")), "(Cost - Salvage) / Life")
    }
)
