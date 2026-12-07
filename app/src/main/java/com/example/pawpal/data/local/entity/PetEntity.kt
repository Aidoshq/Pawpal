package com.example.pawpal.data.local.entity

import com.example.pawpal.domain.model.pets

import androidx.room.Entity

@Entity(
    tableName = "pets",
    primaryKeys = ["ownerId", "id"]
)
data class PetEntity(
    val ownerId: String,
    val id: String,
    val name: String,
    val type: String,
    val age: String,
    val breed: String
)
