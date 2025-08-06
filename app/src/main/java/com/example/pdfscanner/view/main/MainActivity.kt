package com.example.pdfscanner.view.main

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pdfscanner.R

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

//        val uri = intent?.data
//        if (uri != null) {
//            // Nếu là content:// thì mở bằng contentResolver
//            // Nếu là file:// thì lấy path trực tiếp
//            startPdf(uri)
//        } else {
//            Toast.makeText(this, "Không tìm thấy file", Toast.LENGTH_SHORT).show()
//            finish()
//        }
    }

    private fun startPdf(uri: Uri) {
        startActivity(
            com.rajat.pdfviewer.PdfViewerActivity.launchPdfFromPath(
                context = this,
                path = uri.toString(),
                pdfTitle = "Tài liệu",
                saveTo = com.rajat.pdfviewer.util.saveTo.ASK_EVERYTIME,
                fromAssets = false
            )
        )
    }
}