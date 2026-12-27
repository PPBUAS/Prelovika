package com.ppbuas.prelovika.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BarangValidatorTest {

    // Pembantu: semua kolom valid, kolom tertentu bisa diganti per test.
    private fun validasi(
        judul: String = "Kipas Angin",
        deskripsi: String = "Masih berfungsi baik",
        harga: String = "50000",
        kategori: String = "Elektronik",
        kondisi: String = "Bekas, baik"
    ) = BarangValidator.validasi(judul, deskripsi, harga, kategori, kondisi)

    @Test
    fun semuaKolomValid_hasilValid() {
        val hasil = validasi()
        assertTrue(hasil.valid)
        assertNull(hasil.errorHarga)
    }

    @Test
    fun judulKosong_errorJudul() {
        val hasil = validasi(judul = "")
        assertEquals("Judul wajib diisi", hasil.errorJudul)
        assertFalse(hasil.valid)
    }

    @Test
    fun judulHanyaSpasi_errorJudul() {
        assertEquals("Judul wajib diisi", validasi(judul = "   ").errorJudul)
    }

    @Test
    fun deskripsiKosong_errorDeskripsi() {
        assertEquals("Deskripsi wajib diisi", validasi(deskripsi = "").errorDeskripsi)
    }

    @Test
    fun hargaKosong_errorHarga() {
        assertEquals("Harga wajib diisi", validasi(harga = "").errorHarga)
    }

    @Test
    fun hargaNol_errorHarga() {
        assertEquals("Harga harus lebih dari 0", validasi(harga = "0").errorHarga)
    }

    @Test
    fun hargaNegatif_errorHarga() {
        assertEquals("Harga harus lebih dari 0", validasi(harga = "-5000").errorHarga)
    }

    @Test
    fun hargaBukanAngka_errorHarga() {
        assertEquals("Harga harus berupa angka", validasi(harga = "abc").errorHarga)
    }

    @Test
    fun hargaTerlaluBesar_errorHarga() {
        assertEquals(
            "Harga harus berupa angka",
            validasi(harga = "99999999999999999999").errorHarga
        )
    }

    @Test
    fun kategoriKosong_errorKategori() {
        assertEquals("Pilih kategori", validasi(kategori = "").errorKategori)
    }

    @Test
    fun kondisiKosong_errorKondisi() {
        assertEquals("Pilih kondisi", validasi(kondisi = "").errorKondisi)
    }

    @Test
    fun beberapaKolomSalah_semuaErrorMuncul() {
        val hasil = validasi(judul = "", harga = "0", kategori = "")
        assertEquals("Judul wajib diisi", hasil.errorJudul)
        assertEquals("Harga harus lebih dari 0", hasil.errorHarga)
        assertEquals("Pilih kategori", hasil.errorKategori)
        assertFalse(hasil.valid)
    }

    @Test
    fun ubahHargaKeAngka_hargaValid_mengembalikanAngka() {
        assertEquals(50000L, BarangValidator.ubahHargaKeAngka(" 50000 "))
    }

    @Test
    fun ubahHargaKeAngka_hargaTidakValid_mengembalikanNull() {
        assertNull(BarangValidator.ubahHargaKeAngka("abc"))
    }

    @Test
    fun hargaTepatBatasAtas_lolos() {
        assertNull(validasi(harga = "100000000").errorHarga)
    }

    @Test
    fun hargaMelebihiBatasAtas_ditolak() {
        assertEquals("Harga maksimal Rp 100.000.000", validasi(harga = "100000001").errorHarga)
    }
}