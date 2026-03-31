package com.example.smartbell.data

import kotlinx.coroutines.flow.Flow

class DeadlineRepository(private val deadlineDao: DeadlineDao) {
    fun getAllDeadlinesForUser(email: String): Flow<List<DeadlineItem>> = deadlineDao.getAllDeadlinesForUser(email)

    suspend fun insert(deadline: DeadlineItem) {
        deadlineDao.insertDeadline(deadline)
    }

    suspend fun update(deadline: DeadlineItem) {
        deadlineDao.updateDeadline(deadline)
    }

    suspend fun delete(deadline: DeadlineItem) {
        deadlineDao.deleteDeadline(deadline)
    }

    suspend fun deleteByIds(ids: List<String>) {
        deadlineDao.deleteDeadlinesByIds(ids)
    }

    suspend fun updateCompletionStatus(id: String, completed: Boolean) {
        deadlineDao.updateCompletionStatus(id, completed)
    }

    suspend fun updateAlarmStatus(id: String, isAlarmEnabled: Boolean) {
        deadlineDao.updateAlarmStatus(id, isAlarmEnabled)
    }
}
