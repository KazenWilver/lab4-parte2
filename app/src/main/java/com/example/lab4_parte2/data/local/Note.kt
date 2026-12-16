package com.example.lab4_parte2.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Uma nota guardada na tabela "notes". */
@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)
