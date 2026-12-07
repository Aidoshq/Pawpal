package com.example.pawpal.data.local.database

import androidx.room.Database
import com.example.pawpal.data.local.entity.TipEntity
import com.example.pawpal.data.local.dao.TipDao
import androidx.room.RoomDatabase
import com.example.pawpal.data.local.entity.PetEntity
import com.example.pawpal.data.local.entity.CareTaskEntity
import com.example.pawpal.data.local.dao.PetDao
import com.example.pawpal.data.local.dao.CareTaskDao

@Database(
    entities = [
        PetEntity::class,
        CareTaskEntity::class,
        TipEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class PawPalDatabase : RoomDatabase() {

    abstract fun tipDao(): TipDao

    abstract fun petDao(): PetDao

    abstract fun careTaskDao(): CareTaskDao
}
