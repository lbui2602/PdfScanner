package com.example.pdfscanner

import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.pdfscanner.databinding.ActivityPdfViewBinding
import com.example.pdfscanner.databinding.FragmentHomeBinding

class PdfViewActivity : AppCompatActivity() {

    private val binding: ActivityPdfViewBinding by lazy {
        ActivityPdfViewBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pdf_view)


        val uriString = intent.getStringExtra("pdf_uri")
        Log.d("uri",uriString.toString())
        if (uriString != null) {
            val uri = Uri.parse(uriString)

            // Với Pdf-Viewer:2.1.1 bạn có thể dùng trực tiếp uri
            binding.pdfView.initWithUri(uri)

        } else {
            Toast.makeText(this, "Không nhận được URI", Toast.LENGTH_SHORT).show()
        }
    }
}
