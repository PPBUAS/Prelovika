package com.ppbuas.prelovika.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ppbuas.prelovika.data.repository.BarangRepository

class HomeViewModelFactory(
    private val repository: BarangRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            "ViewModel tidak dikenal"
        }
        return HomeViewModel(repository) as T
    }
}