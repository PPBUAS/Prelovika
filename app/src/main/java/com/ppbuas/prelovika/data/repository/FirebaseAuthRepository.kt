package com.ppbuas.prelovika.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.ppbuas.prelovika.data.model.Pengguna
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : AuthRepository {

    private val koleksi = firestore.collection("pengguna")

    override fun penggunaSaatIni(): Pengguna? = auth.currentUser?.keModel()

    override suspend fun daftar(nama: String, email: String, password: String): Result<Pengguna> =
        runCatching {
            val namaBersih = nama.trim()
            val user = auth.createUserWithEmailAndPassword(email.trim(), password).await().user
                ?: throw IllegalStateException("Akun gagal dibuat")

            val profil = UserProfileChangeRequest.Builder().setDisplayName(namaBersih).build()
            user.updateProfile(profil).await()

            val pengguna = Pengguna(uid = user.uid, nama = namaBersih, email = user.email.orEmpty())
            // Salinan di Firestore sifatnya pelengkap. Nama utama tersimpan di akun Firebase Auth,
            // jadi kegagalan menyimpan di sini tidak membatalkan pendaftaran.
            runCatching { koleksi.document(user.uid).set(pengguna).await() }
            pengguna
        }

    override suspend fun masuk(email: String, password: String): Result<Pengguna> =
        runCatching {
            val user = auth.signInWithEmailAndPassword(email.trim(), password).await().user
                ?: throw IllegalStateException("Gagal masuk")
            user.keModel()
        }

    override fun keluar() {
        auth.signOut()
    }

    private fun FirebaseUser.keModel() = Pengguna(
        uid = uid,
        nama = displayName.orEmpty(),
        email = email.orEmpty()
    )
}
