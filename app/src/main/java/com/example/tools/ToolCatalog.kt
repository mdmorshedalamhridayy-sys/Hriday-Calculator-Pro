package com.example.tools

object ToolCatalog {
    val allTools: List<CalculatorTool> by lazy {
        mathTools() +
            statisticsTools() +
            financeTools() +
            businessTools() +
            currencyMoneyTools() +
            landTools() +
            goldTools() +
            constructionTools() +
            unitConverterTools() +
            geometryTools() +
            dateEduTools() +
            healthPhysicsTools()
    }

    private val byIdMap: Map<String, CalculatorTool> by lazy {
        allTools.associateBy { it.id }
    }

    val totalCount: Int get() = allTools.size

    fun findById(id: String): CalculatorTool? = byIdMap[id]

    fun byCategory(category: ToolCategory): List<CalculatorTool> =
        allTools.filter { it.category == category }

    fun bdSpecialTools(): List<CalculatorTool> =
        allTools.filter { it.isBdSpecial }

    fun search(query: String, category: ToolCategory? = null, bdOnly: Boolean = false): List<CalculatorTool> {
        val q = query.trim().lowercase()
        return allTools.filter { tool ->
            val catOk = category == null || tool.category == category
            val bdOk = !bdOnly || tool.isBdSpecial
            val qOk = q.isEmpty() ||
                tool.nameEn.lowercase().contains(q) ||
                tool.nameBn.lowercase().contains(q) ||
                tool.descEn.lowercase().contains(q) ||
                tool.descBn.lowercase().contains(q) ||
                tool.category.titleEn.lowercase().contains(q) ||
                tool.keywords.any { it.contains(q) }
            catOk && bdOk && qOk
        }
    }

    val featuredIds = listOf(
        "bd_land_converter",
        "gold_price_bd",
        "emi_calc",
        "bdt_note_counter",
        "mfs_cashout_calc",
        "bd_electricity_bill",
        "age_calc",
        "gpa_bd_ssc_hsc"
    )
}
