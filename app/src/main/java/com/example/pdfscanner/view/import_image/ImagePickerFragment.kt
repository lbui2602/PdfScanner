package com.example.pdfscanner.view.import_image

import android.Manifest
import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.bumptech.glide.Glide
import com.example.pdfscanner.R
import com.example.pdfscanner.data.local.PdfFileEntity
import com.example.pdfscanner.databinding.FragmentImagePickerBinding
import com.example.pdfscanner.view.adapter.ImageAdapter
import com.example.pdfscanner.view.home.HomeViewModel
import com.rajat.pdfviewer.PdfViewerActivity
import com.rajat.pdfviewer.util.saveTo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.android.ext.android.inject
import java.io.File

class ImagePickerFragment : Fragment() {

    private lateinit var binding: FragmentImagePickerBinding
    private lateinit var adapter: ImageAdapter

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms.any { it.value } // at least one granted
        if (granted) loadImages()
        else Toast.makeText(requireContext(), "Permission required to list images", Toast.LENGTH_SHORT).show()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        binding = FragmentImagePickerBinding.inflate(inflater, container, false)
        return binding.root
    }
    fun imagesToPdf(imageUris: List<Uri>, context: Context): File {
        val docsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
        if (!docsDir!!.exists()) docsDir.mkdirs()
        val outFile = File(docsDir, "scan_${System.currentTimeMillis()}.pdf")

        val pdfDocument = PdfDocument()
        val resolver = context.contentResolver

        imageUris.forEachIndexed { index, uri ->
            resolver.openInputStream(uri)?.use { input ->
                val bitmap = BitmapFactory.decodeStream(input) ?: return@forEachIndexed

                val pageWidth = 595
                val scale = pageWidth.toFloat() / bitmap.width
                val pageHeight = (bitmap.height * scale).toInt()

                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, index + 1).create()
                val page = pdfDocument.startPage(pageInfo)
                val canvas = page.canvas

                val matrix = Matrix().apply { postScale(scale, scale) }
                canvas.drawBitmap(bitmap, matrix, null)
                pdfDocument.finishPage(page)

                bitmap.recycle()
            }
        }

        outFile.outputStream().use { fos ->
            pdfDocument.writeTo(fos)
        }
        pdfDocument.close()

        // Lưu vào DB
        // pdfDao.insert(PdfFileEntity(uri = outFile.absolutePath, filePath = outFile.absolutePath, ...))

        return outFile
    }


    override fun onViewCreated(v: View, s: Bundle?) {
        super.onViewCreated(v, s)
        binding.rvImages.layoutManager = GridLayoutManager(requireContext(), 3)

        binding.btnCreatePdf.setOnClickListener {
            val selected = adapter.getSelected()
            if (selected.isEmpty()) {
                Toast.makeText(requireContext(), "No images selected", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            // convert to pdf in background and save to DB
            lifecycleScope.launch {
                try {
                    val pdfFile = imagesToPdf(selected, requireContext())
                    Log.d("uri",pdfFile.absolutePath)
                    startActivity(
                        PdfViewerActivity.launchPdfFromPath(
                            context = requireContext(),
                            path = pdfFile.absolutePath,
                            pdfTitle = pdfFile.name,
                            saveTo = saveTo.ASK_EVERYTIME,
                            fromAssets = false
                        )
                    )

                    // create entity and save via ViewModel (in this example using Koin viewModel)
                    val vm: HomeViewModel by inject()
                    val entity = PdfFileEntity(
                        uri = Uri.fromFile(pdfFile).toString(),
                        filePath = pdfFile.absolutePath,
                        fileName = pdfFile.name,
                        lastOpened = System.currentTimeMillis(),
                        isFavorite = false,
                        isScanned = false
                    )
                    vm.addPdf(entity)
                    withContext(Dispatchers.Main) {
                        Toast.makeText(requireContext(), "Saved PDF: ${pdfFile.name}", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }

        checkAndLoad()
    }

    private fun checkAndLoad() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES
            ))
        } else {
            permissionLauncher.launch(arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE
            ))
        }
    }

    private fun loadImages() {
        lifecycleScope.launch(Dispatchers.IO) {
            val uris = queryImageUris(requireContext().contentResolver)
            withContext(Dispatchers.Main) {
                adapter = ImageAdapter(uris, loader = { iv, uri ->
                    Glide.with(this@ImagePickerFragment).load(uri).centerCrop().into(iv)
                })
                binding.rvImages.adapter = adapter
            }
        }
    }

    private fun queryImageUris(cr: ContentResolver): List<Uri> {
        val list = mutableListOf<Uri>()
        val projection = arrayOf(MediaStore.Images.Media._ID, MediaStore.Images.Media.DATE_ADDED)
        val sort = "${MediaStore.Images.Media.DATE_ADDED} DESC"
        val query = cr.query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, projection, null, null, sort)
        query?.use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idIdx)
                val contentUri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id)
                list.add(contentUri)
            }
        }
        return list
    }
}
