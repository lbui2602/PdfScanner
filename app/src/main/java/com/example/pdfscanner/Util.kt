package com.example.pdfscanner

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Rect
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Build
import android.os.ParcelFileDescriptor

object Util {
    fun getFirstPageBitmapFromUri(
        context: Context,
        uri: Uri,
        maxWidth: Int? = null
    ): Bitmap? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) return null

        var pfd: ParcelFileDescriptor? = null
        var renderer: PdfRenderer? = null
        var page: PdfRenderer.Page? = null

        return try {
            pfd = context.contentResolver.openFileDescriptor(uri, "r") ?: return null
            renderer = PdfRenderer(pfd)

            if (renderer.pageCount == 0) return null

            page = renderer.openPage(0)

            // Kích thước gốc của trang
            val pageWidth = page.width
            val pageHeight = page.height

            // Nếu muốn resize theo maxWidth (giữ tỉ lệ)
            val (outWidth, outHeight) = if (maxWidth != null && maxWidth < pageWidth) {
                val ratio = maxWidth.toFloat() / pageWidth.toFloat()
                Pair((pageWidth * ratio).toInt(), (pageHeight * ratio).toInt())
            } else {
                Pair(pageWidth, pageHeight)
            }

            // Tạo bitmap với nền trắng để tránh trong suốt
            val bitmap = Bitmap.createBitmap(outWidth, outHeight, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            canvas.drawColor(Color.WHITE)

            // Nếu resize, truyền dest rect để PdfRenderer vẽ scale vào bitmap
            val dest = if (outWidth != pageWidth || outHeight != pageHeight) {
                Rect(0, 0, outWidth, outHeight)
            } else {
                null
            }

            page.render(bitmap, dest, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

            bitmap
        } catch (e: Exception) {
            e.printStackTrace()
            null
        } finally {
            page?.close()
            renderer?.close()
            try {
                pfd?.close()
            } catch (ignored: Exception) {
            }
        }
    }
}