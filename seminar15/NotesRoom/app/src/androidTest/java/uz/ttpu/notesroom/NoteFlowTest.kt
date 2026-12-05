package uz.ttpu.notesroom

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import uz.ttpu.notesroom.data.AppDatabase
import uz.ttpu.notesroom.data.Note
import uz.ttpu.notesroom.data.Tag

@RunWith(AndroidJUnit4::class)
class NoteFlowTest {

    private lateinit var db: AppDatabase

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
    }

    @After
    fun closeDb() = db.close()

    @Test
    fun emitsEmptyThenInserted() = runTest {
        db.noteDao().observeAll().test {
            assertEquals(0, awaitItem().size)
            db.noteDao().insert(Note(title = "A"))
            assertEquals(listOf("A"), awaitItem().map { it.title })
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun updateEmitsNewList() = runTest {
        val id = db.noteDao().insert(Note(title = "A"))
        db.noteDao().observeAll().test {
            assertEquals("A", awaitItem()[0].title)
            db.noteDao().update(Note(id = id, title = "B"))
            assertEquals("B", awaitItem()[0].title)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun otherTableDoesNotEmit() = runTest {
        db.noteDao().observeAll().test {
            awaitItem()
            db.tagDao().insert(Tag(name = "x"))
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }
}
