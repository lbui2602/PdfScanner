package com.example.pdfscanner

import androidx.room.Room
import com.example.pdfscanner.base.HomeViewModel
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
