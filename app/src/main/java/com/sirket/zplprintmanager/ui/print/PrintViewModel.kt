package com.sirket.zplprintmanager.ui.print

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sirket.zplprintmanager.bluetooth.ZebraPrinterService
import com.sirket.zplprintmanager.data.model.LabelTemplate
import com.sirket.zplprintmanager.data.model.PrintLog
import com.sirket.zplprintmanager.data.model.Printer
import com.sirket.zplprintmanager.data.repository.LabelRepository
import com.sirket.zplprintmanager.data.repository.PrinterRepository
import com.sirket.zplprintmanager.data.repository.PrintLogRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PrintViewModel(
    private val printerRepository: PrinterRepository,
    private val printLogRepository: PrintLogRepository,
    private val zebraPrinterService: ZebraPrinterService
) : ViewModel() {

    private val _labels = MutableStateFlow<List<LabelTemplate>>(emptyList())
    val labels: StateFlow<List<LabelTemplate>> = _labels.asStateFlow()

    private val _selectedPrinter = MutableStateFlow<Printer?>(null)
    val selectedPrinter: StateFlow<Printer?> = _selectedPrinter.asStateFlow()

    private val _printingState = MutableStateFlow<PrintingState>(PrintingState.Idle)
    val printingState: StateFlow<PrintingState> = _printingState.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private var isPrinterConnected = false

    init {
        loadLabels()
        loadLastUsedPrinter()
    }

    private fun loadLabels() {
        // LabelRepository'den yüklenen etiketleri kullan
        _labels.value = LabelRepository.templates
    }

    private fun loadLastUsedPrinter() {
        viewModelScope.launch {
            try {
                // Tüm printer değişikliklerini dinle (insert/delete/update)
                printerRepository.getAllPrinters().collect { printers ->
                    val currentSelected = _selectedPrinter.value

                    // Seçili yazıcı silinmişse veya liste boşsa reset et
                    if (currentSelected != null) {
                        // Aynı ID'ye sahip güncellenmiş printer'ı bul
                        val updatedPrinter = printers.find { it.id == currentSelected.id }
                        if (updatedPrinter != null) {
                            // Printer güncellenmiş (ad, displayName vs.), state'i güncelle
                            _selectedPrinter.value = updatedPrinter
                        } else {
                            // Printer silinmişse başka bir seç
                            _selectedPrinter.value = printers.firstOrNull()
                        }
                    } else if (printers.isNotEmpty()) {
                        // İlk defa liste yükleniyorsa ilk printer'ı seç
                        _selectedPrinter.value = printers.first()
                    }
                }
            } catch (e: Exception) {
                _errorMessage.value = "Yazıcı yüklenemedi: ${e.message}"
            }
        }
    }

    fun selectPrinter(printer: Printer) {
        _selectedPrinter.value = printer
    }

    fun printLabel(label: LabelTemplate) {
        val selectedPrinter = _selectedPrinter.value
        if (selectedPrinter == null) {
            _errorMessage.value = "Lütfen önce bir yazıcı seçin"
            return
        }

        viewModelScope.launch {
            try {
                _printingState.value = PrintingState.Printing

                // Yazıcı bağlı değilse bağlan
                if (!isPrinterConnected) {
                    val connectResult = zebraPrinterService.connectPrinter(selectedPrinter.macAddress)
                    if (connectResult.isFailure) {
                        throw Exception("Yazıcıya bağlanılamadı: ${connectResult.exceptionOrNull()?.message}")
                    }
                    isPrinterConnected = true
                }

                // ZPL kodunu gönder
                val printResult = zebraPrinterService.printZpl(label.zplCode)
                if (printResult.isFailure) {
                    isPrinterConnected = false
                    throw Exception("Yazdırma başarısız: ${printResult.exceptionOrNull()?.message}")
                }

                // Log kayıt
                val log = PrintLog(
                    printerId = selectedPrinter.id,
                    labelTemplateId = label.id,
                    labelName = label.name,
                    status = "SUCCESS",
                    timestamp = System.currentTimeMillis(),
                    errorMessage = null
                )
                printLogRepository.insertLog(log)

                _printingState.value = PrintingState.Success
                _errorMessage.value = null

            } catch (e: Exception) {
                handlePrintError(e.message ?: "Bilinmeyen hata", label, selectedPrinter)
            }
        }
    }

    private suspend fun handlePrintError(
        errorMsg: String,
        label: LabelTemplate,
        printer: Printer
    ) {
        try {
            zebraPrinterService.disconnectPrinter()
            isPrinterConnected = false
        } catch (e: Exception) {
            // Bağlantı kapatma hatası yönet
        }

        val log = PrintLog(
            printerId = printer.id,
            labelTemplateId = label.id,
            labelName = label.name,
            status = "FAILED",
            timestamp = System.currentTimeMillis(),
            errorMessage = errorMsg
        )
        printLogRepository.insertLog(log)

        _printingState.value = PrintingState.Error(errorMsg)
        _errorMessage.value = errorMsg
    }

    fun clearError() {
        _errorMessage.value = null
        if (_printingState.value is PrintingState.Error || _printingState.value is PrintingState.Success) {
            _printingState.value = PrintingState.Idle
        }
    }

    override fun onCleared() {
        super.onCleared()
        viewModelScope.launch {
            zebraPrinterService.disconnectPrinter()
        }
    }

    sealed class PrintingState {
        object Idle : PrintingState()
        object Printing : PrintingState()
        object Success : PrintingState()
        data class Error(val message: String) : PrintingState()
    }
}