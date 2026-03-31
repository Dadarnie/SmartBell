package com.example.smartbell.data

import com.example.smartbell.ui.ScheduleItem
import kotlinx.coroutines.flow.Flow

class ScheduleRepository(private val scheduleDao: ScheduleDao) {
    fun getAllItemsForUser(email: String): Flow<List<ScheduleItem>> = scheduleDao.getAllItemsForUser(email)

    suspend fun insert(item: ScheduleItem) {
        scheduleDao.insertItem(item)
    }

    suspend fun update(item: ScheduleItem) {
        scheduleDao.updateItem(item)
    }

    suspend fun delete(item: ScheduleItem) {
        scheduleDao.deleteItem(item)
    }

    suspend fun deleteByIds(ids: List<String>) {
        scheduleDao.deleteItemsByIds(ids)
    }
}
