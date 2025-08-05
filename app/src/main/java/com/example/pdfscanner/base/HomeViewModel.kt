package com.example.pdfscanner.base

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.pdfscanner.PdfFileEntity
import com.example.pdfscanner.PdfRepository
import kotlinx.coroutines.launch

class HomeViewModel(private val repo: PdfRepository) : ViewModel() {

    val recentFiles = repo.getRecentFiles().asLiveData()

    fun savePdf(uri: Uri, context: Context) {
        viewModelScope.launch {
            try {
                // Lấy thông tin file
                val fileName = getFileName(context, uri)
                val fileSize = getFileSize(context, uri)

                val pdfEntity = PdfFileEntity(
                    uri = uri.toString(),
                    filePath = uri.path ?: "",
                    fileName = fileName ?: "Unknown",
                    lastOpened = System.currentTimeMillis(),
                    isFavorite = false,
                    isScanned = false
                )

                repo.insertPdfFile(pdfEntity)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    private fun getFileName(context: Context, uri: Uri): String? {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        return cursor?.use {
            val nameIndex = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (it.moveToFirst()) it.getString(nameIndex) else null
        }
    }

    private fun getFileSize(context: Context, uri: Uri): Long {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        return cursor?.use {
            val sizeIndex = it.getColumnIndex(android.provider.OpenableColumns.SIZE)
            if (it.moveToFirst()) it.getLong(sizeIndex) else 0
        } ?: 0
    }

    fun addPdf(pdf: PdfFileEntity) {
        viewModelScope.launch {
            repo.insertPdfFile(pdf)
        }
    }

    fun toggleFavorite(filePath: String, current: Boolean) {
        viewModelScope.launch {
            repo.updateFavorite(filePath, !current)
        }
    }
}
