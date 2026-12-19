package com.ppbuas.prelovika.ui.posting

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ppbuas.prelovika.data.model.Barang
import com.ppbuas.prelovika.data.repository.BarangRepository
import com.ppbuas.prelovika.domain.BarangValidator
import com.ppbuas.prelovika.domain.HasilValidasi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PostBarangUiState(
    val hasilValidasi: HasilValidasi = HasilValidasi(),
    val sedangMengirim: Boolean = false,
    val pesanError: String? = null,
    val berhasil: Boolean = false
)

class PostBarangViewModel(
    private val repository: BarangRepository,
    private val penjualId: String,
    private val namaPenjual: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(PostBarangUiState())
    val uiState: StateFlow<PostBarangUiState> = _uiState.asStateFlow()

    fun kirim(
        judul: String,
        deskripsi: String,
        harga: String,
        kategori: String,
        kondisi: String
    ) {
        if (_uiState.value.sedangMengirim) return

        val hasil = BarangValidator.validasi(judul, deskripsi, harga, kategori, kondisi)
        if (!hasil.valid) {
            _uiState.value = PostBarangUiState(hasilValidasi = hasil)
            return
        }

        val angkaHarga = BarangValidator.ubahHargaKeAngka(harga) ?: return
        _uiState.value = PostBarangUiState(sedangMengirim = true)

        viewModelScope.launch {
            val barang = Barang(
                judul = judul.trim(),
                deskripsi = deskripsi.trim(),
                harga = angkaHarga,
                kategori = kategori,
                kondisi = kondisi,
                penjualId = penjualId,
                namaPenjual = namaPenjual
            )
            repository.addBarang(barang)
                .onSuccess { _uiState.value = PostBarangUiState(berhasil = true) }
                .onFailure {
                    _uiState.value = PostBarangUiState(
                        pesanError = "Gagal memposting barang. Periksa koneksi lalu coba lagi."
                    )
                }
        }
    }
    fun statusSudahDitangani() {
        _uiState.value = _uiState.value.copy(pesanError = null, berhasil = false)
    }

}