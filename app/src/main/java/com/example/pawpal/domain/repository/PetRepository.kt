package com.example.pawpal.domain.repository

import com.example.pawpal.domain.model.Pet
import com.example.pawpal.domain.model.CareTask
import kotlinx.coroutines.flow.Flow

interface PetRepository {

    var shouldFail: Boolean

    fun observePets(): Flow<List<Pet>>

    suspend fun getPets(): List<Pet>

    suspend fun addPet(pet: Pet)

    suspend fun updatePet(pet: Pet)

    suspend fun deletePet(petId: String)

    fun observeTasks(): Flow<List<CareTask>>

    suspend fun getTasks(): List<CareTask>

    suspend fun addTask(task: CareTask): String

    suspend fun updateTask(task: CareTask)

    suspend fun deleteTask(taskId: String)

    suspend fun completeTask(
        taskId: String,
        completed: Boolean
    )
}
