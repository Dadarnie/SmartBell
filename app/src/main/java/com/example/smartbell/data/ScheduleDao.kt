package com.example.smartbell.data

import androidx.room.*
import com.example.smartbell.ui.ScheduleItem
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduleDao {
    @Query("SELECT * FROM schedule_items WHERE userEmail = :email")
    fun getAllItemsForUser(email: String): Flow<List<ScheduleItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ScheduleItem)

    @Update
    suspend fun updateItem(item: ScheduleItem)

    @Delete
    suspend fun deleteItem(item: ScheduleItem)

    @Query("DELETE FROM schedule_items WHERE id IN (:ids)")
    suspend fun deleteItemsByIds(ids: List<String>)
}
