package com.example.pdfscanner

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pdf_files")
data class PdfFileEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val uri : String,
    val filePath: String,
    val fileName: String,
    val lastOpened: Long?,
    val isFavorite: Boolean = false,
    val isScanned: Boolean = false
)
