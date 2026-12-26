package com.example.navigation

object AppRoutes {
    const val HOME = "home"
    const val CALCULATOR = "calculator"
    const val TOOLS = "tools"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
    const val ABOUT = "about"
    const val TOOL_DETAIL = "tool_detail/{toolId}"

    fun toolDetail(toolId: String): String = "tool_detail/$toolId"
}
