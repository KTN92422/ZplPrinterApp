package com.sirket.zplprintmanager.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sirket.zplprintmanager.data.model.PrintLog
import com.sirket.zplprintmanager.data.repository.PrintLogRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HistoryViewModel(
    private val printLogRepository: PrintLogRepository
) : ViewModel() {

    private val _filteredLogs = MutableStateFlow<List<PrintLog>>(emptyList())
    val filteredLogs: StateFlow<List<PrintLog>> = _filteredLogs.asStateFlow()

    private val _allLogs = MutableStateFlow<List<PrintLog>>(emptyList())
    private val _currentFilter = MutableStateFlow<String?>(null)
    private val _searchQuery = MutableStateFlow("")

    init {
        loadAllLogs()
    }

    private fun loadAllLogs() {
        viewModelScope.launch {
            printLogRepository.getAllLogs().collect { logs ->
                _allLogs.value = logs
                applyFilter()
            }
        }
    }

    fun filterByStatus(status: String) {
        _currentFilter.value = status
        applyFilter()
    }

    fun showAllLogs() {
        _currentFilter.value = null
        applyFilter()
    }

    fun searchLogs(query: String) {
        _searchQuery.value = query
        applyFilter()
    }

    private fun applyFilter() {
        val logs = if (_currentFilter.value == null) {
            _allLogs.value
        } else {
            _allLogs.value.filter { it.status == _currentFilter.value }
        }

        // Apply search filter
        val filtered = if (_searchQuery.value.isEmpty()) {
            logs
        } else {
            logs.filter { it.labelName.contains(_searchQuery.value, ignoreCase = true) }
        }

        _filteredLogs.value = filtered.sortedByDescending { it.timestamp }
    }

    fun clearAllLogs() {
        viewModelScope.launch {
            printLogRepository.deleteAllLogs()
            _allLogs.value = emptyList()
            _filteredLogs.value = emptyList()
        }
    }

    fun getLogById(id: Int) = printLogRepository.getLogById(id)

    fun retryPrint(logId: Int) {
        viewModelScope.launch {
            // Retry işlemi yapılıyor - log silinecek veya güncellenmeyecek
            // PrintFragment'e geri dönülecek
        }
    }
}