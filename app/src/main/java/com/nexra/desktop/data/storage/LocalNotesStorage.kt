package com.nexra.desktop.data.storage

import android.content.Context
import com.nexra.desktop.data.model.NoteItem
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class LocalNotesStorage(context: Context) {

    private val storageFile = File(context.filesDir, "nexra_notes.json")

    fun loadNotes(): List<NoteItem> {
        if (!storageFile.exists()) return emptyList()
        return runCatching {
            val raw = storageFile.readText(Charsets.UTF_8)
            val array = JSONArray(raw)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        NoteItem(
                            id = obj.getString("id"),
                            title = obj.optString("title", ""),
                            content = obj.optString("content", ""),
                            updatedAtMillis = obj.optLong("updatedAtMillis", 0L)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveNotes(notes: List<NoteItem>) {
        val array = JSONArray()
        notes.forEach { note ->
            val obj = JSONObject().apply {
                put("id", note.id)
                put("title", note.title)
                put("content", note.content)
                put("updatedAtMillis", note.updatedAtMillis)
            }
            array.put(obj)
        }
        storageFile.writeText(array.toString(), Charsets.UTF_8)
    }
}
