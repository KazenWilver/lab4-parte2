package com.example.lab4_parte2.data.remote

import com.example.lab4_parte2.data.local.Note
import io.github.jan.supabase.postgrest.from

private const val NOTES_TABLE = "notes"

/** Lê e grava notas na tabela "notes" do Supabase (API REST do PostgREST). */
class SupabaseNoteDataSource {

    private val notesTable get() = SupabaseProvider.client.from(NOTES_TABLE)

    suspend fun getAllNotes(): List<Note> =
        notesTable.select().decodeList<Note>()

    /** Insere a nota ou atualiza-a se o id já existir. */
    suspend fun upsert(note: Note) {
        notesTable.upsert(note)
    }

    suspend fun delete(note: Note) {
        notesTable.delete {
            filter { eq("id", note.id) }
        }
    }
}
