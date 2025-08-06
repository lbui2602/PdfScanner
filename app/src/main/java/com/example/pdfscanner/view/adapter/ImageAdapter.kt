package com.example.pdfscanner.view.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.example.pdfscanner.R

class ImageAdapter(
    private val items: List<Uri>,
    private val loader: (ImageView, Uri) -> Unit
) : RecyclerView.Adapter<ImageAdapter.VH>() {

    private val selected = mutableSetOf<Uri>()
    fun getSelected() = selected.toList()

    inner class VH(val view: View) : RecyclerView.ViewHolder(view) {
        val img: ImageView = view.findViewById(R.id.imgThumb)
        val overlay: View = view.findViewById(R.id.overlay)
        val check: ImageView = view.findViewById(R.id.check)
        init {
            view.setOnClickListener {
                val uri = items[adapterPosition]
                if (selected.contains(uri)) selected.remove(uri) else selected.add(uri)
                updateUI(uri, adapterPosition)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.image_item, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val uri = items[position]
        loader(holder.img, uri)
        val isSel = selected.contains(uri)
        holder.overlay.visibility = if (isSel) View.VISIBLE else View.GONE
        holder.check.visibility = if (isSel) View.VISIBLE else View.GONE
    }

    override fun getItemCount(): Int = items.size

    private fun updateUI(uri: Uri, pos: Int) {
        notifyItemChanged(pos)
    }
}
