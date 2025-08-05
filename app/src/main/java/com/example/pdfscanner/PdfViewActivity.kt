package com.example.pdfscanner

import android.content.Context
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
import com.rajat.pdfviewer.util.CacheStrategy
import java.io.File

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
            Log.d("uri",uri.toString())
            binding.pdfView.initWithFile(uriToFile(uri,this)!!, cacheStrategy = CacheStrategy.MAXIMIZE_PERFORMANCE)
        } else {
            Toast.makeText(this, "Không nhận được URI", Toast.LENGTH_SHORT).show()
        }
    }

    fun uriToFile(uri: Uri, context: Context): File? {
        return try {
            // Tạo file tạm trong cache
            val inputStream = context.contentResolver.openInputStream(uri)
            val tempFile = File.createTempFile("temp_pdf", ".pdf", context.cacheDir)
            tempFile.outputStream().use { output ->
                inputStream?.copyTo(output)
            }
            tempFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

}
