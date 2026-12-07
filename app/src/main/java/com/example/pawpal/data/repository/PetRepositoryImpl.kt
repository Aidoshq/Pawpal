package com.example.pawpal.data.repository

import com.example.pawpal.domain.model.pets

import com.example.pawpal.domain.repository.PetRepository

import com.example.pawpal.domain.model.CareTask

import com.example.pawpal.domain.model.Pet

import com.example.pawpal.data.mapper.toPet
import com.example.pawpal.data.mapper.toCareTask
import com.example.pawpal.data.mapper.toFirestoreMap

import com.example.pawpal.data.local.dao.PetDao
import com.example.pawpal.data.local.dao.CareTaskDao
import com.example.pawpal.data.local.entity.PetEntity
import com.example.pawpal.data.local.entity.CareTaskEntity
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalCoroutinesApi::class)
class PetRepositoryImpl(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val petDao: PetDao,
    private val careTaskDao: CareTaskDao
) : PetRepository {

    override var shouldFail = false

    private fun userDocument() =
        firestore.collection("users")
            .document(
                auth.currentUser?.uid
                    ?: error("User is not authenticated")
            )

    private fun petsCollection() =
        userDocument().collection("pets")

    private fun tasksCollection() =
        userDocument().collection("tasks")

    // =========================
    // PETS
    // =========================

    private fun observeUser() = callbackFlow<String?> {
        val listener = FirebaseAuth.AuthStateListener {
            trySend(it.currentUser?.uid)
        }

        auth.addAuthStateListener(listener)
        awaitClose {
            auth.removeAuthStateListener(listener)
        }
    }.distinctUntilChanged()

    override fun observePets(): Flow<List<Pet>> =
        observeUser().flatMapLatest { uid ->
            if (uid == null) {
                flowOf(emptyList<Pet>())
            } else {
                channelFlow {
                    if (shouldFail) {
                        error("Failed to load pets")
                    }

                    launch {
                        petDao.observePets(uid).collect { entities ->
                            send(entities.map {
                                Pet(
                                    id = it.id,
                                    name = it.name,
                                    type = it.type,
                                    age = it.age,
                                    breed = it.breed
                                )
                            })
                        }
                    }

                    launch {
                        firestore.collection("users")
                            .document(uid)
                            .collection("pets")
                            .snapshots(MetadataChanges.INCLUDE)
                            .collect { snapshot ->
                                if (!snapshot.metadata.isFromCache &&
                                    !snapshot.metadata.hasPendingWrites()
                                ) {
                                    val entities = snapshot
                                        .documents.map { it.toPet() }
                                        .map {
                                            PetEntity(
                                                ownerId = uid,
                                                id = it.id,
                                                name = it.name,
                                                type = it.type,
                                                age = it.age,
                                                breed = it.breed
                                            )
                                        }

                                    petDao.replacePets(uid, entities)
                                }
                            }
                    }
                }
            }
        }

    override suspend fun getPets(): List<Pet> {
        if (shouldFail) {
            throw Exception("Failed to load pets")
        }

        return petsCollection()
            .get()
            .await()
            .documents.map { it.toPet() }
    }

    override suspend fun addPet(pet: Pet) {
        petsCollection()
            .add(pet.toFirestoreMap())
            .await()
    }

    override suspend fun updatePet(pet: Pet) {
        require(pet.id.isNotBlank())

        petsCollection()
            .document(pet.id)
            .set(pet.toFirestoreMap())
            .await()
    }

    override suspend fun deletePet(petId: String) {
        val user = userDocument()

        val tasks = user.collection("tasks")
            .whereEqualTo("petId", petId)
            .get()
            .await()

        val batch = firestore.batch()

        tasks.documents.forEach { document ->
            batch.delete(document.reference)
        }

        batch.delete(
            user.collection("pets").document(petId)
        )

        batch.commit().await()
    }

    // =========================
    // CARE TASKS
    // =========================

    override fun observeTasks(): Flow<List<CareTask>> =
        observeUser().flatMapLatest { uid ->
            if (uid == null) {
                flowOf(emptyList<CareTask>())
            } else {
                channelFlow {

                    launch {
                        careTaskDao.observeTasks(uid).collect { entities ->
                            send(entities.map {
                                CareTask(
                                    id = it.id,
                                    petId = it.petId,
                                    title = it.title,
                                    time = it.time,
                                    notes = it.notes,
                                    isCompleted = it.isCompleted
                                )
                            })
                        }
                    }

                    launch {
                        firestore.collection("users")
                            .document(uid)
                            .collection("tasks")
                            .snapshots(MetadataChanges.INCLUDE)
                            .collect { snapshot ->
                                if (!snapshot.metadata.isFromCache &&
                                    !snapshot.metadata.hasPendingWrites()
                                ) {
                                    val entities = snapshot
                                        .documents.map { document ->
                CareTask(
                    id = document.id,
                    petId = document.getString("petId").orEmpty(),
                    title = document.getString("title").orEmpty(),
                    time = document.getString("time").orEmpty(),
                    notes = document.getString("notes").orEmpty(),
                    isCompleted = document.getBoolean("completed")
                        ?: document.getBoolean("isCompleted")
                        ?: false
                )
            }
                                        .map {
                                            CareTaskEntity(
                                                ownerId = uid,
                                                id = it.id,
                                                petId = it.petId,
                                                title = it.title,
                                                time = it.time,
                                                notes = it.notes,
                                                isCompleted = it.isCompleted
                                            )
                                        }

                                    careTaskDao.replaceTasks(uid, entities)
                                }
                            }
                    }
                }
            }
        }

    override suspend fun getTasks(): List<CareTask> {
        return tasksCollection()
            .get()
            .await()
            .documents.map { document ->
                CareTask(
                    id = document.id,
                    petId = document.getString("petId").orEmpty(),
                    title = document.getString("title").orEmpty(),
                    time = document.getString("time").orEmpty(),
                    notes = document.getString("notes").orEmpty(),
                    isCompleted = document.getBoolean("completed")
                        ?: document.getBoolean("isCompleted")
                        ?: false
                )
            }
    }

    override suspend fun addTask(task: CareTask): String {
        return tasksCollection()
            .add(task.toFirestoreMap())
            .await()
            .id
    }

    override suspend fun updateTask(task: CareTask) {
        require(task.id.isNotBlank())

        tasksCollection()
            .document(task.id)
            .set(task.toFirestoreMap())
            .await()
    }

    override suspend fun deleteTask(taskId: String) {
        tasksCollection()
            .document(taskId)
            .delete()
            .await()
    }

    override suspend fun completeTask(
        taskId: String,
        completed: Boolean
    ) {
        tasksCollection()
            .document(taskId)
            .update("completed", completed)
            .await()
    }
}
