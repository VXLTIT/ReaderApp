package com.example.readerapp.data.model
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
@Entity(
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
        )],
    indices = [Index("bookId"), Index("chapterId")]
)
data class ReadingProgress(
    @PrimaryKey(autoGenerate = true) val progressId: Long = 0,
    val bookId: Long,
    val chapterId: Long?,
    val position: String,
    val positionType: PositionType,
    val percentage: Float,
    val updatedAt: Long
)