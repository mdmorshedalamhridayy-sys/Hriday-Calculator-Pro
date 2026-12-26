package com.example

import com.example.calculator.ExpressionEngine
import com.example.tools.ToolCatalog
import com.example.utils.BengaliDateUtils
import com.example.utils.NumberFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorEngineTest {

    @Test
    fun basicArithmetic_respectsPrecedence() {
        val r = ExpressionEngine.evaluate("2+3×4−10÷2") as ExpressionEngine.EvalResult.Success
        assertEquals(9.0, r.value, 1e-9)
    }

    @Test
    fun scientificFunctions_degreeMode_areAccurate() {
        val s = ExpressionEngine.evaluate("sin(30)+cos(60)+sqrt(16)", angleInDegrees = true)
            as ExpressionEngine.EvalResult.Success
        assertEquals(5.0, s.value, 1e-9)
    }

    @Test
    fun implicitMultiplication_andFactorial_work() {
        val r = ExpressionEngine.evaluate("2(3+4)+5!") as ExpressionEngine.EvalResult.Success
        assertEquals(134.0, r.value, 1e-9)
    }

    @Test
    fun divideByZero_returnsError() {
        val r = ExpressionEngine.evaluate("10÷0")
        assertTrue(r is ExpressionEngine.EvalResult.Error)
    }

    @Test
    fun bengaliDigits_andBdtFormatting_work() {
        assertEquals("১২৩৪৫", NumberFormatter.toBengaliDigits("12345"))
        assertEquals("12345", NumberFormatter.toEnglishDigits("১২৩৪৫"))
        assertEquals("৳1,25,000.00", NumberFormatter.formatBdt(125000.0))
    }

    @Test
    fun dualDate_producesNonBlankBengaliAndGregorian() {
        val d = BengaliDateUtils.todayDualDate()
        assertTrue(d.gregorianEn.isNotBlank())
        assertTrue(d.bengaliDateBn.contains("বঙ্গাব্দ"))
    }

    @Test
    fun toolCatalog_hasOver150UniqueWorkingTools() {
        val all = ToolCatalog.allTools
        assertTrue("Expected >= 150 tools, got ${all.size}", all.size >= 150)

        val uniqueIds = all.map { it.id }.toSet()
        assertEquals("Duplicate tool IDs found!", all.size, uniqueIds.size)

        all.forEach { tool ->
            val defaults = tool.fields.associate { it.key to it.defaultValue }
            val result = tool.compute(defaults)
            assertNull("Tool ${tool.id} returned error on defaults: ${result.error}", result.error)
            assertNotNull("Tool ${tool.id} returned null primary value", result.primaryValue)
            assertTrue("Tool ${tool.id} returned blank primary value", result.primaryValue.isNotBlank())
        }
    }

    @Test
    fun bdLand_andGoldFormulas_areAccurate() {
        val landTool = ToolCatalog.findById("bd_land_converter")!!
        val res = landTool.compute(mapOf("val" to "1", "unit" to "Acre (একর)"))
        assertEquals("100 dec", res.primaryValue)

        val goldTool = ToolCatalog.findById("gold_unit_conv")!!
        val gRes = goldTool.compute(mapOf("bhori" to "1", "ana" to "0", "roti" to "0", "point" to "0"))
        assertEquals("11.664 g", gRes.primaryValue)
    }
}
