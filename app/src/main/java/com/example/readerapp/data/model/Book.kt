package com.example.readerapp.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = Series::class,
            parentColumns = ["seriesId"],
            childColumns = ["seriesId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("seriesId")]
)
data class Book(
    @PrimaryKey(autoGenerate = true) val bookId: Long = 0,
    val title: String,
    val subtitle: String?,
    val description: String?,
    val coverPath: String?,
    val seriesId: Long?,
)