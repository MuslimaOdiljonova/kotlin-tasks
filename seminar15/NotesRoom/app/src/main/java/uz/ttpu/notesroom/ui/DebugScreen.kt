package uz.ttpu.notesroom.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import uz.ttpu.notesroom.NotesApp
import uz.ttpu.notesroom.data.Note
import uz.ttpu.notesroom.data.Notebook
import uz.ttpu.notesroom.data.NoteTagCrossRef
import uz.ttpu.notesroom.data.Tag

// Q8, Q16, Q20: buttons to try things by hand
@Composable
fun DebugScreen(modifier: Modifier = Modifier) {
    val db = (LocalContext.current.applicationContext as NotesApp).database
    val scope = rememberCoroutineScope()
    val notebooks by db.notebookDao().notebooksWithNotes().collectAsState(initial = emptyList())
    val tags by db.tagDao().tagsWithNotes().collectAsState(initial = emptyList())

    Column(modifier.padding(16.dp)) {
        // Crashes: IllegalStateException, cannot access database on the main thread
        Button(onClick = { println(db.noteDao().getAllBlocking()) }) {
            Text("Blocking query on main thread")
        }

        Button(onClick = {
            scope.launch {
                val nb = db.notebookDao().insertReplace(Notebook(name = "Uni"))
                val n1 = db.noteDao().insert(Note(title = "Lecture 21", notebookId = nb))
                val n2 = db.noteDao().insert(Note(title = "Homework", notebookId = nb))
                val t1 = db.tagDao().insert(Tag(name = "room"))
                val t2 = db.tagDao().insert(Tag(name = "urgent"))
                db.tagDao().link(NoteTagCrossRef(n1, t1))
                db.tagDao().link(NoteTagCrossRef(n1, t2))
                db.tagDao().link(NoteTagCrossRef(n2, t2))
            }
        }) { Text("Add sample data") }

        LazyColumn {
            items(notebooks) { Text("${it.notebook.name}: ${it.notes.map { n -> n.title }}") }
            items(tags) { Text("#${it.tag.name}: ${it.notes.map { n -> n.title }}") }
        }
    }
}
