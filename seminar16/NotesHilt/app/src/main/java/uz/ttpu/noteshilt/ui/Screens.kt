package uz.ttpu.noteshilt.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun NoteListScreen(
    onOpen: (Long) -> Unit,
    onNewDraft: () -> Unit,
    vm: NoteViewModel = hiltViewModel()
) {
    val notes by vm.notes.collectAsStateWithLifecycle()
    var title by remember { mutableStateOf("") }

    Column(Modifier.padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(title, { title = it }, label = { Text("New note") }, modifier = Modifier.weight(1f))
            Button(onClick = { vm.add(title); title = "" }) { Text("Add") }
        }
        TextButton(onClick = onNewDraft) { Text("Write a long draft") }

        LazyColumn {
            items(notes, key = { it.id }) { note ->
                Row(Modifier.fillMaxWidth().clickable { onOpen(note.id) }.padding(vertical = 8.dp)) {
                    Text(note.title, Modifier.weight(1f))
                    TextButton(onClick = { vm.delete(note.id) }) { Text("Delete") }
                }
            }
        }
    }
}

@Composable
fun NoteDetailScreen(vm: NoteDetailViewModel = hiltViewModel()) {
    val note by vm.note.collectAsStateWithLifecycle()
    Column(Modifier.padding(16.dp)) {
        Text("Note id: ${vm.noteId}")
        Text(note?.title ?: "Loading...")
    }
}

@Composable
fun EditTitleScreen(vm: DraftViewModel, onNext: () -> Unit) {
    val title by vm.title.collectAsStateWithLifecycle()
    Column(Modifier.padding(16.dp)) {
        OutlinedTextField(title, { vm.title.value = it }, label = { Text("Title") })
        Button(onClick = onNext) { Text("Next") }
    }
}

@Composable
fun EditBodyScreen(vm: DraftViewModel, onDone: () -> Unit) {
    val title by vm.title.collectAsStateWithLifecycle()
    val body by vm.body.collectAsStateWithLifecycle()
    Column(Modifier.padding(16.dp)) {
        Text("Draft title: $title")
        OutlinedTextField(body, { vm.body.value = it }, label = { Text("Body") })
        Button(onClick = onDone) { Text("Done") }
    }
}
