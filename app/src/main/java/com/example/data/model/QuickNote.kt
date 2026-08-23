package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quick_notes")
data class QuickNote(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val content: String,
    val category: String = "Assistant", // "Assistant", "Reminder", "Task", "Voice Note"
    val timestamp: Long = System.currentTimeMillis(),
    val isCompleted: Boolean = false,
    val isPinned: Boolean = false
)
