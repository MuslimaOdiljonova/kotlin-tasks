package uz.ttpu.noteshilt

import kotlinx.coroutines.flow.MutableStateFlow
import uz.ttpu.noteshilt.data.Note
import uz.ttpu.noteshilt.data.NoteDao

class FakeNoteDao : NoteDao {
    val notes = MutableStateFlow<List<Note>>(emptyList())
    private var nextId = 1L

    override fun observeAll() = notes
    override suspend fun getById(id: Long) = notes.value.find { it.id == id }
    override suspend fun insert(note: Note): Long {
        val id = nextId++
        notes.value = notes.value + note.copy(id = id)
        return id
    }
    override suspend fun deleteById(id: Long) {
        notes.value = notes.value.filter { it.id != id }
    }
}
