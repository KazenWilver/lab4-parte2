package com.example.lab4_parte2.ui.notes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab4_parte2.data.NoteRepository
import com.example.lab4_parte2.data.SyncResult
import com.example.lab4_parte2.data.files.NoteFileManager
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

    private val noteFileManager = NoteFileManager(application)

    val allNotes: StateFlow<List<Note>> = repository.allNotes.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
    )

    private val _noteTitle = MutableStateFlow("")
    val noteTitle: StateFlow<String> = _noteTitle.asStateFlow()

    private val _noteContent = MutableStateFlow("")
    val noteContent: StateFlow<String> = _noteContent.asStateFlow()

    private val _fileContent = MutableStateFlow<String?>(null)
    val fileContent: StateFlow<String?> = _fileContent.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    init {
        syncWithCloud()
    }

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
            val result = repository.insert(Note(title = title, content = content))
            clearForm()
            showSyncResult(result, successMessage = "Nota guardada no Room e no Supabase")
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            val result = repository.delete(note)
            showSyncResult(result, successMessage = "Nota apagada no Room e no Supabase")
        }
    }

    fun syncWithCloud() {
        viewModelScope.launch {
            val result = repository.syncFromCloud()
            showSyncResult(result, successMessage = "Notas sincronizadas com o Supabase")
        }
    }

    fun exportNotesToFile() {
        viewModelScope.launch {
            val filePath = noteFileManager.exportNotes(allNotes.value)
            _statusMessage.value = "Notas exportadas para $filePath"
        }
    }

    fun readNotesFile() {
        viewModelScope.launch {
            val content = noteFileManager.readExportedNotes()
            _fileContent.value = content ?: "O ficheiro ainda não existe. Exporte as notas primeiro."
        }
    }

    private fun showSyncResult(result: SyncResult, successMessage: String) {
        _statusMessage.value = when (result) {
            SyncResult.Success -> successMessage
            SyncResult.NotConfigured -> "Supabase não configurado: dados guardados só no Room"
            is SyncResult.Failure -> "Sem ligação ao Supabase (${result.reason}). Dados guardados no Room"
        }
    }

    private fun clearForm() {
        _noteTitle.value = ""
        _noteContent.value = ""
    }
}
