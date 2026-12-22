package com.glutenbynumbers.app.data

import com.glutenbynumbers.app.model.Additive
import com.glutenbynumbers.app.model.AdditiveCategory
import com.glutenbynumbers.app.model.GlutenRisk

/**
 * Curated offline database of FSANZ INS & EU E-numbers and their gluten classifications.
 *
 * Guidance aligns with Coeliac Australia / FSANZ Plain English Allergen Labelling (PEAL)
 * and international (EU/Codex) allergen standards.
 */
object AdditiveDatabase {

    private fun starchAdditive(
        code: String,
        name: String,
        aliases: List<String> = emptyList(),
        commonFoods: List<String> = listOf("Sauces & gravies", "Soups", "Custards & yoghurts", "Processed meats", "Frozen meals")
    ): Additive = Additive(
        code = code,
        name = name,
        aliases = aliases + listOf("Modified starch", "Thickener $code"),
        category = AdditiveCategory.MODIFIED_STARCHES,
        functionLabel = "Thickener / Modified Starch",
        risk = GlutenRisk.HIGH_RISK,
        potentialGlutenSources = listOf("Wheat"),
        summary = "A chemically or physically modified starch that can be manufactured from wheat, maize (corn), tapioca, or potato. When derived from wheat, it may contain gluten unless specially processed and tested gluten-free.",
        labelTip = "Coeliac Australia guidance: Avoid if listed with '(Wheat)' or if 'Contains: Gluten' appears on the pack. Under AU/NZ PEAL rules, $code listed without 'wheat' is derived from a gluten-free starch (e.g. corn/tapioca). On imported foods without mandatory allergen labelling, avoid or contact the manufacturer.",
        commonFoods = commonFoods
    )

    private fun safeAdditive(
        code: String,
        name: String,
        category: AdditiveCategory,
        functionLabel: String,
        aliases: List<String> = emptyList(),
        summary: String? = null,
        labelTip: String = "Naturally or synthetically gluten-free. Always still verify the product's overall 'Contains:' allergen statement.",
        commonFoods: List<String> = emptyList(),
        isCommonMyth: Boolean = false
    ): Additive = Additive(
        code = code,
        name = name,
        aliases = aliases,
        category = category,
        functionLabel = functionLabel,
        risk = GlutenRisk.GLUTEN_FREE,
        potentialGlutenSources = emptyList(),
        summary = summary ?: "$name is a $functionLabel that does not contain gluten and is suitable for a gluten-free diet.",
        labelTip = labelTip,
        commonFoods = commonFoods,
        isCommonMyth = isCommonMyth
    )

    val allAdditives: List<Additive> = listOf(
        // =========================================================================
        // 100–199: COLOURS
        // =========================================================================
        safeAdditive("100", "Curcumin", AdditiveCategory.COLOURS, "Natural Colour", listOf("Turmeric"), commonFoods = listOf("Mustard", "Curry sauces", "Margarine", "Confectionery")),
        safeAdditive("101", "Riboflavin", AdditiveCategory.COLOURS, "Colour / Vitamin B2", listOf("Vitamin B2", "Lactoflavin"), commonFoods = listOf("Breakfast cereals", "Dairy drinks", "Sauces")),
        safeAdditive("102", "Tartrazine", AdditiveCategory.COLOURS, "Synthetic Colour", listOf("Yellow 5"), commonFoods = listOf("Soft drinks", "Lollies", "Custard powder")),
        safeAdditive("104", "Quinoline Yellow", AdditiveCategory.COLOURS, "Synthetic Colour", commonFoods = listOf("Confectionery", "Cordials")),
        safeAdditive("110", "Sunset Yellow FCF", AdditiveCategory.COLOURS, "Synthetic Colour", listOf("Yellow 6"), commonFoods = listOf("Orange drinks", "Snacks", "Sweets")),
        safeAdditive("120", "Cochineal / Carmines", AdditiveCategory.COLOURS, "Natural Colour", listOf("Carminic acid"), commonFoods = listOf("Yoghurt", "Jams", "Confectionery")),
        safeAdditive("122", "Azorubine / Carmoisine", AdditiveCategory.COLOURS, "Synthetic Colour", commonFoods = listOf("Jellies", "Sweets", "Cordials")),
        safeAdditive("123", "Amaranth", AdditiveCategory.COLOURS, "Synthetic Colour", commonFoods = listOf("Aperitifs", "Beverages")),
        safeAdditive("124", "Ponceau 4R", AdditiveCategory.COLOURS, "Synthetic Colour", commonFoods = listOf("Dessert toppings", "Salami", "Sweets")),
        safeAdditive("127", "Erythrosine", AdditiveCategory.COLOURS, "Synthetic Colour", listOf("Red 3"), commonFoods = listOf("Glace cherries", "Decorations")),
        safeAdditive("129", "Allura Red AC", AdditiveCategory.COLOURS, "Synthetic Colour", listOf("Red 40"), commonFoods = listOf("Soft drinks", "Confectionery", "Sauces")),
        safeAdditive("132", "Indigotine", AdditiveCategory.COLOURS, "Synthetic Colour", listOf("Indigo carmine"), commonFoods = listOf("Confectionery", "Ice cream")),
        safeAdditive("133", "Brilliant Blue FCF", AdditiveCategory.COLOURS, "Synthetic Colour", listOf("Blue 1"), commonFoods = listOf("Soft drinks", "Icing", "Lollies")),
        safeAdditive("140", "Chlorophylls", AdditiveCategory.COLOURS, "Natural Colour", commonFoods = listOf("Pesto", "Confectionery", "Pickles")),
        safeAdditive("141", "Copper Chlorophylls", AdditiveCategory.COLOURS, "Natural Colour", commonFoods = listOf("Green sweets", "Canned vegetables")),
        safeAdditive("142", "Green S", AdditiveCategory.COLOURS, "Synthetic Colour", commonFoods = listOf("Mint sauce", "Tinned peas")),
        safeAdditive("143", "Fast Green FCF", AdditiveCategory.COLOURS, "Synthetic Colour", commonFoods = listOf("Confectionery", "Desserts")),

        // 150 Caramel colours — Check Label internationally, safe in AU/NZ
        Additive(
            code = "150",
            name = "Caramel Colour (Unspecified)",
            aliases = listOf("Caramel", "Colour 150"),
            category = AdditiveCategory.COLOURS,
            functionLabel = "Colour",
            risk = GlutenRisk.CHECK_LABEL,
            potentialGlutenSources = listOf("Barley malt (rare, imported foods)", "Wheat glucose (processed to be gluten-free)"),
            summary = "Caramel colour is made by heating food-grade carbohydrates (usually corn or wheat glucose syrup). Coeliac Australia confirms wheat-derived caramel 150 is highly processed and gluten-free, though some imported products may use barley malt syrup.",
            labelTip = "In Australia & NZ, Caramel 150 (even from wheat) is considered suitable for coeliacs unless 'Contains: Gluten' or 'Barley' is declared. Check labels closely on imported sauces and drinks.",
            commonFoods = listOf("Cola & soft drinks", "Soy sauce", "Gravy mixes", "Vinegar", "Baked goods"),
            isCommonMyth = true
        ),
        Additive(
            code = "150a",
            name = "Plain Caramel (Caramel I)",
            aliases = listOf("Caustic caramel", "Spirit caramel"),
            category = AdditiveCategory.COLOURS,
            functionLabel = "Colour",
            risk = GlutenRisk.CHECK_LABEL,
            potentialGlutenSources = listOf("Barley malt (rare in imported products)"),
            summary = "Made by heating sugars (corn, cane, or wheat glucose syrup). Wheat-derived caramel 150a is confirmed gluten-free by Coeliac Australia, but check imported foods for barley malt.",
            labelTip = "Suitable in AU/NZ and EU when no gluten is declared. Check imported Asian sauces or malted products.",
            commonFoods = listOf("Whisky", "Soy sauce", "Desserts", "Sauces"),
            isCommonMyth = true
        ),
        Additive(
            code = "150b",
            name = "Caustic Sulphite Caramel (Caramel II)",
            aliases = listOf("Caramel II"),
            category = AdditiveCategory.COLOURS,
            functionLabel = "Colour",
            risk = GlutenRisk.CHECK_LABEL,
            potentialGlutenSources = listOf("Barley malt (rare in imported products)"),
            summary = "Caramel colour produced with sulphite compounds. Highly processed and gluten-free when made from glucose syrup, including wheat glucose, per Coeliac Australia.",
            labelTip = "Safe under AU/NZ PEAL when no gluten is declared. Verify allergen summary on imported foods.",
            commonFoods = listOf("Brandy", "Sherry", "Vinegars")
        ),
        Additive(
            code = "150c",
            name = "Ammonia Caramel (Caramel III)",
            aliases = listOf("Caramel III", "Beer caramel"),
            category = AdditiveCategory.COLOURS,
            functionLabel = "Colour",
            risk = GlutenRisk.CHECK_LABEL,
            potentialGlutenSources = listOf("Barley malt (in malted foods/beverages)"),
            summary = "Commonly used in sauces, gravies, and brewed drinks. The colour additive itself is normally gluten-free (even if wheat-derived), but it frequently appears in products that also contain barley malt or soy sauce with wheat.",
            labelTip = "Check the rest of the ingredient list for barley malt or wheat soy sauce. Safe on its own when no gluten is declared.",
            commonFoods = listOf("Gravies", "Soy sauce", "Beer", "Pet & savoury sauces")
        ),
        Additive(
            code = "150d",
            name = "Sulphite Ammonia Caramel (Caramel IV)",
            aliases = listOf("Caramel IV", "Soft drink caramel"),
            category = AdditiveCategory.COLOURS,
            functionLabel = "Colour",
            risk = GlutenRisk.CHECK_LABEL,
            potentialGlutenSources = listOf("Barley malt (rare in imported products)"),
            summary = "The most common caramel colour in colas and dark sauces. Confirmed gluten-free by Coeliac Australia even when produced from wheat glucose syrup.",
            labelTip = "Suitable in AU/NZ and EU unless 'Contains: Gluten' is listed. Verify imported sauces.",
            commonFoods = listOf("Cola drinks", "Worcestershire sauce", "BBQ sauce", "Dark breads"),
            isCommonMyth = true
        ),

        safeAdditive("151", "Brilliant Black BN", AdditiveCategory.COLOURS, "Synthetic Colour", commonFoods = listOf("Liquorice", "Sauces", "Caviar substitutes")),
        safeAdditive("153", "Vegetable Carbon", AdditiveCategory.COLOURS, "Natural Colour", listOf("Carbon black"), commonFoods = listOf("Black liquorice", "Cheese rinds")),
        safeAdditive("155", "Brown HT", AdditiveCategory.COLOURS, "Synthetic Colour", commonFoods = listOf("Chocolate cakes", "Sauces")),
        safeAdditive("160a", "Carotenes / Beta-carotene", AdditiveCategory.COLOURS, "Natural Colour", listOf("Beta-carotene"), commonFoods = listOf("Butter", "Margarine", "Juices", "Cheese")),
        safeAdditive("160b", "Annatto Extracts", AdditiveCategory.COLOURS, "Natural Colour", listOf("Bixin", "Norbixin"), commonFoods = listOf("Cheddar cheese", "Custard", "Crackers")),
        safeAdditive("160c", "Paprika Extract", AdditiveCategory.COLOURS, "Natural Colour", listOf("Capsanthin"), commonFoods = listOf("Chips", "Sausages", "Sauces")),
        safeAdditive("160d", "Lycopene", AdditiveCategory.COLOURS, "Natural Colour", commonFoods = listOf("Tomato sauces", "Soups")),
        safeAdditive("160e", "Beta-apo-8'-carotenal", AdditiveCategory.COLOURS, "Colour", commonFoods = listOf("Cheese", "Dressings")),
        safeAdditive("161b", "Lutein", AdditiveCategory.COLOURS, "Natural Colour", commonFoods = listOf("Confectionery", "Beverages")),
        safeAdditive("162", "Beetroot Red", AdditiveCategory.COLOURS, "Natural Colour", listOf("Betanin"), commonFoods = listOf("Ice cream", "Yoghurt", "Sweets")),
        safeAdditive("163", "Anthocyanins", AdditiveCategory.COLOURS, "Natural Colour", listOf("Grape skin extract"), commonFoods = listOf("Jams", "Drinks", "Yoghurt")),
        safeAdditive("170", "Calcium Carbonate", AdditiveCategory.COLOURS, "Colour / Anti-caking / Mineral", listOf("Chalk"), commonFoods = listOf("Plant milks", "Baked goods", "Supplements")),
        safeAdditive("171", "Titanium Dioxide", AdditiveCategory.COLOURS, "Mineral Colour", commonFoods = listOf("Chewing gum", "Icing", "White sweets")),
        safeAdditive("172", "Iron Oxides and Hydroxides", AdditiveCategory.COLOURS, "Mineral Colour", commonFoods = listOf("Confectionery", "Coatings")),
        safeAdditive("175", "Gold", AdditiveCategory.COLOURS, "Mineral Colour", commonFoods = listOf("Luxury confectionery")),

        // =========================================================================
        // 200–299: PRESERVATIVES & ACIDS
        // =========================================================================
        safeAdditive("200", "Sorbic Acid", AdditiveCategory.PRESERVATIVES, "Preservative", commonFoods = listOf("Cheese", "Wine", "Dips")),
        safeAdditive("202", "Potassium Sorbate", AdditiveCategory.PRESERVATIVES, "Preservative", commonFoods = listOf("Cheese", "Dried fruit", "Sauces", "Soft drinks")),
        safeAdditive("203", "Calcium Sorbate", AdditiveCategory.PRESERVATIVES, "Preservative", commonFoods = listOf("Cheese", "Bakery")),
        safeAdditive("210", "Benzoic Acid", AdditiveCategory.PRESERVATIVES, "Preservative", commonFoods = listOf("Soft drinks", "Pickles")),
        safeAdditive("211", "Sodium Benzoate", AdditiveCategory.PRESERVATIVES, "Preservative", commonFoods = listOf("Cordials", "Soft drinks", "Condiments")),
        safeAdditive("212", "Potassium Benzoate", AdditiveCategory.PRESERVATIVES, "Preservative", commonFoods = listOf("Low-sodium drinks", "Syrups")),
        safeAdditive("220", "Sulphur Dioxide", AdditiveCategory.PRESERVATIVES, "Preservative / Antioxidant", listOf("Sulfur dioxide", "Sulphites"), commonFoods = listOf("Dried fruit", "Wine", "Sausages")),
        safeAdditive("221", "Sodium Sulphite", AdditiveCategory.PRESERVATIVES, "Preservative", commonFoods = listOf("Wine", "Dried fruit")),
        safeAdditive("222", "Sodium Bisulphite", AdditiveCategory.PRESERVATIVES, "Preservative", commonFoods = listOf("Fruit juices", "Wine")),
        safeAdditive("223", "Sodium Metabisulphite", AdditiveCategory.PRESERVATIVES, "Preservative", commonFoods = listOf("Sausages", "Prawns", "Dried fruit")),
        safeAdditive("224", "Potassium Metabisulphite", AdditiveCategory.PRESERVATIVES, "Preservative", commonFoods = listOf("Wine", "Cider")),

        // 234 Nisin — Explicitly flagged by Coeliac Australia!
        Additive(
            code = "234",
            name = "Nisin",
            aliases = listOf("Preservative 234", "Nisin preparation"),
            category = AdditiveCategory.PRESERVATIVES,
            functionLabel = "Preservative",
            risk = GlutenRisk.HIGH_RISK,
            potentialGlutenSources = listOf("Barley"),
            summary = "An antimicrobial polypeptide preservative produced by bacterial fermentation. Coeliac Australia specifically flags 234 because commercial preparations can occasionally be cultured on a barley-derived medium.",
            labelTip = "Coeliac Australia guidance: Avoid if listed as '234 (Barley)' or if 'Contains: Gluten' is declared. If listed simply as '234' without barley under AU/NZ PEAL rules, it comes from a non-gluten source (e.g. dairy or sugar fermentation) and is suitable.",
            commonFoods = listOf("Processed cheese", "Crumpets & flatbreads", "Canned soups", "Dairy desserts", "Ready meals")
        ),

        safeAdditive("235", "Natamycin", AdditiveCategory.PRESERVATIVES, "Preservative", listOf("Pimaricin"), commonFoods = listOf("Cheese rinds", "Cured sausages")),
        safeAdditive("249", "Potassium Nitrite", AdditiveCategory.PRESERVATIVES, "Preservative", commonFoods = listOf("Cured meats", "Bacon")),
        safeAdditive("250", "Sodium Nitrite", AdditiveCategory.PRESERVATIVES, "Preservative", commonFoods = listOf("Ham", "Bacon", "Salami", "Frankfurts")),
        safeAdditive("251", "Sodium Nitrate", AdditiveCategory.PRESERVATIVES, "Preservative", commonFoods = listOf("Cured meats", "Aged cheese")),
        safeAdditive("252", "Potassium Nitrate", AdditiveCategory.PRESERVATIVES, "Preservative", commonFoods = listOf("Salami", "Corned beef")),
        safeAdditive("260", "Acetic Acid", AdditiveCategory.PRESERVATIVES, "Food Acid / Preservative", listOf("Vinegar acid"), summary = "Pure acetic acid is gluten-free. Note: only malt vinegar (barley-based) contains gluten, not acetic acid 260 itself.", commonFoods = listOf("Pickles", "Dressings", "Sauces")),
        safeAdditive("261", "Potassium Acetate", AdditiveCategory.PRESERVATIVES, "Preservative / Acidity Regulator", commonFoods = listOf("Sauces", "Baked goods")),
        safeAdditive("262", "Sodium Acetates", AdditiveCategory.PRESERVATIVES, "Preservative / Flavour", listOf("Sodium diacetate"), commonFoods = listOf("Salt & vinegar chips", "Bread")),
        safeAdditive("263", "Calcium Acetate", AdditiveCategory.PRESERVATIVES, "Preservative", commonFoods = listOf("Baked goods")),
        safeAdditive("270", "Lactic Acid", AdditiveCategory.PRESERVATIVES, "Food Acid", summary = "Fermented organic acid that is gluten-free (and typically vegan/dairy-free despite its name).", commonFoods = listOf("Olives", "Pickles", "Dressings", "Sweets")),
        safeAdditive("280", "Propionic Acid", AdditiveCategory.PRESERVATIVES, "Preservative", commonFoods = listOf("Bread", "Tortillas")),
        safeAdditive("281", "Sodium Propionate", AdditiveCategory.PRESERVATIVES, "Preservative", commonFoods = listOf("Baked goods", "Wraps")),
        safeAdditive("282", "Calcium Propionate", AdditiveCategory.PRESERVATIVES, "Preservative", commonFoods = listOf("Gluten-free bread", "Wraps", "Bakery items")),
        safeAdditive("290", "Carbon Dioxide", AdditiveCategory.PRESERVATIVES, "Propellant / Carbonating Gas", commonFoods = listOf("Sparkling water", "Soft drinks")),
        safeAdditive("296", "Malic Acid", AdditiveCategory.PRESERVATIVES, "Food Acid", commonFoods = listOf("Sour lollies", "Apple drinks", "Cider")),
        safeAdditive("297", "Fumaric Acid", AdditiveCategory.PRESERVATIVES, "Food Acid", commonFoods = listOf("Fruit drinks", "Desserts", "Tortillas")),

        // =========================================================================
        // 300–399: ANTIOXIDANTS & ACIDITY REGULATORS
        // =========================================================================
        safeAdditive("300", "Ascorbic Acid", AdditiveCategory.ANTIOXIDANTS_ACIDS, "Antioxidant / Vitamin C", listOf("Vitamin C"), commonFoods = listOf("Fruit juices", "Bread", "Cured meats")),
        safeAdditive("301", "Sodium Ascorbate", AdditiveCategory.ANTIOXIDANTS_ACIDS, "Antioxidant", commonFoods = listOf("Sausages", "Ham", "Juices")),
        safeAdditive("302", "Calcium Ascorbate", AdditiveCategory.ANTIOXIDANTS_ACIDS, "Antioxidant", commonFoods = listOf("Cut fruit", "Beverages")),
        safeAdditive("304", "Ascorbyl Palmitate", AdditiveCategory.ANTIOXIDANTS_ACIDS, "Antioxidant", commonFoods = listOf("Cooking oils", "Infant formula", "Snacks")),
        safeAdditive("306", "Tocopherols (Natural)", AdditiveCategory.ANTIOXIDANTS_ACIDS, "Antioxidant / Vitamin E", listOf("Vitamin E", "Mixed tocopherols"), summary = "Natural vitamin E extracted from vegetable oils (usually soy or sunflower). Even when extracted from wheat germ oil, refined tocopherols are gluten-free.", commonFoods = listOf("Oils", "Cereals", "Snacks")),
        safeAdditive("307", "Alpha-tocopherol", AdditiveCategory.ANTIOXIDANTS_ACIDS, "Antioxidant / Vitamin E", commonFoods = listOf("Margarine", "Oils", "Cereals")),
        safeAdditive("307b", "Tocopherol Concentrate, Mixed", AdditiveCategory.ANTIOXIDANTS_ACIDS, "Antioxidant", commonFoods = listOf("Vegetable oils", "Snacks")),
        safeAdditive("310", "Propyl Gallate", AdditiveCategory.ANTIOXIDANTS_ACIDS, "Antioxidant", commonFoods = listOf("Oils", "Chewing gum")),
        safeAdditive("315", "Erythorbic Acid", AdditiveCategory.ANTIOXIDANTS_ACIDS, "Antioxidant", commonFoods = listOf("Processed meats", "Frozen fruit")),
        safeAdditive("316", "Sodium Erythorbate", AdditiveCategory.ANTIOXIDANTS_ACIDS, "Antioxidant", commonFoods = listOf("Bacon", "Hot dogs", "Deli meats")),
        safeAdditive("319", "TBHQ", AdditiveCategory.ANTIOXIDANTS_ACIDS, "Antioxidant", listOf("Tertiary butylhydroquinone"), commonFoods = listOf("Frying oils", "Crackers", "Snacks")),
        safeAdditive("320", "BHA", AdditiveCategory.ANTIOXIDANTS_ACIDS, "Antioxidant", listOf("Butylated hydroxyanisole"), commonFoods = listOf("Snack foods", "Fats")),
        safeAdditive("321", "BHT", AdditiveCategory.ANTIOXIDANTS_ACIDS, "Antioxidant", listOf("Butylated hydroxytoluene"), commonFoods = listOf("Cereals", "Chewing gum")),
        safeAdditive("322", "Lecithins", AdditiveCategory.ANTIOXIDANTS_ACIDS, "Emulsifier", listOf("Soy lecithin", "Sunflower lecithin"), summary = "Lipid emulsifier usually derived from soybeans, sunflower seeds, or egg yolk. Completely gluten-free.", commonFoods = listOf("Chocolate", "Margarine", "Biscuits", "Protein powders")),
        safeAdditive("325", "Sodium Lactate", AdditiveCategory.ANTIOXIDANTS_ACIDS, "Humectant / Acidity Regulator", commonFoods = listOf("Deli meats", "Confectionery")),
        safeAdditive("326", "Potassium Lactate", AdditiveCategory.ANTIOXIDANTS_ACIDS, "Acidity Regulator", commonFoods = listOf("Cooked meats", "Poultry")),
        safeAdditive("327", "Calcium Lactate", AdditiveCategory.ANTIOXIDANTS_ACIDS, "Firming Agent / Acid Regulator", commonFoods = listOf("Canned fruit", "Baking powder")),
        safeAdditive("330", "Citric Acid", AdditiveCategory.ANTIOXIDANTS_ACIDS, "Food Acid", summary = "One of the most common food acids worldwide, made via fermentation of corn or cane sugar. Completely gluten-free.", commonFoods = listOf("Soft drinks", "Jams", "Sauces", "Sweets"), isCommonMyth = true),
        safeAdditive("331", "Sodium Citrates", AdditiveCategory.ANTIOXIDANTS_ACIDS, "Acidity Regulator / Emulsifier", commonFoods = listOf("Processed cheese", "Soft drinks", "Jams")),
        safeAdditive("332", "Potassium Citrates", AdditiveCategory.ANTIOXIDANTS_ACIDS, "Acidity Regulator", commonFoods = listOf("Drinks", "Low-sodium foods")),
        safeAdditive("333", "Calcium Citrates", AdditiveCategory.ANTIOXIDANTS_ACIDS, "Firming Agent", commonFoods = listOf("Canned tomatoes", "Fortified juices")),
        safeAdditive("334", "Tartaric Acid", AdditiveCategory.ANTIOXIDANTS_ACIDS, "Food Acid", commonFoods = listOf("Wine", "Baking powder", "Sweets")),
        safeAdditive("335", "Sodium Tartrates", AdditiveCategory.ANTIOXIDANTS_ACIDS, "Acidity Regulator", commonFoods = listOf("Jams", "Margarine")),
        safeAdditive("336", "Potassium Tartrates", AdditiveCategory.ANTIOXIDANTS_ACIDS, "Raising Agent", listOf("Cream of tartar"), commonFoods = listOf("Baking powder", "Meringues")),
        safeAdditive("338", "Phosphoric Acid", AdditiveCategory.ANTIOXIDANTS_ACIDS, "Food Acid", commonFoods = listOf("Cola drinks", "Processed cheese")),
        safeAdditive("339", "Sodium Phosphates", AdditiveCategory.ANTIOXIDANTS_ACIDS, "Emulsifying Salt / Mineral Salt", commonFoods = listOf("Processed cheese", "Deli meats", "Condensed milk")),
        safeAdditive("340", "Potassium Phosphates", AdditiveCategory.ANTIOXIDANTS_ACIDS, "Stabiliser / Mineral Salt", commonFoods = listOf("Coffee creamers", "Plant milks")),
        safeAdditive("341", "Calcium Phosphates", AdditiveCategory.ANTIOXIDANTS_ACIDS, "Raising Agent / Anti-caking", commonFoods = listOf("Self-raising flour", "Baking powder", "Plant milks")),
        safeAdditive("343", "Magnesium Phosphates", AdditiveCategory.ANTIOXIDANTS_ACIDS, "Anti-caking Agent", commonFoods = listOf("Powdered mixes")),
        safeAdditive("350", "Sodium Malates", AdditiveCategory.ANTIOXIDANTS_ACIDS, "Acidity Regulator", commonFoods = listOf("Jams", "Sweets")),
        safeAdditive("385", "Calcium Disodium EDTA", AdditiveCategory.ANTIOXIDANTS_ACIDS, "Antioxidant / Preservative", commonFoods = listOf("Mayonnaise", "Salad dressings", "Canned beans")),
        safeAdditive("392", "Rosemary Extract", AdditiveCategory.ANTIOXIDANTS_ACIDS, "Natural Antioxidant", commonFoods = listOf("Oils", "Sausages", "Potato chips")),

        // =========================================================================
        // 400–499: THICKENERS, STABILISERS, EMULSIFIERS & GUMS
        // =========================================================================
        safeAdditive("400", "Alginic Acid", AdditiveCategory.THICKENERS_EMULSIFIERS, "Thickener / Stabiliser", commonFoods = listOf("Ice cream", "Sauces")),
        safeAdditive("401", "Sodium Alginate", AdditiveCategory.THICKENERS_EMULSIFIERS, "Thickener / Gelling Agent", commonFoods = listOf("Ice cream", "Desserts", "Plant-based foods")),
        safeAdditive("402", "Potassium Alginate", AdditiveCategory.THICKENERS_EMULSIFIERS, "Thickener", commonFoods = listOf("Desserts", "Dairy")),
        safeAdditive("406", "Agar", AdditiveCategory.THICKENERS_EMULSIFIERS, "Gelling Agent", listOf("Agar-agar"), commonFoods = listOf("Jellies", "Custards", "Vegan desserts")),
        safeAdditive("407", "Carrageenan", AdditiveCategory.THICKENERS_EMULSIFIERS, "Thickener / Stabiliser", commonFoods = listOf("Flavoured milk", "Ice cream", "Deli meats")),
        safeAdditive("407a", "Processed Eucheuma Seaweed", AdditiveCategory.THICKENERS_EMULSIFIERS, "Thickener / Stabiliser", commonFoods = listOf("Dairy desserts", "Processed meats")),
        safeAdditive("410", "Locust Bean Gum", AdditiveCategory.THICKENERS_EMULSIFIERS, "Thickener / Gum", listOf("Carob bean gum"), commonFoods = listOf("Ice cream", "Cream cheese", "GF baking")),
        safeAdditive("412", "Guar Gum", AdditiveCategory.THICKENERS_EMULSIFIERS, "Thickener / Gum", commonFoods = listOf("Gluten-free bread", "Coconut milk", "Ice cream", "Sauces")),
        safeAdditive("413", "Tragacanth", AdditiveCategory.THICKENERS_EMULSIFIERS, "Thickener / Gum", commonFoods = listOf("Icing", "Salad dressings")),
        safeAdditive("414", "Acacia Gum", AdditiveCategory.THICKENERS_EMULSIFIERS, "Stabiliser / Gum", listOf("Gum arabic"), commonFoods = listOf("Soft drinks", "Sweets", "Glazes")),

        Additive(
            code = "415",
            name = "Xanthan Gum",
            aliases = listOf("Thickener 415", "Vegetable gum 415"),
            category = AdditiveCategory.THICKENERS_EMULSIFIERS,
            functionLabel = "Thickener / Stabiliser",
            risk = GlutenRisk.CHECK_LABEL,
            potentialGlutenSources = listOf("Wheat (very rare fermentation substrate)"),
            summary = "A widely used gluten-free baking binder produced by fermenting sugars (almost always corn, soy, or dairy sugar). Very rarely, wheat sugar is used as the growth medium, though final protein levels are typically negligible.",
            labelTip = "Widely safe and a staple in gluten-free products. In AU/NZ and EU, any wheat allergen must be declared if present. Only double-check unlabelled imported products if extremely sensitive.",
            commonFoods = listOf("Gluten-free breads & cakes", "Salad dressings", "Sauces", "Ice cream")
        ),

        safeAdditive("416", "Karaya Gum", AdditiveCategory.THICKENERS_EMULSIFIERS, "Thickener", commonFoods = listOf("Dressings", "Desserts")),
        safeAdditive("417", "Tara Gum", AdditiveCategory.THICKENERS_EMULSIFIERS, "Thickener", commonFoods = listOf("Ice cream", "Yoghurt")),
        safeAdditive("418", "Gellan Gum", AdditiveCategory.THICKENERS_EMULSIFIERS, "Stabiliser / Gelling Agent", commonFoods = listOf("Plant milks", "Jellies", "Drinks")),
        safeAdditive(
            code = "420",
            name = "Sorbitol",
            category = AdditiveCategory.THICKENERS_EMULSIFIERS,
            functionLabel = "Sweetener / Humectant",
            aliases = listOf("Sorbitol syrup"),
            summary = "A sugar alcohol (polyol) made by hydrogenating glucose. Even when derived from wheat glucose, Coeliac Australia confirms sorbitol is highly processed and gluten-free.",
            labelTip = "Confirmed gluten-free by Coeliac Australia even if listed as 'Sorbitol (wheat)'. May cause digestive discomfort (FODMAP) unrelated to gluten.",
            commonFoods = listOf("Sugar-free gum", "Mints", "Dried fruit", "Baked goods"),
            isCommonMyth = true
        ),
        safeAdditive("421", "Mannitol", AdditiveCategory.THICKENERS_EMULSIFIERS, "Sweetener / Anti-caking", commonFoods = listOf("Sugar-free lollies", "Chewing gum")),
        safeAdditive("422", "Glycerol", AdditiveCategory.THICKENERS_EMULSIFIERS, "Humectant", listOf("Glycerin", "Glycerine"), commonFoods = listOf("Protein bars", "Icing", "Cakes")),
        safeAdditive("425", "Konjac", AdditiveCategory.THICKENERS_EMULSIFIERS, "Thickener / Gelling Agent", commonFoods = listOf("Noodles", "Jellies")),
        safeAdditive("432", "Polysorbate 20", AdditiveCategory.THICKENERS_EMULSIFIERS, "Emulsifier", commonFoods = listOf("Flavourings", "Desserts")),
        safeAdditive("433", "Polysorbate 80", AdditiveCategory.THICKENERS_EMULSIFIERS, "Emulsifier", commonFoods = listOf("Ice cream", "Pickles", "Sauces")),
        safeAdditive("435", "Polysorbate 60", AdditiveCategory.THICKENERS_EMULSIFIERS, "Emulsifier", commonFoods = listOf("Whipped toppings", "Cakes")),
        safeAdditive("440", "Pectins", AdditiveCategory.THICKENERS_EMULSIFIERS, "Gelling Agent / Thickener", commonFoods = listOf("Jams", "Fruit jellies", "Yoghurt")),
        safeAdditive("442", "Ammonium Phosphatides", AdditiveCategory.THICKENERS_EMULSIFIERS, "Emulsifier", commonFoods = listOf("Chocolate", "Cocoa products")),
        safeAdditive("445", "Glycerol Esters of Wood Rosin", AdditiveCategory.THICKENERS_EMULSIFIERS, "Stabiliser", commonFoods = listOf("Citrus soft drinks")),
        safeAdditive("450", "Diphosphates", AdditiveCategory.THICKENERS_EMULSIFIERS, "Raising Agent / Mineral Salt", listOf("Pyrophosphates"), commonFoods = listOf("Baking powder", "Sausages", "Processed cheese")),
        safeAdditive("451", "Triphosphates", AdditiveCategory.THICKENERS_EMULSIFIERS, "Mineral Salt / Stabiliser", commonFoods = listOf("Seafood", "Deli meats")),
        safeAdditive("452", "Polyphosphates", AdditiveCategory.THICKENERS_EMULSIFIERS, "Emulsifier / Stabiliser", commonFoods = listOf("Processed cheese", "Ham", "Noodles")),
        safeAdditive("460", "Cellulose", AdditiveCategory.THICKENERS_EMULSIFIERS, "Anti-caking / Bulking Agent", listOf("Microcrystalline cellulose"), commonFoods = listOf("Grated cheese", "GF breads", "Supplements")),
        safeAdditive("461", "Methyl Cellulose", AdditiveCategory.THICKENERS_EMULSIFIERS, "Thickener / Binder", commonFoods = listOf("Plant-based burgers", "GF bakery")),
        safeAdditive("464", "Hydroxypropyl Methyl Cellulose", AdditiveCategory.THICKENERS_EMULSIFIERS, "Thickener / Stabiliser", listOf("HPMC"), commonFoods = listOf("Gluten-free bread", "Capsules")),
        safeAdditive("466", "Carboxymethyl Cellulose", AdditiveCategory.THICKENERS_EMULSIFIERS, "Thickener / Stabiliser", listOf("Cellulose gum", "CMC"), commonFoods = listOf("Ice cream", "Syrups", "GF baking")),
        safeAdditive("470a", "Sodium, Potassium & Calcium Salts of Fatty Acids", AdditiveCategory.THICKENERS_EMULSIFIERS, "Emulsifier / Anti-caking", commonFoods = listOf("Baked goods", "Sweets")),
        safeAdditive("470b", "Magnesium Salts of Fatty Acids", AdditiveCategory.THICKENERS_EMULSIFIERS, "Anti-caking Agent", listOf("Magnesium stearate"), commonFoods = listOf("Mints", "Tablets", "Confectionery")),
        safeAdditive("471", "Mono- and Diglycerides of Fatty Acids", AdditiveCategory.THICKENERS_EMULSIFIERS, "Emulsifier", summary = "Made from vegetable oils or animal fats and glycerol. Completely gluten-free (though often used inside standard wheat bread, the additive itself contains no gluten).", commonFoods = listOf("Margarine", "Ice cream", "Peanut butter", "Breads"), isCommonMyth = true),
        safeAdditive("472a", "Acetic Acid Esters of Mono- & Diglycerides", AdditiveCategory.THICKENERS_EMULSIFIERS, "Emulsifier", commonFoods = listOf("Desserts", "Toppings")),
        safeAdditive("472b", "Lactic Acid Esters of Mono- & Diglycerides", AdditiveCategory.THICKENERS_EMULSIFIERS, "Emulsifier", commonFoods = listOf("Cakes", "Whipped desserts")),
        safeAdditive("472c", "Citric Acid Esters of Mono- & Diglycerides", AdditiveCategory.THICKENERS_EMULSIFIERS, "Emulsifier", commonFoods = listOf("Margarine", "Sausages")),
        safeAdditive("472e", "DATEM", AdditiveCategory.THICKENERS_EMULSIFIERS, "Emulsifier", listOf("Diacetyl tartaric acid esters"), commonFoods = listOf("Breads", "Crackers", "Sauces")),
        safeAdditive("473", "Sucrose Esters of Fatty Acids", AdditiveCategory.THICKENERS_EMULSIFIERS, "Emulsifier", commonFoods = listOf("Canned coffee", "Ice cream")),
        safeAdditive("475", "Polyglycerol Esters of Fatty Acids", AdditiveCategory.THICKENERS_EMULSIFIERS, "Emulsifier", commonFoods = listOf("Cake mixes", "Margarine")),
        safeAdditive("476", "Polyglycerol Polyricinoleate", AdditiveCategory.THICKENERS_EMULSIFIERS, "Emulsifier", listOf("PGPR"), commonFoods = listOf("Chocolate", "Spreads")),
        safeAdditive("481", "Sodium Stearoyl-2-Lactylate", AdditiveCategory.THICKENERS_EMULSIFIERS, "Emulsifier", listOf("SSL"), commonFoods = listOf("Breads", "Waffles", "Crackers")),
        safeAdditive("482", "Calcium Stearoyl-2-Lactylate", AdditiveCategory.THICKENERS_EMULSIFIERS, "Emulsifier", listOf("CSL"), commonFoods = listOf("Bakery items")),
        safeAdditive("491", "Sorbitan Monostearate", AdditiveCategory.THICKENERS_EMULSIFIERS, "Emulsifier", commonFoods = listOf("Yeast", "Icings", "Chocolate coatings")),
        safeAdditive("492", "Sorbitan Tristearate", AdditiveCategory.THICKENERS_EMULSIFIERS, "Emulsifier", commonFoods = listOf("Chocolate", "Confectionery")),

        // =========================================================================
        // 500–599: MINERAL SALTS, RAISING AGENTS & ANTI-CAKING AGENTS
        // =========================================================================
        safeAdditive("500", "Sodium Carbonates", AdditiveCategory.MINERAL_SALTS, "Raising Agent / Acidity Regulator", listOf("Baking soda", "Bicarbonate of soda", "500(ii)"), commonFoods = listOf("Baked goods", "Noodles", "Cocoa")),
        safeAdditive("501", "Potassium Carbonates", AdditiveCategory.MINERAL_SALTS, "Acidity Regulator / Raising Agent", commonFoods = listOf("Cocoa powder", "Noodles")),
        safeAdditive("503", "Ammonium Carbonates", AdditiveCategory.MINERAL_SALTS, "Raising Agent", commonFoods = listOf("Biscuits", "Crackers")),
        safeAdditive("504", "Magnesium Carbonates", AdditiveCategory.MINERAL_SALTS, "Anti-caking Agent", commonFoods = listOf("Table salt", "Seasonings")),
        safeAdditive("507", "Hydrochloric Acid", AdditiveCategory.MINERAL_SALTS, "Acidity Regulator", commonFoods = listOf("Syrups", "Processed foods")),
        safeAdditive("508", "Potassium Chloride", AdditiveCategory.MINERAL_SALTS, "Salt Substitute / Mineral Salt", commonFoods = listOf("Low-sodium salt", "Sports drinks", "Soups")),
        safeAdditive("509", "Calcium Chloride", AdditiveCategory.MINERAL_SALTS, "Firming Agent", commonFoods = listOf("Canned tomatoes", "Pickles", "Tofu", "Cheese")),
        safeAdditive("511", "Magnesium Chloride", AdditiveCategory.MINERAL_SALTS, "Firming Agent", listOf("Tofu", "Electrolyte drinks")),
        safeAdditive("516", "Calcium Sulphate", AdditiveCategory.MINERAL_SALTS, "Firming Agent / Flour Improver", commonFoods = listOf("Tofu", "Canned vegetables", "Breads")),
        safeAdditive("524", "Sodium Hydroxide", AdditiveCategory.MINERAL_SALTS, "Acidity Regulator", commonFoods = listOf("Olives", "Pretzels", "Cocoa")),
        safeAdditive("535", "Sodium Ferrocyanide", AdditiveCategory.MINERAL_SALTS, "Anti-caking Agent", commonFoods = listOf("Table salt")),
        safeAdditive("536", "Potassium Ferrocyanide", AdditiveCategory.MINERAL_SALTS, "Anti-caking Agent", commonFoods = listOf("Table salt")),
        safeAdditive("541", "Sodium Aluminium Phosphate", AdditiveCategory.MINERAL_SALTS, "Raising Agent", commonFoods = listOf("Baking mixes", "Processed cheese")),
        safeAdditive("551", "Silicon Dioxide", AdditiveCategory.MINERAL_SALTS, "Anti-caking Agent", listOf("Silica"), commonFoods = listOf("Spice blends", "Powdered drinks", "Supplements")),
        safeAdditive("552", "Calcium Silicate", AdditiveCategory.MINERAL_SALTS, "Anti-caking Agent", commonFoods = listOf("Salt", "Baking powder")),
        safeAdditive("553b", "Talc", AdditiveCategory.MINERAL_SALTS, "Anti-caking / Glazing Agent", commonFoods = listOf("Chewing gum", "Tablets")),
        safeAdditive("554", "Sodium Aluminosilicate", AdditiveCategory.MINERAL_SALTS, "Anti-caking Agent", commonFoods = listOf("Seasoning sachets", "Coffee whitener")),
        safeAdditive("570", "Fatty Acids / Stearic Acid", AdditiveCategory.MINERAL_SALTS, "Anti-caking / Glazing Agent", commonFoods = listOf("Confectionery", "Tablets")),
        safeAdditive(
            code = "575",
            name = "Glucono Delta-Lactone (GDL)",
            category = AdditiveCategory.MINERAL_SALTS,
            functionLabel = "Acidity Regulator / Coagulant",
            aliases = listOf("GDL", "Glucono-delta-lactone"),
            summary = "An acidifier made from glucose. Even when the starting glucose comes from wheat, Coeliac Australia confirms 575 is highly purified and gluten-free.",
            labelTip = "Confirmed suitable for coeliacs by Coeliac Australia even when derived from wheat.",
            commonFoods = listOf("Silken tofu", "Feta cheese", "Salami", "Cottage cheese"),
            isCommonMyth = true
        ),
        safeAdditive("579", "Ferrous Gluconate", AdditiveCategory.MINERAL_SALTS, "Colour Retention Agent", commonFoods = listOf("Black olives")),

        // =========================================================================
        // 600–699: FLAVOUR ENHANCERS
        // =========================================================================
        safeAdditive(
            code = "620",
            name = "Glutamic Acid",
            category = AdditiveCategory.FLAVOUR_ENHANCERS,
            functionLabel = "Flavour Enhancer",
            summary = "An amino acid naturally found in tomatoes and cheese. Despite sharing a similar root word, glutamic acid has NO chemical relationship to gluten and is completely gluten-free.",
            labelTip = "Common myth: 'Glutamic' does NOT mean gluten. Confirmed gluten-free by Coeliac Australia even if fermented from wheat starch.",
            commonFoods = listOf("Savoury seasonings", "Soups", "Stock cubes"),
            isCommonMyth = true
        ),
        safeAdditive(
            code = "621",
            name = "Monosodium Glutamate (MSG)",
            category = AdditiveCategory.FLAVOUR_ENHANCERS,
            functionLabel = "Flavour Enhancer",
            aliases = listOf("MSG", "Flavour enhancer 621"),
            summary = "The sodium salt of glutamic acid. Despite the similar-sounding name, MSG contains NO gluten and is completely safe for people with coeliac disease—even when fermented from wheat.",
            labelTip = "Coeliac Australia explicitly lists glutamate flavour enhancers (620–625) as gluten-free, even if wheat-derived. Always check other ingredients in the same seasoning packet (like soy sauce or wheat flour).",
            commonFoods = listOf("Chips & crisps", "Instant noodle seasonings", "Stocks & gravies", "Savoury snacks"),
            isCommonMyth = true
        ),
        safeAdditive(
            code = "622",
            name = "Monopotassium Glutamate",
            category = AdditiveCategory.FLAVOUR_ENHANCERS,
            functionLabel = "Flavour Enhancer",
            summary = "Potassium salt of glutamic acid. Completely gluten-free even when produced via wheat fermentation.",
            labelTip = "Confirmed gluten-free by Coeliac Australia (620–625 group).",
            commonFoods = listOf("Low-sodium seasonings", "Soups"),
            isCommonMyth = true
        ),
        safeAdditive(
            code = "623",
            name = "Calcium Diglutamate",
            category = AdditiveCategory.FLAVOUR_ENHANCERS,
            functionLabel = "Flavour Enhancer",
            summary = "Calcium salt of glutamic acid. Completely gluten-free even when wheat-derived.",
            labelTip = "Confirmed gluten-free by Coeliac Australia (620–625 group).",
            commonFoods = listOf("Savoury snacks", "Stocks")
        ),
        safeAdditive(
            code = "624",
            name = "Monoammonium Glutamate",
            category = AdditiveCategory.FLAVOUR_ENHANCERS,
            functionLabel = "Flavour Enhancer",
            summary = "Ammonium salt of glutamic acid. Completely gluten-free.",
            labelTip = "Confirmed gluten-free by Coeliac Australia (620–625 group).",
            commonFoods = listOf("Seasonings", "Condiments")
        ),
        safeAdditive(
            code = "625",
            name = "Magnesium Diglutamate",
            category = AdditiveCategory.FLAVOUR_ENHANCERS,
            functionLabel = "Flavour Enhancer",
            summary = "Magnesium salt of glutamic acid. Completely gluten-free.",
            labelTip = "Confirmed gluten-free by Coeliac Australia (620–625 group).",
            commonFoods = listOf("Savoury mixes")
        ),
        Additive(
            code = "627",
            name = "Disodium Guanylate",
            aliases = listOf("Flavour enhancer 627"),
            category = AdditiveCategory.FLAVOUR_ENHANCERS,
            functionLabel = "Flavour Enhancer",
            risk = GlutenRisk.CHECK_LABEL,
            potentialGlutenSources = listOf("Yeast extract (rarely barley-cultured in imported foods)"),
            summary = "A ribonucleotide flavour enhancer typically produced from tapioca starch, cane sugar, or yeast. Generally gluten-free, though some imported products pair it with barley-derived yeast extract.",
            labelTip = "Safe under AU/NZ PEAL & EU rules when no gluten is declared. Check the allergen summary on imported instant noodles and snacks.",
            commonFoods = listOf("Potato chips", "Instant noodles", "Cup soups", "Seasoning blends")
        ),
        Additive(
            code = "631",
            name = "Disodium Inosinate",
            aliases = listOf("Flavour enhancer 631"),
            category = AdditiveCategory.FLAVOUR_ENHANCERS,
            functionLabel = "Flavour Enhancer",
            risk = GlutenRisk.CHECK_LABEL,
            potentialGlutenSources = listOf("Yeast extract (rarely barley-cultured in imported foods)"),
            summary = "Flavour enhancer produced by bacterial fermentation of sugars (usually tapioca/corn) or from fish/meat. Normally gluten-free, but often accompanies soy sauce or yeast extract.",
            labelTip = "Safe in AU/NZ when no gluten is declared. Check accompanying seasoning ingredients on imported packs.",
            commonFoods = listOf("Crisps & snacks", "Instant noodles", "Stock powders")
        ),
        Additive(
            code = "635",
            name = "Disodium 5'-Ribonucleotides",
            aliases = listOf("Ribonucleotides", "Flavour enhancer 635", "627 + 631 mix"),
            category = AdditiveCategory.FLAVOUR_ENHANCERS,
            functionLabel = "Flavour Enhancer",
            risk = GlutenRisk.CHECK_LABEL,
            potentialGlutenSources = listOf("Yeast extract (rarely barley-cultured in imported foods)"),
            summary = "A 50/50 blend of 627 (disodium guanylate) and 631 (disodium inosinate). Typically gluten-free, though consumers should check imported savoury mixes for accompanying barley yeast extract or wheat.",
            labelTip = "Suitable in AU/NZ if 'Contains: Gluten' is absent. Double-check imported snack and noodle seasoning sachets.",
            commonFoods = listOf("Flavoured chips", "Two-minute noodles", "Gravies", "Crackers")
        ),
        safeAdditive("640", "Glycine", AdditiveCategory.FLAVOUR_ENHANCERS, "Flavour Enhancer", commonFoods = listOf("Beverages", "Processed meats")),

        // =========================================================================
        // 900–999: GLAZING AGENTS, GASES & SWEETENERS
        // =========================================================================
        safeAdditive("900", "Dimethylpolysiloxane", AdditiveCategory.SWEETENERS_GLAZES, "Anti-foaming Agent", commonFoods = listOf("Cooking oils", "Jams", "Juices")),
        safeAdditive("901", "Beeswax", AdditiveCategory.SWEETENERS_GLAZES, "Glazing Agent", commonFoods = listOf("Gummy lollies", "Fruit coatings")),
        safeAdditive("903", "Carnauba Wax", AdditiveCategory.SWEETENERS_GLAZES, "Glazing Agent", commonFoods = listOf("Jelly beans", "Chocolate buttons", "Apples")),
        safeAdditive("904", "Shellac", AdditiveCategory.SWEETENERS_GLAZES, "Glazing Agent", commonFoods = listOf("Shiny sweets", "Chocolate-coated nuts")),
        safeAdditive("920", "L-Cysteine", AdditiveCategory.SWEETENERS_GLAZES, "Flour Treatment Agent", summary = "An amino acid used as a dough conditioner. L-Cysteine itself is gluten-free, though it is frequently found in regular wheat breads and wraps.", commonFoods = listOf("Commercial breads", "Pizza bases", "Wraps")),
        safeAdditive("941", "Nitrogen", AdditiveCategory.SWEETENERS_GLAZES, "Packaging Gas", commonFoods = listOf("Chip packets", "Coffee", "Salads")),
        safeAdditive("942", "Nitrous Oxide", AdditiveCategory.SWEETENERS_GLAZES, "Propellant", commonFoods = listOf("Whipped cream cans")),
        safeAdditive("950", "Acesulfame Potassium", AdditiveCategory.SWEETENERS_GLAZES, "Artificial Sweetener", listOf("Ace-K"), commonFoods = listOf("Diet soft drinks", "Sugar-free yoghurt", "Gum")),
        safeAdditive("951", "Aspartame", AdditiveCategory.SWEETENERS_GLAZES, "Artificial Sweetener", commonFoods = listOf("Diet sodas", "Chewing gum", "Tabletop sweeteners")),
        safeAdditive("952", "Cyclamate", AdditiveCategory.SWEETENERS_GLAZES, "Artificial Sweetener", commonFoods = listOf("Cordials", "Tabletop sweeteners")),
        safeAdditive("953", "Isomalt", AdditiveCategory.SWEETENERS_GLAZES, "Sweetener / Polyol", summary = "Sugar alcohol derived from beet sugar (sucrose). Completely gluten-free despite 'malt' in its name.", commonFoods = listOf("Hard lollies", "Sugar-free mints"), isCommonMyth = true),
        safeAdditive("954", "Saccharin", AdditiveCategory.SWEETENERS_GLAZES, "Artificial Sweetener", commonFoods = listOf("Diet drinks", "Sweetener tablets")),
        safeAdditive("955", "Sucralose", AdditiveCategory.SWEETENERS_GLAZES, "Artificial Sweetener", commonFoods = listOf("Protein powders", "Zero-sugar drinks", "Sauces")),
        safeAdditive("957", "Thaumatin", AdditiveCategory.SWEETENERS_GLAZES, "Natural Sweetener / Flavour", commonFoods = listOf("Chewing gum", "Beverages")),
        safeAdditive("960", "Steviol Glycosides (Stevia)", AdditiveCategory.SWEETENERS_GLAZES, "Natural Sweetener", listOf("Stevia", "960a"), commonFoods = listOf("Naturally sweetened drinks", "Protein bars", "Yoghurt")),
        safeAdditive("961", "Neotame", AdditiveCategory.SWEETENERS_GLAZES, "Artificial Sweetener", commonFoods = listOf("Beverages", "Desserts")),
        safeAdditive(
            code = "965",
            name = "Maltitol",
            category = AdditiveCategory.SWEETENERS_GLAZES,
            functionLabel = "Sweetener / Polyol",
            aliases = listOf("Maltitol syrup", "965(i)", "965(ii)"),
            summary = "A sugar alcohol made by hydrogenating maltose from corn or wheat starch. Despite containing the letters 'malt', Coeliac Australia confirms maltitol (even from wheat) is completely gluten-free.",
            labelTip = "Major myth busted! Maltitol 965 is NOT barley malt and is confirmed gluten-free by Coeliac Australia. Always check the rest of the bar/chocolate for wheat or barley malt extract.",
            commonFoods = listOf("Sugar-free chocolate", "Low-carb protein bars", "Sugar-free lollies"),
            isCommonMyth = true
        ),
        safeAdditive("966", "Lactitol", AdditiveCategory.SWEETENERS_GLAZES, "Sweetener / Polyol", commonFoods = listOf("Low-calorie baked goods", "Chocolate")),
        safeAdditive("967", "Xylitol", AdditiveCategory.SWEETENERS_GLAZES, "Sweetener / Polyol", commonFoods = listOf("Chewing gum", "Mints", "Toothpaste")),
        safeAdditive("968", "Erythritol", AdditiveCategory.SWEETENERS_GLAZES, "Sweetener / Polyol", commonFoods = listOf("Keto snacks", "Low-sugar ice cream", "Drinks")),
        safeAdditive("999", "Quillaia Extract", AdditiveCategory.SWEETENERS_GLAZES, "Foaming Agent", commonFoods = listOf("Ginger beer", "Root beer", "Soft drinks")),

        // =========================================================================
        // 1000–1399: ENZYMES & MISCELLANEOUS ADDITIVES
        // =========================================================================
        Additive(
            code = "1100",
            name = "Alpha-Amylase",
            aliases = listOf("Amylase", "Enzyme 1100", "α-Amylase"),
            category = AdditiveCategory.ENZYMES_MISC,
            functionLabel = "Enzyme / Flour Treatment",
            risk = GlutenRisk.HIGH_RISK,
            potentialGlutenSources = listOf("Malted Barley", "Wheat"),
            summary = "A starch-breaking enzyme used in baking, brewing, and syrups. While often produced by fungi or bacteria, commercial alpha-amylase can also be extracted from malted barley or wheat, or standardised on a wheat flour carrier.",
            labelTip = "Check the allergen declaration carefully. Avoid if derived from barley or wheat, or on imported baked goods without clear gluten-free certification.",
            commonFoods = listOf("Bread & rolls", "Flour mixes", "Brewed beverages", "Syrups")
        ),
        Additive(
            code = "1101",
            name = "Proteases",
            aliases = listOf("Papain", "Bromelain", "Enzyme 1101"),
            category = AdditiveCategory.ENZYMES_MISC,
            functionLabel = "Enzyme / Flavour / Tenderiser",
            risk = GlutenRisk.HIGH_RISK,
            potentialGlutenSources = listOf("Wheat (occasionally as carrier)", "Barley (fermentation media)"),
            summary = "Protein-breaking enzymes (such as papain, bromelain, or fungal protease). The enzymes themselves are gluten-free, but commercial dry preparations used in baking or meat seasoning can occasionally use wheat starch/flour carriers.",
            labelTip = "Check the 'Contains:' statement. Safe when the product is labelled gluten-free or carries no wheat/gluten declaration under PEAL/EU rules.",
            commonFoods = listOf("Meat tenderisers", "Crackers & wafers", "Brewing", "Hydrolysed sauces")
        ),
        Additive(
            code = "1102",
            name = "Glucose Oxidase",
            aliases = listOf("Enzyme 1102"),
            category = AdditiveCategory.ENZYMES_MISC,
            functionLabel = "Antioxidant Enzyme",
            risk = GlutenRisk.CHECK_LABEL,
            potentialGlutenSources = listOf("Wheat (occasional enzyme carrier in bakery)"),
            summary = "Microbial enzyme used as an oxygen scavenger and dough improver. Usually gluten-free, though bakery enzyme blends may occasionally use a wheat carrier.",
            labelTip = "Safe if no wheat/gluten is declared on the pack. Verify on imported baked products.",
            commonFoods = listOf("Packaged breads", "Mayonnaise", "Beverages")
        ),
        Additive(
            code = "1104",
            name = "Lipases",
            aliases = listOf("Enzyme 1104"),
            category = AdditiveCategory.ENZYMES_MISC,
            functionLabel = "Flavour / Dairy Enzyme",
            risk = GlutenRisk.CHECK_LABEL,
            potentialGlutenSources = listOf("Cereal carriers (rare)"),
            summary = "Fat-splitting enzyme used in cheese ripening and baking. Generally gluten-free, though verify enzyme blends in baked goods.",
            labelTip = "Generally safe; check allergen summary statement for wheat or gluten.",
            commonFoods = listOf("Aged cheeses", "Baked goods")
        ),
        safeAdditive("1105", "Lysozyme", AdditiveCategory.ENZYMES_MISC, "Preservative Enzyme", summary = "Antimicrobial enzyme derived from egg white. Completely gluten-free (contains egg allergen, not gluten).", commonFoods = listOf("Hard cheeses", "Wine")),
        safeAdditive(
            code = "1200",
            name = "Polydextrose",
            category = AdditiveCategory.ENZYMES_MISC,
            functionLabel = "Bulking Agent / Soluble Fibre",
            summary = "Synthesised from dextrose (glucose), sorbitol, and citric acid. Even when sourced from wheat glucose, polydextrose is highly processed and gluten-free.",
            labelTip = "Gluten-free additive; commonly used in low-sugar and gluten-free protein bars.",
            commonFoods = listOf("Protein bars", "Low-sugar ice cream", "Baked goods"),
            isCommonMyth = true
        ),
        safeAdditive("1201", "Polyvinylpyrrolidone (PVP)", AdditiveCategory.ENZYMES_MISC, "Stabiliser / Clarifier", commonFoods = listOf("Tablets", "Wine", "Vinegar")),
        safeAdditive("1202", "Polyvinylpolypyrrolidone (PVPP)", AdditiveCategory.ENZYMES_MISC, "Clarifying Agent", commonFoods = listOf("Wine", "Fruit juices")),
        safeAdditive("1204", "Pullulan", AdditiveCategory.ENZYMES_MISC, "Glazing / Film Agent", commonFoods = listOf("Breath strips", "Capsules")),

        // =========================================================================
        // 1400–1452: MODIFIED STARCHES & DEXTRINS (PRIMARY GLUTEN WATCH LIST)
        // =========================================================================
        starchAdditive(
            code = "1400",
            name = "Dextrin (Roasted Starch)",
            aliases = listOf("White dextrin", "Yellow dextrin", "British gum"),
            commonFoods = listOf("Coated nuts", "Seasoning mixes", "Crisps", "Instant soups", "Gravies")
        ),
        starchAdditive(
            code = "1401",
            name = "Acid-Treated Starch",
            aliases = listOf("Acid-modified starch"),
            commonFoods = listOf("Gummy lollies", "Jelly sweets", "Sauces", "Desserts")
        ),
        starchAdditive(
            code = "1402",
            name = "Alkaline-Treated Starch",
            commonFoods = listOf("Sauces", "Thickened soups", "Bakery fillings")
        ),
        starchAdditive(
            code = "1403",
            name = "Bleached Starch",
            commonFoods = listOf("Batter mixes", "Confectionery", "Instant puddings")
        ),
        starchAdditive(
            code = "1404",
            name = "Oxidised Starch",
            aliases = listOf("Oxidized starch"),
            commonFoods = listOf("Coated snacks", "Battered foods", "Dairy desserts", "Soups")
        ),
        starchAdditive(
            code = "1405",
            name = "Enzyme-Treated Starch",
            aliases = listOf("Maltodextrin-type modified starch"),
            commonFoods = listOf("Instant sauces", "Dry soup mixes", "Flavourings")
        ),
        starchAdditive(
            code = "1410",
            name = "Monostarch Phosphate",
            commonFoods = listOf("Frozen meals", "Pies & fillings", "Gravies")
        ),
        starchAdditive(
            code = "1412",
            name = "Distarch Phosphate",
            commonFoods = listOf("Sauces", "Canned soups", "Processed meats", "Sausages")
        ),
        starchAdditive(
            code = "1413",
            name = "Phosphated Distarch Phosphate",
            commonFoods = listOf("Frozen sauces", "Mayonnaise", "Custards", "Baby food")
        ),
        starchAdditive(
            code = "1414",
            name = "Acetylated Distarch Phosphate",
            commonFoods = listOf("Yoghurt", "Pasta sauces", "Gravies", "Frozen pies", "Deli meats")
        ),
        starchAdditive(
            code = "1420",
            name = "Starch Acetate",
            aliases = listOf("Acetylated starch"),
            commonFoods = listOf("Instant noodles", "Frozen dinners", "Fruit fillings", "Confectionery")
        ),
        starchAdditive(
            code = "1422",
            name = "Acetylated Distarch Adipate",
            commonFoods = listOf("Tomato & BBQ sauces", "Yoghurt", "Gravies", "Salad dressings", "Ready meals")
        ),
        starchAdditive(
            code = "1440",
            name = "Hydroxypropyl Starch",
            commonFoods = listOf("Mayonnaise", "Dressings", "Frozen desserts", "Noodles")
        ),
        starchAdditive(
            code = "1442",
            name = "Hydroxypropyl Distarch Phosphate",
            commonFoods = listOf("Yoghurt", "Custard", "Stir-fry sauces", "Creamy soups", "Ice cream")
        ),
        starchAdditive(
            code = "1450",
            name = "Starch Sodium Octenyl Succinate",
            aliases = listOf("OSA starch"),
            commonFoods = listOf("Soft drinks (flavour emulsions)", "Salad dressings", "Beverage powders", "Baby food")
        ),
        starchAdditive(
            code = "1451",
            name = "Acetylated Oxidised Starch",
            aliases = listOf("Acetylated oxidized starch"),
            commonFoods = listOf("Soft confectionery", "Jellies", "Snack coatings")
        ),
        starchAdditive(
            code = "1452",
            name = "Starch Aluminium Octenyl Succinate",
            aliases = listOf("Starch aluminum octenyl succinate"),
            commonFoods = listOf("Vitamin supplements", "Powdered mixes")
        ),

        // =========================================================================
        // 1500–1599: CARRIERS & SOLVENTS
        // =========================================================================
        safeAdditive("1505", "Triethyl Citrate", AdditiveCategory.CARRIERS_SOLVENTS, "Foam Stabiliser / Carrier", commonFoods = listOf("Dried egg white", "Flavourings")),
        safeAdditive("1518", "Glyceryl Triacetate (Triacetin)", AdditiveCategory.CARRIERS_SOLVENTS, "Humectant / Flavour Carrier", commonFoods = listOf("Chewing gum", "Essences", "Sweets")),
        safeAdditive("1520", "Propylene Glycol", AdditiveCategory.CARRIERS_SOLVENTS, "Humectant / Flavour Carrier", commonFoods = listOf("Food colouring", "Vanilla essence", "Icings")),
        safeAdditive("1521", "Polyethylene Glycol", AdditiveCategory.CARRIERS_SOLVENTS, "Anti-foaming / Glazing Agent", commonFoods = listOf("Sweetener tablets", "Supplements"))
    ).sortedWith(compareBy<Additive> { it.numericSortKey }.thenBy { it.code })
}
