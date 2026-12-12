package com.nexra.desktop

import com.nexra.desktop.ui.apps.CalculatorEvaluator
import org.junit.Assert.assertEquals
import org.junit.Test

class CalculatorEvaluatorTest {

    @Test
    fun basicArithmeticAndPrecedence() {
        assertEquals("14", CalculatorEvaluator.evaluate("2+3*4"))
        assertEquals("20", CalculatorEvaluator.evaluate("(2+3)*4"))
        assertEquals("2.5", CalculatorEvaluator.evaluate("5÷2"))
        assertEquals("6", CalculatorEvaluator.evaluate("10−4"))
    }

    @Test(expected = ArithmeticException::class)
    fun divisionByZeroThrows() {
        CalculatorEvaluator.evaluate("10/0")
    }
}
