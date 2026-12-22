package com.glutenbynumbers.app.model

/**
 * Represents a numbered food additive (INS number / European E-number) and its gluten status.
 */
data class Additive(
    val code: String,
    val name: String,
    val aliases: List<String> = emptyList(),
    val category: AdditiveCategory,
    val functionLabel: String,
    val risk: GlutenRisk,
    val potentialGlutenSources: List<String> = emptyList(),
    val summary: String,
    val labelTip: String,
    val commonFoods: List<String> = emptyList(),
    val isCommonMyth: Boolean = false
) {
    /** Numeric prefix used for natural numerical sorting (e.g. "150a" -> 150). */
    val numericSortKey: Int
        get() = code.takeWhile { it.isDigit() }.toIntOrNull() ?: Int.MAX_VALUE

    /** Display both INS (AU/NZ) and E-number notation. */
    val eCode: String
        get() = "E$code"
}
