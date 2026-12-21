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
    fun nama_1_karakter_ditolak() {
        assertEquals("Nama minimal 2 karakter", AuthValidator.validasiNama("a"))
    }

    @Test
    fun nama_2_karakter_lolos() {
        assertNull(AuthValidator.validasiNama("ab"))
    }

    @Test
    fun nama_terisi_lolos() {
        assertNull(AuthValidator.validasiNama("Fadil"))
    }

    @Test
    fun nama_40_karakter_lolos() {
        assertNull(AuthValidator.validasiNama("a".repeat(40)))
    }

    @Test
    fun nama_41_karakter_ditolak() {
        assertEquals("Nama maksimal 40 karakter", AuthValidator.validasiNama("a".repeat(41)))
    }

    @Test
    fun nama_dihitung_setelah_spasi_di_ujung_dibuang() {
        assertEquals("Nama minimal 2 karakter", AuthValidator.validasiNama("  a  "))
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

    @Test
    fun passwordMasuk_kosong_ditolak() {
        assertEquals("Password wajib diisi", AuthValidator.validasiPasswordMasuk(""))
    }

    @Test
    fun passwordMasuk_pendekTetapLolos() {
        assertNull(AuthValidator.validasiPasswordMasuk("abc"))
    }
}
