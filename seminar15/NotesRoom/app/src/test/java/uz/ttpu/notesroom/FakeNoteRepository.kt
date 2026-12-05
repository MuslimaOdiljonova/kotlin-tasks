package uz.ttpu.notesroom

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import uz.ttpu.notesroom.data.Note
import uz.ttpu.notesroom.data.NoteRepository

// In-memory fake, no Android needed
class FakeNoteRepository : NoteRepository {
    val notes = MutableStateFlow<List<Note>>(emptyList())
    private var nextId = 1L

    override fun observeAll() = notes
    override fun search(q: String) = notes.map { list -> list.filter { it.title.contains(q, ignoreCase = true) } }

    override suspend fun add(note: Note): Long {
        val id = nextId++
        notes.value = notes.value + note.copy(id = id)
        return id
    }

    override suspend fun deleteById(id: Long) {
        notes.value = notes.value.filter { it.id != id }
    }
}
