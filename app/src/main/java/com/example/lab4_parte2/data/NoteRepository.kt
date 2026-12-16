package com.example.lab4_parte2.data

import com.example.lab4_parte2.data.local.Note
import com.example.lab4_parte2.data.local.NoteDao
import kotlinx.coroutines.flow.Flow

/** Ponto único de acesso às notas. O ViewModel não sabe de onde vêm os dados. */
class NoteRepository(private val noteDao: NoteDao) {

    val allNotes: Flow<List<Note>> = noteDao.getAllNotes()

    suspend fun insert(note: Note) {
        noteDao.insertNote(note)
    }

    suspend fun delete(note: Note) {
        noteDao.deleteNote(note)
    }
}
