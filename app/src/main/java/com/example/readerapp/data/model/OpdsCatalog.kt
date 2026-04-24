package com.example.readerapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "OpdsCatalog")
data class OpdsCatalog(
    @PrimaryKey(autoGenerate = true) val opdsId: Long = 0,
    val title: String,
    val url: String,
    val description: String
)
