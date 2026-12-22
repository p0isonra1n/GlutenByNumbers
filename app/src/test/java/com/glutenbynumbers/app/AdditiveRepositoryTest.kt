package com.glutenbynumbers.app

import com.glutenbynumbers.app.data.AdditiveDatabase
import com.glutenbynumbers.app.data.AdditiveRepository
import com.glutenbynumbers.app.data.QuickFilter
import com.glutenbynumbers.app.model.AdditiveCategory
import com.glutenbynumbers.app.model.GlutenRisk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AdditiveRepositoryTest {

    private val repository = AdditiveRepository()

    @Test
    fun databaseHasNoDuplicateCodes() {
        val codes = AdditiveDatabase.allAdditives.map { AdditiveRepository.normalizeCode(it.code) }
        assertEquals(codes.size, codes.toSet().size)
    }

    @Test
    fun coeliacAustraliaWatchlistNumbersAreFlaggedHighRisk() {
        val mustBeHighRisk = listOf(
            "234", "1100", "1101",
            "1400", "1401", "1402", "1403", "1404", "1405",
            "1410", "1412", "1413", "1414", "1420", "1422",
            "1440", "1442", "1450", "1451", "1452"
        )
        mustBeHighRisk.forEach { code ->
            val additive = repository.findByCode(code)
            assertNotNull("Expected additive $code to exist", additive)
            assertEquals("Expected $code to be HIGH_RISK", GlutenRisk.HIGH_RISK, additive!!.risk)
        }
    }

    @Test
    fun commonGlutenMythsAreClassifiedGlutenFree() {
        val safeMyths = listOf("620", "621", "622", "965", "420", "575", "953", "1200")
        safeMyths.forEach { code ->
            val additive = repository.findByCode(code)
            assertNotNull("Expected additive $code to exist", additive)
            assertEquals("Expected $code to be GLUTEN_FREE", GlutenRisk.GLUTEN_FREE, additive!!.risk)
            assertTrue("Expected $code to be marked as common myth", additive.isCommonMyth)
        }
    }

    @Test
    fun codeNormalizationHandlesEAndInsPrefixes() {
        assertEquals("1422", repository.findByCode("E1422")?.code)
        assertEquals("1422", repository.findByCode("e 1422")?.code)
        assertEquals("234", repository.findByCode("INS-234")?.code)
        assertEquals("150d", repository.findByCode("E150D")?.code)
    }

    @Test
    fun searchRanksExactCodeMatchFirst() {
        val results = repository.search("142")
        assertTrue(results.isNotEmpty())
        assertEquals("142", results.first().code)
    }

    @Test
    fun searchMatchesByNameAndAlias() {
        val msgResults = repository.search("MSG")
        assertTrue(msgResults.any { it.code == "621" })

        val dextrinResults = repository.search("dextrin")
        assertTrue(dextrinResults.any { it.code == "1400" })
    }

    @Test
    fun filtersAndCategoriesWorkTogether() {
        val starches = repository.search(
            query = "",
            filter = QuickFilter.HIGH_RISK,
            category = AdditiveCategory.MODIFIED_STARCHES
        )
        assertTrue(starches.size >= 15)
        assertTrue(starches.all { it.category == AdditiveCategory.MODIFIED_STARCHES })

        val saved = repository.search(
            query = "",
            filter = QuickFilter.SAVED,
            savedCodes = setOf("234", "1422")
        )
        assertEquals(setOf("234", "1422"), saved.map { it.code }.toSet())
    }
}
