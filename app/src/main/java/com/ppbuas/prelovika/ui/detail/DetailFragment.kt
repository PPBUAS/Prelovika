package com.ppbuas.prelovika.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.ppbuas.prelovika.data.repository.FirestoreBarangRepository
import com.ppbuas.prelovika.databinding.FragmentDetailBinding
import com.ppbuas.prelovika.ui.common.keRupiah
import com.ppbuas.prelovika.ui.common.keTanggal
import kotlinx.coroutines.launch

class DetailFragment : Fragment() {

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DetailViewModel by viewModels {
        DetailViewModelFactory(
            barangRepository = FirestoreBarangRepository(),
            barangId = requireArguments().getString(ARG_BARANG_ID).orEmpty()
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnCobaLagi.setOnClickListener { viewModel.muat() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { tampilkan(it) }
            }
        }
    }

    private fun tampilkan(state: DetailUiState) {
        val barang = state.barang

        binding.progressDetail.isVisible = state.sedangMemuat && barang == null
        binding.layoutError.isVisible = state.pesanError != null && barang == null
        binding.tvError.text = state.pesanError
        binding.scrollDetail.isVisible = barang != null

        if (barang != null) {
            binding.tvStatusTerjual.isVisible = state.terjual
            binding.tvJudul.text = barang.judul
            binding.tvHarga.text = barang.harga.keRupiah()
            binding.tvKategori.text = barang.kategori
            binding.tvKondisi.text = barang.kondisi
            binding.rowTanggal.isVisible = barang.dibuatPada > 0
            binding.tvTanggal.text = barang.dibuatPada.keTanggal()
            binding.tvDeskripsi.text = barang.deskripsi.ifBlank { "Tidak ada deskripsi." }
            binding.tvPenjual.text = barang.namaPenjual
            binding.tvInisialPenjual.text =
                barang.namaPenjual.trim().firstOrNull()?.uppercase() ?: "?"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val ARG_BARANG_ID = "barangId"
    }
}