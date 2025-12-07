package com.example.readerapp.data.model
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    indices = [Index(value = ["fullName"], unique = true)]
)
data class Author(
    @PrimaryKey(autoGenerate = true) val authorId: Long = 0,
    val fullName: String,
    val firstName : String?,
    val lastName : String?,
    val patronymic : String?
)