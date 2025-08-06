package com.example.pdfscanner.view.adapter

import android.content.Context
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.pdfscanner.Util
import com.example.pdfscanner.databinding.PdfItemBinding
import com.example.pdfscanner.diff_util.PdfDiffCallback
import com.example.pdfscanner.domain.model.PdfFile
import com.example.pdfscanner.helper.toDateTimeString
import com.example.pdfscanner.iclick.IClickPdf

class PdfAdapter(private val iClickPdf: IClickPdf,val context: Context) : ListAdapter<PdfFile, PdfAdapter.PdfViewHolder>(PdfDiffCallback()) {

    inner class PdfViewHolder(private val binding: PdfItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: PdfFile) {
            binding.tvFileName.text = item.fileName
            binding.tvDateTime.text = item.lastOpened!!.toDateTimeString()
            binding.llItem.setOnClickListener {
                iClickPdf.clickPdf(item)
            }
            binding.imgFile.setImageBitmap(Util.getFirstPageBitmapFromUri(context, Uri.parse(item.uri),null))
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PdfViewHolder {
        val binding = PdfItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PdfViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PdfViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}
