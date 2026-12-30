package com.vela.launcher.domain.engine

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Safe recursive-descent arithmetic expression evaluator for Smart Search.
 * Supports +, -, *, /, %, parentheses, decimals, and unary +/-.
 * Intentionally rejects plain text or isolated single numbers without operators
 * so normal search queries are not treated as math expressions.
 */
object MathEvaluator {

    sealed class EvalResult {
        data class Success(val formatted: String, val value: Double) : EvalResult()
        data class SyntaxError(val message: String) : EvalResult()
        data object NotAMathExpression : EvalResult()
    }

    private val allowedChars = Regex("^[0-9+\\-*/%().\\s]+$")
    private val hasOperator = Regex("[+\\-*/%()]")

    fun evaluateIfExpression(rawInput: String): EvalResult {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return EvalResult.NotAMathExpression
        if (!allowedChars.matches(trimmed)) return EvalResult.NotAMathExpression
        if (!hasOperator.containsMatchIn(trimmed)) return EvalResult.NotAMathExpression
        // Avoid treating phone-like numbers starting with '+' and spaces as math unless another operator exists
        if (trimmed.startsWith("+") && !trimmed.drop(1).contains(Regex("[+\\-*/%()]"))) {
            return EvalResult.NotAMathExpression
        }
        // Must contain at least one digit
        if (!trimmed.any { it.isDigit() }) return EvalResult.NotAMathExpression

        return try {
            val parser = Parser(trimmed)
            val result = parser.parseExpression()
            if (!parser.isAtEnd()) {
                EvalResult.SyntaxError("Unexpected token near '${parser.peek()}'")
            } else if (result.isNaN() || result.isInfinite()) {
                EvalResult.SyntaxError("Cannot divide by zero")
            } else {
                EvalResult.Success(formatNumber(result), result)
            }
        } catch (e: IllegalArgumentException) {
            EvalResult.SyntaxError(e.message ?: "Invalid expression")
        }
    }

    private fun formatNumber(value: Double): String {
        val bd = BigDecimal.valueOf(value).setScale(8, RoundingMode.HALF_UP).stripTrailingZeros()
        return if (bd.scale() <= 0) bd.toPlainString() else bd.toPlainString()
    }

    private class Parser(private val src: String) {
        private var pos = 0

        fun isAtEnd(): Boolean {
            skipWhitespace()
            return pos >= src.length
        }

        fun peek(): Char = if (pos < src.length) src[pos] else '\u0000'

        private fun skipWhitespace() {
            while (pos < src.length && src[pos].isWhitespace()) pos++
        }

        fun parseExpression(): Double {
            var value = parseTerm()
            while (true) {
                skipWhitespace()
                when (peek()) {
                    '+' -> { pos++; value += parseTerm() }
                    '-' -> { pos++; value -= parseTerm() }
                    else -> return value
                }
            }
        }

        private fun parseTerm(): Double {
            var value = parseFactor()
            while (true) {
                skipWhitespace()
                when (peek()) {
                    '*' -> { pos++; value *= parseFactor() }
                    '/' -> {
                        pos++
                        val divisor = parseFactor()
                        if (divisor == 0.0) throw IllegalArgumentException("Division by zero")
                        value /= divisor
                    }
                    '%' -> {
                        pos++
                        val divisor = parseFactor()
                        if (divisor == 0.0) throw IllegalArgumentException("Modulo by zero")
                        value %= divisor
                    }
                    else -> return value
                }
            }
        }

        private fun parseFactor(): Double {
            skipWhitespace()
            return when (peek()) {
                '+' -> { pos++; parseFactor() }
                '-' -> { pos++; -parseFactor() }
                '(' -> {
                    pos++
                    val inner = parseExpression()
                    skipWhitespace()
                    if (peek() != ')') throw IllegalArgumentException("Missing closing parenthesis")
                    pos++
                    inner
                }
                else -> parseNumber()
            }
        }

        private fun parseNumber(): Double {
            skipWhitespace()
            val start = pos
            var dotCount = 0
            while (pos < src.length && (src[pos].isDigit() || src[pos] == '.')) {
                if (src[pos] == '.') dotCount++
                if (dotCount > 1) throw IllegalArgumentException("Invalid decimal number")
                pos++
            }
            if (start == pos) {
                throw IllegalArgumentException("Expected number")
            }
            return src.substring(start, pos).toDoubleOrNull()
                ?: throw IllegalArgumentException("Invalid number")
        }
    }
}
