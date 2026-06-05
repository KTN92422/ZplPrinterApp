package com.sirket.zplprintmanager.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.sirket.zplprintmanager.data.model.Printer
import kotlinx.coroutines.flow.Flow

@Dao
interface PrinterDao {
    @Insert
    suspend fun insert(printer: Printer): Long

    @Update
    suspend fun update(printer: Printer)

    @Delete
    suspend fun delete(printer: Printer)

    @Query("SELECT * FROM printers WHERE id = :id")
    suspend fun getPrinterById(id: Int): Printer?

    @Query("SELECT * FROM printers")
    fun getAllPrinters(): Flow<List<Printer>>

    @Query("SELECT * FROM printers ORDER BY lastUsedAt DESC LIMIT 1")
    suspend fun getLastUsedPrinter(): Printer?
}