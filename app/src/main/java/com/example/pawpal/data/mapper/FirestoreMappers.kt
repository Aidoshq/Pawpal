package com.example.pawpal.data.mapper

import com.example.pawpal.domain.model.Pet
import com.example.pawpal.domain.model.CareTask
import com.google.firebase.firestore.DocumentSnapshot

fun DocumentSnapshot.toPet() = Pet(
    id = id,
    name = getString("name").orEmpty(),
    type = getString("type").orEmpty(),
    age = getString("age").orEmpty(),
    breed = getString("breed").orEmpty()
)

fun DocumentSnapshot.toCareTask() = CareTask(
    id = id,
    petId = getString("petId").orEmpty(),
    title = getString("title").orEmpty(),
    time = getString("time").orEmpty(),
    notes = getString("notes").orEmpty(),
    isCompleted = getBoolean("completed")
        ?: getBoolean("isCompleted")
        ?: false
)

fun Pet.toFirestoreMap(): Map<String, Any> = mapOf(
    "name" to name,
    "type" to type,
    "age" to age,
    "breed" to breed
)

fun CareTask.toFirestoreMap(): Map<String, Any> = mapOf(
    "petId" to petId,
    "title" to title,
    "time" to time,
    "notes" to notes,
    "completed" to isCompleted
)
