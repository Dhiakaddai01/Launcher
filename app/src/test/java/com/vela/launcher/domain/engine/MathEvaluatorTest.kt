package com.vela.launcher.domain.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MathEvaluatorTest {

    @Test
    fun evaluatesPrecedenceAndParentheses() {
        val result = MathEvaluator.evaluateIfExpression("2 + 3 * (4 + 1)")
        assertTrue(result is MathEvaluator.EvalResult.Success)
        assertEquals("17", (result as MathEvaluator.EvalResult.Success).formatted)
    }

    @Test
    fun evaluatesDecimalsAndUnaryMinus() {
        val result = MathEvaluator.evaluateIfExpression("-5.5 + 10 / 4")
        assertTrue(result is MathEvaluator.EvalResult.Success)
        assertEquals("-3", (result as MathEvaluator.EvalResult.Success).formatted)
    }

    @Test
    fun returnsSyntaxErrorOnDivisionByZero() {
        val result = MathEvaluator.evaluateIfExpression("10 / (5 - 5)")
        assertTrue(result is MathEvaluator.EvalResult.SyntaxError)
    }

    @Test
    fun ignoresPlainTextAndPhoneNumbers() {
        assertEquals(
            MathEvaluator.EvalResult.NotAMathExpression,
            MathEvaluator.evaluateIfExpression("whatsapp")
        )
        assertEquals(
            MathEvaluator.EvalResult.NotAMathExpression,
            MathEvaluator.evaluateIfExpression("+966 555 1234")
        )
        assertEquals(
            MathEvaluator.EvalResult.NotAMathExpression,
            MathEvaluator.evaluateIfExpression("42")
        )
    }
}
