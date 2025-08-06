package com.example.pdfscanner.app

import androidx.room.Room
import com.example.pdfscanner.data.local.AppDatabase
import com.example.pdfscanner.domain.repository.PdfRepository
import com.example.pdfscanner.data.repository.PdfRepositoryImpl
import com.example.pdfscanner.view.home.HomeViewModel
import org.koin.dsl.module
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CoroutineDispatcher
import org.koin.androidx.viewmodel.dsl.viewModel

val appModule = module {

    // Room DB
    single {
        Room.databaseBuilder(get(), AppDatabase::class.java, "pdf_reader_db")
            .fallbackToDestructiveMigration()
            .build()
    }

    // DAO
    single { get<AppDatabase>().pdfFileDao() }

    // Dispatcher (nếu bạn muốn inject)
    single<CoroutineDispatcher>(qualifier = null) { Dispatchers.IO }

    // Repository
    single<PdfRepository> { PdfRepositoryImpl(get(), get()) }

    // Ví dụ ViewModel (nếu bạn dùng Koin viewModel DSL)
    viewModel { HomeViewModel(get()) }
    // viewModel { HomeViewModel(get()) }
}
