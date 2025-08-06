package com.example.pdfscanner.domain.repository

import com.example.pdfscanner.data.local.PdfFileEntity
import com.example.pdfscanner.domain.model.PdfFile
import kotlinx.coroutines.flow.Flow

interface PdfRepository {
    fun getRecentFiles(): Flow<List<PdfFileEntity>>
    fun getFavoriteFiles(): Flow<List<PdfFileEntity>>

    suspend fun insertPdfFile(pdfFile: PdfFileEntity)
    suspend fun updatePdfFile(pdfFile: PdfFileEntity)
    suspend fun deletePdfFile(pdfFile: PdfFileEntity)

    suspend fun updateFavorite(filePath: String, isFavorite: Boolean)

//    suspend fun getByUri(uri: String): PdfFileEntity?
//    suspend fun getByFilePath(filePath: String): PdfFileEntity?
}