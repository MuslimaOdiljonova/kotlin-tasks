package uz.ttpu.notesroom.data

import androidx.room.TypeConverter
import kotlinx.serialization.json.Json
import java.time.Instant

class Converters {

    @TypeConverter
    fun instantToLong(value: Instant?): Long? = value?.toEpochMilli()

    @TypeConverter
    fun longToInstant(value: Long?): Instant? = value?.let { Instant.ofEpochMilli(it) }

    // JSON, so commas and quotes inside a tag are safe
    @TypeConverter
    fun tagsToString(tags: List<String>): String = Json.encodeToString(tags)

    @TypeConverter
    fun stringToTags(text: String): List<String> = Json.decodeFromString(text)

    // Saved by name, not by ordinal
    @TypeConverter
    fun priorityToString(p: Priority): String = p.name

    @TypeConverter
    fun stringToPriority(text: String): Priority = Priority.valueOf(text)
}
