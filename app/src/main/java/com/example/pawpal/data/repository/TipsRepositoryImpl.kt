package com.example.pawpal.data.repository

import com.example.pawpal.data.remote.ApiService
import com.example.pawpal.data.local.dao.TipDao
import com.example.pawpal.data.mapper.toEntity
import com.example.pawpal.data.mapper.toDomain
import com.example.pawpal.domain.repository.TipsRepository
import com.example.pawpal.domain.repository.TipsResult
import kotlinx.coroutines.CancellationException

class TipsRepositoryImpl(
    private val api: ApiService,
    private val dao: TipDao
) : TipsRepository {

    override suspend fun getItems(): TipsResult {

        val remote = try {
            api.getTips()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {

            val cached = dao.getTips()

            if (cached.isEmpty()) throw e

            return TipsResult(
                items = cached.map { it.toDomain() },
                fromCache = true
            )
        }

        val entities = remote.map { it.toEntity() }

        dao.replaceTips(entities)

        return TipsResult(
            items = entities.map { it.toDomain() }
        )
    }
}
