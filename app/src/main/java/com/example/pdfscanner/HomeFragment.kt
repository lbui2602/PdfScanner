package com.example.pdfscanner

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import com.example.pdfscanner.base.BaseFragment
import com.example.pdfscanner.base.HomeViewModel
import com.example.pdfscanner.databinding.FragmentHomeBinding
import com.rajat.pdfviewer.PdfViewerActivity
import com.rajat.pdfviewer.util.saveTo
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class HomeFragment : BaseFragment() {
    private lateinit var pickPdfLauncher: ActivityResultLauncher<Array<String>>
    private val viewModel: HomeViewModel by viewModel()
    private val binding: FragmentHomeBinding by lazy {
        FragmentHomeBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        pickPdfLauncher = registerForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri: Uri? ->
            uri?.let {
                // Lưu URI, mở file PDF, hoặc hiển thị
                Log.d("PDF", "File URI: $uri")
                // Ví dụ: mở bằng PdfViewerActivity
//                val intent = Intent(requireContext(), PdfViewActivity::class.java)
//                intent.putExtra("pdf_uri", uri.toString())
//                startActivity(intent)
                viewModel.savePdf(it, requireContext())
                lifecycleScope.launch {
                    delay(1000)
                    startActivity(
                        PdfViewerActivity.launchPdfFromPath(
                            context = requireContext(),
                            path = uri.toString(),
                            pdfTitle = "Title",
                            saveTo = saveTo.ASK_EVERYTIME,
                            fromAssets = false
                        )
                    )
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return binding.root
    }

    override fun setView() {
        viewModel.recentFiles.observe(viewLifecycleOwner, Observer{ list ->
            Log.d("list",list.toString())

        })

    }

    override fun setAction() {
        binding.btnImport.setOnClickListener {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(
                        requireContext(),
                        Manifest.permission.READ_EXTERNAL_STORAGE
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    // Xin quyền
                    requestPermissions(arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE), 100)
                } else {
                    // Đã có quyền, mở picker
                    pickPdfLauncher.launch(arrayOf("application/pdf"))
                }
            } else {
                // Android 13+ không cần quyền, cứ mở
                pickPdfLauncher.launch(arrayOf("application/pdf"))
            }
        }
    }



    override fun setObserves() {

    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                pickPdfLauncher.launch(arrayOf("application/pdf"))
            } else {
                // Người dùng từ chối quyền
                Log.d("Permission", "READ_EXTERNAL_STORAGE bị từ chối")
            }
        }
    }
}