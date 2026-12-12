package com.nexra.desktop.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nexra.desktop.R
import com.nexra.desktop.data.model.NoteItem
import com.nexra.desktop.data.repository.NotesRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotesApp(
    notesRepository: NotesRepository,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val notes by notesRepository.notes.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedNoteId by remember { mutableStateOf<String?>(null) }
    var editorTitle by remember { mutableStateOf("") }
    var editorContent by remember { mutableStateOf("") }
    var isEditingMobile by remember { mutableStateOf(false) }

    val savedMsg = stringResource(R.string.notes_saved_msg)

    val filteredNotes = remember(notes, searchQuery) {
        if (searchQuery.isBlank()) notes
        else notes.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.content.contains(searchQuery, ignoreCase = true)
        }
    }

    fun startNewNote() {
        selectedNoteId = null
        editorTitle = ""
        editorContent = ""
        isEditingMobile = true
    }

    fun selectNote(note: NoteItem) {
        selectedNoteId = note.id
        editorTitle = note.title
        editorContent = note.content
        isEditingMobile = true
    }

    fun saveCurrent() {
        if (editorTitle.isBlank() && editorContent.isBlank()) return
        val saved = notesRepository.saveNote(
            id = selectedNoteId,
            title = editorTitle.ifBlank { editorContent.lineSequence().firstOrNull()?.take(32) ?: "Note" },
            content = editorContent
        )
        selectedNoteId = saved.id
        editorTitle = saved.title
        onNotify(savedMsg)
    }

    fun deleteCurrent() {
        val id = selectedNoteId ?: return
        notesRepository.deleteNote(id)
        selectedNoteId = null
        editorTitle = ""
        editorContent = ""
        isEditingMobile = false
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 460.dp

        if (isWide) {
            Row(modifier = Modifier.fillMaxSize()) {
                NotesListPane(
                    notes = filteredNotes,
                    selectedId = selectedNoteId,
                    searchQuery = searchQuery,
                    onSearchChange = { searchQuery = it },
                    onNewNote = { startNewNote() },
                    onSelectNote = { selectNote(it) },
                    modifier = Modifier
                        .width(210.dp)
                        .fillMaxHeight()
                )
                NotesEditorPane(
                    title = editorTitle,
                    content = editorContent,
                    canDelete = selectedNoteId != null,
                    showBack = false,
                    onBack = {},
                    onTitleChange = { editorTitle = it },
                    onContentChange = { editorContent = it },
                    onSave = { saveCurrent() },
                    onDelete = { deleteCurrent() },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        } else {
            if (isEditingMobile) {
                NotesEditorPane(
                    title = editorTitle,
                    content = editorContent,
                    canDelete = selectedNoteId != null,
                    showBack = true,
                    onBack = { isEditingMobile = false },
                    onTitleChange = { editorTitle = it },
                    onContentChange = { editorContent = it },
                    onSave = { saveCurrent() },
                    onDelete = { deleteCurrent() },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                NotesListPane(
                    notes = filteredNotes,
                    selectedId = selectedNoteId,
                    searchQuery = searchQuery,
                    onSearchChange = { searchQuery = it },
                    onNewNote = { startNewNote() },
                    onSelectNote = { selectNote(it) },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun NotesListPane(
    notes: List<NoteItem>,
    selectedId: String?,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onNewNote: () -> Unit,
    onSelectNote: (NoteItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormat = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }

    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.app_notes),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            IconButton(onClick = onNewNote, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.notes_new)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text(stringResource(R.string.notes_search_hint), style = MaterialTheme.typography.bodySmall) },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodySmall,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (notes.isEmpty()) {
            Text(
                text = stringResource(R.string.notes_empty),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(8.dp)
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(notes, key = { it.id }) { note ->
                    val isSelected = note.id == selectedId
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                else MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                            )
                            .clickable { onSelectNote(note) }
                            .padding(10.dp)
                    ) {
                        Text(
                            text = note.title.ifBlank { "Untitled" },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = dateFormat.format(Date(note.updatedAtMillis)),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotesEditorPane(
    title: String,
    content: String,
    canDelete: Boolean,
    showBack: Boolean,
    onBack: () -> Unit,
    onTitleChange: (String) -> Unit,
    onContentChange: (String) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (showBack) {
                    IconButton(onClick = onBack, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                    }
                }
                Button(onClick = onSave) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.notes_save))
                }
            }

            if (canDelete) {
                TextButton(onClick = onDelete) {
                    Icon(
                        Icons.Rounded.Delete,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.notes_delete), color = MaterialTheme.colorScheme.error)
                }
            }
        }

        OutlinedTextField(
            value = title,
            onValueChange = onTitleChange,
            placeholder = { Text(stringResource(R.string.notes_title_hint)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

        OutlinedTextField(
            value = content,
            onValueChange = onContentChange,
            placeholder = { Text(stringResource(R.string.notes_body_hint)) },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
    }
}
