package com.example.readerapp.data.model

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromPositionType(type: PositionType): String = type.name

    @TypeConverter
    fun toPositionType(value: String): PositionType =
        PositionType.valueOf(value)
}