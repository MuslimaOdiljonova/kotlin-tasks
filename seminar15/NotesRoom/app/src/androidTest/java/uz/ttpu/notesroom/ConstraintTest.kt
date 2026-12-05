package uz.ttpu.notesroom

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import uz.ttpu.notesroom.data.AppDatabase
import uz.ttpu.notesroom.data.Note
import uz.ttpu.notesroom.data.Notebook
import uz.ttpu.notesroom.data.NoteTagCrossRef
import uz.ttpu.notesroom.data.Tag

@RunWith(AndroidJUnit4::class)
class ConstraintTest {

    private lateinit var db: AppDatabase

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun closeDb() = db.close()

    @Test
    fun deletingNotebookDeletesItsNotes() = runTest {
        val nbId = db.notebookDao().insertReplace(Notebook(name = "Uni"))
        db.noteDao().insert(Note(title = "a", notebookId = nbId))
        db.noteDao().insert(Note(title = "b", notebookId = nbId))

        db.notebookDao().delete(Notebook(id = nbId, name = "Uni"))
        assertEquals(0, db.noteDao().count())
    }

    @Test
    fun noteWithMissingNotebookThrows() {
        val e = assertThrows(SQLiteConstraintException::class.java) {
            kotlinx.coroutines.runBlocking { db.noteDao().insert(Note(title = "x", notebookId = 42)) }
        }
        println(e)
    }

    @Test
    fun duplicatePrimaryKeyThrows() {
        assertThrows(SQLiteConstraintException::class.java) {
            kotlinx.coroutines.runBlocking {
                db.noteDao().insert(Note(id = 1, title = "a"))
                db.noteDao().insert(Note(id = 1, title = "b"))
            }
        }
    }

    @Test
    fun replaceLosesNotesButUpsertDoesNot() = runTest {
        val nbId = db.notebookDao().insertReplace(Notebook(name = "Uni"))
        repeat(3) { db.noteDao().insert(Note(title = "n$it", notebookId = nbId)) }

        // REPLACE deletes the old row first -> CASCADE deletes the notes
        db.notebookDao().insertReplace(Notebook(id = nbId, name = "Uni"))
        println("notes after REPLACE: ${db.noteDao().count()}")
        assertEquals(0, db.noteDao().count())

        repeat(3) { db.noteDao().insert(Note(title = "n$it", notebookId = nbId)) }
        // UPSERT updates the row in place -> notes stay
        db.notebookDao().upsert(Notebook(id = nbId, name = "Uni 2"))
        println("notes after UPSERT: ${db.noteDao().count()}")
        assertEquals(3, db.noteDao().count())
    }

    @Test
    fun manyToMany() = runTest {
        val n1 = db.noteDao().insert(Note(title = "Note 1"))
        val n2 = db.noteDao().insert(Note(title = "Note 2"))
        val t1 = db.tagDao().insert(Tag(name = "uni"))
        val t2 = db.tagDao().insert(Tag(name = "home"))
        val t3 = db.tagDao().insert(Tag(name = "urgent"))
        db.tagDao().link(NoteTagCrossRef(n1, t1))
        db.tagDao().link(NoteTagCrossRef(n1, t3))
        db.tagDao().link(NoteTagCrossRef(n2, t2))
        db.tagDao().link(NoteTagCrossRef(n2, t3))

        val notes = db.noteDao().notesWithTags().first()
        val tags = db.tagDao().tagsWithNotes().first()
        println(notes.map { it.note.title to it.tags.map { t -> t.name } })
        println(tags.map { it.tag.name to it.notes.map { n -> n.title } })
        assertEquals(2, tags.first { it.tag.name == "urgent" }.notes.size)
    }
}
