package com.example.readerapp.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    foreignKeys = [ForeignKey(
        entity = Book::class,
        parentColumns = ["bookId"],
        childColumns = ["bookId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [
        Index("bookId"),
        Index(value = ["fileHash"], unique = true)
    ]
)
data class BookFile(
    @PrimaryKey(autoGenerate = true) val fileId: Long = 0,
    val bookId: Long,
    val filePath: String,
    val coverPath: String?,
    val format: String,
    val isPrimary: Boolean,
    val fileHash: String,
    val sizeBytes: Long?,
    val addedAt: Long
)