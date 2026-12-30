package com.ppbuas.prelovika.ui.barangsaya

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ppbuas.prelovika.data.model.Barang
import com.ppbuas.prelovika.data.repository.BarangRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BarangSayaUiState(
    val daftar: List<Barang> = emptyList(),
    val sedangMemuat: Boolean = false,
    val sedangMemproses: Boolean = false,
    val errorMuat: String? = null,
    val pesan: String? = null
)

class BarangSayaViewModel(
    private val repository: BarangRepository,
    private val penjualId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(BarangSayaUiState())
    val uiState: StateFlow<BarangSayaUiState> = _uiState.asStateFlow()

    fun muat() {
        if (_uiState.value.sedangMemuat) return
        _uiState.update { it.copy(sedangMemuat = true, errorMuat = null) }

        viewModelScope.launch {
            repository.getBarangSaya(penjualId)
                .onSuccess { daftar ->
                    _uiState.update { it.copy(daftar = daftar, sedangMemuat = false) }
                }
                .onFailure {
                    _uiState.update {
                        it.copy(
                            sedangMemuat = false,
                            errorMuat = "Gagal memuat barang. Periksa koneksi lalu coba lagi."
                        )
                    }
                }
        }
    }

    fun tandaiTerjual(barang: Barang) {
        if (barang.status == Barang.STATUS_TERJUAL) return
        val terjual = barang.copy(status = Barang.STATUS_TERJUAL)
        proses(
            aksi = { repository.updateBarang(terjual) },
            daftarBaru = { daftar -> daftar.map { if (it.id == barang.id) terjual else it } },
            pesanBerhasil = "Barang ditandai terjual",
            pesanGagal = "Gagal menandai terjual. Coba lagi."
        )
    }

    fun hapus(barang: Barang) {
        proses(
            aksi = { repository.deleteBarang(barang.id) },
            daftarBaru = { daftar -> daftar.filterNot { it.id == barang.id } },
            pesanBerhasil = "Barang dihapus",
            pesanGagal = "Gagal menghapus barang. Coba lagi."
        )
    }

    fun pesanSudahDitampilkan() {
        _uiState.update { it.copy(pesan = null) }
    }

    // Satu aksi dalam satu waktu; daftar hanya diubah jika server berhasil.
    private fun proses(
        aksi: suspend () -> Result<Unit>,
        daftarBaru: (List<Barang>) -> List<Barang>,
        pesanBerhasil: String,
        pesanGagal: String
    ) {
        if (_uiState.value.sedangMemproses || _uiState.value.sedangMemuat) return
        _uiState.update { it.copy(sedangMemproses = true) }

        viewModelScope.launch {
            aksi()
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            daftar = daftarBaru(it.daftar),
                            sedangMemproses = false,
                            pesan = pesanBerhasil
                        )
                    }
                }
                .onFailure {
                    _uiState.update { it.copy(sedangMemproses = false, pesan = pesanGagal) }
                }
        }
    }
}
