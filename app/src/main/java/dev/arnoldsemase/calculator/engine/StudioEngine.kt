package dev.arnoldsemase.calculator.engine

/** No scripts, reflection or network: only named numeric inputs and the existing math parser. */
data class StudioTemplate(val title: String, val fields: List<String>, val formula: String)
object StudioEngine {
    private val identifier = Regex("[a-z][a-z0-9_]{0,23}")
    private val words = Regex("[A-Za-z][A-Za-z0-9_]*")
    private val functions = setOf("sin", "cos", "tan", "asin", "acos", "atan", "log", "ln", "e")
    fun validate(t: StudioTemplate): String? = when {
        t.title.isBlank() || t.title.length > 80 -> "Enter a title (1–80 characters)."
        t.fields.size !in 1..8 || t.fields.distinct().size != t.fields.size -> "Use 1–8 distinct input names."
        t.fields.any { !identifier.matches(it) || it in functions } -> "Use lowercase names such as unit_price (not math function names)."
        t.formula.isBlank() || t.formula.length > 300 -> "Enter a formula (up to 300 characters)."
        words.findAll(t.formula).any { it.value !in t.fields && it.value !in functions } -> "Formula contains an unknown input or function."
        t.fields.any { field -> words.findAll(t.formula).none { it.value == field } } -> "Every input must appear in the formula."
        else -> null
    }
    fun evaluate(t: StudioTemplate, values: Map<String, String>): EvalResult {
        if (validate(t) != null) return EvalResult.Failure(CalcError.INVALID)
        val numbers = t.fields.associateWith { key ->
            val v = values[key]?.trim()?.toDoubleOrNull()
            if (v == null || !v.isFinite()) return EvalResult.Failure(CalcError.INVALID)
            java.math.BigDecimal.valueOf(v).stripTrailingZeros().toPlainString()
        }
        val expr = words.replace(t.formula) { m -> numbers[m.value]?.let { "($it)" } ?: m.value }
        if (expr.length > 4000 || expr.count { it == '(' } > 120) return EvalResult.Failure(CalcError.INVALID)
        return ExpressionEvaluator.evaluate(expr)
    }
    val catalog = listOf(
        StudioTemplate("Business gross profit", listOf("cost", "price", "quantity"), "(price-cost)*quantity"),
        StudioTemplate("Discount price", listOf("price", "discount"), "price*(1-discount/100)"),
        StudioTemplate("Grade percentage", listOf("score", "maximum"), "score/maximum*100"),
        StudioTemplate("Fuel cost", listOf("distance", "efficiency", "price"), "distance/efficiency*price"),
        StudioTemplate("Electric power (W)", listOf("voltage", "current"), "voltage*current"),
        StudioTemplate("Monthly savings", listOf("income", "expenses"), "income-expenses"),
        StudioTemplate("Rectangle area", listOf("length", "width"), "length*width"),
        StudioTemplate("Unit price", listOf("price", "quantity"), "price/quantity")
    )
}

data class GuidedAnswer(val expression: String, val explanation: String, val result: EvalResult)
object EmberGuide {
    private const val NUM = "(-?\\d+(?:\\.\\d+)?)"
    fun solve(raw: String): GuidedAnswer? {
        if (raw.length > 300) return null
        val q = raw.trim().lowercase(java.util.Locale.ROOT).replace(Regex("[?]$"), "")
            .replace(Regex("^(what is|calculate|compute|find)\\s+"), "").trim()
        val percent = Regex("$NUM\\s*(?:%|percent)\\s+of\\s+$NUM").matchEntire(q)
        val discount = Regex("$NUM\\s*(?:%|percent)\\s+off\\s+$NUM").matchEntire(q)
        val root = Regex("square root of\\s+$NUM").matchEntire(q)
        val pair = Regex("$NUM\\s+(plus|minus|times|multiplied by|divided by)\\s+$NUM").matchEntire(q)
        val (expr, explanation) = when {
            percent != null -> "(${percent.groupValues[1]}/100)*(${percent.groupValues[2]})" to "Divide the percentage by 100, then multiply by the amount."
            discount != null -> "(${discount.groupValues[2]})*(1-${discount.groupValues[1]}/100)" to "Convert the discount to a decimal, subtract it from 1, and multiply by the original price."
            root != null -> "√(${root.groupValues[1]})" to "Find the non-negative number whose square equals the input."
            pair != null -> {
                val op = mapOf("plus" to "+", "minus" to "-", "times" to "*", "multiplied by" to "*", "divided by" to "/").getValue(pair.groupValues[2])
                "(${pair.groupValues[1]})$op(${pair.groupValues[3]})" to "Translate the words into a mathematical operation and evaluate."
            }
            q.matches(Regex("[0-9a-zπ√+−×÷*/^().!%\\s-]+")) && Regex("[a-z]+").findAll(q).all { it.value in setOf("sin", "cos", "tan", "asin", "acos", "atan", "log", "ln", "e") } -> q to "Evaluate using parentheses, powers, multiplication and division, then addition and subtraction."
            else -> return null
        }
        if (expr.count { it == '(' } > 100) return null
        return GuidedAnswer(expr, explanation, ExpressionEvaluator.evaluate(expr))
    }
}
