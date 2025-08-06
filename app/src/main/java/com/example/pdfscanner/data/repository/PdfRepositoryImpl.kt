package com.example.pdfscanner.data.repository

import com.example.pdfscanner.data.local.PdfFileDao
import com.example.pdfscanner.data.local.PdfFileEntity
import com.example.pdfscanner.domain.repository.PdfRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class PdfRepositoryImpl(
    private val dao: PdfFileDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : PdfRepository {

    override fun getRecentFiles(): Flow<List<PdfFileEntity>> =
        dao.getRecentFiles()

    override fun getFavoriteFiles(): Flow<List<PdfFileEntity>> =
        dao.getFavoriteFiles()

    override suspend fun insertPdfFile(pdfFile: PdfFileEntity) = withContext(ioDispatcher) {
        dao.insertPdfFile(pdfFile)
    }

    override suspend fun updatePdfFile(pdfFile: PdfFileEntity) = withContext(ioDispatcher) {
        dao.updatePdfFile(pdfFile)
    }

    override suspend fun deletePdfFile(pdfFile: PdfFileEntity) = withContext(ioDispatcher) {
        dao.deletePdfFile(pdfFile)
    }

    override suspend fun updateFavorite(filePath: String, isFavorite: Boolean) = withContext(ioDispatcher) {
        dao.updateFavorite(filePath, isFavorite)
    }

    // Convenience queries (not in your DAO now; implemented here using getRecentFiles or add new DAO methods)
//    override suspend fun getByUri(uri: String): PdfFileEntity? = withContext(ioDispatcher) {
//        // If you have a DAO query by uri, call it; otherwise filter from recent (small cost)
//        // Better: add @Query("SELECT * FROM pdf_files WHERE uri = :uri LIMIT 1") suspend fun getByUri(uri:String): PdfFileEntity?
//        // Here we try to use DAO flows (take first emission)
//        val list = dao.getRecentFiles().toList(PdfFileEntity) // F
//        list?.firstOrNull { it.uri == uri }
//    }
//
//    override suspend fun getByFilePath(filePath: String): PdfFileEntity? = withContext(ioDispatcher) {
//        // Prefer implementing DAO query. Otherwise:
//        val list = dao.getRecentFiles()
//            .let { flow ->
//                kotlinx.coroutines.flow.firstOrNull(flow)
//            }
//        list?.firstOrNull { it.filePath == filePath }
//    }
}