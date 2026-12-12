package com.nexra.desktop.data.model

import android.net.Uri

data class FileEntry(
    val uri: Uri,
    val name: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val mimeType: String?,
    val lastModifiedMillis: Long
)
