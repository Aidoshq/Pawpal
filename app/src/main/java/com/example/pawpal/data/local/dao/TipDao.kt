package com.example.pawpal.data.local.dao

import androidx.room.*
import com.example.pawpal.data.local.entity.TipEntity

@Dao
abstract class TipDao {

    @Query("SELECT * FROM tips ORDER BY id")
    abstract suspend fun getTips(): List<TipEntity>

    @Upsert
    abstract suspend fun saveTips(items: List<TipEntity>)

    @Query("DELETE FROM tips")
    abstract suspend fun clearTips()

    @Transaction
    open suspend fun replaceTips(items: List<TipEntity>) {
        clearTips()
        saveTips(items)
    }
}
