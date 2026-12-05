package uz.ttpu.noteshilt

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import uz.ttpu.noteshilt.data.AppDatabase
import uz.ttpu.noteshilt.data.NoteDao
import uz.ttpu.noteshilt.di.DatabaseModule
import javax.inject.Singleton

// In tests the real database module is replaced by an in-memory one
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [DatabaseModule::class])
object TestDatabaseModule {

    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): AppDatabase =
        Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()

    @Provides
    fun noteDao(db: AppDatabase): NoteDao = db.noteDao()
}
