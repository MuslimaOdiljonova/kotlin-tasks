package uz.ttpu.notesroom.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun NoteScreen(modifier: Modifier = Modifier, vm: NoteViewModel = viewModel(factory = NoteViewModel.Factory)) {
    val notes by vm.notes.collectAsStateWithLifecycle()
    val query by vm.query.collectAsStateWithLifecycle()
    val order by vm.sortOrder.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    var title by remember { mutableStateOf("") }

    println("NoteViewModel hashCode: ${vm.hashCode()}")

    Column(modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("New note") },
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = { if (vm.add(title)) title = "" }) { Text("Add") }
        }
        error?.let { Text(it) }

        OutlinedTextField(
            value = query,
            onValueChange = { vm.query.value = it },
            label = { Text("Search") },
            modifier = Modifier.fillMaxWidth()
        )

        Row {
            FilterChip(order == SortOrder.ByDate, { vm.sortOrder.value = SortOrder.ByDate }, { Text("Date") })
            Spacer(Modifier.width(8.dp))
            FilterChip(order == SortOrder.ByTitle, { vm.sortOrder.value = SortOrder.ByTitle }, { Text("Title") })
            Spacer(Modifier.width(8.dp))
            FilterChip(order == SortOrder.PinnedFirst, { vm.sortOrder.value = SortOrder.PinnedFirst }, { Text("Pinned") })
        }

        LazyColumn {
            items(notes, key = { it.id }) { note ->
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(note.title)
                        Text(note.dateText)
                    }
                    TextButton(onClick = { vm.delete(note.id) }) { Text("Delete") }
                }
                HorizontalDivider()
            }
        }
    }
}
