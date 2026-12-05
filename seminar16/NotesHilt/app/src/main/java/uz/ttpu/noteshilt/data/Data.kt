package uz.ttpu.noteshilt.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.flow.Flow
import retrofit2.http.GET
import retrofit2.http.Query as Q

@Entity(tableName = "note")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String = ""
)

@Dao
interface NoteDao {
    @Query("SELECT * FROM note ORDER BY id DESC")
    fun observeAll(): Flow<List<Note>>

    @Query("SELECT * FROM note WHERE id = :id")
    suspend fun getById(id: Long): Note?

    @Insert
    suspend fun insert(note: Note): Long

    @Query("DELETE FROM note WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Database(entities = [Note::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
}

data class User(
    val id: Long,
    val login: String,
    @SerializedName("avatar_url") val avatarUrl: String?
)

interface GitHubService {
    @GET("/users")
    suspend fun users(@Q("per_page") perPage: Int = 5): List<User>
}
