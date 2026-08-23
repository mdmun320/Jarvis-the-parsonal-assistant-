package com.example.data.model

import java.util.UUID

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val actionType: ActionType? = null,
    val actionDetails: String? = null,
    val actionSuccess: Boolean? = null,
    val suggestedActions: List<String> = emptyList(),
    val isSpeaking: Boolean = false
)
