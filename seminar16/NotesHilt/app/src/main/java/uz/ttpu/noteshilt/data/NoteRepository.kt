package uz.ttpu.noteshilt.data

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.withContext
import uz.ttpu.noteshilt.di.IoDispatcher
import javax.inject.Inject

interface NoteRepository {
    fun observeAll(): Flow<List<Note>>
    suspend fun getById(id: Long): Note?
    suspend fun add(title: String): Long
    suspend fun delete(id: Long)
}

class RoomNoteRepository @Inject constructor(
    private val dao: NoteDao,
    @IoDispatcher private val io: CoroutineDispatcher
) : NoteRepository {
    override fun observeAll() = dao.observeAll()
    override suspend fun getById(id: Long) = withContext(io) { dao.getById(id) }
    override suspend fun add(title: String) = withContext(io) { dao.insert(Note(title = title)) }
    override suspend fun delete(id: Long) = withContext(io) { dao.deleteById(id) }
}

// Sample data, used in the debug mode and in tests
class FakeNoteRepository @Inject constructor() : NoteRepository {
    private val notes = MutableStateFlow(
        listOf(Note(1, "Sample note 1"), Note(2, "Sample note 2"), Note(3, "Sample note 3"))
    )
    private var nextId = 4L

    override fun observeAll() = notes
    override suspend fun getById(id: Long) = notes.value.find { it.id == id }
    override suspend fun add(title: String): Long {
        val id = nextId++
        notes.value = listOf(Note(id, title)) + notes.value
        return id
    }
    override suspend fun delete(id: Long) {
        notes.value = notes.value.filter { it.id != id }
    }
}
