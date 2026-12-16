package com.example.lab4_parte2.ui.notes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab4_parte2.data.NoteRepository
import com.example.lab4_parte2.data.local.Note
import com.example.lab4_parte2.data.local.NoteDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val STOP_TIMEOUT_MILLIS = 5_000L

class NoteViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = NoteRepository(
        NoteDatabase.getDatabase(application).noteDao()
    )

    val allNotes: StateFlow<List<Note>> = repository.allNotes.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
    )

    private val _noteTitle = MutableStateFlow("")
    val noteTitle: StateFlow<String> = _noteTitle.asStateFlow()

    private val _noteContent = MutableStateFlow("")
    val noteContent: StateFlow<String> = _noteContent.asStateFlow()

    fun updateTitle(newTitle: String) {
        _noteTitle.value = newTitle
    }

    fun updateContent(newContent: String) {
        _noteContent.value = newContent
    }

    fun saveNote() {
        val title = _noteTitle.value.trim()
        val content = _noteContent.value.trim()
        if (title.isBlank() && content.isBlank()) return

        viewModelScope.launch {
            repository.insert(Note(title = title, content = content))
            clearForm()
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch { repository.delete(note) }
    }

    private fun clearForm() {
        _noteTitle.value = ""
        _noteContent.value = ""
    }
}
