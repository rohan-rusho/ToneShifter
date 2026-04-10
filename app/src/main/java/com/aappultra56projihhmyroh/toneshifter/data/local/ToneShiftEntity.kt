package com.aappultra56projihhmyroh.toneshifter.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tone_shifts")
data class ToneShiftEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val originalText: String,
    val rewrittenText: String,
    val selectedTones: String, // Comma separated
    val timestamp: Long = System.currentTimeMillis(),
    val isSaved: Boolean = false
)