package com.glutenbynumbers.app.model

/**
 * Gluten safety classification for a numbered food additive (INS / E-number).
 */
enum class GlutenRisk(
    val shortLabel: String,
    val badgeLabel: String,
    val headline: String,
    val guidance: String,
    val sortPriority: Int
) {
    /**
     * Frequently derived from wheat or barley and can contain gluten unless the label
     * specifies a gluten-free source (e.g. corn/maize, tapioca, potato) or carries no
     * gluten allergen declaration under strict PEAL / EU labelling laws.
     */
    HIGH_RISK(
        shortLabel = "High Risk",
        badgeLabel = "Gluten Risk",
        headline = "May contain gluten — check grain source",
        guidance = "Avoid if listed with wheat or barley (e.g. '1422 (Wheat)' or '234 (Barley)') or if the label does not declare allergens. Safe only when derived from a gluten-free source (such as maize, tapioca, or potato) or certified gluten-free.",
        sortPriority = 0
    ),

    /**
     * Usually gluten-free, but occasionally fermented on or paired with barley/wheat
     * ingredients in certain regions or imported foods.
     */
    CHECK_LABEL(
        shortLabel = "Check Label",
        badgeLabel = "Verify Source",
        headline = "Usually gluten-free — check imported labels",
        guidance = "Generally suitable on a gluten-free diet, especially under Australian/NZ PEAL or EU allergen rules when no gluten is declared. Double-check the 'Contains:' statement on imported foods.",
        sortPriority = 1
    ),

    /**
     * Naturally or chemically gluten-free, or processed to remove gluten below safe
     * coeliac thresholds even if originally derived from wheat (e.g. 621 MSG, 965 Maltitol).
     */
    GLUTEN_FREE(
        shortLabel = "Gluten-Free",
        badgeLabel = "Gluten-Free",
        headline = "Gluten-free additive",
        guidance = "Does not contain gluten. Always still check the product's overall ingredient list and 'Contains:' statement for other gluten-containing ingredients or cross-contact.",
        sortPriority = 2
    )
}
