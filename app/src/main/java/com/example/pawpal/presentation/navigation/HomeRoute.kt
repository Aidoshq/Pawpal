package com.example.pawpal.presentation.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pawpal.presentation.screen.HomeScreen
import com.example.pawpal.presentation.viewmodel.HomeViewModel

@Composable
fun HomeRoute(
    homeViewModel: HomeViewModel,
    onPetClick: (String) -> Unit,
    onAddPetClick: () -> Unit,
    onTipsClick: () -> Unit,
    onNearMeClick: () -> Unit
) {
    val uiState by homeViewModel.uiState
        .collectAsStateWithLifecycle()

    HomeScreen(
        uiState = uiState,
        onPetClick = onPetClick,
        onAddPetClick = onAddPetClick,
        onTipsClick = onTipsClick,
        onNearMeClick = onNearMeClick,
        onSearchChange = homeViewModel::onSearchChange,
        onTypeSelected = homeViewModel::onTypeSelected,
        onSortClick = homeViewModel::onSortClick,
        onRetry = homeViewModel::retryAfterError,
        onSimulateError = homeViewModel::simulateError
    )
}
