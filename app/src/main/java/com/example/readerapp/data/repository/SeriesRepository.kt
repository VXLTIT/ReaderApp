package com.example.readerapp.data.repository

import com.example.readerapp.data.database.SeriesDao
import com.example.readerapp.data.model.Series

class SeriesRepository(
    private val seriesDao: SeriesDao
) {
    fun observeSeries() = seriesDao.observeAll()
    suspend fun addSeries(s: Series) = seriesDao.insert(s)
    suspend fun updateSeries(s: Series) = seriesDao.update(s)
    suspend fun deleteSeries(s: Series) = seriesDao.delete(s)
}