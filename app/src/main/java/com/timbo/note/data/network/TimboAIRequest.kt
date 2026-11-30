package com.timbo.note.data.network

data class TimboAIRequest(
    val message: String,
    val history: List<MessageDto>,
    val context: TimboContextDto
)

data class MessageDto(val role: String, val content: String)

data class TimboContextDto(
    val userName: String,
    val today: String,
    val recentTimbos: List<TimboSummaryDto>,
    val currentTimbo: TimboSummaryDto?
)

data class TimboSummaryDto(
    val id: String,
    val title: String,
    val contentPreview: String,
    val hasAlarm: Boolean,
    val alarmTime: Long?
)
