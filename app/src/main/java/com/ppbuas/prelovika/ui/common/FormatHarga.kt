package com.ppbuas.prelovika.ui.common

import java.text.NumberFormat
import java.util.Locale

fun Long.keRupiah(): String =
    "Rp " + NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID")).format(this)