package uz.ttpu.notesroom

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import uz.ttpu.notesroom.ui.NoteViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class NoteViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var repo: FakeNoteRepository
    private lateinit var vm: NoteViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repo = FakeNoteRepository()
        vm = NoteViewModel(repo)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun blankTitleIsRejected() = runTest {
        assertFalse(vm.add("   "))
        advanceUntilIdle()
        assertEquals(0, repo.notes.value.size)
    }

    @Test
    fun titleIsTrimmed() = runTest {
        assertTrue(vm.add("  Shopping  "))
        advanceUntilIdle()
        assertEquals("Shopping", repo.notes.value[0].title)
    }

    @Test
    fun titleLongerThan100IsRejected() = runTest {
        assertFalse(vm.add("a".repeat(101)))
        assertTrue(vm.add("a".repeat(100)))
        advanceUntilIdle()
        assertEquals(1, repo.notes.value.size)
    }

    @Test
    fun addAndDelete() = runTest {
        vm.add("First")
        vm.add("Second")
        advanceUntilIdle()
        assertEquals(2, repo.notes.value.size)

        vm.delete(repo.notes.value[0].id)
        advanceUntilIdle()
        assertEquals(listOf("Second"), repo.notes.value.map { it.title })
    }
}
