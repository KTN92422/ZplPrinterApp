package com.sirket.zplprintmanager

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.sirket.zplprintmanager.data.db.AppDatabase
import com.sirket.zplprintmanager.data.model.Printer
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals

@RunWith(AndroidJUnit4::class)
class PrinterDaoTest {
    private lateinit var database: AppDatabase

    @Before
    fun createDb() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(
            context,
            AppDatabase::class.java
        ).build()
    }

    @After
    fun closeDb() {
        database.close()
    }

    @Test
    fun insertAndRetrievePrinter() = runBlocking {
        val printer = Printer(
            macAddress = "00:11:22:33:44:55",
            name = "Test Yazıcısı"
        )

        database.printerDao().insert(printer)
        val allPrinters = database.printerDao().getAllPrinters()

        var printerCount = 0
        allPrinters.collect { printers ->
            printerCount = printers.size
        }

        assertEquals(1, printerCount)
    }
}