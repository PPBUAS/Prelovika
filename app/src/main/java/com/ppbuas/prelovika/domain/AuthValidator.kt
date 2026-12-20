package com.ppbuas.prelovika.domain

object AuthValidator {

    const val PANJANG_MIN_PASSWORD = 6

    private val POLA_EMAIL =
        Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    // Setiap fungsi mengembalikan pesan error, atau null kalau isiannya sudah benar.

    fun validasiNama(nama: String): String? =
        if (nama.isBlank()) "Nama wajib diisi" else null

    fun validasiEmail(email: String): String? {
        val bersih = email.trim()
        return when {
            bersih.isEmpty() -> "Email wajib diisi"
            !POLA_EMAIL.matches(bersih) -> "Format email tidak valid"
            else -> null
        }
    }

    fun validasiPassword(password: String): String? = when {
        password.isEmpty() -> "Password wajib diisi"
        password.length < PANJANG_MIN_PASSWORD ->
            "Password minimal $PANJANG_MIN_PASSWORD karakter"
        else -> null
    }

    fun validasiKonfirmasi(password: String, konfirmasi: String): String? =
        if (password != konfirmasi) "Konfirmasi password tidak sama" else null
}