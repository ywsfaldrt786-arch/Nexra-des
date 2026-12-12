package com.nexra.desktop.data.repository

import com.nexra.desktop.data.model.NoteItem
import com.nexra.desktop.data.storage.LocalNotesStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class NotesRepository(private val storage: LocalNotesStorage) {

    private val _notes = MutableStateFlow(
        storage.loadNotes().sortedByDescending { it.updatedAtMillis }
    )
    val notes: StateFlow<List<NoteItem>> = _notes.asStateFlow()

    fun saveNote(id: String?, title: String, content: String): NoteItem {
        val now = System.currentTimeMillis()
        val updatedList = _notes.value.toMutableList()
        val finalNote: NoteItem

        if (id != null) {
            val index = updatedList.indexOfFirst { it.id == id }
            finalNote = NoteItem(
                id = id,
                title = title.trim(),
                content = content,
                updatedAtMillis = now
            )
            if (index >= 0) {
                updatedList[index] = finalNote
            } else {
                updatedList.add(0, finalNote)
            }
        } else {
            finalNote = NoteItem(
                id = UUID.randomUUID().toString(),
                title = title.trim(),
                content = content,
                updatedAtMillis = now
            )
            updatedList.add(0, finalNote)
        }

        val sorted = updatedList.sortedByDescending { it.updatedAtMillis }
        _notes.value = sorted
        storage.saveNotes(sorted)
        return finalNote
    }

    fun deleteNote(id: String) {
        val updated = _notes.value.filterNot { it.id == id }
        _notes.value = updated
        storage.saveNotes(updated)
    }
}
