package uz.ttpu.notesroom.data

import kotlinx.coroutines.flow.Flow

// The ViewModel only knows this interface, so tests can use a fake.
interface NoteRepository {
    fun observeAll(): Flow<List<Note>>
    fun search(q: String): Flow<List<Note>>
    suspend fun add(note: Note): Long
    suspend fun deleteById(id: Long)
}

class RoomNoteRepository(private val dao: NoteDao) : NoteRepository {
    override fun observeAll() = dao.observeAll()
    override fun search(q: String) = dao.search(q)
    override suspend fun add(note: Note) = dao.insert(note)
    override suspend fun deleteById(id: Long) {
        dao.deleteById(id)
    }
}
