package com.ppbuas.prelovika.data.repository

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import org.junit.Assert.assertEquals
import org.junit.Test

class PesanErrorAuthTest {

    @Test
    fun email_sudah_terdaftar() {
        val error = FirebaseAuthUserCollisionException("ERROR_EMAIL_ALREADY_IN_USE", "x")
        assertEquals("Email sudah terdaftar", error.pesanErrorAuth())
    }

    @Test
    fun password_lemah_tidak_tertukar_dengan_password_salah() {
        val error = FirebaseAuthWeakPasswordException("ERROR_WEAK_PASSWORD", "x", "terlalu pendek")
        assertEquals("Password terlalu lemah", error.pesanErrorAuth())
    }

    @Test
    fun kredensial_salah() {
        val error = FirebaseAuthInvalidCredentialsException("ERROR_INVALID_CREDENTIAL", "x")
        assertEquals("Email atau password salah", error.pesanErrorAuth())
    }

    @Test
    fun akun_tidak_ditemukan_pesannya_sama_dengan_kredensial_salah() {
        val error = FirebaseAuthInvalidUserException("ERROR_USER_NOT_FOUND", "x")
        assertEquals("Email atau password salah", error.pesanErrorAuth())
    }

    @Test
    fun terlalu_banyak_percobaan() {
        val error = FirebaseTooManyRequestsException("x")
        assertEquals(
            "Terlalu banyak percobaan. Coba lagi beberapa saat lagi",
            error.pesanErrorAuth()
        )
    }

    @Test
    fun tidak_ada_koneksi() {
        val error = FirebaseNetworkException("x")
        assertEquals("Tidak ada koneksi internet. Coba lagi", error.pesanErrorAuth())
    }

    @Test
    fun error_lain_memakai_pesan_umum() {
        val error = IllegalStateException("x")
        assertEquals("Terjadi kesalahan. Coba lagi", error.pesanErrorAuth())
    }
}
