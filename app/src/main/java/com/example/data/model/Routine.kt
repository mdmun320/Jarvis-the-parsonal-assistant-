package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "routines")
data class Routine(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val triggerPhrase: String,
    val description: String,
    val actionsJson: String, // comma separated or serialized actions
    val iconName: String = "bolt",
    val isEnabled: Boolean = true,
    val executionCount: Int = 0,
    val lastExecutedAt: Long = 0
)
