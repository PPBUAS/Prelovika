package com.ppbuas.prelovika.domain

import com.ppbuas.prelovika.data.model.Barang
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ChatValidatorTest {

    private val barang = Barang(id = "b1", judul = "Kipas Angin", penjualId = "penjual-1")

    @Test
    fun pesan_kosong_ditolak() {
        assertEquals("Pesan tidak boleh kosong", ChatValidator.validasiPesan(""))
    }

    @Test
    fun pesan_hanya_spasi_ditolak() {
        assertEquals("Pesan tidak boleh kosong", ChatValidator.validasiPesan("    "))
    }

    @Test
    fun pesan_1000_karakter_lolos() {
        assertNull(ChatValidator.validasiPesan("a".repeat(1000)))
    }

    @Test
    fun pesan_1001_karakter_ditolak() {
        assertEquals(
            "Pesan maksimal 1000 karakter",
            ChatValidator.validasiPesan("a".repeat(1001))
        )
    }

    @Test
    fun mulai_percakapan_belumMasuk_ditolak() {
        assertEquals(
            "Silakan masuk terlebih dahulu",
            ChatValidator.validasiMulaiPercakapan(barang, "")
        )
    }

    @Test
    fun mulai_percakapan_barangSendiri_ditolak() {
        assertEquals(
            "Tidak bisa memulai chat pada barang sendiri",
            ChatValidator.validasiMulaiPercakapan(barang, "penjual-1")
        )
    }

    @Test
    fun mulai_percakapan_barangTerjual_ditolak() {
        val terjual = barang.copy(status = Barang.STATUS_TERJUAL)
        assertEquals(
            "Barang ini sudah terjual",
            ChatValidator.validasiMulaiPercakapan(terjual, "pembeli-1")
        )
    }

    @Test
    fun mulai_percakapan_pembeliLain_lolos() {
        assertNull(ChatValidator.validasiMulaiPercakapan(barang, "pembeli-1"))
    }
}
