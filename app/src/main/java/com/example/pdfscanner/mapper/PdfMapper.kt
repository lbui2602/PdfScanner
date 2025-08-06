package com.example.pdfscanner.mapper

import com.example.pdfscanner.data.local.PdfFileEntity
import com.example.pdfscanner.domain.model.PdfFile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

fun PdfFileEntity.toDomain(): PdfFile {
    return PdfFile(
        id = this.id,
        uri = this.uri,
        filePath = this.filePath,
        fileName = this.fileName,
        lastOpened = this.lastOpened,
        isFavorite = this.isFavorite,
        isScanned = this.isScanned
    )
}
fun PdfFile.toEntity(): PdfFileEntity {
    return PdfFileEntity(
        id = this.id,
        uri = this.uri,
        filePath = this.filePath,
        fileName = this.fileName,
        lastOpened = this.lastOpened,
        isFavorite = this.isFavorite,
        isScanned = this.isScanned
    )
}

fun List<PdfFileEntity>.toDomainList(): List<PdfFile> = this.map { it.toDomain() }

fun List<PdfFile>.toEntityList(): List<PdfFileEntity> = this.map { it.toEntity() }

fun Flow<List<PdfFileEntity>>.toDomainFlow(): Flow<List<PdfFile>> =
    this.map { entities -> entities.toDomainList() }