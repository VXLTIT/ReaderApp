package com.example.readerapp.data.model
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    indices = [Index("bookId"), Index("chapterId"), Index("colorId")],
    foreignKeys = [
        ForeignKey(
            entity = Book::class,
            parentColumns = ["bookId"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Chapter::class,
            parentColumns = ["chapterId"],
            childColumns = ["chapterId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = HighlightColor::class,
            parentColumns = ["colorId"],
            childColumns = ["colorId"],
            onDelete = ForeignKey.SET_NULL
        )
    ]
)

data class Note(
    @PrimaryKey(autoGenerate = true) val noteId: Long = 0,
    val bookId: Long,
    val chapterId: Long? = null,
    val posStart: String,
    val posEnd: String?,
    val colorId: Long?,
    val positionType: PositionType,
    val text: String,
    val createdAt: Long = System.currentTimeMillis()
)