package com.glutenbynumbers.app.data

import com.glutenbynumbers.app.model.Additive
import com.glutenbynumbers.app.model.GlutenRisk

data class BatchCheckResult(
    val matchedAdditives: List<Additive>,
    val unknownCodes: List<String>,
    val explicitGrainMentions: List<String>,
    val overallRisk: GlutenRisk?
) {
    val totalDetected: Int
        get() = matchedAdditives.size + unknownCodes.size
}

/**
 * Extracts additive codes (100–1599, with optional E/INS prefixes and letter suffixes like 150d or 472e)
 * from comma-separated numbers or pasted supermarket ingredient lists, plus detects explicit gluten grain words.
 */
object IngredientParser {

    // Matches tokens like: E1422, E-150d, INS 234, 1442, 472e, 160a, 621
    private val additiveTokenRegex = Regex(
        pattern = """(?i)(?<![A-Za-z0-9])(?:(?:INS|E)[\s-]?)?([1-9]\d{2,3}[a-f]?)(?![A-Za-z0-9])"""
    )

    private val glutenGrainKeywords = listOf(
        "wheat",
        "barley",
        "rye",
        "oats",
        "spelt",
        "triticale",
        "kamut",
        "semolina",
        "couscous",
        "malt",
        "gluten"
    )

    fun analyze(input: String, repository: AdditiveRepository): BatchCheckResult {
        if (input.isBlank()) {
            return BatchCheckResult(
                matchedAdditives = emptyList(),
                unknownCodes = emptyList(),
                explicitGrainMentions = emptyList(),
                overallRisk = null
            )
        }

        val seenNormalized = LinkedHashSet<String>()
        val matched = mutableListOf<Additive>()
        val unknown = mutableListOf<String>()

        additiveTokenRegex.findAll(input).forEach { match ->
            val rawCode = match.groupValues[1]
            val numericPart = rawCode.takeWhile { it.isDigit() }.toIntOrNull() ?: return@forEach

            // Valid food additive INS/E numbers fall within 100..1599.
            // Ignore obvious years or quantities outside the additive numbering range.
            if (numericPart !in 100..1599) return@forEach

            // Skip numbers immediately followed by measurement units (e.g. "250 g", "500 ml", "100%")
            val endIndex = match.range.last + 1
            val trailing = input.substring(endIndex).take(8)
            if (Regex("""(?i)^\s*(?:mg|ml|kj|kcal|kg|g|%)(?![a-z])""").containsMatchIn(trailing)) {
                return@forEach
            }

            val normalized = AdditiveRepository.normalizeCode(rawCode)
            if (!seenNormalized.add(normalized)) return@forEach

            val found = repository.findByCode(normalized)
            if (found != null) {
                matched.add(found)
            } else {
                unknown.add(normalized)
            }
        }

        // Ignore explicit "gluten-free" / "gluten free" / "no gluten" claims when scanning for gluten grain mentions.
        val cleanedForGrainScan = input.lowercase()
            .replace(Regex("""\b(?:gluten[\s-]?free|no\s+gluten|free\s+from\s+gluten)\b"""), " ")

        val grainMentions = glutenGrainKeywords.filter { keyword ->
            Regex("""(?i)\b${Regex.escape(keyword)}\b""").containsMatchIn(cleanedForGrainScan)
        }

        // Sort matched additives with highest risk first so dangerous numbers appear at the top.
        val sortedMatched = matched.sortedWith(
            compareBy<Additive>({ it.risk.sortPriority }, { it.numericSortKey }, { it.code })
        )

        val overallRisk = when {
            grainMentions.isNotEmpty() -> GlutenRisk.HIGH_RISK
            sortedMatched.any { it.risk == GlutenRisk.HIGH_RISK } -> GlutenRisk.HIGH_RISK
            sortedMatched.any { it.risk == GlutenRisk.CHECK_LABEL } || unknown.isNotEmpty() -> GlutenRisk.CHECK_LABEL
            sortedMatched.isNotEmpty() -> GlutenRisk.GLUTEN_FREE
            else -> null
        }

        return BatchCheckResult(
            matchedAdditives = sortedMatched,
            unknownCodes = unknown,
            explicitGrainMentions = grainMentions,
            overallRisk = overallRisk
        )
    }
}
