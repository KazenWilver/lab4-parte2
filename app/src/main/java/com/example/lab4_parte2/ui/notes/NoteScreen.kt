package com.example.lab4_parte2.ui.notes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lab4_parte2.ui.settings.SettingSwitch

/** Ecrã principal: formulário para criar notas e lista de notas guardadas. */
@Composable
fun NoteScreen(
    isDarkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NoteViewModel = viewModel()
) {
    val notes by viewModel.allNotes.collectAsState()
    val title by viewModel.noteTitle.collectAsState()
    val content by viewModel.noteContent.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = "As minhas notas", style = MaterialTheme.typography.headlineSmall)

        SettingSwitch(
            label = "Tema escuro",
            checked = isDarkTheme,
            onCheckedChange = onDarkThemeChange
        )

        OutlinedTextField(
            value = title,
            onValueChange = viewModel::updateTitle,
            label = { Text("Título") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = content,
            onValueChange = viewModel::updateContent,
            label = { Text("Conteúdo") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = viewModel::saveNote, modifier = Modifier.fillMaxWidth()) {
            Text("Guardar nota")
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(items = notes, key = { note -> note.id }) { note ->
                NoteItem(note = note, onDelete = { viewModel.deleteNote(note) })
            }
        }
    }
}
