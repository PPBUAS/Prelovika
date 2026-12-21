package com.ppbuas.prelovika.data.repository

import com.ppbuas.prelovika.data.model.Pengguna

interface AuthRepository {
    // Pengguna yang sedang login, atau null jika belum login.
    fun penggunaSaatIni(): Pengguna?
    suspend fun daftar(nama: String, email: String, password: String): Result<Pengguna>
    suspend fun masuk(email: String, password: String): Result<Pengguna>
    fun keluar()
}
