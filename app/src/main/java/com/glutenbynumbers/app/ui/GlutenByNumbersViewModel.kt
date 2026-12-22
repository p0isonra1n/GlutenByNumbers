package com.glutenbynumbers.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.glutenbynumbers.app.data.AdditiveRepository
import com.glutenbynumbers.app.data.BatchCheckResult
import com.glutenbynumbers.app.data.BookmarkStore
import com.glutenbynumbers.app.data.IngredientParser
import com.glutenbynumbers.app.data.QuickFilter
import com.glutenbynumbers.app.model.Additive
import com.glutenbynumbers.app.model.AdditiveCategory
import com.glutenbynumbers.app.model.GlutenRisk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AppDestination(val label: String) {
    LOOKUP("Numbers"),
    SCAN("Scan"),
    GUIDE("Guide")
}

data class GlutenByNumbersUiState(
    val currentDestination: AppDestination = AppDestination.LOOKUP,
    val searchQuery: String = "",
    val selectedFilter: QuickFilter = QuickFilter.ALL,
    val selectedCategory: AdditiveCategory? = null,
    val sortByRiskFirst: Boolean = true,
    val filteredAdditives: List<Additive> = emptyList(),
    val highRiskCount: Int = 0,
    val checkLabelCount: Int = 0,
    val glutenFreeCount: Int = 0,
    val totalCount: Int = 0,
    val savedCodes: Set<String> = emptySet(),
    val selectedAdditive: Additive? = null,
    val scannedText: String = "",
    val scanResult: BatchCheckResult = BatchCheckResult(emptyList(), emptyList(), emptyList(), null),
    val isScanPaused: Boolean = false,
    val isTorchEnabled: Boolean = false,
    val isProcessingPhoto: Boolean = false,
    val scanError: String? = null
)

class GlutenByNumbersViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AdditiveRepository()
    private val bookmarkStore = BookmarkStore(application)

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<GlutenByNumbersUiState> = _uiState.asStateFlow()

    private fun createInitialState(): GlutenByNumbersUiState {
        val saved = bookmarkStore.loadSavedCodes()
        val initialList = repository.search(
            query = "",
            filter = QuickFilter.ALL,
            category = null,
            savedCodes = saved,
            sortByRiskFirst = true
        )
        return GlutenByNumbersUiState(
            filteredAdditives = initialList,
            highRiskCount = repository.countByRisk(GlutenRisk.HIGH_RISK),
            checkLabelCount = repository.countByRisk(GlutenRisk.CHECK_LABEL),
            glutenFreeCount = repository.countByRisk(GlutenRisk.GLUTEN_FREE),
            totalCount = repository.getAll().size,
            savedCodes = saved
        )
    }

    fun selectDestination(destination: AppDestination) {
        _uiState.update { state ->
            // Turn off torch automatically when navigating away from the scanner.
            val torch = if (destination == AppDestination.SCAN) state.isTorchEnabled else false
            state.copy(currentDestination = destination, isTorchEnabled = torch)
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            state.copy(searchQuery = query).recomputeFiltered()
        }
    }

    fun onFilterSelected(filter: QuickFilter) {
        _uiState.update { state ->
            val next = if (state.selectedFilter == filter && filter != QuickFilter.ALL) {
                QuickFilter.ALL
            } else {
                filter
            }
            state.copy(selectedFilter = next).recomputeFiltered()
        }
    }

    fun onCategorySelected(category: AdditiveCategory?) {
        _uiState.update { state ->
            val next = if (state.selectedCategory == category) null else category
            state.copy(selectedCategory = next).recomputeFiltered()
        }
    }

    fun toggleSortOrder() {
        _uiState.update { state ->
            state.copy(sortByRiskFirst = !state.sortByRiskFirst).recomputeFiltered()
        }
    }

    fun clearFilters() {
        _uiState.update { state ->
            state.copy(
                searchQuery = "",
                selectedFilter = QuickFilter.ALL,
                selectedCategory = null
            ).recomputeFiltered()
        }
    }

    fun openAdditiveDetail(additive: Additive) {
        _uiState.update { it.copy(selectedAdditive = additive) }
    }

    fun openAdditiveByCode(code: String) {
        repository.findByCode(code)?.let { found ->
            _uiState.update { it.copy(selectedAdditive = found) }
        }
    }

    fun dismissAdditiveDetail() {
        _uiState.update { it.copy(selectedAdditive = null) }
    }

    fun toggleBookmark(code: String) {
        _uiState.update { state ->
            val updated = if (code in state.savedCodes) {
                state.savedCodes - code
            } else {
                state.savedCodes + code
            }
            bookmarkStore.saveCodes(updated)
            state.copy(savedCodes = updated).recomputeFiltered()
        }
    }

    fun onLiveOcrText(cleanedText: String) {
        if (cleanedText.isBlank()) return
        val parsed = IngredientParser.analyze(cleanedText, repository)
        val hasFindings = parsed.totalDetected > 0 || parsed.explicitGrainMentions.isNotEmpty()

        _uiState.update { state ->
            val alreadyHasFindings =
                state.scanResult.totalDetected > 0 || state.scanResult.explicitGrainMentions.isNotEmpty()

            // Avoid wiping stable findings if a single intermediate camera frame is blurry.
            if (!hasFindings && alreadyHasFindings) {
                state.copy(scanError = null)
            } else {
                state.copy(
                    scannedText = cleanedText,
                    scanResult = parsed,
                    scanError = null
                )
            }
        }
    }

    fun onPhotoOcrStarted() {
        _uiState.update { it.copy(isProcessingPhoto = true, scanError = null) }
    }

    fun onPhotoOcrComplete(cleanedText: String) {
        val parsed = IngredientParser.analyze(cleanedText, repository)
        _uiState.update { state ->
            state.copy(
                scannedText = cleanedText,
                scanResult = parsed,
                isScanPaused = true,
                isProcessingPhoto = false,
                scanError = if (cleanedText.isBlank()) "No readable text found in that photo. Try a sharper, closer shot of the ingredient panel." else null
            )
        }
    }

    fun onScanError(message: String) {
        _uiState.update { it.copy(isProcessingPhoto = false, scanError = message) }
    }

    fun toggleScanPaused() {
        _uiState.update { it.copy(isScanPaused = !it.isScanPaused, scanError = null) }
    }

    fun toggleTorch() {
        _uiState.update { it.copy(isTorchEnabled = !it.isTorchEnabled) }
    }

    fun clearScanResults() {
        _uiState.update {
            it.copy(
                scannedText = "",
                scanResult = BatchCheckResult(emptyList(), emptyList(), emptyList(), null),
                isScanPaused = false,
                scanError = null
            )
        }
    }

    private fun GlutenByNumbersUiState.recomputeFiltered(): GlutenByNumbersUiState {
        return copy(
            filteredAdditives = repository.search(
                query = searchQuery,
                filter = selectedFilter,
                category = selectedCategory,
                savedCodes = savedCodes,
                sortByRiskFirst = sortByRiskFirst
            )
        )
    }
}
