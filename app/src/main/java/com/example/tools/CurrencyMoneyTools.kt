package com.example.tools

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.ShoppingCart
import kotlin.math.pow

// Reference offline exchange rates per 1 USD (users can also override custom rate)
private val USD_RATES = mapOf(
    "BDT (৳)" to 120.0,
    "USD ($)" to 1.0,
    "EUR (€)" to 0.92,
    "GBP (£)" to 0.79,
    "INR (₹)" to 84.5,
    "SAR (﷼)" to 3.75,
    "AED (د.إ)" to 3.67,
    "MYR (RM)" to 4.45,
    "SGD (S$)" to 1.34,
    "JPY (¥)" to 154.0,
    "CAD (C$)" to 1.40,
    "AUD (A$)" to 1.54,
    "KWD (د.ك)" to 0.31,
    "QAR (﷼)" to 3.64,
    "OMR (﷼)" to 0.385
)

fun currencyMoneyTools(): List<CalculatorTool> = listOf(
    CalculatorTool(
        "currency_converter", ToolCategory.BD_MONEY, "Currency Converter", "মুদ্রা রূপান্তরকারী",
        "Offline converter across 15 currencies incl. BDT", "টাকাসহ ১৫টি মুদ্রার অফলাইন রূপান্তর",
        Icons.Outlined.CurrencyExchange,
        listOf(
            numField("amt", "Amount", "পরিমাণ", "100"),
            selectField("from", "From", "হতে", USD_RATES.keys.toList(), "USD ($)"),
            selectField("to", "To", "তে", USD_RATES.keys.toList(), "BDT (৳)"),
            numField("override", "Custom Rate (0 = Default)", "কাস্টম রেট (০ = ডিফল্ট)", "0")
        ),
        keywords = listOf("usd", "bdt", "taka", "dollar", "riyal", "dirham")
    ) { m ->
        val amt = m.num("amt"); val f = m.str("from", "USD ($)"); val t = m.str("to", "BDT (৳)")
        val ov = m.num("override")
        val rate = if (ov > 0) ov else (USD_RATES[t] ?: 1.0) / (USD_RATES[f] ?: 1.0)
        val out = amt * rate
        ToolResult(
            "Converted Amount", "রূপান্তরিত পরিমাণ", "${fmt(out, 2)} ${t.substringBefore(" ")}",
            listOf(
                ResultRow("Exchange Rate", "বিনিময় হার", "1 ${f.substringBefore(" ")} = ${fmt(rate, 4)} ${t.substringBefore(" ")}", true),
                ResultRow("Reverse Rate", "বিপরীত হার", "1 ${t.substringBefore(" ")} = ${fmt(1 / rate.coerceAtLeast(1e-9), 4)} ${f.substringBefore(" ")}")
            ),
            "Offline reference rate (editable via Custom Rate)"
        )
    },
    CalculatorTool(
        "bdt_note_counter", ToolCategory.BD_MONEY, "BDT Note Counter", "টাকার নোট গণনা",
        "Count ৳1000 to ৳1 notes & coins instantly", "১০০০ থেকে ১ টাকার নোট ও কয়েন হিসাব",
        Icons.Outlined.Payments,
        listOf(
            intField("n1000", "৳1000 Notes", "১০০০ টাকার নোট", "5"),
            intField("n500", "৳500 Notes", "৫০০ টাকার নোট", "8"),
            intField("n200", "৳200 Notes", "২০০ টাকার নোট", "4"),
            intField("n100", "৳100 Notes", "১০০ টাকার নোট", "10"),
            intField("n50", "৳50 Notes", "৫০ টাকার নোট", "6"),
            intField("n20", "৳20 Notes", "২০ টাকার নোট", "5"),
            intField("n10", "৳10 Notes", "১০ টাকার নোট", "10"),
            intField("n5", "৳5 Notes/Coins", "৫ টাকার নোট", "4"),
            intField("n2", "৳2 Notes/Coins", "২ টাকার নোট", "5"),
            intField("n1", "৳1 Coins", "১ টাকার কয়েন", "3")
        ),
        keywords = listOf("cash", "taka", "tally", "drawer", "note")
    ) { m ->
        val denoms = listOf(1000, 500, 200, 100, 50, 20, 10, 5, 2, 1)
        var total = 0.0
        var count = 0
        val rows = denoms.mapNotNull { d ->
            val c = m.intVal("n$d").coerceAtLeast(0)
            if (c == 0) null else {
                total += c * d
                count += c
                ResultRow("৳$d × $c", "৳$d × $c", bdt((c * d).toDouble(), 0))
            }
        }
        ToolResult("Total Cash (BDT)", "মোট টাকা", bdt(total, 0), rows + ResultRow("Total Pieces", "মোট নোট/কয়েন", "$count pcs", true), "Sum of (Denomination × Count)")
    },
    CalculatorTool(
        "mfs_cashout_calc", ToolCategory.BD_MONEY, "bKash/Nagad Cashout", "মোবাইল ব্যাংকিং চার্জ",
        "Calculate bKash, Nagad, Rocket fees & send total", "বিকাশ, নগদ, রকেট ক্যাশআউট চার্জ ও মোট",
        Icons.Outlined.PhoneAndroid,
        listOf(
            numField("amt", "Cashout Amount", "ক্যাশআউট পরিমাণ", "10000", "৳"),
            selectField("service", "Service / Rate", "সার্ভিস ও হার", listOf("bKash App (1.85%)", "bKash Priyo (1.49%)", "Nagad App (1.25%)", "Nagad USSD (1.50%)", "Rocket (1.67%)", "Upay (1.40%)")),
            selectField("mode", "Fee Option", "খরচের ধরন", listOf("Add Fee (Receiver Gets Full)", "Deduct Fee from Amount"))
        ),
        keywords = listOf("bkash", "nagad", "rocket", "recharge", "mobile")
    ) { m ->
        val amt = m.num("amt")
        val rate = when {
            m.str("service").contains("1.85") -> 0.0185
            m.str("service").contains("1.49") -> 0.0149
            m.str("service").contains("1.25") -> 0.0125
            m.str("service").contains("1.50") -> 0.0150
            m.str("service").contains("1.67") -> 0.0167
            else -> 0.0140
        }
        val addFee = m.str("mode").startsWith("Add")
        val fee = amt * rate
        val total = if (addFee) amt + fee else amt
        val received = if (addFee) amt else amt - fee
        ToolResult(
            if (addFee) "Total Required" else "Net Cash Received",
            if (addFee) "মোট প্রয়োজন" else "হাতে পাবেন",
            bdt(if (addFee) total else received),
            listOf(
                ResultRow("Cashout Fee (${fmt(rate * 100, 2)}%)", "ক্যাশআউট চার্জ", bdt(fee), true),
                ResultRow("Recipient Gets", "প্রাপক পাবে", bdt(received))
            ),
            "Fee = Amount × Service Rate"
        )
    },
    CalculatorTool(
        "mobile_recharge_calc", ToolCategory.BD_MONEY, "Mobile Recharge Calc", "মোবাইল রিচার্জ হিসাব",
        "Talktime / balance estimator with SD, VAT & SC", "ট্যাক্স বাদে মূল ব্যালেন্স ও টকটাইম",
        Icons.Outlined.PhoneAndroid,
        listOf(
            numField("recharge", "Recharge Amount", "রিচার্জ পরিমাণ", "100", "৳"),
            numField("ratePerMin", "Call Rate (৳/min)", "কল রেট (৳/মিনিট)", "0.60"),
            numField("taxPct", "Total Govt Tax (SD+VAT)", "মোট ভ্যাট ও এসডি %", "39", "%")
        )
    ) { m ->
        val amt = m.num("recharge"); val rate = m.num("ratePerMin", 0.6).coerceAtLeast(0.01)
        val tax = m.num("taxPct") / 100.0
        val effectiveRate = rate * (1 + tax)
        val mins = amt / effectiveRate
        ToolResult("Estimated Talktime", "আনুমানিক কথা বলার সময়", "${fmt(mins, 1)} mins", listOf(ResultRow("Effective Rate / Min", "করসহ মিনিট রেট", bdt(effectiveRate, 3), true)), "Minutes = Recharge / (BaseRate × (1 + Tax))")
    },
    CalculatorTool(
        "bazar_shopping_calc", ToolCategory.BD_MONEY, "Market Bazar Calc", "বাজার খরচ ক্যালকুলেটর",
        "Price by kg/gram/piece + total budget check", "কেজি/গ্রাম হিসেবে বাজারের দাম ও বাজেট",
        Icons.Outlined.ShoppingCart,
        listOf(
            numField("pricePerKg", "Price per Kg / Dozen", "প্রতি কেজি দাম", "160", "৳"),
            numField("qtyGrams", "Weight (Grams)", "ওজন (গ্রাম)", "750"),
            numField("extra", "Other Items Total", "অন্যান্য খরচ", "450", "৳"),
            numField("budget", "Wallet / Budget", "বাজেট", "1000", "৳")
        )
    ) { m ->
        val itemCost = (m.num("pricePerKg") / 1000.0) * m.num("qtyGrams")
        val grandTotal = itemCost + m.num("extra")
        val left = m.num("budget") - grandTotal
        ToolResult("Item Cost", "পণ্যের দাম", bdt(itemCost), listOf(ResultRow("Grand Total", "সর্বমোট বাজার", bdt(grandTotal), true), ResultRow(if (left >= 0) "Balance Left" else "Over Budget", "অবশিষ্ট / ঘাটতি", bdt(left))), "Item = (Price/kg × grams) / 1000")
    },
    CalculatorTool(
        "bd_electricity_bill", ToolCategory.BD_MONEY, "BD Electricity Bill", "বিদ্যুৎ বিল (বাংলাদেশ)",
        "Residential tiered slab bill + demand & VAT", "আবাসিক ধাপভিত্তিক বিদ্যুৎ বিল আনুমানিক",
        Icons.Outlined.Bolt,
        listOf(
            numField("units", "Units Consumed (kWh)", "ব্যবহৃত ইউনিট", "240"),
            numField("demand", "Demand Charge", "ডিমান্ড চার্জ", "84", "৳"),
            numField("vat", "VAT %", "ভ্যাট %", "5", "%")
        ),
        keywords = listOf("desco", "dpdc", "palli bidyut", "power", "meter")
    ) { m ->
        var rem = m.num("units").coerceAtLeast(0.0)
        val slabs = listOf(
            75.0 to 5.26,
            125.0 to 7.20,
            100.0 to 7.59,
            100.0 to 8.02,
            200.0 to 12.67,
            Double.MAX_VALUE to 14.61
        )
        var energyCost = 0.0
        val breakdown = mutableListOf<ResultRow>()
        val labels = listOf("0-75", "76-200", "201-300", "301-400", "401-600", "600+")
        for (i in slabs.indices) {
            if (rem <= 0) break
            val (cap, rate) = slabs[i]
            val used = rem.coerceAtMost(cap)
            val cost = used * rate
            energyCost += cost
            breakdown.add(ResultRow("Slab ${labels[i]} (${fmt(used, 0)}u @ ৳$rate)", "ধাপ ${labels[i]}", bdt(cost)))
            rem -= used
        }
        val demand = m.num("demand")
        val sub = energyCost + demand
        val vat = sub * m.num("vat") / 100.0
        breakdown.add(ResultRow("Demand Charge", "ডিমান্ড চার্জ", bdt(demand)))
        breakdown.add(ResultRow("VAT", "ভ্যাট", bdt(vat)))
        ToolResult("Estimated Total Bill", "মোট আনুমানিক বিল", bdt(sub + vat), breakdown, "BD Residential tiered tariff reference")
    },
    CalculatorTool(
        "kisti_installment", ToolCategory.BD_MONEY, "Installment (Kisti)", "কিস্তি ক্যালকুলেটর",
        "Down payment, monthly/weekly kisti & markup", "ডাউন পেমেন্ট ও সাপ্তাহিক/মাসিক কিস্তি",
        Icons.Outlined.Payments,
        listOf(
            numField("price", "Product Price", "পণ্যের মূল্য", "45000", "৳"),
            numField("down", "Down Payment", "ডাউন পেমেন্ট", "10000", "৳"),
            numField("markup", "Service Charge %", "সার্ভিস চার্জ %", "12", "%"),
            intField("count", "No. of Installments", "কিস্তির সংখ্যা", "12")
        )
    ) { m ->
        val bal = (m.num("price") - m.num("down")).coerceAtLeast(0.0)
        val charge = bal * m.num("markup") / 100.0
        val count = m.intVal("count", 12).coerceAtLeast(1)
        val kisti = (bal + charge) / count
        ToolResult("Per Installment", "প্রতি কিস্তি", bdt(kisti), listOf(ResultRow("Balance Financed", "বাকি মূলধন", bdt(bal)), ResultRow("Service Charge", "সার্ভিস চার্জ", bdt(charge)), ResultRow("Total Paid", "সর্বমোট পরিশোধ", bdt(m.num("down") + bal + charge), true)), "Kisti = (Price - Down) × (1 + Rate) / N")
    },
    CalculatorTool(
        "utility_split", ToolCategory.BD_MONEY, "Flat / Mess Utility Split", "মেস ও ফ্ল্যাট বিল ভাগ",
        "Divide gas, water, net, guard & maid bills", "গ্যাস, পানি, ওয়াইফাই ও বুয়া বিল ভাগ",
        Icons.Outlined.Bolt,
        listOf(
            numField("elec", "Electricity", "বিদ্যুৎ", "2200", "৳"),
            numField("gas", "Gas & Water", "গ্যাস ও পানি", "1580", "৳"),
            numField("net", "Internet & Misc", "ইন্টারনেট ও অন্যান্য", "1200", "৳"),
            intField("members", "Members / Flats", "সদস্য সংখ্যা", "4")
        )
    ) { m ->
        val tot = m.num("elec") + m.num("gas") + m.num("net")
        val mem = m.intVal("members", 1).coerceAtLeast(1)
        ToolResult("Share Per Member", "জনপ্রতি বিল", bdt(tot / mem), listOf(ResultRow("Total Combined Bill", "মোট বিল", bdt(tot), true)), "Total Bills / Members")
    },
    CalculatorTool(
        "zakat_calc", ToolCategory.BD_MONEY, "Zakat Calculator (BDT)", "যাকাত ক্যালকুলেটর",
        "2.5% Zakat check against gold/silver Nisab", "স্বর্ণ/রৌপ্য নিসাব অনুযায়ী ২.৫% যাকাত",
        Icons.Outlined.Payments,
        listOf(
            numField("cash", "Cash & Bank Savings", "নগদ ও ব্যাংক জমা", "350000", "৳"),
            numField("gold", "Gold / Silver Value", "স্বর্ণ ও রৌপ্যের মূল্য", "200000", "৳"),
            numField("invest", "Business / Shares", "ব্যবসা ও বিনিয়োগ", "100000", "৳"),
            numField("debt", "Short-Term Liabilities", "ঋণ / দায়", "50000", "৳"),
            numField("nisab", "Nisab Threshold", "নিসাব পরিমাণ", "130000", "৳")
        )
    ) { m ->
        val net = (m.num("cash") + m.num("gold") + m.num("invest") - m.num("debt")).coerceAtLeast(0.0)
        val nisab = m.num("nisab")
        val zakat = if (net >= nisab) net * 0.025 else 0.0
        ToolResult("Zakat Payable (2.5%)", "প্রদেয় যাকাত", bdt(zakat), listOf(ResultRow("Net Zakatable Wealth", "যাকাতযোগ্য সম্পদ", bdt(net), true), ResultRow("Status", "অবস্থা", if (net >= nisab) "Zakat Eligible" else "Below Nisab")), "2.5% of Net Wealth if ≥ Nisab")
    },
    CalculatorTool(
        "eid_gift_budget", ToolCategory.BD_MONEY, "Gift / Salami Planner", "ঈদ সালামি বাজেট",
        "Allocate festive budget across family tiers", "পরিবার ও আত্মীয়দের জন্য বাজেট বণ্টন",
        Icons.Outlined.ShoppingCart,
        listOf(
            numField("total", "Total Budget", "মোট বাজেট", "15000", "৳"),
            intField("elders", "Elders / Parents", "বড়রা", "2"),
            intField("kids", "Kids / Cousins", "ছোটরা", "8"),
            numField("elderAmt", "Per Elder Amount", "বড়দের জনপ্রতি", "2500", "৳")
        )
    ) { m ->
        val elderTotal = m.intVal("elders") * m.num("elderAmt")
        val rem = (m.num("total") - elderTotal).coerceAtLeast(0.0)
        val kids = m.intVal("kids", 1).coerceAtLeast(1)
        ToolResult("Per Kid Salami", "ছোটদের জনপ্রতি", bdt(rem / kids, 0), listOf(ResultRow("Total for Elders", "বড়দের মোট", bdt(elderTotal, 0)), ResultRow("Remaining for Kids", "ছোটদের মোট", bdt(rem, 0), true)), "(Total - Elders) / Kids")
    },
    CalculatorTool(
        "daily_expense", ToolCategory.BD_MONEY, "Daily Expense Total", "দৈনিক খরচ হিসাব",
        "Project daily spending to monthly & yearly", "দৈনিক খরচ থেকে মাসিক ও বার্ষিক হিসাব",
        Icons.Outlined.ShoppingCart,
        listOf(
            numField("food", "Food & Meals", "খাবার", "350", "৳"),
            numField("trans", "Transport", "যাতায়াত", "120", "৳"),
            numField("misc", "Snacks & Misc", "অন্যান্য", "180", "৳")
        )
    ) { m ->
        val day = m.num("food") + m.num("trans") + m.num("misc")
        ToolResult("Daily Total", "দৈনিক খরচ", bdt(day, 0), listOf(ResultRow("Monthly (30d)", "মাসিক", bdt(day * 30, 0), true), ResultRow("Yearly (365d)", "বার্ষিক", bdt(day * 365, 0))), "Sum × 30 / 365")
    },
    CalculatorTool(
        "monthly_budget", ToolCategory.BD_MONEY, "50/30/20 Budget", "মাসিক বাজেট প্ল্যানার",
        "Needs, Wants & Savings allocation rule", "প্রয়োজন, শখ ও সঞ্চয় অনুযায়ী বাজেট",
        Icons.Outlined.Payments,
        listOf(
            numField("income", "Monthly Income", "মাসিক আয়", "50000", "৳"),
            numField("needsPct", "Needs %", "প্রয়োজন %", "50", "%"),
            numField("wantsPct", "Wants %", "শখ %", "30", "%")
        )
    ) { m ->
        val inc = m.num("income"); val np = m.num("needsPct"); val wp = m.num("wantsPct")
        val sp = (100 - np - wp).coerceAtLeast(0.0)
        ToolResult("Monthly Savings ($sp%)", "মাসিক সঞ্চয়", bdt(inc * sp / 100, 0), listOf(ResultRow("Needs ($np%)", "প্রয়োজন", bdt(inc * np / 100, 0), true), ResultRow("Wants ($wp%)", "শখ", bdt(inc * wp / 100, 0))), "Income split by percentages")
    },
    CalculatorTool(
        "remittance_bonus", ToolCategory.BD_MONEY, "Remittance Bonus (2.5%)", "রেমিট্যান্স প্রণোদনা",
        "Calculate BDT received with 2.5% BD incentive", "২.৫% প্রণোদনাসহ মোট প্রাপ্ত টাকা",
        Icons.Outlined.CurrencyExchange,
        listOf(
            numField("foreign", "Foreign Amount", "বিদেশি মুদ্রা", "1000"),
            numField("rate", "Bank Rate (BDT)", "ব্যাংক রেট", "120", "৳"),
            numField("bonus", "Govt Incentive %", "সরকারি প্রণোদনা %", "2.5", "%")
        )
    ) { m ->
        val base = m.num("foreign") * m.num("rate")
        val inc = base * m.num("bonus") / 100.0
        ToolResult("Total BDT Received", "মোট প্রাপ্ত টাকা", bdt(base + inc), listOf(ResultRow("Base Conversion", "মূল টাকা", bdt(base)), ResultRow("Incentive Bonus", "প্রণোদনা", bdt(inc), true)), "Base + Base × Incentive%")
    }
)
