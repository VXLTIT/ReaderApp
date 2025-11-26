package com.example.readerapp.data.model
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class HighlightColor(
    @PrimaryKey(autoGenerate = true) val colorId: Long = 0,
    val colorValue: Long,
    val name: String?
)