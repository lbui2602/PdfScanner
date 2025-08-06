package com.example.pdfscanner.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "pdf_files",
    indices = [Index(value = ["uri"], unique = true)])

data class PdfFileEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val uri : String,
    val filePath: String,
    val fileName: String,
    val lastOpened: Long?,
    val isFavorite: Boolean = false,
    val isScanned: Boolean = false
)

