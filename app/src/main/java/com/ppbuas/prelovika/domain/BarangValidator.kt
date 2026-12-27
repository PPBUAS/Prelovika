package com.ppbuas.prelovika.domain

data class HasilValidasi(
    val errorJudul: String? = null,
    val errorDeskripsi: String? = null,
    val errorHarga: String? = null,
    val errorKategori: String? = null,
    val errorKondisi: String? = null
) {
    val valid: Boolean
        get() = listOf(
            errorJudul, errorDeskripsi, errorHarga, errorKategori, errorKondisi
        ).all { it == null }
}

object BarangValidator {

    const val HARGA_MAKS = 100_000_000L

    fun validasi(
        judul: String,
        deskripsi: String,
        harga: String,
        kategori: String,
        kondisi: String
    ): HasilValidasi = HasilValidasi(
        errorJudul = if (judul.isBlank()) "Judul wajib diisi" else null,
        errorDeskripsi = if (deskripsi.isBlank()) "Deskripsi wajib diisi" else null,
        errorHarga = validasiHarga(harga),
        errorKategori = if (kategori.isBlank()) "Pilih kategori" else null,
        errorKondisi = if (kondisi.isBlank()) "Pilih kondisi" else null
    )

    private fun validasiHarga(harga: String): String? {
        val bersih = harga.trim()
        if (bersih.isEmpty()) return "Harga wajib diisi"
        val angka = bersih.toLongOrNull() ?: return "Harga harus berupa angka"
        if (angka <= 0L) return "Harga harus lebih dari 0"
        if (angka > HARGA_MAKS) return "Harga maksimal Rp 100.000.000"
        return null
    }

    // Dipakai form setelah validasi lolos, untuk mengubah teks harga menjadi angka.
    fun ubahHargaKeAngka(harga: String): Long? = harga.trim().toLongOrNull()
}