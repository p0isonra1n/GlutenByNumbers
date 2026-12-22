package com.glutenbynumbers.app.model

enum class AdditiveCategory(
    val displayName: String,
    val rangeLabel: String
) {
    COLOURS("Colours", "100–199"),
    PRESERVATIVES("Preservatives", "200–299"),
    ANTIOXIDANTS_ACIDS("Antioxidants & Acids", "300–399"),
    THICKENERS_EMULSIFIERS("Thickeners & Emulsifiers", "400–499"),
    MINERAL_SALTS("Mineral Salts & Anti-caking", "500–599"),
    FLAVOUR_ENHANCERS("Flavour Enhancers", "600–699"),
    SWEETENERS_GLAZES("Sweeteners & Glazes", "900–999"),
    ENZYMES_MISC("Enzymes & Misc", "1000–1399"),
    MODIFIED_STARCHES("Modified Starches", "1400–1499"),
    CARRIERS_SOLVENTS("Carriers & Solvents", "1500–1599")
}
