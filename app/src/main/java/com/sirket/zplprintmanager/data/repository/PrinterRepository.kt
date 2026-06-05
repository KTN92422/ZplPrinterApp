package com.sirket.zplprintmanager.data.repository

import com.sirket.zplprintmanager.data.db.PrinterDao
import com.sirket.zplprintmanager.data.model.Printer
import kotlinx.coroutines.flow.Flow

class PrinterRepository(private val printerDao: PrinterDao) {
    fun getAllPrinters(): Flow<List<Printer>> = printerDao.getAllPrinters()

    suspend fun insertPrinter(printer: Printer): Long = printerDao.insert(printer)

    suspend fun updatePrinter(printer: Printer) = printerDao.update(printer)

    suspend fun deletePrinter(printer: Printer) = printerDao.delete(printer)

    suspend fun getPrinterById(id: Int): Printer? = printerDao.getPrinterById(id)

    suspend fun getLastUsedPrinter(): Printer? = printerDao.getLastUsedPrinter()
}