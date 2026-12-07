package com.example.pawpal.data.local.entity

import androidx.room.Entity

@Entity(
    tableName = "care_tasks",
    primaryKeys = ["ownerId", "id"]
)
data class CareTaskEntity(
    val ownerId: String,
    val id: String,
    val petId: String,
    val title: String,
    val time: String,
    val notes: String,
    val isCompleted: Boolean
)
