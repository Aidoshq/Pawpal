package com.example.pawpal.data.local.dao

import androidx.room.*
import com.example.pawpal.data.local.entity.CareTaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class CareTaskDao {

    @Query("SELECT * FROM care_tasks WHERE ownerId = :uid")
    abstract fun observeTasks(uid: String): Flow<List<CareTaskEntity>>

    @Query("SELECT * FROM care_tasks WHERE ownerId = :uid")
    abstract suspend fun getTasks(uid: String): List<CareTaskEntity>

    @Upsert
    abstract suspend fun upsertTask(task: CareTaskEntity)

    @Upsert
    abstract suspend fun upsertTasks(tasks: List<CareTaskEntity>)

    @Query("DELETE FROM care_tasks WHERE ownerId = :uid AND id = :taskId")
    abstract suspend fun deleteTask(uid: String, taskId: String)

    @Query("UPDATE care_tasks SET isCompleted = :completed WHERE ownerId = :uid AND id = :taskId")
    abstract suspend fun completeTask(
        uid: String,
        taskId: String,
        completed: Boolean
    )

    @Query("DELETE FROM care_tasks WHERE ownerId = :uid AND petId = :petId")
    abstract suspend fun deleteTasksByPet(uid: String, petId: String)

    @Query("DELETE FROM care_tasks WHERE ownerId = :uid")
    abstract suspend fun clearTasks(uid: String)

    @Transaction
    open suspend fun replaceTasks(uid: String, tasks: List<CareTaskEntity>) {
        require(tasks.all { it.ownerId == uid })
        clearTasks(uid)
        upsertTasks(tasks)
    }
}
