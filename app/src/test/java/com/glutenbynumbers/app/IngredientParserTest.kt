package com.glutenbynumbers.app

import com.glutenbynumbers.app.data.AdditiveRepository
import com.glutenbynumbers.app.data.IngredientParser
import com.glutenbynumbers.app.model.GlutenRisk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IngredientParserTest {

    private val repository = AdditiveRepository()

    @Test
    fun parsesMixedIngredientLabelAndPrioritizesHighestRisk() {
        val label = "Water, Sugar, Thickener (1422, 415), Colour (E150d), Preservative (INS 234), Flavour Enhancer (621)"
        val result = IngredientParser.analyze(label, repository)

        assertEquals(GlutenRisk.HIGH_RISK, result.overallRisk)
        assertEquals(setOf("234", "1422", "150d", "415", "621"), result.matchedAdditives.map { it.code }.toSet())
        // High risk items should be sorted before CHECK_LABEL and GLUTEN_FREE
        assertEquals(GlutenRisk.HIGH_RISK, result.matchedAdditives.first().risk)
        assertTrue(result.unknownCodes.isEmpty())
    }

    @Test
    fun ignoresWeightsVolumesPercentagesAndYears() {
        val label = "Net 250 g, Energy 500 kJ, 100% Natural, Best before 2026, Emulsifier (322), Acid (330)"
        val result = IngredientParser.analyze(label, repository)

        assertEquals(GlutenRisk.GLUTEN_FREE, result.overallRisk)
        assertEquals(listOf("322", "330"), result.matchedAdditives.map { it.code })
        assertTrue(result.unknownCodes.isEmpty())
    }

    @Test
    fun detectsExplicitGlutenGrainsWithoutFalsePositiveOnGlutenFreeClaim() {
        val safeClaim = "Gluten-free chocolate bar, Sweetener (965), Emulsifier (322)"
        val safeResult = IngredientParser.analyze(safeClaim, repository)
        assertTrue(safeResult.explicitGrainMentions.isEmpty())
        assertEquals(GlutenRisk.GLUTEN_FREE, safeResult.overallRisk)

        val riskyLabel = "Barley malt extract, Salt, Colour (150a)"
        val riskyResult = IngredientParser.analyze(riskyLabel, repository)
        assertTrue(riskyResult.explicitGrainMentions.containsAll(listOf("barley", "malt")))
        assertEquals(GlutenRisk.HIGH_RISK, riskyResult.overallRisk)
    }

    @Test
    fun flagsUnknownAdditiveNumbersForVerification() {
        val result = IngredientParser.analyze("Additives: 330, 998", repository)
        assertEquals(listOf("330"), result.matchedAdditives.map { it.code })
        assertEquals(listOf("998"), result.unknownCodes)
        assertEquals(GlutenRisk.CHECK_LABEL, result.overallRisk)
    }

    @Test
    fun emptyInputReturnsNullOverallRisk() {
        val result = IngredientParser.analyze("   ", repository)
        assertNull(result.overallRisk)
        assertEquals(0, result.totalDetected)
    }
}
