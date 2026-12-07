package com.example.pawpal.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawpal.domain.model.CareTask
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

data class TasksUiState(
    val tasks: List<CareTask> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class TasksViewModel(
    private val repository: PetRepository
) : ViewModel() {

    private val retryTrigger = MutableStateFlow(0)
    private val operationError = MutableStateFlow<String?>(null)

    private val tasksState = retryTrigger.flatMapLatest {
        flow {
            emitAll(repository.observeTasks())
        }
            .map { tasks ->
                TasksUiState(
                    tasks = tasks,
                    isLoading = false
                )
            }
            .onStart {
                emit(TasksUiState())
            }
            .catch { e ->
                emit(
                    TasksUiState(
                        isLoading = false,
                        error = e.message ?: "Failed to load tasks"
                    )
                )
            }
    }

    val uiState: StateFlow<TasksUiState> = combine(
        tasksState,
        operationError
    ) { state, error ->
        state.copy(error = state.error ?: error)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(
            5_000,
            replayExpirationMillis = 0
        ),
        initialValue = TasksUiState()
    )

    fun addTask(
        task: CareTask,
        onSuccess: (CareTask) -> Unit = {}
    ) {
        execute {
            val id = repository.addTask(task)
            onSuccess(task.copy(id = id))
        }
    }

    fun updateTask(
        task: CareTask,
        onSuccess: () -> Unit = {}
    ) {
        execute {
            repository.updateTask(task)
            onSuccess()
        }
    }

    fun deleteTask(
        taskId: String,
        onSuccess: () -> Unit = {}
    ) {
        execute {
            repository.deleteTask(taskId)
            onSuccess()
        }
    }

    fun completeTask(
        taskId: String,
        completed: Boolean,
        onSuccess: () -> Unit = {}
    ) {
        execute {
            repository.completeTask(taskId, completed)
            onSuccess()
        }
    }

    fun onRetry() {
        operationError.value = null
        retryTrigger.update { it + 1 }
    }

    private fun execute(
        action: suspend () -> Unit
    ) {
        viewModelScope.launch {
            try {
                operationError.value = null
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                operationError.value =
                    e.message ?: "Task operation failed"
            }
        }
    }
}
