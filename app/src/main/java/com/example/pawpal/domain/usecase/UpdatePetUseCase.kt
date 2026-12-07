package com.example.pawpal.domain.usecase

import com.example.pawpal.domain.model.Pet
import com.example.pawpal.domain.repository.PetRepository

class UpdatePetUseCase(
    private val repository: PetRepository
) {

    suspend operator fun invoke(pet: Pet) {

        require(pet.name.isNotBlank()) {
            "Pet name is required"
        }

        require(pet.type.isNotBlank()) {
            "Pet type is required"
        }

        require(pet.breed.isNotBlank()) {
            "Pet breed is required"
        }

        require(pet.age.isNotBlank()) {
            "Pet age is required"
        }

        require(pet.id.isNotBlank()) {
            "Pet ID is required"
        }

        repository.updatePet(
            pet.copy(
                name = pet.name.trim(),
                type = pet.type.trim(),
                breed = pet.breed.trim(),
                age = pet.age.trim()
            )
        )
    }
}
