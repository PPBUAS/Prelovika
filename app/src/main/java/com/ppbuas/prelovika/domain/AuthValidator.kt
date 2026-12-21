package com.ppbuas.prelovika.domain

object AuthValidator {

    const val PANJANG_MIN_NAMA = 2
    const val PANJANG_MAKS_NAMA = 40
    const val PANJANG_MIN_PASSWORD = 6

    private val POLA_EMAIL =
        Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    // Setiap fungsi mengembalikan pesan error, atau null kalau isiannya sudah benar.

    fun validasiNama(nama: String): String? {
        val bersih = nama.trim()
        return when {
            bersih.isEmpty() -> "Nama wajib diisi"
            bersih.length < PANJANG_MIN_NAMA -> "Nama minimal $PANJANG_MIN_NAMA karakter"
            bersih.length > PANJANG_MAKS_NAMA -> "Nama maksimal $PANJANG_MAKS_NAMA karakter"
            else -> null
        }
    }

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

    // Saat masuk cukup memastikan password terisi. Batas panjang hanya berlaku saat daftar.
    fun validasiPasswordMasuk(password: String): String? =
        if (password.isEmpty()) "Password wajib diisi" else null

    fun validasiKonfirmasi(password: String, konfirmasi: String): String? =
        if (password != konfirmasi) "Konfirmasi password tidak sama" else null
}