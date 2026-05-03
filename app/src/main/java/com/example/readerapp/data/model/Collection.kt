package com.example.readerapp.data.model
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    indices = [Index(value = ["name"], unique = true)]
)
data class Collection(
    @PrimaryKey(autoGenerate = true) val collectionId: Long = 0,
    val name: String,
    val description: String?,
    val order: Int
)