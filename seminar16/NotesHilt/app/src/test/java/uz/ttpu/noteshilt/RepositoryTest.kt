package uz.ttpu.noteshilt

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import uz.ttpu.noteshilt.data.RoomNoteRepository

// No Hilt, no Android: the constructor is enough
@OptIn(ExperimentalCoroutinesApi::class)
class RepositoryTest {

    @Test
    fun addAndDelete() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val dao = FakeNoteDao()
        val repo = RoomNoteRepository(dao, dispatcher)

        val id = repo.add("Hello")
        assertEquals("Hello", repo.getById(id)?.title)

        repo.delete(id)
        assertNull(repo.getById(id))
    }
}
