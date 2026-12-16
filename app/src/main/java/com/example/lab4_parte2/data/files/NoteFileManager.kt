package com.example.lab4_parte2.data.files

import android.content.Context
import com.example.lab4_parte2.data.local.Note
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val EXPORT_FILE_NAME = "notas.txt"
private const val DATE_PATTERN = "dd/MM/yyyy HH:mm"

/** Cria e lê um ficheiro de texto com as notas, na memória interna da app. */
class NoteFileManager(context: Context) {

    private val exportFile = File(context.applicationContext.filesDir, EXPORT_FILE_NAME)

    /** Escreve todas as notas no ficheiro e devolve o caminho onde ficou guardado. */
    suspend fun exportNotes(notes: List<Note>): String = withContext(Dispatchers.IO) {
        exportFile.writeText(notes.joinToString(separator = "\n\n") { note -> toText(note) })
        exportFile.absolutePath
    }

    /** Devolve o conteúdo do ficheiro, ou null se ainda não foi criado. */
    suspend fun readExportedNotes(): String? = withContext(Dispatchers.IO) {
        if (exportFile.exists()) exportFile.readText() else null
    }

    private fun toText(note: Note): String {
        val date = SimpleDateFormat(DATE_PATTERN, Locale.getDefault()).format(Date(note.timestamp))
        return "# ${note.title}\n$date\n${note.content}"
    }
}
