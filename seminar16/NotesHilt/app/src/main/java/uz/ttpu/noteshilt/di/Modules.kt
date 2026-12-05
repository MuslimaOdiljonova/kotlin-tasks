package uz.ttpu.noteshilt.di

import android.content.Context
import androidx.room.Room
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import uz.ttpu.noteshilt.data.AppDatabase
import uz.ttpu.noteshilt.data.FakeNoteRepository
import uz.ttpu.noteshilt.data.GitHubService
import uz.ttpu.noteshilt.data.NoteDao
import uz.ttpu.noteshilt.data.NoteRepository
import uz.ttpu.noteshilt.data.RoomNoteRepository
import uz.ttpu.noteshilt.log.LogcatLogger
import uz.ttpu.noteshilt.log.Logger
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class LoggingModule {
    // To use the file logger, change LogcatLogger to FileLogger here only
    @Binds
    abstract fun bindLogger(impl: LogcatLogger): Logger
}

@Module
@InstallIn(SingletonComponent::class)
object ConfigModule {

    @Provides
    @BaseUrl
    fun baseUrl(): String = "https://api.github.com/"

    @Provides
    @IoDispatcher
    fun ioDispatcher(): CoroutineDispatcher = Dispatchers.IO
}

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    @ApiClient
    fun apiClient(): OkHttpClient {
        println("created api OkHttpClient")
        return OkHttpClient.Builder().callTimeout(10, TimeUnit.SECONDS).build()
    }

    @Provides
    @Singleton
    @DownloadClient
    fun downloadClient(): OkHttpClient {
        println("created download OkHttpClient")
        return OkHttpClient.Builder().callTimeout(60, TimeUnit.SECONDS).build()
    }

    @Provides
    @Singleton
    fun retrofit(@ApiClient client: OkHttpClient, @BaseUrl baseUrl: String): Retrofit {
        println("created Retrofit")
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun gitHubService(retrofit: Retrofit): GitHubService = retrofit.create(GitHubService::class.java)
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "notes.db").build()

    @Provides
    fun noteDao(db: AppDatabase): NoteDao = db.noteDao()
}

// Q23: set to true to run the app with sample data
const val USE_FAKE_DATA = false

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    @Provides
    @Singleton
    fun noteRepository(room: RoomNoteRepository, fake: FakeNoteRepository): NoteRepository =
        if (USE_FAKE_DATA) fake else room
}
