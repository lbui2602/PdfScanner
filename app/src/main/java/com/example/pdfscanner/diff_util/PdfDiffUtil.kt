package com.example.pdfscanner.diff_util

import androidx.recyclerview.widget.DiffUtil
import com.example.pdfscanner.domain.model.PdfFile

class PdfDiffCallback : DiffUtil.ItemCallback<PdfFile>() {
    override fun areItemsTheSame(oldItem: PdfFile, newItem: PdfFile): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: PdfFile, newItem: PdfFile): Boolean {
        return oldItem == newItem
    }
}
