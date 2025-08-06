package com.example.pdfscanner.view

import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.pdfscanner.R
import com.example.pdfscanner.base.BaseFragment
import com.example.pdfscanner.databinding.FragmentHomeBinding
import com.example.pdfscanner.databinding.FragmentPdfBinding
import java.io.File

class PdfFragment : BaseFragment() {
    var path = ""
    private val binding: FragmentPdfBinding by lazy {
        FragmentPdfBinding.inflate(layoutInflater)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        path = arguments?.getString("path")?:""
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return binding.root
    }

    override fun setView() {
        binding.pdfView.initWithFile(File(path))
//        binding.pdfView.initWithUri(Uri.parse(path))
    }

    override fun setAction() {

    }

    override fun setObserves() {

    }
}