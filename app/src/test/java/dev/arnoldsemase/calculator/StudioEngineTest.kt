package dev.arnoldsemase.calculator

import dev.arnoldsemase.calculator.engine.*
import org.junit.Assert.*
import org.junit.Test

class StudioEngineTest {
    private fun value(result: EvalResult) = (result as EvalResult.Success).value
    @Test fun profit() { assertEquals(3000.0, value(StudioEngine.evaluate(StudioEngine.catalog.first(), mapOf("cost" to "250", "price" to "400", "quantity" to "20"))), 0.00001) }
    @Test fun negativeInput() { assertEquals(9.0, value(StudioEngine.evaluate(StudioTemplate("Square", listOf("x"), "x^2"), mapOf("x" to "-3"))), 0.00001) }
    @Test fun unknownVariable() { assertNotNull(StudioEngine.validate(StudioTemplate("Test", listOf("x"), "x+y"))) }
    @Test fun invalidInputs() { assertTrue(StudioEngine.evaluate(StudioEngine.catalog.first(), emptyMap()) is EvalResult.Failure) }
    @Test fun divideByZero() { assertEquals(EvalResult.Failure(CalcError.DIVIDE_BY_ZERO), StudioEngine.evaluate(StudioEngine.catalog.last(), mapOf("price" to "2", "quantity" to "0"))) }
    @Test fun catalogValid() { StudioEngine.catalog.forEach { assertNull(StudioEngine.validate(it)); assertTrue(StudioEngine.evaluate(it, it.fields.associateWith { "2" }) is EvalResult.Success) } }
    @Test fun englishQuestions() { assertEquals(375.0, value(EmberGuide.solve("What is 15 percent of 2500?")!!.result), 0.00001); assertEquals(12.0, value(EmberGuide.solve("square root of 144")!!.result), 0.00001); assertEquals(399.2, value(EmberGuide.solve("20% off 499")!!.result), 0.00001) }
    @Test fun arithmetic() { assertEquals(7.0, value(EmberGuide.solve("2*(3^2+5)/4")!!.result), 0.00001) }
    @Test fun unsupported() { assertNull(EmberGuide.solve("How long is a piece of string?")); assertTrue(EmberGuide.solve("1/0")!!.result is EvalResult.Failure) }
}
