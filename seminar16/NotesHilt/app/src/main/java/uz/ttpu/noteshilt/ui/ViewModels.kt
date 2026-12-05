package uz.ttpu.noteshilt.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import uz.ttpu.noteshilt.data.Note
import uz.ttpu.noteshilt.data.NoteRepository
import uz.ttpu.noteshilt.demo.NoScope
import uz.ttpu.noteshilt.demo.RetainedThing
import uz.ttpu.noteshilt.demo.SingletonThing
import uz.ttpu.noteshilt.demo.VmThing
import javax.inject.Inject

@HiltViewModel
class NoteViewModel @Inject constructor(
    private val repository: NoteRepository,
    // Q16: only here to count the creations
    noScope: NoScope,
    singleton: SingletonThing,
    retained: RetainedThing,
    vmThing: VmThing
) : ViewModel() {

    val notes: StateFlow<List<Note>> = repository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun add(title: String) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch { repository.add(clean) }
    }

    fun delete(id: Long) {
        viewModelScope.launch { repository.delete(id) }
    }
}

@HiltViewModel
class NoteDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: NoteRepository
) : ViewModel() {

    // The route argument "noteId"
    val noteId: Long = checkNotNull(savedStateHandle["noteId"])

    val note = MutableStateFlow<Note?>(null)

    init {
        viewModelScope.launch { note.value = repository.getById(noteId) }
    }
}

// Q25: one draft shared by the two edit screens
@HiltViewModel
class DraftViewModel @Inject constructor() : ViewModel() {
    val title = MutableStateFlow("")
    val body = MutableStateFlow("")

    override fun onCleared() {
        println("DraftViewModel onCleared")
    }
}
