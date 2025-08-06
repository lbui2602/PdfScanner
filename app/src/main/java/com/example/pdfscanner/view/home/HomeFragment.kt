package com.example.pdfscanner.view.home

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pdfscanner.R
import com.example.pdfscanner.base.BaseFragment
import com.example.pdfscanner.databinding.FragmentHomeBinding
import com.example.pdfscanner.domain.model.PdfFile
import com.example.pdfscanner.iclick.IClickPdf
import com.example.pdfscanner.view.adapter.PdfAdapter
import com.rajat.pdfviewer.PdfViewerActivity
import com.rajat.pdfviewer.util.CacheStrategy
import com.rajat.pdfviewer.util.saveTo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.androidx.viewmodel.ext.android.viewModel
import java.io.File
import java.io.IOException

class HomeFragment : BaseFragment(), IClickPdf {
    private lateinit var pickPdfLauncher: ActivityResultLauncher<Array<String>>
    private val viewModel: HomeViewModel by viewModel()
    private val binding: FragmentHomeBinding by lazy {
        FragmentHomeBinding.inflate(layoutInflater)
    }
    lateinit var adapter: PdfAdapter

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                // Được cấp quyền → chuyển sang ImagePickerFragment
                findNavController().navigate(R.id.action_homeFragment_to_imagePickerFragment)
            } else {
                Toast.makeText(requireContext(), "Bạn cần cấp quyền để tiếp tục", Toast.LENGTH_SHORT).show()
            }
        }

    suspend fun copyUriToAppStorage(
        context: Context,
        uri: Uri,
        targetDir: File = context.filesDir // hoặc context.cacheDir nếu muốn
    ): File? = withContext(Dispatchers.IO) {
        var cursor = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
        val displayName = try {
            cursor?.use {
                if (it.moveToFirst()) {
                    val idx = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) it.getString(idx) else null
                } else null
            }
        } catch (e: Exception) {
            null
        } finally {
            cursor?.close()
        }

        val safeName = (displayName?.takeIf { it.isNotBlank() } ?: "document.pdf")
        // thêm timestamp để tránh trùng tên
        val outFile = File(targetDir, "${System.currentTimeMillis()}_$safeName")

        try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                outFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null

            // (Tuỳ bạn) đảm bảo quyền persist nếu muốn giữ quyền truy cập vào content provider
            // try { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) {}

            return@withContext outFile
        } catch (e: IOException) {
            e.printStackTrace()
            // Nếu copy thất bại, đảm bảo xóa file partial
            if (outFile.exists()) outFile.delete()
            return@withContext null
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        pickPdfLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
            uri?.let { selectedUri ->
                // Yêu cầu cấp quyền persistable để giữ quyền sau khi app restart
                try {
                    requireContext().contentResolver.takePersistableUriPermission(
                        selectedUri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (e: Exception) {
                    Log.w("HomeFragment", "takePersistableUriPermission failed: ${e.message}")
                }
                Log.d("uri act",uri.toString())
                lifecycleScope.launch {
                    val savedFile = copyUriToAppStorage(requireContext(), selectedUri, requireContext().filesDir)
                    // gọi viewModel.savePdf trả về Unit / hoặc suspend tới khi insert xong
                    viewModel.savePdf(selectedUri, requireContext()) // đảm bảo hàm là suspend hoặc hoàn thành trước khi tiếp tục

                    // Không dùng delay; sau khi lưu xong thì open
                    val bundle = Bundle()
                    bundle.putString("path",savedFile!!.absolutePath)
                    findNavController().navigate(R.id.action_homeFragment_to_pdfFragment,bundle)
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
        initAdapter()
    }

    fun initAdapter(){
        adapter = PdfAdapter(this,requireContext())
        binding.rcv.adapter = adapter
        binding.rcv.layoutManager = LinearLayoutManager(requireContext())
    }

    override fun setAction() {
        binding.llImport.setOnClickListener {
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
        binding.llImportImage.setOnClickListener {
            checkAndRequestPermission()
        }
    }
    private fun checkAndRequestPermission() {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        when {
            ContextCompat.checkSelfPermission(requireContext(), permission) == PackageManager.PERMISSION_GRANTED -> {
                findNavController().navigate(R.id.action_homeFragment_to_imagePickerFragment)
            }
            shouldShowRequestPermissionRationale(permission) -> {
                Toast.makeText(requireContext(), "Vui lòng cấp quyền để chọn ảnh", Toast.LENGTH_SHORT).show()
                requestPermissionLauncher.launch(permission)
            }
            else -> {
                // Chưa xin bao giờ → xin quyền
                requestPermissionLauncher.launch(permission)
            }
        }
    }



    override fun setObserves() {
        viewModel.recentFiles.observe(viewLifecycleOwner, Observer{ list ->
            Log.d("list",list.toString())
            adapter.submitList(list)
        })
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

    override fun clickPdf(pdfFile: PdfFile) {
        val bundle = Bundle()
        bundle.putString("path",pdfFile.filePath)
        findNavController().navigate(R.id.action_homeFragment_to_pdfFragment,bundle)
    }

    override fun deletePdf(pdfFile: PdfFile) {

    }

    override fun longClickPdf(pdfFile: PdfFile) {

    }

    override fun renamePdf(pdfFile: PdfFile) {

    }
}