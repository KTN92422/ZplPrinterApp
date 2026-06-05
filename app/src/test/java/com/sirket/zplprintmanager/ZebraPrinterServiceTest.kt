import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.sirket.zplprintmanager.data.db.AppDatabase
import com.sirket.zplprintmanager.data.db.PrinterDao
import com.sirket.zplprintmanager.data.model.Printer
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PrinterDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var printerDao: PrinterDao

    @Before
    fun setup() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = AppDatabase.getInstance(context)
        printerDao = database.printerDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertAndGetPrinter() = runBlocking {
        val printer = Printer(name = "Test Printer", macAddress = "00:11:22:33:44:55")
        printerDao.insertPrinter(printer)

        val retrievedPrinter = printerDao.getAllPrinters().first()
        assertEquals(printer.name, retrievedPrinter[0].name)
        assertEquals(printer.macAddress, retrievedPrinter[0].macAddress)
    }

    @Test
    fun updatePrinter() = runBlocking {
        val printer = Printer(name = "Test Printer", macAddress = "00:11:22:33:44:55")
        printerDao.insertPrinter(printer)

        val updatedPrinter = printer.copy(name = "Updated Printer")
        printerDao.updatePrinter(updatedPrinter)

        val retrievedPrinter = printerDao.getAllPrinters().first()
        assertEquals(updatedPrinter.name, retrievedPrinter[0].name)
    }

    @Test
    fun deletePrinter() = runBlocking {
        val printer = Printer(name = "Test Printer", macAddress = "00:11:22:33:44:55")
        printerDao.insertPrinter(printer)

        printerDao.deletePrinter(printer)

        val retrievedPrinters = printerDao.getAllPrinters().first()
        assertEquals(0, retrievedPrinters.size)
    }
}