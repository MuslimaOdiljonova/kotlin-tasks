package uz.ttpu.noteshilt

import androidx.lifecycle.SavedStateHandle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import uz.ttpu.noteshilt.data.FakeNoteRepository
import uz.ttpu.noteshilt.demo.NoScope
import uz.ttpu.noteshilt.demo.RetainedThing
import uz.ttpu.noteshilt.demo.SingletonThing
import uz.ttpu.noteshilt.demo.VmThing
import uz.ttpu.noteshilt.ui.NoteDetailViewModel
import uz.ttpu.noteshilt.ui.NoteViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelTest {

    @Before
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun noteViewModelAddsAndDeletes() = runTest {
        val repo = FakeNoteRepository()
        val vm = NoteViewModel(repo, NoScope(), SingletonThing(), RetainedThing(), VmThing())

        vm.add("  New  ")
        advanceUntilIdle()
        assertEquals("New", repo.observeAll().value[0].title)

        vm.delete(1)
        advanceUntilIdle()
        assertEquals(3, repo.observeAll().value.size)
    }

    @Test
    fun blankTitleIsIgnored() = runTest {
        val repo = FakeNoteRepository()
        val vm = NoteViewModel(repo, NoScope(), SingletonThing(), RetainedThing(), VmThing())
        vm.add("   ")
        advanceUntilIdle()
        assertEquals(3, repo.observeAll().value.size)
    }

    @Test
    fun detailReadsNoteIdFromSavedStateHandle() = runTest {
        val vm = NoteDetailViewModel(SavedStateHandle(mapOf("noteId" to 2L)), FakeNoteRepository())
        advanceUntilIdle()
        assertEquals(2L, vm.noteId)
        assertEquals("Sample note 2", vm.note.value?.title)
    }
}
