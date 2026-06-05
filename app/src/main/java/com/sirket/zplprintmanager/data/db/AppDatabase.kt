package com.sirket.zplprintmanager.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.sirket.zplprintmanager.data.model.Printer
import com.sirket.zplprintmanager.data.model.PrintLog

@Database(
    entities = [Printer::class, PrintLog::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun printerDao(): PrinterDao
    abstract fun printLogDao(): PrintLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "zpl_printer_db"
                )
                    .fallbackToDestructiveMigration() // Dev mode için - production'da migration ekle
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}