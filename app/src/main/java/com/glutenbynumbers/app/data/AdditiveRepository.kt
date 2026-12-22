package com.glutenbynumbers.app.data

import com.glutenbynumbers.app.model.Additive
import com.glutenbynumbers.app.model.AdditiveCategory
import com.glutenbynumbers.app.model.GlutenRisk

enum class QuickFilter(val label: String) {
    ALL("All"),
    HIGH_RISK("High Risk"),
    CHECK_LABEL("Check Label"),
    GLUTEN_FREE("Gluten-Free"),
    MYTHS_BUSTED("Myths Busted"),
    SAVED("Saved")
}

class AdditiveRepository(
    private val additives: List<Additive> = AdditiveDatabase.allAdditives
) {
    private val byNormalizedCode: Map<String, Additive> =
        additives.associateBy { normalizeCode(it.code) }

    fun getAll(): List<Additive> = additives

    fun findByCode(rawCode: String): Additive? =
        byNormalizedCode[normalizeCode(rawCode)]

    fun countByRisk(risk: GlutenRisk): Int =
        additives.count { it.risk == risk }

    fun search(
        query: String,
        filter: QuickFilter = QuickFilter.ALL,
        category: AdditiveCategory? = null,
        savedCodes: Set<String> = emptySet(),
        sortByRiskFirst: Boolean = false
    ): List<Additive> {
        val trimmed = query.trim()
        val normalizedQueryCode = normalizeCode(trimmed)
        val lowerQuery = trimmed.lowercase()

        val filtered = additives.filter { item ->
            val matchesFilter = when (filter) {
                QuickFilter.ALL -> true
                QuickFilter.HIGH_RISK -> item.risk == GlutenRisk.HIGH_RISK
                QuickFilter.CHECK_LABEL -> item.risk == GlutenRisk.CHECK_LABEL
                QuickFilter.GLUTEN_FREE -> item.risk == GlutenRisk.GLUTEN_FREE
                QuickFilter.MYTHS_BUSTED -> item.isCommonMyth
                QuickFilter.SAVED -> item.code in savedCodes
            }
            if (!matchesFilter) return@filter false

            if (category != null && item.category != category) return@filter false

            if (trimmed.isEmpty()) return@filter true

            val codeNorm = normalizeCode(item.code)
            codeNorm.contains(normalizedQueryCode) ||
                item.eCode.lowercase().contains(lowerQuery) ||
                item.name.lowercase().contains(lowerQuery) ||
                item.functionLabel.lowercase().contains(lowerQuery) ||
                item.aliases.any { it.lowercase().contains(lowerQuery) } ||
                item.potentialGlutenSources.any { it.lowercase().contains(lowerQuery) }
        }

        if (trimmed.isNotEmpty()) {
            // Rank exact code match first, then code prefix match, then risk/numerical order.
            return filtered.sortedWith(
                compareBy<Additive>(
                    { normalizeCode(it.code) != normalizedQueryCode },
                    { !normalizeCode(it.code).startsWith(normalizedQueryCode) },
                    { if (sortByRiskFirst) it.risk.sortPriority else 0 },
                    { it.numericSortKey },
                    { it.code }
                )
            )
        }

        return if (sortByRiskFirst) {
            filtered.sortedWith(
                compareBy<Additive>({ it.risk.sortPriority }, { it.numericSortKey }, { it.code })
            )
        } else {
            filtered
        }
    }

    companion object {
        /**
         * Normalises user input such as "E 1422", "INS-1422", "e150d", or "1422" -> "1422" / "150d".
         */
        fun normalizeCode(raw: String): String {
            return raw.trim()
                .lowercase()
                .replace(Regex("^(ins|e)[\\s-]*"), "")
                .replace(Regex("[\\s()-]+"), "")
        }
    }
}
