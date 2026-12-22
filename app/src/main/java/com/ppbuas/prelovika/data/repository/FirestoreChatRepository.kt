package com.ppbuas.prelovika.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.ppbuas.prelovika.data.model.Barang
import com.ppbuas.prelovika.data.model.Percakapan
import com.ppbuas.prelovika.data.model.Pesan
import com.ppbuas.prelovika.domain.ChatValidator
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestoreChatRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : ChatRepository {

    private val koleksi = firestore.collection("percakapan")

    override suspend fun bukaAtauBuatPercakapan(
        barang: Barang,
        pembeliId: String,
        namaPembeli: String
    ): Result<Percakapan> = runCatching {
        val id = Percakapan.buatId(barang.id, pembeliId)
        val ref = koleksi.document(id)

        // Kalau percakapan sudah ada, buka yang itu (juga untuk barang yang sudah terjual).
        val yangAda = ref.get().await().toObject(Percakapan::class.java)
        if (yangAda != null) return@runCatching yangAda.copy(id = id)

        ChatValidator.validasiMulaiPercakapan(barang, pembeliId)?.let {
            throw IllegalStateException(it)
        }

        val baru = Percakapan(
            id = id,
            barangId = barang.id,
            judulBarang = barang.judul,
            penjualId = barang.penjualId,
            pembeliId = pembeliId,
            namaPenjual = barang.namaPenjual,
            namaPembeli = namaPembeli,
            pesertaIds = listOf(barang.penjualId, pembeliId),
            waktuPesanTerakhir = System.currentTimeMillis()
        )
        ref.set(baru).await()
        baru
    }

    override suspend fun ambilPercakapan(percakapanId: String): Result<Percakapan> = runCatching {
        val doc = koleksi.document(percakapanId).get().await()
        doc.toObject(Percakapan::class.java)?.copy(id = doc.id)
            ?: throw NoSuchElementException("Percakapan tidak ditemukan")
    }

    override fun amatiPercakapanSaya(penggunaId: String): Flow<List<Percakapan>> = callbackFlow {
        val pendengar = koleksi
            .whereArrayContains("pesertaIds", penggunaId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val daftar = snapshot?.documents.orEmpty()
                    .mapNotNull { doc -> doc.toObject(Percakapan::class.java)?.copy(id = doc.id) }
                    // Diurutkan di sini supaya Firestore tidak butuh index tambahan.
                    .sortedByDescending { it.waktuPesanTerakhir }
                trySend(daftar)
            }
        // Pendengar dihentikan otomatis saat Flow tidak lagi dikumpulkan (hemat baterai dan kuota).
        awaitClose { pendengar.remove() }
    }

    override fun amatiPesan(percakapanId: String): Flow<List<Pesan>> = callbackFlow {
        val pendengar = koleksi.document(percakapanId).collection("pesan")
            .orderBy("dibuatPada", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val daftar = snapshot?.documents.orEmpty()
                    .mapNotNull { doc -> doc.toObject(Pesan::class.java)?.copy(id = doc.id) }
                trySend(daftar)
            }
        awaitClose { pendengar.remove() }
    }

    override suspend fun kirimPesan(
        percakapanId: String,
        pengirimId: String,
        isi: String
    ): Result<Unit> = runCatching {
        ChatValidator.validasiPesan(isi)?.let { throw IllegalArgumentException(it) }

        val bersih = isi.trim()
        val sekarang = System.currentTimeMillis()
        val ref = koleksi.document(percakapanId)
        val pesanRef = ref.collection("pesan").document()

        // Pesan dan ringkasan "pesan terakhir" disimpan bersamaan: berhasil keduanya atau tidak sama sekali.
        val batch = firestore.batch()
        batch.set(pesanRef, Pesan(id = pesanRef.id, pengirimId = pengirimId, isi = bersih, dibuatPada = sekarang))
        batch.update(ref, mapOf("pesanTerakhir" to bersih, "waktuPesanTerakhir" to sekarang))
        batch.commit().await()
    }
}
