package uz.ttpu.notesroom.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "notebook")
data class Notebook(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)

data class NotebookWithNotes(
    @Embedded val notebook: Notebook,
    @Relation(parentColumn = "id", entityColumn = "notebookId")
    val notes: List<Note>
)
