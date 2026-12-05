package uz.ttpu.notesroom.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import uz.ttpu.notesroom.NotesApp
import uz.ttpu.notesroom.data.Note
import uz.ttpu.notesroom.data.NoteRepository
import uz.ttpu.notesroom.data.RoomNoteRepository
import java.time.ZoneId
import java.time.format.DateTimeFormatter

sealed interface SortOrder {
    data object ByDate : SortOrder
    data object ByTitle : SortOrder
    data object PinnedFirst : SortOrder
}

// What the screen shows. The composable never sees the entity.
data class NoteUi(val id: Long, val title: String, val preview: String, val dateText: String)

private val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm").withZone(ZoneId.systemDefault())

fun Note.toUi() = NoteUi(id, title, body.take(40), formatter.format(createdAt))

fun sortNotes(notes: List<Note>, order: SortOrder): List<Note> = when (order) {
    SortOrder.ByDate -> notes.sortedByDescending { it.createdAt }
    SortOrder.ByTitle -> notes.sortedBy { it.title.lowercase() }
    SortOrder.PinnedFirst -> notes.sortedWith(compareByDescending<Note> { it.pinned }.thenByDescending { it.createdAt })
}

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class NoteViewModel(private val repository: NoteRepository) : ViewModel() {

    val query = MutableStateFlow("")
    val sortOrder = MutableStateFlow<SortOrder>(SortOrder.ByDate)
    val error = MutableStateFlow<String?>(null)

    private val found = query
        .debounce(300)
        .flatMapLatest { q -> if (q.isBlank()) repository.observeAll() else repository.search(q.trim()) }

    val notes: StateFlow<List<NoteUi>> =
        combine(found, sortOrder) { list, order -> sortNotes(list, order).map { it.toUi() } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Returns true if the note was added
    fun add(title: String, body: String = ""): Boolean {
        val clean = title.trim()
        when {
            clean.isEmpty() -> { error.value = "Title is empty"; return false }
            clean.length > 100 -> { error.value = "Title is longer than 100"; return false }
        }
        error.value = null
        viewModelScope.launch { repository.add(Note(title = clean, body = body)) }
        return true
    }

    fun delete(id: Long) {
        viewModelScope.launch { repository.deleteById(id) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as NotesApp
                NoteViewModel(RoomNoteRepository(app.database.noteDao()))
            }
        }
    }
}
