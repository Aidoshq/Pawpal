package com.example.pawpal.presentation.viewmodel

import com.example.pawpal.domain.model.pets

import android.util.Log
import com.example.pawpal.domain.repository.SettingsRepository
import com.example.pawpal.domain.usecase.AddPetUseCase
import com.example.pawpal.domain.usecase.UpdatePetUseCase
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawpal.presentation.state.HomeUiState
import com.example.pawpal.domain.model.Pet
import com.example.pawpal.domain.repository.PetRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val repository: PetRepository,
    private val settingsRepository: SettingsRepository,
    private val addPetUseCase: AddPetUseCase,
    private val updatePetUseCase: UpdatePetUseCase
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedType = MutableStateFlow("All")
    private val sortAscending = MutableStateFlow(settingsRepository.getSortAscending())
    private val retryTrigger = MutableStateFlow(0)
    private val operationError = MutableStateFlow<String?>(null)

    // Real-time Firestore data
    private val petsState = retryTrigger.flatMapLatest {
        flow {
            emitAll(repository.observePets())
        }
            .map { pets ->
                HomeUiState(
                    pets = pets,
                    isLoading = false
                )
            }
            .onStart {
                emit(HomeUiState(isLoading = true))
            }
            .catch { e ->
                emit(
                    HomeUiState(
                        isLoading = false,
                        error = e.message ?: "Failed to load pets"
                    )
                )
            }
    }

    // Complete list without filters
    val allPets: StateFlow<List<Pet>> = petsState
        .map { it.pets }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(
                5_000,
                replayExpirationMillis = 0
            ),
            initialValue = emptyList()
        )

    // Search, filter and sorting
    val uiState: StateFlow<HomeUiState> = combine(
        petsState,
        searchQuery,
        selectedType,
        sortAscending,
        operationError
    ) { state, query, type, ascending, writeError ->

        val filtered = state.pets
            .filter { pet ->
                pet.name.contains(
                    query,
                    ignoreCase = true
                )
            }
            .filter { pet ->
                type == "All" || pet.type == type
            }

        val sorted = if (ascending) {
            filtered.sortedBy {
                it.name.lowercase()
            }
        } else {
            filtered.sortedByDescending {
                it.name.lowercase()
            }
        }

        state.copy(
            pets = sorted,
            searchQuery = query,
            selectedType = type,
            sortAscending = ascending,
            error = state.error ?: writeError
        )

    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(
            5_000,
            replayExpirationMillis = 0
        ),
        initialValue = HomeUiState(isLoading = true)
    )

    init {
        Log.d(
            "PawPalLifecycle",
            "HomeViewModel created"
        )
    }

    fun onSearchChange(query: String) {
        searchQuery.value = query
    }

    fun onTypeSelected(type: String) {
        selectedType.value = type
    }

    fun onSortClick() {
        val ascending = !sortAscending.value
        sortAscending.value = ascending
        settingsRepository.saveSortAscending(ascending)
    }

    fun loadPets() {
        operationError.value = null
        retryTrigger.update { it + 1 }
    }

    fun onRetry() {
        repository.shouldFail = false
        loadPets()
    }

    // Create
    fun addPet(pet: Pet) {
        viewModelScope.launch {
            try {
                operationError.value = null
                addPetUseCase(pet)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                operationError.value =
                    e.message ?: "Failed to add pet"
            }
        }
    }

    // Update
    fun updatePet(
        pet: Pet,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                operationError.value = null
                updatePetUseCase(pet)
                onSuccess()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val message = e.message ?: "Failed to update pet"
                operationError.value = message
                onError(message)
            }
        }
    }

    // Delete
    fun deletePet(petId: String) {
        viewModelScope.launch {
            try {
                operationError.value = null
                repository.deletePet(petId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                operationError.value =
                    e.message ?: "Failed to delete pet"
            }
        }
    }

    fun setSimulatedError(enabled: Boolean) {
        repository.shouldFail = enabled
    }

    fun simulateError() {
        repository.shouldFail = true
        loadPets()
    }

    fun retryAfterError() {
        repository.shouldFail = false
        loadPets()
    }

    override fun onCleared() {
        Log.d(
            "PawPalLifecycle",
            "HomeViewModel cleared"
        )
        super.onCleared()
    }
}
