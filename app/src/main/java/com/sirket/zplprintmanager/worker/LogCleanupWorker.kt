package com.sirket.zplprintmanager.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.sirket.zplprintmanager.data.db.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LogCleanupWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    private val TAG = "LogCleanupWorker"

    override suspend fun doWork(): Result {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Log temizleme işi başlatıldı")
                
                val database = AppDatabase.getDatabase(applicationContext)
                val printLogDao = database.printLogDao()
                
                deleteOldLogs(printLogDao)
                
                Log.d(TAG, "Log temizleme işi tamamlandı")
                Result.success()
            } catch (e: Exception) {
                Log.e(TAG, "Log temizleme hatası: ${e.message}")
                Result.retry()
            }
        }
    }

    private suspend fun deleteOldLogs(printLogDao: com.sirket.zplprintmanager.data.db.PrintLogDao) {
        withContext(Dispatchers.IO) {
            try {
                // 7 gün öncesi milisaniye cinsinden
                val sevenDaysAgoMillis = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000)
                
                Log.d(TAG, "7 günden eski loglar siliniyor. Zaman: $sevenDaysAgoMillis")
                
                printLogDao.deleteOldLogs(sevenDaysAgoMillis)
            } catch (e: Exception) {
                Log.e(TAG, "Eski logları silme hatası: ${e.message}")
                throw e
            }
        }
    }
}