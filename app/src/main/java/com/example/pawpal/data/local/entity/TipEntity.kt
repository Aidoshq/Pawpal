package com.example.pawpal.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tips")
data class TipEntity(
    @PrimaryKey val id: Int,
    val animal: String,
    val category: String,
    val title: String,
    val text: String
)
