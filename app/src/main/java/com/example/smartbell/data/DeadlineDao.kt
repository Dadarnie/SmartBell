package com.example.smartbell.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DeadlineDao {
    @Query("SELECT * FROM deadline_items WHERE userEmail = :email ORDER BY dueDate ASC, dueTime ASC")
    fun getAllDeadlinesForUser(email: String): Flow<List<DeadlineItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeadline(deadline: DeadlineItem)

    @Update
    suspend fun updateDeadline(deadline: DeadlineItem)

    @Delete
    suspend fun deleteDeadline(deadline: DeadlineItem)

    @Query("DELETE FROM deadline_items WHERE id IN (:ids)")
    suspend fun deleteDeadlinesByIds(ids: List<String>)
    
    @Query("UPDATE deadline_items SET isCompleted = :completed WHERE id = :id")
    suspend fun updateCompletionStatus(id: String, completed: Boolean)

    @Query("UPDATE deadline_items SET isEnabled = :isAlarmEnabled WHERE id = :id")
    suspend fun updateAlarmStatus(id: String, isAlarmEnabled: Boolean)
}
