package com.nexra.desktop.data.storage

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import com.nexra.desktop.data.model.FileEntry
import java.util.Locale

class SafFileProvider(private val context: Context) {

    fun listDirectory(treeUri: Uri): List<FileEntry> {
        val root = DocumentFile.fromTreeUri(context, treeUri) ?: return emptyList()
        return listDocumentChildren(root)
    }

    fun listFolder(folderUri: Uri): List<FileEntry> {
        val doc = DocumentFile.fromSingleUri(context, folderUri)
            ?: DocumentFile.fromTreeUri(context, folderUri)
            ?: return emptyList()
        return listDocumentChildren(doc)
    }

    fun listDocumentChildren(parent: DocumentFile): List<FileEntry> {
        val children = parent.listFiles()
        return children.mapNotNull { file ->
            val name = file.name ?: return@mapNotNull null
            FileEntry(
                uri = file.uri,
                name = name,
                isDirectory = file.isDirectory,
                sizeBytes = if (file.isDirectory) 0L else file.length(),
                mimeType = file.type,
                lastModifiedMillis = file.lastModified()
            )
        }.sortedWith(compareByDescending<FileEntry> { it.isDirectory }.thenBy { it.name.lowercase(Locale.getDefault()) })
    }

    fun openFile(entry: FileEntry): Boolean {
        val mime = entry.mimeType
            ?: context.contentResolver.getType(entry.uri)
            ?: "*/*"
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(entry.uri, mime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun formatSize(bytes: Long): String {
        if (bytes < 1024L) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024.0) return String.format(Locale.US, "%.1f KB", kb)
        val mb = kb / 1024.0
        if (mb < 1024.0) return String.format(Locale.US, "%.1f MB", mb)
        val gb = mb / 1024.0
        return String.format(Locale.US, "%.2f GB", gb)
    }
}
