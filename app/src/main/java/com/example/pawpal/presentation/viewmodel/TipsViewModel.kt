package com.example.pawpal.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawpal.domain.model.Tip
import com.example.pawpal.domain.repository.TipsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface TipsUiState {

    data object Loading : TipsUiState

    data object Empty : TipsUiState

    data class Success(
        val items: List<Tip>,
        val fromCache: Boolean
    ) : TipsUiState

    data class Error(
        val message: String
    ) : TipsUiState
}

class TipsViewModel(
    private val repository: TipsRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<TipsUiState>(TipsUiState.Loading)

    val uiState = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadTips()
    }

    fun loadTips() {

        loadJob?.cancel()

        loadJob = viewModelScope.launch {

            _uiState.value = TipsUiState.Loading

            try {

                val result = repository.getItems()

                _uiState.value = if (result.items.isEmpty()) {
                    TipsUiState.Empty
                } else {
                    TipsUiState.Success(
                        result.items,
                        result.fromCache
                    )
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = TipsUiState.Error(
                    e.message ?: "Unable to load pet care tips"
                )
            }
        }
    }
}
