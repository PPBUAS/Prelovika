package com.ppbuas.prelovika.ui.detail

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ppbuas.prelovika.data.model.Barang
import com.ppbuas.prelovika.data.repository.BarangRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailUiState(
    val barang: Barang? = null,
    val sedangMemuat: Boolean = true,
    val pesanError: String? = null
) {
    val terjual: Boolean
        get() = barang?.status == Barang.STATUS_TERJUAL
}

class DetailViewModel(
    private val barangRepository: BarangRepository,
    private val barangId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        muat()
    }

    // Dipakai saat layar dibuka dan tombol coba lagi.
    fun muat() {
        _uiState.update { it.copy(sedangMemuat = true, pesanError = null) }
        viewModelScope.launch {
            barangRepository.getBarangById(barangId)
                .onSuccess { barang ->
                    _uiState.update { it.copy(barang = barang, sedangMemuat = false) }
                }
                .onFailure { error ->
                    Log.w(TAG, "Gagal memuat detail barang", error)
                    _uiState.update {
                        it.copy(
                            sedangMemuat = false,
                            pesanError = if (error is NoSuchElementException) {
                                "Barang tidak ditemukan. Mungkin sudah dihapus penjual."
                            } else {
                                "Gagal memuat detail barang. Periksa koneksi lalu coba lagi."
                            }
                        )
                    }
                }
        }
    }

    companion object {
        private const val TAG = "DetailViewModel"
    }
}