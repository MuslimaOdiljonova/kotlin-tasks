package uz.ttpu.notesroom.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import java.util.concurrent.Executors

@Database(
    entities = [
        Note::class, Notebook::class, Tag::class, NoteTagCrossRef::class,
        Contact::class, UserEntity::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun noteDao(): NoteDao
    abstract fun notebookDao(): NotebookDao
    abstract fun tagDao(): TagDao
    abstract fun contactDao(): ContactDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(context, AppDatabase::class.java, "notes.db")
                    .addMigrations(MIGRATION_1_2)
                    // Q14: log every SQL statement
                    .setQueryCallback({ sql, args ->
                        println("SQL: $sql args: $args")
                    }, Executors.newSingleThreadExecutor())
                    .build()
                    .also { INSTANCE = it }
            }
    }
}

// Version 1 -> 2: new column priority
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE note ADD COLUMN priority TEXT NOT NULL DEFAULT 'NORMAL'")
    }
}
