package uz.ttpu.notesroom.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Ignore
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant

enum class Priority { LOW, NORMAL, HIGH }

@Entity(
    tableName = "note",
    indices = [Index("created_at"), Index("notebookId")],
    foreignKeys = [
        ForeignKey(
            entity = Notebook::class,
            parentColumns = ["id"],
            childColumns = ["notebookId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String = "",
    @ColumnInfo(name = "created_at") val createdAt: Instant = Instant.now(),
    val pinned: Boolean = false,
    val priority: Priority = Priority.NORMAL,
    val tags: List<String> = emptyList(),
    val notebookId: Long? = null
) {
    // Not saved in the table
    @Ignore
    var isSelected: Boolean = false
}
