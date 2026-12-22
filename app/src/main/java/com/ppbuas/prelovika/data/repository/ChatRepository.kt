package com.ppbuas.prelovika.data.repository

import com.ppbuas.prelovika.data.model.Barang
import com.ppbuas.prelovika.data.model.Percakapan
import com.ppbuas.prelovika.data.model.Pesan
import kotlinx.coroutines.flow.Flow

interface ChatRepository {

    // Membuka percakapan pembeli dan penjual untuk sebuah barang. Dibuat kalau belum ada,
    // kalau sudah ada yang dikembalikan percakapan yang sama (FR-18).
    suspend fun bukaAtauBuatPercakapan(
        barang: Barang,
        pembeliId: String,
        namaPembeli: String
    ): Result<Percakapan>

    // Daftar percakapan milik pengguna, terbaru di atas. Terus diperbarui (real-time).
    fun amatiPercakapanSaya(penggunaId: String): Flow<List<Percakapan>>

    // Pesan sebuah percakapan, terlama di atas. Terus diperbarui (real-time).
    // Flow berhenti dengan error kalau Firestore menolak atau gagal.
    fun amatiPesan(percakapanId: String): Flow<List<Pesan>>

    // Mengambil satu percakapan lewat id-nya, misalnya untuk header layar chat
    // (nama lawan bicara dan judul barang).
    suspend fun ambilPercakapan(percakapanId: String): Result<Percakapan>

    suspend fun kirimPesan(percakapanId: String, pengirimId: String, isi: String): Result<Unit>
}
