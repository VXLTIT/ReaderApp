package com.example.readerapp.data.model
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    indices = [Index("bookId"), Index("chapterStartId"), Index("chapterEndId")],
    foreignKeys = [ForeignKey(
        entity = Book::class,
        parentColumns = ["bookId"],
        childColumns = ["bookId"],
        onDelete = ForeignKey.SET_NULL
    ),
    ForeignKey(
        entity = Chapter::class,
        parentColumns = ["chapterId"],
        childColumns = ["chapterStartId"],
        onDelete = ForeignKey.SET_NULL
    ),
    ForeignKey(
        entity = Chapter::class,
        parentColumns = ["chapterId"],
        childColumns = ["chapterEndId"],
        onDelete = ForeignKey.SET_NULL
    )]
)
data class ReadingSession(
    @PrimaryKey(autoGenerate = true) val sessionId: Long = 0,
    val bookId: Long?,
    val startTime: Long,
    val endTime: Long,
    val posStart: String? = null,
    val posEnd: String? = null,
    val chapterStartId: Long? = null,
    val chapterEndId: Long? = null
)
