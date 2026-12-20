package com.ppbuas.prelovika.data.repository

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

fun Throwable.pesanErrorAuth(): String = when (this) {
    is FirebaseAuthUserCollisionException -> "Email sudah terdaftar"
    // Harus di atas InvalidCredentials, karena WeakPassword adalah turunannya.
    is FirebaseAuthWeakPasswordException -> "Password terlalu lemah"
    is FirebaseAuthInvalidCredentialsException,
    is FirebaseAuthInvalidUserException -> "Email atau password salah"
    is FirebaseTooManyRequestsException -> "Terlalu banyak percobaan. Coba lagi beberapa saat lagi"
    is FirebaseNetworkException -> "Tidak ada koneksi internet. Coba lagi"
    else -> "Terjadi kesalahan. Coba lagi"
}
