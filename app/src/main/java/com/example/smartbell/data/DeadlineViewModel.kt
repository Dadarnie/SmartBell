package com.example.smartbell.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class DeadlineViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: DeadlineRepository
    private val _userEmail = MutableStateFlow<String?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val allDeadlines: StateFlow<List<DeadlineItem>> = _userEmail
        .flatMapLatest { email ->
            if (email == null) flowOf(emptyList())
            else repository.getAllDeadlinesForUser(email)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        val deadlineDao = AppDatabase.getDatabase(application).deadlineDao()
        repository = DeadlineRepository(deadlineDao)
    }

    fun setUserEmail(email: String?) {
        _userEmail.value = email
    }

    fun insert(deadline: DeadlineItem) = viewModelScope.launch {
        repository.insert(deadline)
    }

    fun update(deadline: DeadlineItem) = viewModelScope.launch {
        repository.update(deadline)
    }

    fun delete(deadline: DeadlineItem) = viewModelScope.launch {
        repository.delete(deadline)
    }

    fun deleteByIds(ids: List<String>) = viewModelScope.launch {
        repository.deleteByIds(ids)
    }

    fun updateCompletionStatus(id: String, completed: Boolean) = viewModelScope.launch {
        repository.updateCompletionStatus(id, completed)
    }

    fun updateAlarmStatus(id: String, isAlarmEnabled: Boolean) = viewModelScope.launch {
        repository.updateAlarmStatus(id, isAlarmEnabled)
    }
}
