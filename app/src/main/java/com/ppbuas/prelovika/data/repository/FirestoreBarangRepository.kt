package com.ppbuas.prelovika.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.ppbuas.prelovika.data.model.Barang
import kotlinx.coroutines.tasks.await

class FirestoreBarangRepository(
    firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : BarangRepository {

    private val koleksi = firestore.collection("barang")

    override suspend fun getBarangList(batas: Long, setelahWaktu: Long?): Result<List<Barang>> =
        runCatching {
            var query = koleksi
                .whereEqualTo("status", Barang.STATUS_TERSEDIA)
                .orderBy("dibuatPada", Query.Direction.DESCENDING)
            if (setelahWaktu != null) query = query.startAfter(setelahWaktu)
            query.limit(batas).get().await().documents.mapNotNull { doc ->
                doc.toObject(Barang::class.java)?.copy(id = doc.id)
            }
        }

    override suspend fun getBarangById(id: String): Result<Barang> = runCatching {
        val doc = koleksi.document(id).get().await()
        doc.toObject(Barang::class.java)?.copy(id = doc.id)
            ?: throw NoSuchElementException("Barang tidak ditemukan")
    }

    override suspend fun getBarangSaya(penjualId: String): Result<List<Barang>> = runCatching {
        koleksi.whereEqualTo("penjualId", penjualId)
            .orderBy("dibuatPada", Query.Direction.DESCENDING)
            .get().await().documents.mapNotNull { doc ->
                doc.toObject(Barang::class.java)?.copy(id = doc.id)
            }
    }

    override suspend fun addBarang(barang: Barang): Result<Unit> = runCatching {
        val ref = koleksi.document()
        ref.set(barang.copy(id = ref.id, dibuatPada = System.currentTimeMillis())).await()
    }

    override suspend fun updateBarang(barang: Barang): Result<Unit> = runCatching {
        koleksi.document(barang.id).set(barang).await()
    }

    override suspend fun deleteBarang(id: String): Result<Unit> = runCatching {
        koleksi.document(id).delete().await()
    }
}