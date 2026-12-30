package com.ppbuas.prelovika.ui.barangsaya

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ppbuas.prelovika.data.model.Barang
import com.ppbuas.prelovika.data.repository.BarangRepository
import com.ppbuas.prelovika.domain.BarangValidator
import com.ppbuas.prelovika.domain.HasilValidasi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditBarangUiState(
    val barang: Barang? = null,
    val hasilValidasi: HasilValidasi = HasilValidasi(),
    val sedangMemuat: Boolean = false,
    val sedangMenyimpan: Boolean = false,
    val errorMuat: String? = null,
    val pesanError: String? = null,
    val berhasil: Boolean = false
)

class EditBarangViewModel(
    private val repository: BarangRepository,
    private val barangId: String,
    private val penjualId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditBarangUiState())
    val uiState: StateFlow<EditBarangUiState> = _uiState.asStateFlow()

    init {
        muat()
    }

    fun muat() {
        if (_uiState.value.sedangMemuat) return
        _uiState.value = EditBarangUiState(sedangMemuat = true)

        viewModelScope.launch {
            repository.getBarangById(barangId)
                .onSuccess { barang ->
                    _uiState.value = if (barang.penjualId == penjualId) {
                        EditBarangUiState(barang = barang)
                    } else {
                        EditBarangUiState(errorMuat = "Kamu tidak bisa mengedit barang ini.")
                    }
                }
                .onFailure {
                    _uiState.value = EditBarangUiState(
                        errorMuat = "Gagal memuat barang. Periksa koneksi lalu coba lagi."
                    )
                }
        }
    }

    fun simpan(
        judul: String,
        deskripsi: String,
        harga: String,
        kategori: String,
        kondisi: String
    ) {
        val state = _uiState.value
        val lama = state.barang ?: return
        if (state.sedangMenyimpan) return

        val hasil = BarangValidator.validasi(judul, deskripsi, harga, kategori, kondisi)
        if (!hasil.valid) {
            _uiState.update { it.copy(hasilValidasi = hasil) }
            return
        }
        val angkaHarga = BarangValidator.ubahHargaKeAngka(harga) ?: return
        _uiState.update { it.copy(hasilValidasi = HasilValidasi(), sedangMenyimpan = true) }

        // copy() menjaga id, penjual, status, foto, dan waktu posting.
        val baru = lama.copy(
            judul = judul.trim(),
            deskripsi = deskripsi.trim(),
            harga = angkaHarga,
            kategori = kategori,
            kondisi = kondisi
        )

        viewModelScope.launch {
            repository.updateBarang(baru)
                .onSuccess {
                    _uiState.update { it.copy(sedangMenyimpan = false, berhasil = true) }
                }
                .onFailure {
                    _uiState.update {
                        it.copy(
                            sedangMenyimpan = false,
                            pesanError = "Gagal menyimpan perubahan. Periksa koneksi lalu coba lagi."
                        )
                    }
                }
        }
    }

    fun statusSudahDitangani() {
        _uiState.update { it.copy(pesanError = null, berhasil = false) }
    }
}
