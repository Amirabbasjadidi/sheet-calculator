package com.daryapolymer.sc

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

enum class ThicknessUnit(val label: String, val toCm: Double) { UM("µm", 1e-4), MM("mm", 0.1) }
enum class SizeUnit(val label: String, val toCm: Double) { MM("mm", 0.1), CM("cm", 1.0), M("m", 100.0) }

data class SheetResult(
    val sheetGrams: Double, // weight of one sheet
    val sheetsPerKg: Double,
    val gsm: Double,        // grams per square metre
    val totalKg: Double?,   // weight of `quantity` sheets, if given
)

/** Accepts Persian/Arabic digits and `,` or `٫` as decimal separator. Null for blank or invalid. */
fun parseNumber(text: String): Double? {
    val s = buildString {
        for (c in text.trim()) append(
            when (c) {
                in '۰'..'۹' -> '0' + (c - '۰')
                in '٠'..'٩' -> '0' + (c - '٠')
                ',', '٫' -> '.'
                else -> c
            }
        )
    }
    // Plain decimals only: toDoubleOrNull alone would also accept "NaN", "1e9", "0x1p3".
    if (!Regex("""\d*\.?\d+|\d+\.""").matches(s)) return null
    return s.toDouble()
}

/** Density in g/cm³. Returns null unless every dimension and the density are positive. */
fun calculate(
    density: Double,
    thickness: Double, thicknessUnit: ThicknessUnit,
    length: Double, width: Double, sizeUnit: SizeUnit,
    quantity: Double? = null,
): SheetResult? {
    val t = thickness * thicknessUnit.toCm
    val l = length * sizeUnit.toCm
    val w = width * sizeUnit.toCm
    if (density <= 0 || t <= 0 || l <= 0 || w <= 0) return null
    val grams = l * w * t * density
    return SheetResult(
        sheetGrams = grams,
        sheetsPerKg = 1000 / grams,
        gsm = t * density * 10_000, // 1 m² = 10 000 cm²
        totalKg = quantity?.takeIf { it > 0 }?.let { it * grams / 1000 },
    )
}

private val symbols = DecimalFormatSymbols(Locale.US)
fun fmt(v: Double, decimals: Int = 2): String =
    DecimalFormat("#,##0" + if (decimals > 0) "." + "#".repeat(decimals) else "", symbols).format(v)
