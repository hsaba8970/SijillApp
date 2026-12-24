package com.sijill.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sijill.app.data.PersonRecord
import com.sijill.app.data.PersonRepository
import com.sijill.app.data.PhotoStorage
import com.sijill.app.data.RecordFilter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PersonListUiState(
    val records: List<PersonRecord> = emptyList(),
    val totalCount: Int = 0,
    val searchQuery: String = "",
    val selectedFilter: RecordFilter = RecordFilter.ALL
)

class PersonViewModel(private val repository: PersonRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedFilter = MutableStateFlow(RecordFilter.ALL)

    val listUiState: StateFlow<PersonListUiState> = combine(
        repository.allRecords,
        _searchQuery,
        _selectedFilter
    ) { all, query, filter ->
        PersonListUiState(
            records = PersonRepository.filterRecords(all, query, filter),
            totalCount = all.size,
            searchQuery = query,
            selectedFilter = filter
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PersonListUiState()
    )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onFilterChange(filter: RecordFilter) {
        _selectedFilter.value = filter
    }

    fun getRecordById(id: Long) = repository.getRecordById(id)

    fun saveRecord(record: PersonRecord, onSaved: (Long) -> Unit) {
        viewModelScope.launch {
            if (record.id == 0L) {
                val newId = repository.insert(record)
                onSaved(newId)
            } else {
                repository.update(record)
                onSaved(record.id)
            }
        }
    }

    fun deleteRecord(record: PersonRecord, onDeleted: () -> Unit) {
        viewModelScope.launch {
            PhotoStorage.deletePhoto(record.photoPath)
            repository.delete(record)
            onDeleted()
        }
    }

    fun addSampleData() {
        viewModelScope.launch {
            repository.insertSampleData()
        }
    }

    class Factory(private val repository: PersonRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(PersonViewModel::class.java)) {
                return PersonViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
