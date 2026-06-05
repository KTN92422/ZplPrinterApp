import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.sirket.zplprintmanager.data.db.AppDatabase
import com.sirket.zplprintmanager.data.model.PrintLog
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals

@RunWith(AndroidJUnit4::class)
class PrintLogDaoTest {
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
    fun insertAndRetrieveLog() = runBlocking {
        val log = PrintLog(
            printerId = 1,
            labelTemplateId = 1,
            labelName = "Ürün Etiketi",
            status = "SUCCESS",
            timestamp = System.currentTimeMillis()
        )

        database.printLogDao().insert(log)
        val allLogs = database.printLogDao().getAllLogs()

        var logCount = 0
        allLogs.collect { logs ->
            logCount = logs.size
        }

        assertEquals(1, logCount)
    }
}