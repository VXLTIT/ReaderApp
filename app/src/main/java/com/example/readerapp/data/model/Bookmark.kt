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
data class Bookmark(
    @PrimaryKey(autoGenerate = true) val bookmarkId: Long = 0,
    val bookId: Long,
    val chapterId: Long?,
    val position: String,
    val positionType: PositionType,
    val createdAt: Long = System.currentTimeMillis()
)