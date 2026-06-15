package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    
    // User accounts
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    // Farm gameplay state
    @Query("SELECT * FROM farm_state WHERE email = :email LIMIT 1")
    fun getFarmState(email: String): Flow<FarmStateEntity?>

    @Query("SELECT * FROM farm_state WHERE email = :email LIMIT 1")
    suspend fun getFarmStateSync(email: String): FarmStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFarmState(farmState: FarmStateEntity)

    // Task Management
    @Query("SELECT * FROM tasks WHERE email = :email AND dateString = :date ORDER BY id ASC")
    fun getTasksForDate(email: String, date: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE email = :email AND dateString = :date ORDER BY id ASC")
    suspend fun getTasksForDateSync(email: String, date: String): List<TaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteTaskById(taskId: Int)
}
