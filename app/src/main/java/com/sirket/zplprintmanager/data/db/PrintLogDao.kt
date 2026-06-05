package com.sirket.zplprintmanager.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sirket.zplprintmanager.data.model.PrintLog
import kotlinx.coroutines.flow.Flow

@Dao
interface PrintLogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: PrintLog)

    @Delete
    suspend fun delete(log: PrintLog)

    @Query("DELETE FROM print_logs")
    suspend fun deleteAll()

    @Query("SELECT * FROM print_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<PrintLog>>

    @Query("SELECT * FROM print_logs WHERE id = :id")
    fun getLogById(id: Int): Flow<PrintLog?>

    @Query("SELECT * FROM print_logs WHERE status = :status ORDER BY timestamp DESC")
    fun getLogsByStatus(status: String): Flow<List<PrintLog>>

    @Query("SELECT COUNT(*) FROM print_logs")
    fun getLogCount(): Flow<Int>

    @Query("DELETE FROM print_logs WHERE timestamp < :timestampMillis")
    suspend fun deleteOldLogs(timestampMillis: Long)

    @Query("DELETE FROM print_logs WHERE status = 'FAILED'")
    suspend fun deleteFailedLogs()
}