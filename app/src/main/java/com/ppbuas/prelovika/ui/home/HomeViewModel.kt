package com.ppbuas.prelovika.ui.home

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

data class HomeUiState(
    val daftar: List<Barang> = emptyList(),
    val sedangMemuat: Boolean = false,
    val sedangMemuatLagi: Boolean = false,
    val sudahHabis: Boolean = false,
    // Error layar penuh, hanya kalau belum ada data sama sekali.
    val pesanError: String? = null,
    // Error ringan (Toast) saat data sudah ada di layar.
    val pesanToast: String? = null
) {
    val kosong: Boolean
        get() = !sedangMemuat && pesanError == null && daftar.isEmpty()
}

class HomeViewModel(
    private val repository: BarangRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        muatAwal()
    }

    // Memuat 20 barang terbaru dari awal. Dipakai saat layar dibuka,
    // tarik-untuk-segarkan, tombol coba lagi, dan setelah posting berhasil.
    fun muatAwal() {
        if (_uiState.value.sedangMemuat) return
        _uiState.update { it.copy(sedangMemuat = true, pesanError = null) }
        viewModelScope.launch {
            repository.getBarangList(batas = UKURAN_MUATAN)
                .onSuccess { hasil ->
                    _uiState.update {
                        it.copy(
                            daftar = hasil,
                            sedangMemuat = false,
                            sudahHabis = hasil.size < UKURAN_MUATAN
                        )
                    }
                }
                .onFailure { error ->
                    Log.w(TAG, "Gagal memuat daftar barang", error)
                    _uiState.update { s ->
                        if (s.daftar.isEmpty()) {
                            s.copy(
                                sedangMemuat = false,
                                pesanError = "Gagal memuat barang. Periksa koneksi lalu coba lagi."
                            )
                        } else {
                            s.copy(
                                sedangMemuat = false,
                                pesanToast = "Gagal menyegarkan daftar. Coba lagi."
                            )
                        }
                    }
                }
        }
    }

    // Memuat 20 barang berikutnya, dimulai setelah barang paling akhir di daftar.
    fun muatLagi() {
        val s = _uiState.value
        if (s.sedangMemuat || s.sedangMemuatLagi || s.sudahHabis || s.daftar.isEmpty()) return
        _uiState.update { it.copy(sedangMemuatLagi = true) }
        viewModelScope.launch {
            repository.getBarangList(
                batas = UKURAN_MUATAN,
                setelahWaktu = s.daftar.last().dibuatPada
            )
                .onSuccess { hasil ->
                    _uiState.update {
                        it.copy(
                            daftar = it.daftar + hasil,
                            sedangMemuatLagi = false,
                            sudahHabis = hasil.size < UKURAN_MUATAN
                        )
                    }
                }
                .onFailure { error ->
                    Log.w(TAG, "Gagal memuat barang berikutnya", error)
                    _uiState.update {
                        it.copy(
                            sedangMemuatLagi = false,
                            pesanToast = "Gagal memuat barang lainnya. Coba lagi."
                        )
                    }
                }
        }
    }

    fun pesanToastSudahDitampilkan() = _uiState.update { it.copy(pesanToast = null) }

    companion object {
        private const val TAG = "HomeViewModel"
        const val UKURAN_MUATAN = 20L
    }
}