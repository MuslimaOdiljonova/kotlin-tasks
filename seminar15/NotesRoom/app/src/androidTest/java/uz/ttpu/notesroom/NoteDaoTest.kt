package uz.ttpu.notesroom

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import uz.ttpu.notesroom.data.AppDatabase
import uz.ttpu.notesroom.data.Note
import uz.ttpu.notesroom.data.NoteDao
import java.time.Instant

@RunWith(AndroidJUnit4::class)
class NoteDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: NoteDao

    // A fresh database for every test
    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.noteDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun insertAndRead() = runTest {
        val id = dao.insert(Note(title = "Salom"))
        println("insert returned $id")
        assertEquals("Salom", dao.getById(id)?.title)
    }

    @Test
    fun update() = runTest {
        val id = dao.insert(Note(title = "Old"))
        val rows = dao.update(Note(id = id, title = "New"))
        println("update returned $rows")
        assertEquals(1, rows)
        assertEquals("New", dao.getById(id)?.title)

        // A row that does not exist: 0 rows changed, no exception
        assertEquals(0, dao.update(Note(id = 999, title = "Nobody")))
    }

    @Test
    fun delete() = runTest {
        val id = dao.insert(Note(title = "Bye"))
        val rows = dao.delete(Note(id = id, title = "Bye"))
        println("delete returned $rows")
        assertEquals(1, rows)
        assertNull(dao.getById(id))
    }

    @Test
    fun ordering() = runTest {
        dao.insert(Note(title = "old", createdAt = Instant.ofEpochMilli(1000)))
        dao.insert(Note(title = "new", createdAt = Instant.ofEpochMilli(9000)))
        assertEquals(listOf("new", "old"), dao.getAll().map { it.title })
    }

    @Test
    fun search() = runTest {
        dao.insertAll(listOf(Note(title = "Salom"), Note(title = "Привет"), Note(title = "Hello")))
        println("salom -> " + dao.search("salom").first().map { it.title })
        println("привет -> " + dao.search("привет").first().map { it.title })
        assertEquals(1, dao.search("salom").first().size)
    }

    @Test
    fun upsert() = runTest {
        val id = dao.insert(Note(title = "A"))
        dao.upsert(Note(id = id, title = "B"))
        dao.upsert(Note(title = "C"))
        assertEquals(2, dao.count())
        assertEquals("B", dao.getById(id)?.title)
    }
}
