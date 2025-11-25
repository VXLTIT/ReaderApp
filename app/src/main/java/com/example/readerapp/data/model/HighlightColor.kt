package com.example.readerapp.data.model
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

data class HighlightColor(
    @PrimaryKey(autoGenerate = true) val colorId: Long = 0,
    val colorValue: Long,
    val name: String?
)