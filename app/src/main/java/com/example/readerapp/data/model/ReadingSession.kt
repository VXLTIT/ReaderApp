package com.example.readerapp.data.model
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    indices = [Index("bookId")],
    foreignKeys = [ForeignKey(
        entity = Book::class,
        parentColumns = ["bookId"],
        childColumns = ["bookId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class ReadingSession(
    @PrimaryKey(autoGenerate = true) val sessionId: Long = 0,
    val bookId: Long,
    val startTime: Long,
    val endTime: Long?,
    val posStart: String,
    val posEnd: String?,
    val chapterStartId: Long?,
    val chapterEndId: Long?
)
