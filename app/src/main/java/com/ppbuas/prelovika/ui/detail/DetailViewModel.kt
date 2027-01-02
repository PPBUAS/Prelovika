package com.ppbuas.prelovika.ui.detail

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ppbuas.prelovika.data.model.Barang
import com.ppbuas.prelovika.data.repository.AuthRepository
import com.ppbuas.prelovika.data.repository.BarangRepository
import com.ppbuas.prelovika.data.repository.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailUiState(
    val barang: Barang? = null,
    val penggunaId: String = "",
    val sedangMemuat: Boolean = false,
    val pesanError: String? = null,
    val sedangMembukaChat: Boolean = false,
    // Pesan ringan (Toast) untuk kegagalan membuka chat.
    val pesanChat: String? = null,
    // Terisi saat percakapan siap dibuka. Dipakai sekali untuk navigasi.
    val percakapanId: String? = null
) {
    val terjual: Boolean
        get() = barang?.status == Barang.STATUS_TERJUAL

    val milikSendiri: Boolean
        get() = barang != null && penggunaId.isNotEmpty() && barang.penjualId == penggunaId

    // FR-18: tombol tidak tampil di barang milik sendiri.
    val tombolChatTampil: Boolean
        get() = barang != null && !milikSendiri
}

class DetailViewModel(
    private val barangRepository: BarangRepository,
    private val chatRepository: ChatRepository,
    private val authRepository: AuthRepository,
    private val barangId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        muat()
    }

    // Dipakai saat layar dibuka dan tombol coba lagi.
    fun muat() {
        if (_uiState.value.sedangMemuat) return
        _uiState.update { it.copy(sedangMemuat = true, pesanError = null) }
        viewModelScope.launch {
            barangRepository.getBarangById(barangId)
                .onSuccess { barang ->
                    _uiState.update {
                        it.copy(
                            barang = barang,
                            penggunaId = authRepository.penggunaSaatIni()?.uid.orEmpty(),
                            sedangMemuat = false
                        )
                    }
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

    // FR-18: membuka (atau membuat) percakapan dengan penjual untuk barang ini.
    fun chatPenjual() {
        val s = _uiState.value
        val barang = s.barang ?: return
        if (s.sedangMembukaChat) return

        val pengguna = authRepository.penggunaSaatIni()
        if (pengguna == null) {
            _uiState.update { it.copy(pesanChat = "Silakan masuk terlebih dahulu") }
            return
        }

        _uiState.update { it.copy(sedangMembukaChat = true) }
        viewModelScope.launch {
            chatRepository.bukaAtauBuatPercakapan(barang, pengguna.uid, pengguna.nama)
                .onSuccess { percakapan ->
                    _uiState.update {
                        it.copy(sedangMembukaChat = false, percakapanId = percakapan.id)
                    }
                }
                .onFailure { error ->
                    Log.w(TAG, "Gagal membuka percakapan", error)
                    // IllegalStateException berisi pesan aturan chat yang sudah berbahasa Indonesia
                    // (barang sendiri, barang terjual).
                    val pesanAturan = (error as? IllegalStateException)
                        ?.message
                        ?.takeIf { it.isNotBlank() }
                    _uiState.update {
                        it.copy(
                            sedangMembukaChat = false,
                            pesanChat = pesanAturan
                                ?: "Gagal membuka chat. Periksa koneksi lalu coba lagi."
                        )
                    }
                }
        }
    }

    fun chatSudahDibuka() = _uiState.update { it.copy(percakapanId = null) }
    fun pesanChatSudahDitampilkan() = _uiState.update { it.copy(pesanChat = null) }

    companion object {
        private const val TAG = "DetailViewModel"
    }
}