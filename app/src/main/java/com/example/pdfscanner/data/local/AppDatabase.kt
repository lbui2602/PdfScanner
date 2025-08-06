package com.example.pdfscanner.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [PdfFileEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun pdfFileDao(): PdfFileDao
}
