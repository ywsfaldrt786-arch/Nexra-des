package com.nexra.desktop.data.model

data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val timestampMillis: Long,
    val appId: NexraAppId? = null
)
