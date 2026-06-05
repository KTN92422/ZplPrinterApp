package com.sirket.zplprintmanager.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.sirket.zplprintmanager.bluetooth.ZebraPrinterService
import com.sirket.zplprintmanager.data.db.AppDatabase
import com.sirket.zplprintmanager.data.repository.PrinterRepository
import com.sirket.zplprintmanager.data.repository.PrintLogRepository
import com.sirket.zplprintmanager.ui.history.HistoryViewModel
import com.sirket.zplprintmanager.ui.print.PrintViewModel
import com.sirket.zplprintmanager.ui.printer.PrinterViewModel

class ViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val database = AppDatabase.getDatabase(context)
        val printerRepository = PrinterRepository(database.printerDao())
        val printLogRepository = PrintLogRepository(database.printLogDao())
        val zebraPrinterService = ZebraPrinterService()

        return when (modelClass) {
            PrintViewModel::class.java -> {
                PrintViewModel(printerRepository, printLogRepository, zebraPrinterService) as T
            }
            PrinterViewModel::class.java -> {
                PrinterViewModel(printerRepository) as T
            }
            HistoryViewModel::class.java -> {
                HistoryViewModel(printLogRepository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}