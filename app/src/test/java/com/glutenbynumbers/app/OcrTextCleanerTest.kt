package com.glutenbynumbers.app

import com.glutenbynumbers.app.data.AdditiveRepository
import com.glutenbynumbers.app.data.IngredientParser
import com.glutenbynumbers.app.model.GlutenRisk
import com.glutenbynumbers.app.ocr.OcrTextCleaner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OcrTextCleanerTest {

    private val repository = AdditiveRepository()

    @Test
    fun repairsCommonOcrDigitConfusionsInAdditiveCodes() {
        val noisy = "Thickeners (l422, I4OO), Colour (E15Od), Preservative (2O2), Flavour (62l)"
        val cleaned = OcrTextCleaner.clean(noisy)

        assertEquals(
            "Thickeners (1422, 1400), Colour (E150d), Preservative (202), Flavour (621)",
            cleaned
        )
    }

    @Test
    fun preservesNormalEnglishWordsContainingOAndIAndL() {
        val label = "Sunflower OIL, Milk, Corn, Oats, Wheat, Salt, Malt, Water"
        val cleaned = OcrTextCleaner.clean(label)

        assertEquals(label, cleaned)
    }

    @Test
    fun cleanedOcrTextFlowsIntoIngredientParserAccurately() {
        val noisyScan = """
            INGREDIENTS: Water, Sugar,
            Modified Starch (l442),
            Colour (15Od), Preservative (234),
            Flavour Enhancer (62l)
        """.trimIndent()

        val cleaned = OcrTextCleaner.clean(noisyScan)
        val result = IngredientParser.analyze(cleaned, repository)

        assertEquals(GlutenRisk.HIGH_RISK, result.overallRisk)
        assertTrue(result.matchedAdditives.map { it.code }.containsAll(listOf("234", "1442", "150d", "621")))
    }
}
