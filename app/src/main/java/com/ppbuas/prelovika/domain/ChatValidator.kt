package com.ppbuas.prelovika.domain

import com.ppbuas.prelovika.data.model.Barang

object ChatValidator {

    const val PANJANG_MAKS_PESAN = 1000

    // Mengembalikan pesan error, atau null kalau pesan boleh dikirim.
    fun validasiPesan(isi: String): String? {
        val bersih = isi.trim()
        return when {
            bersih.isEmpty() -> "Pesan tidak boleh kosong"
            bersih.length > PANJANG_MAKS_PESAN -> "Pesan maksimal $PANJANG_MAKS_PESAN karakter"
            else -> null
        }
    }

    // Aturan memulai percakapan baru (FR-18).
    fun validasiMulaiPercakapan(barang: Barang, pembeliId: String): String? = when {
        pembeliId.isBlank() -> "Silakan masuk terlebih dahulu"
        barang.penjualId == pembeliId -> "Tidak bisa memulai chat pada barang sendiri"
        barang.status == Barang.STATUS_TERJUAL -> "Barang ini sudah terjual"
        else -> null
    }
}
