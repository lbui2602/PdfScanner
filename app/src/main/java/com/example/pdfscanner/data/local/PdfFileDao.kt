package com.example.pdfscanner.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PdfFileDao {

    @Query("SELECT * FROM pdf_files ORDER BY lastOpened DESC")
    fun getRecentFiles(): Flow<List<PdfFileEntity>>

    @Query("SELECT * FROM pdf_files WHERE isFavorite = 1")
    fun getFavoriteFiles(): Flow<List<PdfFileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPdfFile(pdfFile: PdfFileEntity)

    @Update
    suspend fun updatePdfFile(pdfFile: PdfFileEntity)

    @Delete
    suspend fun deletePdfFile(pdfFile: PdfFileEntity)

    @Query("UPDATE pdf_files SET isFavorite = :isFavorite WHERE filePath = :filePath")
    suspend fun updateFavorite(filePath: String, isFavorite: Boolean)

    @Query("SELECT * FROM pdf_files WHERE uri = :uri LIMIT 1")
    suspend fun getByUri(uri: String): PdfFileEntity?

    @Query("SELECT * FROM pdf_files WHERE filePath = :filePath LIMIT 1")
    suspend fun getByFilePath(filePath: String): PdfFileEntity?

}
