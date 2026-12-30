package com.vela.launcher.domain.engine

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Offline unit converter for Universal Search (length, mass, temperature, data, time).
 * Supports inputs like "10 km to mi", "25 c in f", "2.5 gb to mb", "100 kg to lb".
 */
object UnitConverter {

    data class ConversionResult(
        val inputSummary: String,
        val outputValueFormatted: String,
        val targetUnitLabel: String
    )

    private val pattern = Regex(
        """^\s*([+-]?\d+(?:\.\d+)?)\s*([a-zA-Z°]+)\s+(?:to|in|->|إلى|الى)\s+([a-zA-Z°]+)\s*$""",
        RegexOption.IGNORE_CASE
    )

    fun convertIfMatch(rawQuery: String): ConversionResult? {
        val match = pattern.matchEntire(rawQuery) ?: return null
        val amount = match.groupValues[1].toDoubleOrNull() ?: return null
        val fromRaw = normalizeUnit(match.groupValues[2])
        val toRaw = normalizeUnit(match.groupValues[3])
        if (fromRaw == toRaw) return null

        val converted = convertTemperature(amount, fromRaw, toRaw)
            ?: convertLinear(amount, fromRaw, toRaw, lengthFactors)
            ?: convertLinear(amount, fromRaw, toRaw, massFactors)
            ?: convertLinear(amount, fromRaw, toRaw, dataFactors)
            ?: convertLinear(amount, fromRaw, toRaw, timeFactors)
            ?: return null

        val formatted = BigDecimal.valueOf(converted)
            .setScale(4, RoundingMode.HALF_UP)
            .stripTrailingZeros()
            .toPlainString()

        return ConversionResult(
            inputSummary = "$amount $fromRaw",
            outputValueFormatted = formatted,
            targetUnitLabel = toRaw
        )
    }

    private fun convertTemperature(amount: Double, from: String, to: String): Double? {
        val celsius = when (from) {
            "c" -> amount
            "f" -> (amount - 32.0) * 5.0 / 9.0
            "k" -> amount - 273.15
            else -> return null
        }
        return when (to) {
            "c" -> celsius
            "f" -> celsius * 9.0 / 5.0 + 32.0
            "k" -> celsius + 273.15
            else -> null
        }
    }

    private fun convertLinear(
        amount: Double,
        from: String,
        to: String,
        factorsToBase: Map<String, Double>
    ): Double? {
        val fromFactor = factorsToBase[from] ?: return null
        val toFactor = factorsToBase[to] ?: return null
        return (amount * fromFactor) / toFactor
    }

    private fun normalizeUnit(raw: String): String = when (raw.lowercase().trim('°')) {
        "km", "kilometer", "kilometers" -> "km"
        "m", "meter", "meters" -> "m"
        "cm", "centimeter", "centimeters" -> "cm"
        "mm", "millimeter", "millimeters" -> "mm"
        "mi", "mile", "miles" -> "mi"
        "ft", "foot", "feet" -> "ft"
        "in", "inch", "inches" -> "in"
        "kg", "kilogram", "kilograms" -> "kg"
        "g", "gram", "grams" -> "g"
        "lb", "lbs", "pound", "pounds" -> "lb"
        "oz", "ounce", "ounces" -> "oz"
        "c", "celsius" -> "c"
        "f", "fahrenheit" -> "f"
        "k", "kelvin" -> "k"
        "b", "byte", "bytes" -> "B"
        "kb", "kilobyte", "kilobytes" -> "KB"
        "mb", "megabyte", "megabytes" -> "MB"
        "gb", "gigabyte", "gigabytes" -> "GB"
        "tb", "terabyte", "terabytes" -> "TB"
        "s", "sec", "second", "seconds" -> "s"
        "min", "minute", "minutes" -> "min"
        "h", "hr", "hour", "hours" -> "h"
        "d", "day", "days" -> "d"
        else -> raw.lowercase()
    }

    private val lengthFactors = mapOf(
        "mm" to 0.001,
        "cm" to 0.01,
        "m" to 1.0,
        "km" to 1000.0,
        "in" to 0.0254,
        "ft" to 0.3048,
        "mi" to 1609.344
    )

    private val massFactors = mapOf(
        "g" to 1.0,
        "kg" to 1000.0,
        "oz" to 28.349523125,
        "lb" to 453.59237
    )

    private val dataFactors = mapOf(
        "B" to 1.0,
        "KB" to 1024.0,
        "MB" to 1024.0 * 1024.0,
        "GB" to 1024.0 * 1024.0 * 1024.0,
        "TB" to 1024.0 * 1024.0 * 1024.0 * 1024.0
    )

    private val timeFactors = mapOf(
        "s" to 1.0,
        "min" to 60.0,
        "h" to 3600.0,
        "d" to 86400.0
    )
}
