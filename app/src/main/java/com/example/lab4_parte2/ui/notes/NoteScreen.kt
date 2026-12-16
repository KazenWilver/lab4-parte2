package com.example.lab4_parte2.ui.notes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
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
    val fileContent by viewModel.fileContent.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()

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

        OutlinedButton(onClick = viewModel::syncWithCloud, modifier = Modifier.fillMaxWidth()) {
            Text("Sincronizar com Supabase")
        }
        FileButtons(
            onExportClick = viewModel::exportNotesToFile,
            onReadClick = viewModel::readNotesFile
        )
        statusMessage?.let { message ->
            Text(text = message, style = MaterialTheme.typography.bodySmall)
        }
        fileContent?.let { text -> FileContentCard(text) }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(items = notes, key = { note -> note.id }) { note ->
                NoteItem(note = note, onDelete = { viewModel.deleteNote(note) })
            }
        }
    }
}

@Composable
private fun FileButtons(onExportClick: () -> Unit, onReadClick: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = onExportClick, modifier = Modifier.weight(1f)) {
            Text("Exportar ficheiro")
        }
        OutlinedButton(onClick = onReadClick, modifier = Modifier.weight(1f)) {
            Text("Ler ficheiro")
        }
    }
}

@Composable
private fun FileContentCard(text: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(12.dp)
        )
    }
}
