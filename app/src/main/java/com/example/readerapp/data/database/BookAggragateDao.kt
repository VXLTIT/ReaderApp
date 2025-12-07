package com.example.readerapp.data.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface BookAggragateDao {

    @Transaction
    fun insertFullBook(): Long
}