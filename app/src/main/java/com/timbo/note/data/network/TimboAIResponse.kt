package com.timbo.note.data.network

import com.google.gson.JsonObject

data class TimboAIResponse(
    val reply: String,
    val commands: List<AICommandDto>?
)

data class AICommandDto(
    val type: String?,  // "create_timbo", "set_alarm", "pin_timbo", "search_timbos", "update_timbo"
    val data: JsonObject
)
