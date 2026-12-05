package uz.ttpu.notesroom.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {

    @Insert
    suspend fun insert(note: Note): Long

    @Insert
    suspend fun insertAll(notes: List<Note>): List<Long>

    @Update
    suspend fun update(note: Note): Int

    @Delete
    suspend fun delete(note: Note): Int

    @Query("DELETE FROM note WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Upsert
    suspend fun upsert(note: Note)

    @Query("SELECT * FROM note ORDER BY created_at DESC")
    fun observeAll(): Flow<List<Note>>

    @Query("SELECT * FROM note ORDER BY created_at DESC")
    suspend fun getAll(): List<Note>

    // Not suspend: Room throws if this is called on the main thread
    @Query("SELECT * FROM note ORDER BY created_at DESC")
    fun getAllBlocking(): List<Note>

    @Query("SELECT * FROM note WHERE id = :id")
    suspend fun getById(id: Long): Note?

    @Query("SELECT * FROM note WHERE title LIKE '%' || :q || '%' ORDER BY created_at DESC")
    fun search(q: String): Flow<List<Note>>

    @Query("SELECT COUNT(*) FROM note")
    suspend fun count(): Int

    @Query("SELECT * FROM note WHERE created_at > :time")
    suspend fun createdAfter(time: Long): List<Note>

    @Transaction
    @Query("SELECT * FROM note")
    fun notesWithTags(): Flow<List<NoteWithTags>>
}

@Dao
interface NotebookDao {

    @Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    suspend fun insertReplace(notebook: Notebook): Long

    @Upsert
    suspend fun upsert(notebook: Notebook)

    @Delete
    suspend fun delete(notebook: Notebook)

    // @Transaction: the notebooks and their notes are read together
    @Transaction
    @Query("SELECT * FROM notebook")
    fun notebooksWithNotes(): Flow<List<NotebookWithNotes>>
}

@Dao
interface TagDao {

    @Insert
    suspend fun insert(tag: Tag): Long

    @Insert
    suspend fun link(ref: NoteTagCrossRef)

    @Transaction
    @Query("SELECT * FROM tag")
    fun tagsWithNotes(): Flow<List<TagWithNotes>>
}

@Dao
interface ContactDao {
    @Insert
    suspend fun insert(contact: Contact): Long
}

@Dao
interface UserDao {

    @Query("SELECT * FROM user ORDER BY id")
    fun observeAll(): Flow<List<UserEntity>>

    @Insert
    suspend fun insertAll(users: List<UserEntity>)

    @Query("DELETE FROM user")
    suspend fun clear()

    // Delete and insert in one transaction
    @Transaction
    suspend fun replaceAll(users: List<UserEntity>) {
        clear()
        insertAll(users)
    }
}
