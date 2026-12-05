package uz.ttpu.notesroom

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import uz.ttpu.notesroom.data.AppDatabase
import uz.ttpu.notesroom.data.MIGRATION_1_2

// Needs schemas/1.json and schemas/2.json (build once with version = 1, then with 2)
@RunWith(AndroidJUnit4::class)
class MigrationTest {

    private val dbName = "migration-test"

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java
    )

    @Test
    fun migrate1To2() {
        helper.createDatabase(dbName, 1).apply {
            execSQL("INSERT INTO note (id, title, body, created_at, pinned, tags) VALUES (1, 'a', '', 0, 0, '[]')")
            execSQL("INSERT INTO note (id, title, body, created_at, pinned, tags) VALUES (2, 'b', '', 0, 0, '[]')")
            close()
        }

        val db = helper.runMigrationsAndValidate(dbName, 2, true, MIGRATION_1_2)

        val cursor = db.query("SELECT priority FROM note")
        assertEquals(2, cursor.count)
        while (cursor.moveToNext()) {
            assertEquals("NORMAL", cursor.getString(0))
        }
        cursor.close()
    }
}
