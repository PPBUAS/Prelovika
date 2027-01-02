package com.ppbuas.prelovika.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ppbuas.prelovika.data.repository.AuthRepository
import com.ppbuas.prelovika.data.repository.BarangRepository
import com.ppbuas.prelovika.data.repository.ChatRepository

class DetailViewModelFactory(
    private val barangRepository: BarangRepository,
    private val chatRepository: ChatRepository,
    private val authRepository: AuthRepository,
    private val barangId: String
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(DetailViewModel::class.java)) {
            "ViewModel tidak dikenal"
        }
        return DetailViewModel(barangRepository, chatRepository, authRepository, barangId) as T
    }
}