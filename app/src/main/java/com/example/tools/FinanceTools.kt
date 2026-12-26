package com.example.tools

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.TrendingUp
import kotlin.math.ceil
import kotlin.math.ln
import kotlin.math.pow

private fun calcEmi(p: Double, annualRate: Double, months: Int): Double {
    if (months <= 0) return 0.0
    val r = annualRate / 12.0 / 100.0
    if (r == 0.0) return p / months
    val factor = (1 + r).pow(months)
    return p * r * factor / (factor - 1)
}

fun financeTools(): List<CalculatorTool> = listOf(
    CalculatorTool(
        "emi_calc", ToolCategory.FINANCE, "EMI Calculator", "ইএমআই (EMI) ক্যালকুলেটর",
        "Monthly loan EMI, total interest & payable", "মাসিক কিস্তি, মোট সুদ ও পরিশোধযোগ্য টাকা",
        Icons.Outlined.AccountBalance,
        listOf(
            numField("p", "Loan Principal", "ঋণের পরিমাণ", "500000", "৳"),
            numField("r", "Interest Rate (Annual)", "বার্ষিক সুদের হার", "11.5", "%"),
            intField("m", "Tenure (Months)", "মেয়াদ (মাস)", "36")
        ),
        keywords = listOf("loan", "kisti", "installment", "bank")
    ) { m ->
        val p = m.num("p"); val r = m.num("r"); val months = m.intVal("m", 12).coerceAtLeast(1)
        val emi = calcEmi(p, r, months)
        val total = emi * months
        val interest = total - p
        ToolResult(
            "Monthly EMI", "মাসিক কিস্তি (EMI)", bdt(emi),
            listOf(
                ResultRow("Total Interest", "মোট সুদ", bdt(interest), true),
                ResultRow("Total Payable", "মোট পরিশোধ", bdt(total)),
                ResultRow("Interest Ratio", "সুদের হার", "${fmt(interest * 100 / p.coerceAtLeast(1.0), 1)}%")
            ),
            "EMI = P·r·(1+r)ⁿ / ((1+r)ⁿ - 1)"
        )
    },
    CalculatorTool(
        "flat_loan", ToolCategory.FINANCE, "Flat Rate Loan", "ফ্ল্যাট রেট ঋণ",
        "Flat-rate installment and effective APR", "ফ্ল্যাট সুদে মাসিক কিস্তি হিসাব",
        Icons.Outlined.AccountBalance,
        listOf(
            numField("p", "Loan Amount", "ঋণের পরিমাণ", "100000", "৳"),
            numField("r", "Flat Rate / Year", "বার্ষিক ফ্ল্যাট হার", "10", "%"),
            numField("y", "Years", "মেয়াদ (বছর)", "2")
        )
    ) { m ->
        val p = m.num("p"); val r = m.num("r"); val y = m.num("y", 1.0).coerceAtLeast(0.1)
        val interest = p * r * y / 100.0
        val total = p + interest
        val emi = total / (y * 12.0)
        ToolResult("Monthly Payment", "মাসিক কিস্তি", bdt(emi), listOf(ResultRow("Total Interest", "মোট সুদ", bdt(interest), true), ResultRow("Total Repayable", "মোট পরিশোধ", bdt(total)), ResultRow("Approx. Effective APR", "কার্যকর সুদ হার", "${fmt(r * 1.85, 1)}%")), "Flat Interest = P × R × T / 100")
    },
    CalculatorTool(
        "simple_interest", ToolCategory.FINANCE, "Simple Interest", "সরল সুদ ক্যালকুলেটর",
        "Compute I = PRT/100 and maturity sum", "সরল সুদ ও সুদাসল নির্ণয়",
        Icons.Outlined.Savings,
        listOf(
            numField("p", "Principal", "আসল", "50000", "৳"),
            numField("r", "Annual Rate", "বার্ষিক সুদের হার", "8", "%"),
            numField("t", "Time (Years)", "সময় (বছর)", "3")
        )
    ) { m ->
        val p = m.num("p"); val r = m.num("r"); val t = m.num("t")
        val si = p * r * t / 100.0
        ToolResult("Total Amount", "সুদাসল", bdt(p + si), listOf(ResultRow("Simple Interest", "সরল সুদ", bdt(si), true)), "I = (P × R × T) / 100")
    },
    CalculatorTool(
        "compound_interest", ToolCategory.FINANCE, "Compound Interest", "চক্রবৃদ্ধি সুদ",
        "Growth with custom compounding frequency", "চক্রবৃদ্ধি মুনাফা ও চূড়ান্ত মূলধন",
        Icons.Outlined.TrendingUp,
        listOf(
            numField("p", "Principal", "আসল", "100000", "৳"),
            numField("r", "Annual Rate", "বার্ষিক হার", "9", "%"),
            numField("t", "Years", "বছর", "5"),
            selectField("n", "Compounding", "চক্রবৃদ্ধি ধরন", listOf("Yearly (1)", "Half-Yearly (2)", "Quarterly (4)", "Monthly (12)"))
        )
    ) { m ->
        val p = m.num("p"); val r = m.num("r") / 100.0; val t = m.num("t")
        val n = when {
            m.str("n").contains("12") -> 12
            m.str("n").contains("4") -> 4
            m.str("n").contains("2") -> 2
            else -> 1
        }
        val a = p * (1 + r / n).pow(n * t)
        ToolResult("Maturity Amount", "মোট প্রাপ্তি", bdt(a), listOf(ResultRow("Interest Earned", "মোট মুনাফা", bdt(a - p), true), ResultRow("Gain %", "বৃদ্ধি %", "${fmt((a - p) * 100 / p.coerceAtLeast(1.0), 2)}%")), "A = P(1 + r/n)^(nt)")
    },
    CalculatorTool(
        "fd_calc", ToolCategory.FINANCE, "Fixed Deposit (FDR)", "স্থায়ী আমানত (FDR)",
        "FDR maturity and excise/source tax estimate", "এফডিআর মেয়াদপূর্তি ও কর-পরবর্তী মুনাফা",
        Icons.Outlined.Savings,
        listOf(
            numField("p", "Deposit Amount", "জমার পরিমাণ", "200000", "৳"),
            numField("r", "Annual Rate", "বার্ষিক হার", "9.5", "%"),
            intField("m", "Tenure (Months)", "মেয়াদ (মাস)", "12"),
            numField("tax", "Source Tax on Profit", "উৎস কর", "10", "%")
        )
    ) { m ->
        val p = m.num("p"); val r = m.num("r") / 100.0; val months = m.intVal("m", 12)
        val tax = m.num("tax") / 100.0
        val gross = p * (1 + r / 4.0).pow(4.0 * months / 12.0) - p
        val taxAmt = gross * tax
        val net = gross - taxAmt
        ToolResult("Net Maturity", "নিট প্রাপ্তি", bdt(p + net), listOf(ResultRow("Gross Profit", "মোট মুনাফা", bdt(gross)), ResultRow("Tax Deduction", "উৎস কর কর্তন", bdt(taxAmt)), ResultRow("Net Profit", "নিট মুনাফা", bdt(net), true)), "Quarterly compounded FDR less source tax")
    },
    CalculatorTool(
        "rd_dps_calc", ToolCategory.FINANCE, "DPS / RD Calculator", "ডিপিএস (DPS) ক্যালকুলেটর",
        "Monthly deposit scheme maturity value", "মাসিক সঞ্চয় প্রকল্পের মেয়াদপূর্তি",
        Icons.Outlined.Savings,
        listOf(
            numField("pmt", "Monthly Deposit", "মাসিক জমা", "5000", "৳"),
            numField("r", "Annual Rate", "বার্ষিক মুনাফা হার", "8.5", "%"),
            intField("y", "Duration (Years)", "মেয়াদ (বছর)", "5")
        )
    ) { m ->
        val pmt = m.num("pmt"); val i = m.num("r") / 12.0 / 100.0; val n = m.intVal("y", 5) * 12
        val mat = if (i == 0.0) pmt * n else pmt * (((1 + i).pow(n) - 1) / i) * (1 + i)
        val invested = pmt * n
        ToolResult("Maturity Value", "মোট প্রাপ্তি", bdt(mat), listOf(ResultRow("Total Deposited", "মোট জমা", bdt(invested)), ResultRow("Total Profit", "মোট মুনাফা", bdt(mat - invested), true)), "FV = P × [((1+i)ⁿ-1)/i] × (1+i)")
    },
    CalculatorTool(
        "sip_calc", ToolCategory.FINANCE, "SIP Wealth Planner", "এসআইপি (SIP) প্ল্যানার",
        "Long-term systematic investment returns", "মাসিক বিনিয়োগের ভবিষ্যৎ মূল্য",
        Icons.Outlined.TrendingUp,
        listOf(
            numField("pmt", "Monthly SIP", "মাসিক বিনিয়োগ", "10000", "৳"),
            numField("r", "Expected Return / Yr", "প্রত্যাশিত রিটার্ন", "12", "%"),
            intField("y", "Years", "মেয়াদ (বছর)", "10")
        )
    ) { m ->
        val pmt = m.num("pmt"); val i = m.num("r") / 12.0 / 100.0; val n = m.intVal("y", 10) * 12
        val fv = if (i == 0.0) pmt * n else pmt * (((1 + i).pow(n) - 1) / i) * (1 + i)
        val inv = pmt * n
        ToolResult("Estimated Corpus", "মোট মূল্য", bdt(fv), listOf(ResultRow("Invested", "মোট বিনিয়োগ", bdt(inv)), ResultRow("Wealth Gain", "মোট লাভ", bdt(fv - inv), true)), "Compounded monthly SIP formula")
    },
    CalculatorTool(
        "roi_calc", ToolCategory.FINANCE, "ROI Calculator", "বিনিয়োগ রিটার্ন (ROI)",
        "Return on investment percentage & net gain", "বিনিয়োগ থেকে লাভের শতাংশ",
        Icons.Outlined.TrendingUp,
        listOf(
            numField("inv", "Amount Invested", "বিনিয়োগ", "150000", "৳"),
            numField("ret", "Final Return", "প্রাপ্ত টাকা", "210000", "৳")
        )
    ) { m ->
        val inv = m.num("inv"); val ret = m.num("ret")
        if (inv == 0.0) return@CalculatorTool err("Investment cannot be 0")
        val gain = ret - inv
        ToolResult("ROI", "রিটার্ন (ROI)", "${fmt(gain * 100 / inv, 2)}%", listOf(ResultRow("Net Profit/Loss", "নিট লাভ/ক্ষতি", bdt(gain), true)), "(Return - Cost) / Cost × 100")
    },
    CalculatorTool(
        "cagr_calc", ToolCategory.FINANCE, "CAGR Calculator", "বার্ষিক প্রবৃদ্ধির হার (CAGR)",
        "Compound annual growth rate over years", "চক্রবৃদ্ধি বার্ষিক প্রবৃদ্ধি",
        Icons.Outlined.TrendingUp,
        listOf(
            numField("start", "Starting Value", "শুরুর মান", "100000"),
            numField("end", "Ending Value", "শেষের মান", "185000"),
            numField("y", "Years", "বছর", "5")
        )
    ) { m ->
        val s = m.num("start"); val e = m.num("end"); val y = m.num("y")
        if (s <= 0 || e <= 0 || y <= 0) return@CalculatorTool err("All values must be > 0")
        val cagr = ((e / s).pow(1.0 / y) - 1) * 100.0
        ToolResult("CAGR", "বার্ষিক প্রবৃদ্ধি", "${fmt(cagr, 2)}%", listOf(ResultRow("Total Growth", "মোট বৃদ্ধি", "${fmt((e - s) * 100 / s, 2)}%")), "(End / Start)^(1/n) - 1")
    },
    CalculatorTool(
        "rule_72", ToolCategory.FINANCE, "Rule of 72", "টাকা দ্বিগুণ হওয়ার সময়",
        "Years needed to double your investment", "বিনিয়োগ দ্বিগুণ হতে কত বছর লাগবে",
        Icons.Outlined.TrendingUp,
        listOf(numField("r", "Annual Interest Rate", "বার্ষিক সুদের হার", "9", "%"))
    ) { m ->
        val r = m.num("r")
        if (r <= 0) return@CalculatorTool err("Rate must be > 0")
        val approx = 72.0 / r
        val exact = ln(2.0) / ln(1 + r / 100.0)
        ToolResult("Years to Double", "দ্বিগুণ হতে সময়", "${fmt(exact, 2)} yrs", listOf(ResultRow("Rule of 72 Approx", "৭২ সূত্র অনুযায়ী", "${fmt(approx, 2)} yrs", true)), "Exact = ln(2) / ln(1 + r)")
    },
    CalculatorTool(
        "inflation_calc", ToolCategory.FINANCE, "Inflation Impact", "মুদ্রাস্ফীতি প্রভাব",
        "Future cost and eroded purchasing power", "ভবিষ্যৎ খরচ ও ক্রয়ক্ষমতা হ্রাস",
        Icons.Outlined.TrendingUp,
        listOf(
            numField("amt", "Current Amount", "বর্তমান মূল্য", "50000", "৳"),
            numField("rate", "Inflation Rate / Yr", "মুদ্রাস্ফীতি হার", "7.5", "%"),
            intField("y", "Years", "বছর", "10")
        )
    ) { m ->
        val amt = m.num("amt"); val r = m.num("rate") / 100.0; val y = m.intVal("y", 10)
        val future = amt * (1 + r).pow(y)
        val power = amt / (1 + r).pow(y)
        ToolResult("Future Cost", "ভবিষ্যতে প্রয়োজন", bdt(future), listOf(ResultRow("Today's Value Equivalent", "ভবিষ্যৎ টাকার আজকের মান", bdt(power), true)), "Future = Present × (1 + r)ⁿ")
    },
    CalculatorTool(
        "retirement_calc", ToolCategory.FINANCE, "Retirement Corpus", "অবসর তহবিল প্ল্যানার",
        "Target savings to cover monthly expenses", "অবসরের পর মাসিক খরচের প্রয়োজনীয় তহবিল",
        Icons.Outlined.Savings,
        listOf(
            numField("exp", "Monthly Expense (Today)", "মাসিক খরচ", "40000", "৳"),
            intField("yrsLeft", "Years to Retire", "অবসরের বাকি বছর", "25"),
            intField("yrsPost", "Years in Retirement", "অবসর সময়কাল", "20"),
            numField("inf", "Inflation / Yr", "মুদ্রাস্ফীতি", "6", "%")
        )
    ) { m ->
        val exp = m.num("exp"); val yl = m.intVal("yrsLeft", 25); val yp = m.intVal("yrsPost", 20)
        val inf = m.num("inf") / 100.0
        val monthlyAtRetire = exp * (1 + inf).pow(yl)
        val corpus = monthlyAtRetire * 12 * yp
        ToolResult("Target Corpus", "প্রয়োজনীয় তহবিল", bdt(corpus, 0), listOf(ResultRow("Monthly Expense at Retire", "অবসরকালীন মাসিক খরচ", bdt(monthlyAtRetire, 0), true)), "Expense × (1+inf)^years × 12 × retireYears")
    },
    CalculatorTool(
        "cc_payoff", ToolCategory.FINANCE, "Credit Card Payoff", "ক্রেডিট কার্ড পরিশোধ",
        "Months and interest to clear card balance", "কার্ডের বিল পরিশোধে সময় ও সুদ",
        Icons.Outlined.AccountBalance,
        listOf(
            numField("bal", "Card Balance", "বকেয়া বিল", "60000", "৳"),
            numField("apr", "Annual APR", "বার্ষিক সুদের হার", "24", "%"),
            numField("pmt", "Monthly Payment", "মাসিক পরিশোধ", "5000", "৳")
        )
    ) { m ->
        val bal = m.num("bal"); val r = m.num("apr") / 12.0 / 100.0; val pmt = m.num("pmt")
        if (pmt <= bal * r) return@CalculatorTool err("Payment must exceed monthly interest (${bdt(bal * r)})")
        val months = ceil(-ln(1 - bal * r / pmt) / ln(1 + r)).toInt()
        val total = months * pmt
        ToolResult("Months to Zero", "পরিশোধের সময়", "$months mos", listOf(ResultRow("Total Interest", "মোট সুদ", bdt(total - bal), true), ResultRow("Total Paid", "মোট পরিশোধ", bdt(total))), "N = -ln(1 - B·r/P) / ln(1+r)")
    },
    CalculatorTool(
        "loan_afford", ToolCategory.FINANCE, "Loan Affordability", "ঋণ সক্ষমতা নির্ণয়",
        "Max loan principal for a monthly EMI budget", "মাসিক কিস্তির বাজেট অনুযায়ী সর্বোচ্চ ঋণ",
        Icons.Outlined.AccountBalance,
        listOf(
            numField("emi", "Max Monthly EMI", "সর্বোচ্চ মাসিক কিস্তি", "25000", "৳"),
            numField("r", "Interest Rate / Yr", "সুদের হার", "11", "%"),
            intField("m", "Tenure (Months)", "মেয়াদ (মাস)", "60")
        )
    ) { m ->
        val emi = m.num("emi"); val r = m.num("r") / 12.0 / 100.0; val n = m.intVal("m", 60)
        val p = if (r == 0.0) emi * n else emi * (1 - (1 + r).pow(-n)) / r
        ToolResult("Max Loan Principal", "সর্বোচ্চ ঋণ", bdt(p), listOf(ResultRow("Total Repayable", "মোট পরিশোধ", bdt(emi * n)), ResultRow("Total Interest", "মোট সুদ", bdt(emi * n - p), true)), "PV of ordinary annuity")
    },
    CalculatorTool(
        "amort_split", ToolCategory.FINANCE, "EMI Month-1 Split", "প্রথম মাসের সুদ ও আসল",
        "Interest vs principal ratio in first & last EMI", "কিস্তিতে আসল ও সুদের বিভাজন",
        Icons.Outlined.AccountBalance,
        listOf(
            numField("p", "Principal", "আসল", "1000000", "৳"),
            numField("r", "Rate / Yr", "সুদের হার", "10.5", "%"),
            intField("m", "Months", "মাস", "120")
        )
    ) { m ->
        val p = m.num("p"); val r = m.num("r") / 12.0 / 100.0; val n = m.intVal("m", 120)
        val emi = calcEmi(p, m.num("r"), n)
        val firstInt = p * r
        val firstPrin = emi - firstInt
        ToolResult("Month-1 Principal", "১ম মাসে আসল", bdt(firstPrin), listOf(ResultRow("Month-1 Interest", "১ম মাসে সুদ", bdt(firstInt), true), ResultRow("Monthly EMI", "মাসিক কিস্তি", bdt(emi)), ResultRow("Remaining Balance", "বাকি আসল", bdt(p - firstPrin))), "Interest₁ = P × (R/1200)")
    },
    CalculatorTool(
        "breakeven", ToolCategory.FINANCE, "Break-Even Point", "ব্রেক-ইভেন পয়েন্ট",
        "Units & revenue needed to cover fixed costs", "লাভ-ক্ষতি সমান হওয়ার বিক্রয় পরিমাণ",
        Icons.Outlined.TrendingUp,
        listOf(
            numField("fixed", "Fixed Costs", "স্থায়ী খরচ", "50000", "৳"),
            numField("price", "Selling Price / Unit", "বিক্রয়মূল্য (একক)", "500", "৳"),
            numField("varCost", "Variable Cost / Unit", "পরিবর্তনশীল খরচ", "300", "৳")
        )
    ) { m ->
        val fc = m.num("fixed"); val price = m.num("price"); val vc = m.num("varCost")
        val contrib = price - vc
        if (contrib <= 0) return@CalculatorTool err("Selling price must exceed variable cost")
        val units = ceil(fc / contrib)
        ToolResult("Break-Even Units", "প্রয়োজনীয় একক", "${fmt(units, 0)} units", listOf(ResultRow("Break-Even Revenue", "ব্রেক-ইভেন বিক্রয়", bdt(units * price), true), ResultRow("Contribution / Unit", "একক প্রতি মার্জিন", bdt(contrib))), "BEP = Fixed / (Price - VarCost)")
    },
    CalculatorTool(
        "savings_goal", ToolCategory.FINANCE, "Savings Goal Planner", "সঞ্চয় লক্ষ্য প্ল্যানার",
        "Monthly savings needed to reach a target", "লক্ষ্যমাত্রায় পৌঁছাতে মাসিক সঞ্চয়",
        Icons.Outlined.Savings,
        listOf(
            numField("goal", "Target Amount", "লক্ষ্যমাত্রা", "500000", "৳"),
            numField("current", "Already Saved", "বর্তমান সঞ্চয়", "50000", "৳"),
            intField("m", "Months Left", "বাকি মাস", "24"),
            numField("r", "Annual Return", "মুনাফার হার", "7", "%")
        )
    ) { m ->
        val goal = m.num("goal"); val cur = m.num("current"); val n = m.intVal("m", 24).coerceAtLeast(1)
        val i = m.num("r") / 12.0 / 100.0
        val fvCur = cur * (1 + i).pow(n)
        val needed = (goal - fvCur).coerceAtLeast(0.0)
        val pmt = if (i == 0.0) needed / n else needed * i / ((1 + i).pow(n) - 1)
        ToolResult("Save Monthly", "মাসিক জমা প্রয়োজন", bdt(pmt), listOf(ResultRow("Shortfall to Build", "অবশিষ্ট লক্ষ্য", bdt(needed), true)), "PMT from future value gap")
    },
    CalculatorTool(
        "npv_simple", ToolCategory.FINANCE, "Present Value (PV)", "বর্তমান মূল্য (PV)",
        "Discount future cash flow to today's value", "ভবিষ্যৎ টাকার বর্তমান মূল্য",
        Icons.Outlined.AccountBalance,
        listOf(
            numField("fv", "Future Value", "ভবিষ্যৎ মূল্য", "1000000", "৳"),
            numField("r", "Discount Rate / Yr", "ডিসকাউন্ট হার", "10", "%"),
            numField("y", "Years", "বছর", "5")
        )
    ) { m ->
        val fv = m.num("fv"); val r = m.num("r") / 100.0; val y = m.num("y")
        val pv = fv / (1 + r).pow(y)
        ToolResult("Present Value", "বর্তমান মূল্য", bdt(pv), listOf(ResultRow("Discount Amount", "বাদ পরিমাণ", bdt(fv - pv))), "PV = FV / (1 + r)ⁿ")
    }
)
