package com.example.pdfscanner.domain.model

import androidx.room.PrimaryKey

data class PdfFile(
    val id: Int ,
    val uri : String,
    val filePath: String,
    val fileName: String,
    val lastOpened: Long?,
    val isFavorite: Boolean,
    val isScanned: Boolean
)
