package uz.ttpu.noteshilt.manual

import android.content.Context
import androidx.room.Room
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import uz.ttpu.noteshilt.data.AppDatabase
import uz.ttpu.noteshilt.data.GitHubService
import uz.ttpu.noteshilt.data.NoteRepository
import uz.ttpu.noteshilt.data.RoomNoteRepository
import kotlinx.coroutines.Dispatchers

// Q3: manual DI, everything is created by hand in one place.
// Not used by the app anymore: Hilt does the same work now.
class AppContainer(context: Context) {

    val okHttpClient: OkHttpClient = OkHttpClient.Builder().build()
        .also { println("created OkHttpClient") }

    val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl("https://api.github.com/")
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .also { println("created Retrofit") }

    val gitHubService: GitHubService = retrofit.create(GitHubService::class.java)

    val database: AppDatabase = Room.databaseBuilder(context, AppDatabase::class.java, "notes.db").build()
        .also { println("created AppDatabase") }

    val noteRepository: NoteRepository = RoomNoteRepository(database.noteDao(), Dispatchers.IO)
        .also { println("created NoteRepository") }
}
