package com.ppbuas.prelovika.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ppbuas.prelovika.data.repository.AuthRepository
import com.ppbuas.prelovika.data.repository.pesanErrorAuth
import com.ppbuas.prelovika.domain.AuthValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val errorNama: String? = null,
    val errorEmail: String? = null,
    val errorPassword: String? = null,
    val errorKonfirmasi: String? = null,
    val sedangMemuat: Boolean = false,
    val pesanError: String? = null,
    val berhasil: Boolean = false
) {
    val adaErrorIsian: Boolean
        get() = listOf(errorNama, errorEmail, errorPassword, errorKonfirmasi).any { it != null }
}

class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    // Dipakai saat aplikasi dibuka: sudah login atau belum.
    fun sudahMasuk(): Boolean = repository.penggunaSaatIni() != null

    fun daftar(nama: String, email: String, password: String, konfirmasi: String) {
        if (_uiState.value.sedangMemuat) return

        val hasilCek = AuthUiState(
            errorNama = AuthValidator.validasiNama(nama),
            errorEmail = AuthValidator.validasiEmail(email),
            errorPassword = AuthValidator.validasiPassword(password),
            errorKonfirmasi = AuthValidator.validasiKonfirmasi(password, konfirmasi)
        )
        if (hasilCek.adaErrorIsian) {
            _uiState.value = hasilCek
            return
        }

        _uiState.value = AuthUiState(sedangMemuat = true)
        viewModelScope.launch {
            repository.daftar(nama.trim(), email.trim(), password)
                .onSuccess { _uiState.value = AuthUiState(berhasil = true) }
                .onFailure { _uiState.value = AuthUiState(pesanError = it.pesanErrorAuth()) }
        }
    }

    fun masuk(email: String, password: String) {
        if (_uiState.value.sedangMemuat) return

        val hasilCek = AuthUiState(
            errorEmail = AuthValidator.validasiEmail(email),
            errorPassword = AuthValidator.validasiPasswordMasuk(password)
        )
        if (hasilCek.adaErrorIsian) {
            _uiState.value = hasilCek
            return
        }

        _uiState.value = AuthUiState(sedangMemuat = true)
        viewModelScope.launch {
            repository.masuk(email.trim(), password)
                .onSuccess { _uiState.value = AuthUiState(berhasil = true) }
                .onFailure { _uiState.value = AuthUiState(pesanError = it.pesanErrorAuth()) }
        }
    }

    fun keluar() {
        repository.keluar()
    }

    // Dipanggil layar setelah pesan error ditampilkan atau perpindahan layar dilakukan,
    // supaya tidak muncul dua kali (misalnya saat layar diputar).
    fun statusSudahDitangani() {
        _uiState.value = _uiState.value.copy(pesanError = null, berhasil = false)
    }
}
