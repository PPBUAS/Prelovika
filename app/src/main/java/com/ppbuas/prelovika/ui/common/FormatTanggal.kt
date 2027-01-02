package com.ppbuas.prelovika.ui.common

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun Long.keTanggal(): String =
    SimpleDateFormat("d MMM yyyy", Locale.forLanguageTag("id-ID")).format(Date(this))