package com.ppbuas.prelovika.ui.posting

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ppbuas.prelovika.data.repository.BarangRepository

class PostBarangViewModelFactory(
    private val repository: BarangRepository,
    private val penjualId: String,
    private val namaPenjual: String
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(PostBarangViewModel::class.java)) {
            "ViewModel tidak dikenal"
        }
        return PostBarangViewModel(repository, penjualId, namaPenjual) as T
    }
}