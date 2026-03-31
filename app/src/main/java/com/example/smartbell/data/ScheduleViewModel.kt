package com.example.smartbell.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartbell.ui.ScheduleItem
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ScheduleViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ScheduleRepository
    private val _userEmail = MutableStateFlow<String?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val allItems: StateFlow<List<ScheduleItem>> = _userEmail
        .flatMapLatest { email ->
            if (email == null) flowOf(emptyList())
            else repository.getAllItemsForUser(email)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        val scheduleDao = AppDatabase.getDatabase(application).scheduleDao()
        repository = ScheduleRepository(scheduleDao)
    }

    fun setUserEmail(email: String?) {
        _userEmail.value = email
    }

    fun insert(item: ScheduleItem) = viewModelScope.launch {
        repository.insert(item)
    }

    fun update(item: ScheduleItem) = viewModelScope.launch {
        repository.update(item)
    }

    fun delete(item: ScheduleItem) = viewModelScope.launch {
        repository.delete(item)
    }

    fun deleteByIds(ids: List<String>) = viewModelScope.launch {
        repository.deleteByIds(ids)
    }
}
