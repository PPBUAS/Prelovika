package com.ppbuas.prelovika.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AuthValidatorTest {

    @Test
    fun nama_kosong_ditolak() {
        assertEquals("Nama wajib diisi", AuthValidator.validasiNama("   "))
    }

    @Test
    fun nama_terisi_lolos() {
        assertNull(AuthValidator.validasiNama("Fadil"))
    }

    @Test
    fun email_kosong_ditolak() {
        assertEquals("Email wajib diisi", AuthValidator.validasiEmail(""))
    }

    @Test
    fun email_tanpa_at_ditolak() {
        assertEquals("Format email tidak valid", AuthValidator.validasiEmail("fadil.gmail.com"))
    }

    @Test
    fun email_tanpa_domain_ditolak() {
        assertEquals("Format email tidak valid", AuthValidator.validasiEmail("fadil@gmail"))
    }

    @Test
    fun email_benar_lolos() {
        assertNull(AuthValidator.validasiEmail("fadil@gmail.com"))
    }

    @Test
    fun email_dengan_spasi_di_ujung_tetap_lolos() {
        assertNull(AuthValidator.validasiEmail("  fadil@gmail.com  "))
    }

    @Test
    fun password_kosong_ditolak() {
        assertEquals("Password wajib diisi", AuthValidator.validasiPassword(""))
    }

    @Test
    fun password_terlalu_pendek_ditolak() {
        assertEquals("Password minimal 6 karakter", AuthValidator.validasiPassword("abc12"))
    }

    @Test
    fun password_enam_karakter_lolos() {
        assertNull(AuthValidator.validasiPassword("abc123"))
    }

    @Test
    fun konfirmasi_beda_ditolak() {
        assertEquals(
            "Konfirmasi password tidak sama",
            AuthValidator.validasiKonfirmasi("abc123", "abc124")
        )
    }

    @Test
    fun konfirmasi_sama_lolos() {
        assertNull(AuthValidator.validasiKonfirmasi("abc123", "abc123"))
    }
}