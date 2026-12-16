package com.example.lab4_parte2.data

import com.example.lab4_parte2.data.local.Note
import com.example.lab4_parte2.data.local.NoteDao
import com.example.lab4_parte2.data.remote.SupabaseNoteDataSource
import com.example.lab4_parte2.data.remote.SupabaseProvider
import kotlinx.coroutines.flow.Flow

/**
 * Ponto único de acesso às notas.
 *
 * O ecrã lê sempre do Room (cache local), por isso a app funciona sem rede.
 * Cada alteração é também enviada para o Supabase, e [syncFromCloud]
 * traz as notas mais recentes da nuvem para a cache.
 */
class NoteRepository(
    private val noteDao: NoteDao,
    private val remoteDataSource: SupabaseNoteDataSource = SupabaseNoteDataSource()
) {

    val allNotes: Flow<List<Note>> = noteDao.getAllNotes()

    suspend fun insert(note: Note): SyncResult {
        val generatedId = noteDao.insertNote(note).toInt()
        val savedNote = note.copy(id = generatedId)
        return runOnCloud { remoteDataSource.upsert(savedNote) }
    }

    suspend fun delete(note: Note): SyncResult {
        noteDao.deleteNote(note)
        return runOnCloud { remoteDataSource.delete(note) }
    }

    /** Copia as notas do Supabase para o Room e envia as que só existem localmente. */
    suspend fun syncFromCloud(): SyncResult = runOnCloud {
        val cloudNotes = remoteDataSource.getAllNotes()
        noteDao.insertNotes(cloudNotes)

        val cloudIds = cloudNotes.map { it.id }.toSet()
        noteDao.getAllNotesOnce()
            .filterNot { localNote -> localNote.id in cloudIds }
            .forEach { localOnlyNote -> remoteDataSource.upsert(localOnlyNote) }
    }

    private suspend fun runOnCloud(action: suspend () -> Unit): SyncResult {
        if (!SupabaseProvider.isConfigured) return SyncResult.NotConfigured
        return try {
            action()
            SyncResult.Success
        } catch (error: Exception) {
            SyncResult.Failure(error.message ?: "Erro desconhecido")
        }
    }
}

/** Resultado de uma operação no Supabase. */
sealed interface SyncResult {
    data object Success : SyncResult
    data object NotConfigured : SyncResult
    data class Failure(val reason: String) : SyncResult
}
