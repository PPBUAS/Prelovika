package com.ppbuas.prelovika.data.model

data class Barang(
    val id: String = "",
    val judul: String = "",
    val deskripsi: String = "",
    val harga: Long = 0L,
    val kategori: String = "",
    val kondisi: String = "",
    val fotoUrl: String? = null,
    val penjualId: String = "",
    val namaPenjual: String = "",
    val status: String = STATUS_TERSEDIA,
    val dibuatPada: Long = 0L
) {
    companion object {
        const val STATUS_TERSEDIA = "tersedia"
        const val STATUS_TERJUAL = "terjual"
    }
}