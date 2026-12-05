package uz.ttpu.notesroom

import android.app.Application
import uz.ttpu.notesroom.data.AppDatabase

class NotesApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.get(this) }
}
