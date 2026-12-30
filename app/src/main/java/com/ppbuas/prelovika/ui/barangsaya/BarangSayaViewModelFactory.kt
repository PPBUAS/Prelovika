package com.ppbuas.prelovika.ui.barangsaya

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ppbuas.prelovika.data.repository.BarangRepository

class BarangSayaViewModelFactory(
    private val repository: BarangRepository,
    private val penjualId: String,
    private val barangId: String = ""
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(BarangSayaViewModel::class.java) ->
            BarangSayaViewModel(repository, penjualId) as T
        modelClass.isAssignableFrom(EditBarangViewModel::class.java) ->
            EditBarangViewModel(repository, barangId, penjualId) as T
        else -> throw IllegalArgumentException("ViewModel tidak dikenal")
    }
}
