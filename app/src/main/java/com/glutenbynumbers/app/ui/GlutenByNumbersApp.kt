package com.glutenbynumbers.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.glutenbynumbers.app.ui.components.AdditiveDetailSheet
import com.glutenbynumbers.app.ui.screens.LabelGuideScreen
import com.glutenbynumbers.app.ui.screens.LookupScreen
import com.glutenbynumbers.app.ui.screens.ScanScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlutenByNumbersApp(
    viewModel: GlutenByNumbersViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                ),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tag,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier
                                    .padding(6.dp)
                                    .size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Gluten By Numbers",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
                            )
                            Text(
                                text = "INS & E-Number Gluten Checker",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                AppDestination.entries.forEach { destination ->
                    val icon = when (destination) {
                        AppDestination.LOOKUP -> Icons.Rounded.Numbers
                        AppDestination.SCAN -> Icons.Rounded.DocumentScanner
                        AppDestination.GUIDE -> Icons.AutoMirrored.Rounded.MenuBook
                    }
                    NavigationBarItem(
                        selected = state.currentDestination == destination,
                        onClick = { viewModel.selectDestination(destination) },
                        icon = { Icon(imageVector = icon, contentDescription = destination.label) },
                        label = { Text(destination.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        when (state.currentDestination) {
            AppDestination.LOOKUP -> LookupScreen(
                state = state,
                onSearchQueryChange = viewModel::onSearchQueryChange,
                onFilterSelected = viewModel::onFilterSelected,
                onCategorySelected = viewModel::onCategorySelected,
                onToggleSort = viewModel::toggleSortOrder,
                onClearFilters = viewModel::clearFilters,
                onAdditiveClick = viewModel::openAdditiveDetail,
                onToggleBookmark = viewModel::toggleBookmark,
                modifier = Modifier.padding(innerPadding)
            )

            AppDestination.SCAN -> ScanScreen(
                state = state,
                onLiveOcrText = viewModel::onLiveOcrText,
                onPhotoOcrStarted = viewModel::onPhotoOcrStarted,
                onPhotoOcrComplete = viewModel::onPhotoOcrComplete,
                onScanError = viewModel::onScanError,
                onTogglePaused = viewModel::toggleScanPaused,
                onToggleTorch = viewModel::toggleTorch,
                onClearScan = viewModel::clearScanResults,
                onAdditiveClick = viewModel::openAdditiveDetail,
                onToggleBookmark = viewModel::toggleBookmark,
                modifier = Modifier.padding(innerPadding)
            )

            AppDestination.GUIDE -> LabelGuideScreen(
                onOpenCode = viewModel::openAdditiveByCode,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }

    state.selectedAdditive?.let { selected ->
        AdditiveDetailSheet(
            additive = selected,
            isBookmarked = selected.code in state.savedCodes,
            onToggleBookmark = { viewModel.toggleBookmark(selected.code) },
            onDismiss = viewModel::dismissAdditiveDetail
        )
    }
}
