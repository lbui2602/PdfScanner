package com.example.pdfscanner.iclick

import com.example.pdfscanner.domain.model.PdfFile

interface IClickPdf {
    fun clickPdf(pdfFile: PdfFile)
    fun deletePdf(pdfFile: PdfFile)
    fun longClickPdf(pdfFile: PdfFile)
    fun renamePdf(pdfFile: PdfFile)
}