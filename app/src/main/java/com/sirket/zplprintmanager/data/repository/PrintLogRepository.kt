package com.sirket.zplprintmanager.data.repository

import com.sirket.zplprintmanager.data.db.PrintLogDao
import com.sirket.zplprintmanager.data.model.PrintLog
import kotlinx.coroutines.flow.Flow

class PrintLogRepository(private val printLogDao: PrintLogDao) {

    fun getAllLogs(): Flow<List<PrintLog>> = printLogDao.getAllLogs()

    fun getLogById(id: Int): Flow<PrintLog?> = printLogDao.getLogById(id)

    suspend fun insertLog(log: PrintLog) {
        printLogDao.insert(log)
    }

    suspend fun deleteLog(log: PrintLog) {
        printLogDao.delete(log)
    }

    suspend fun deleteAllLogs() {
        printLogDao.deleteAll()
    }

    suspend fun deleteOldLogs(timestampMillis: Long) {
        printLogDao.deleteOldLogs(timestampMillis)
    }

    suspend fun deleteFailedLogs() {
        printLogDao.deleteFailedLogs()
    }

    fun getLogsByStatus(status: String): Flow<List<PrintLog>> {
        return printLogDao.getLogsByStatus(status)
    }

    fun getLogCount(): Flow<Int> = printLogDao.getLogCount()
}