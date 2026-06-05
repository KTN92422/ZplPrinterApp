package com.sirket.zplprintmanager.ui.printer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sirket.zplprintmanager.data.model.Printer
import com.sirket.zplprintmanager.data.repository.PrinterRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PrinterViewModel(
    private val printerRepository: PrinterRepository
) : ViewModel() {

    private val _printers = MutableStateFlow<List<Printer>>(emptyList())
    val printers: StateFlow<List<Printer>> = _printers.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadPrinters()
    }

    private fun loadPrinters() {
        viewModelScope.launch {
            try {
                printerRepository.getAllPrinters().collect { printers ->
                    _printers.value = printers
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Yazıcı listesi yüklenemedi"
            }
        }
    }

    fun addPrinter(macAddress: String, name: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val printer = Printer(
                    macAddress = macAddress,
                    name = name,
                    displayName = name.ifEmpty { null }
                )
                printerRepository.insertPrinter(printer)
                _errorMessage.value = null
                _isLoading.value = false
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Yazıcı eklenemedi"
                _isLoading.value = false
            }
        }
    }

    fun updatePrinter(printer: Printer, newDisplayName: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val updatedPrinter = printer.copy(
                    displayName = newDisplayName.ifEmpty { null }
                )
                printerRepository.updatePrinter(updatedPrinter)
                _errorMessage.value = null
                _isLoading.value = false
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Yazıcı güncellenemedi"
                _isLoading.value = false
            }
        }
    }

    fun deletePrinter(printer: Printer) {
        viewModelScope.launch {
            try {
                printerRepository.deletePrinter(printer)
                _errorMessage.value = null
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Yazıcı silinemedi"
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}