package com.example.pawpal.data.local.dao

import com.example.pawpal.domain.model.pets

import androidx.room.*
import com.example.pawpal.data.local.entity.PetEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class PetDao {

    @Query("SELECT * FROM pets WHERE ownerId = :uid ORDER BY name")
    abstract fun observePets(uid: String): Flow<List<PetEntity>>

    @Query("SELECT * FROM pets WHERE ownerId = :uid")
    abstract suspend fun getPets(uid: String): List<PetEntity>

    @Upsert
    abstract suspend fun upsertPet(pet: PetEntity)

    @Upsert
    abstract suspend fun upsertPets(pets: List<PetEntity>)

    @Query("DELETE FROM pets WHERE ownerId = :uid AND id = :petId")
    abstract suspend fun deletePet(uid: String, petId: String)

    @Query("DELETE FROM pets WHERE ownerId = :uid")
    abstract suspend fun clearPets(uid: String)

    @Transaction
    open suspend fun replacePets(uid: String, pets: List<PetEntity>) {
        require(pets.all { it.ownerId == uid })
        clearPets(uid)
        upsertPets(pets)
    }
}
