package uz.ttpu.notesroom

import org.junit.Assert.assertEquals
import org.junit.Test
import uz.ttpu.notesroom.data.Note
import uz.ttpu.notesroom.ui.SortOrder
import uz.ttpu.notesroom.ui.sortNotes
import java.time.Instant

class SortOrderTest {

    private val notes = listOf(
        Note(id = 1, title = "Banana", createdAt = Instant.ofEpochMilli(1000)),
        Note(id = 2, title = "apple", createdAt = Instant.ofEpochMilli(5000), pinned = true),
        Note(id = 3, title = "Cherry", createdAt = Instant.ofEpochMilli(3000)),
        Note(id = 4, title = "Banana", createdAt = Instant.ofEpochMilli(4000)),
        Note(id = 5, title = "Date", createdAt = Instant.ofEpochMilli(2000), pinned = true)
    )

    @Test
    fun byDate() {
        assertEquals(listOf(2L, 4, 3, 5, 1), sortNotes(notes, SortOrder.ByDate).map { it.id })
    }

    @Test
    fun byTitle() {
        // Two "Banana": sortedBy keeps their first order (1 before 4)
        assertEquals(listOf(2L, 1, 4, 3, 5), sortNotes(notes, SortOrder.ByTitle).map { it.id })
    }

    @Test
    fun pinnedFirst() {
        assertEquals(listOf(2L, 5, 4, 3, 1), sortNotes(notes, SortOrder.PinnedFirst).map { it.id })
    }
}
