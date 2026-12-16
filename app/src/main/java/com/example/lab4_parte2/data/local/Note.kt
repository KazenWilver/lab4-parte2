package com.example.lab4_parte2.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

/**
 * Uma nota. A mesma classe serve para a tabela "notes" do Room (@Entity)
 * e para a tabela "notes" do Supabase (@Serializable, convertida em JSON).
 */
@Serializable
@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)
