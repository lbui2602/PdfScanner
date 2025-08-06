package com.example.pdfscanner.helper

import java.text.SimpleDateFormat
import java.util.*

fun Long.toDateTimeString(): String {
    val date = Date(this) // this = timestamp dạng millis
    val format = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    return format.format(date)
}
