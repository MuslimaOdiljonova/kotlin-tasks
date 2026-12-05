package uz.ttpu.notesroom

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import uz.ttpu.notesroom.data.Converters
import uz.ttpu.notesroom.data.Priority

class ConvertersTest {

    private val c = Converters()

    @Test
    fun emptyList() {
        assertEquals(emptyList<String>(), c.stringToTags(c.tagsToString(emptyList())))
    }

    @Test
    fun tagWithComma() {
        val tags = listOf("a,b", "c")
        assertEquals(tags, c.stringToTags(c.tagsToString(tags)))
    }

    @Test
    fun tagWithQuote() {
        val tags = listOf("say \"hi\"")
        assertEquals(tags, c.stringToTags(c.tagsToString(tags)))
    }

    @Test
    fun nullInstant() {
        assertNull(c.longToInstant(c.instantToLong(null)))
    }

    @Test
    fun priorityByName() {
        assertEquals("HIGH", c.priorityToString(Priority.HIGH))
        assertEquals(Priority.LOW, c.stringToPriority("LOW"))
    }
}
