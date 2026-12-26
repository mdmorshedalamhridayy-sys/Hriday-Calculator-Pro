package com.example.calculator

import com.example.utils.NumberFormatter
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.cosh
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.math.tanh

object ExpressionEngine {

    sealed interface EvalResult {
        data class Success(val value: Double) : EvalResult
        data class Error(val message: String) : EvalResult
    }

    fun evaluate(expression: String, angleInDegrees: Boolean = true): EvalResult {
        val normalized = normalizeExpression(expression)
        if (normalized.isBlank()) return EvalResult.Error("Empty")
        return try {
            val parser = Parser(normalized, angleInDegrees)
            val result = parser.parseExpression()
            if (parser.pos < parser.input.length) {
                EvalResult.Error("Syntax error")
            } else if (result.isNaN() || !result.isFinite()) {
                EvalResult.Error("Math error")
            } else {
                EvalResult.Success(if (abs(result) < 1e-13) 0.0 else result)
            }
        } catch (e: ArithmeticException) {
            EvalResult.Error(e.message ?: "Math error")
        } catch (_: Exception) {
            EvalResult.Error("Syntax error")
        }
    }

    fun tryPreview(expression: String, angleInDegrees: Boolean = true): Double? {
        val trimmed = expression.trim()
        if (trimmed.isEmpty()) return null
        // Auto-close unmatched opening parentheses for live preview
        val openCount = trimmed.count { it == '(' }
        val closeCount = trimmed.count { it == ')' }
        val balanced = if (openCount > closeCount) {
            trimmed + ")".repeat(openCount - closeCount)
        } else {
            trimmed
        }
        return when (val r = evaluate(balanced, angleInDegrees)) {
            is EvalResult.Success -> r.value
            is EvalResult.Error -> null
        }
    }

    private fun normalizeExpression(raw: String): String {
        return NumberFormatter.toEnglishDigits(raw)
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("–", "-")
            .replace("π", "pi")
            .replace("√(", "sqrt(")
            .replace("√", "sqrt")
            .replace(",", "")
            .replace(" ", "")
            .lowercase()
    }

    private class Parser(
        val input: String,
        private val angleInDegrees: Boolean
    ) {
        var pos = 0

        private fun peek(): Char = if (pos < input.length) input[pos] else '\u0000'
        private fun consume(): Char = input[pos++]

        fun parseExpression(): Double {
            var left = parseTerm()
            while (pos < input.length) {
                when (peek()) {
                    '+' -> {
                        consume()
                        val right = parseTerm()
                        left += right
                    }
                    '-' -> {
                        consume()
                        val right = parseTerm()
                        left -= right
                    }
                    else -> break
                }
            }
            return left
        }

        private fun parseTerm(): Double {
            var left = parseUnary()
            while (pos < input.length) {
                val c = peek()
                when {
                    c == '*' -> {
                        consume()
                        left *= parseUnary()
                    }
                    c == '/' -> {
                        consume()
                        val divisor = parseUnary()
                        if (abs(divisor) < 1e-15) throw ArithmeticException("Divide by zero")
                        left /= divisor
                    }
                    // Implicit multiplication: e.g. 2(3), 2pi, 2sin(30), (2)(3)
                    c == '(' || c.isLetter() -> {
                        left *= parseUnary()
                    }
                    else -> break
                }
            }
            return left
        }

        private fun parseUnary(): Double {
            return when (peek()) {
                '+' -> {
                    consume()
                    parseUnary()
                }
                '-' -> {
                    consume()
                    -parseUnary()
                }
                else -> parsePower()
            }
        }

        private fun parsePower(): Double {
            var base = parsePostfix()
            if (peek() == '^') {
                consume()
                val exponent = parseUnary()
                base = base.pow(exponent)
            }
            return base
        }

        private fun parsePostfix(): Double {
            var value = parsePrimary()
            while (pos < input.length) {
                when (peek()) {
                    '!' -> {
                        consume()
                        value = factorial(value)
                    }
                    '%' -> {
                        consume()
                        value /= 100.0
                    }
                    else -> break
                }
            }
            return value
        }

        private fun parsePrimary(): Double {
            val c = peek()
            if (c == '(') {
                consume()
                val value = parseExpression()
                if (peek() == ')') consume() else throw IllegalArgumentException("Unclosed (")
                return value
            }
            if (c.isDigit() || c == '.') {
                return parseNumber()
            }
            if (c.isLetter()) {
                val start = pos
                while (pos < input.length && input[pos].isLetter()) pos++
                val name = input.substring(start, pos)
                return when (name) {
                    "pi" -> PI
                    "e" -> kotlin.math.E
                    "sin", "cos", "tan", "asin", "acos", "atan",
                    "sinh", "cosh", "tanh", "ln", "log", "sqrt", "cbrt", "abs", "exp" -> {
                        val arg = if (peek() == '(') {
                            consume()
                            val v = parseExpression()
                            if (peek() == ')') consume()
                            v
                        } else {
                            parseUnary()
                        }
                        applyFunction(name, arg)
                    }
                    else -> throw IllegalArgumentException("Unknown symbol: $name")
                }
            }
            throw IllegalArgumentException("Unexpected char: $c")
        }

        private fun parseNumber(): Double {
            val start = pos
            while (pos < input.length && (input[pos].isDigit() || input[pos] == '.')) pos++
            // Scientific notation e.g. 1.5e-4 or 2e5
            if (pos < input.length && input[pos] == 'e') {
                val next = if (pos + 1 < input.length) input[pos + 1] else '\u0000'
                if (next.isDigit() || ((next == '+' || next == '-') && pos + 2 < input.length && input[pos + 2].isDigit())) {
                    pos++
                    if (peek() == '+' || peek() == '-') pos++
                    while (pos < input.length && input[pos].isDigit()) pos++
                }
            }
            val token = input.substring(start, pos)
            return token.toDoubleOrNull() ?: throw IllegalArgumentException("Bad number: $token")
        }

        private fun applyFunction(name: String, x: Double): Double {
            val toRad = if (angleInDegrees) PI / 180.0 else 1.0
            val fromRad = if (angleInDegrees) 180.0 / PI else 1.0
            return when (name) {
                "sin" -> sin(x * toRad)
                "cos" -> cos(x * toRad)
                "tan" -> {
                    val c = cos(x * toRad)
                    if (abs(c) < 1e-12) throw ArithmeticException("Undefined")
                    tan(x * toRad)
                }
                "asin" -> {
                    if (x < -1.0 || x > 1.0) throw ArithmeticException("Domain error")
                    asin(x) * fromRad
                }
                "acos" -> {
                    if (x < -1.0 || x > 1.0) throw ArithmeticException("Domain error")
                    acos(x) * fromRad
                }
                "atan" -> atan(x) * fromRad
                "sinh" -> sinh(x)
                "cosh" -> cosh(x)
                "tanh" -> tanh(x)
                "ln" -> {
                    if (x <= 0.0) throw ArithmeticException("Domain error")
                    ln(x)
                }
                "log" -> {
                    if (x <= 0.0) throw ArithmeticException("Domain error")
                    log10(x)
                }
                "sqrt" -> {
                    if (x < 0.0) throw ArithmeticException("Domain error")
                    sqrt(x)
                }
                "cbrt" -> kotlin.math.cbrt(x)
                "abs" -> abs(x)
                "exp" -> exp(x)
                else -> throw IllegalArgumentException("Unknown function")
            }
        }

        private fun factorial(x: Double): Double {
            if (x < 0 || x != kotlin.math.floor(x) || x > 170) {
                throw ArithmeticException("Factorial range")
            }
            var acc = 1.0
            val n = x.toInt()
            for (i in 2..n) acc *= i
            return acc
        }
    }
}
