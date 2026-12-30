package com.ppbuas.prelovika.ui.barangsaya

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import com.ppbuas.prelovika.R
import com.ppbuas.prelovika.data.model.Barang
import com.ppbuas.prelovika.data.repository.FirestoreBarangRepository
import com.ppbuas.prelovika.databinding.FragmentBarangSayaBinding
import kotlinx.coroutines.launch

class BarangSayaFragment : Fragment() {

    private var _binding: FragmentBarangSayaBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BarangSayaViewModel by viewModels {
        BarangSayaViewModelFactory(
            repository = FirestoreBarangRepository(),
            penjualId = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBarangSayaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = BarangSayaAdapter(
            saatTerjual = { barang ->
                konfirmasi(R.string.terjual_judul, barang, R.string.terjual_ya) {
                    viewModel.tandaiTerjual(barang)
                }
            },
            saatEdit = { barang ->
                findNavController().navigate(
                    R.id.action_barang_saya_to_edit,
                    bundleOf(EditBarangFragment.ARG_BARANG_ID to barang.id)
                )
            },
            saatHapus = { barang ->
                konfirmasi(R.string.hapus_judul, barang, R.string.aksi_hapus) {
                    viewModel.hapus(barang)
                }
            }
        )
        binding.rvBarang.layoutManager = LinearLayoutManager(requireContext())
        binding.rvBarang.adapter = adapter
        binding.btnCobaLagi.setOnClickListener { viewModel.muat() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    adapter.tombolAktif = !state.sedangMemproses && !state.sedangMemuat
                    adapter.submitList(state.daftar)

                    binding.progress.isVisible = state.sedangMemuat || state.sedangMemproses
                    binding.layoutError.isVisible = state.errorMuat != null
                    binding.tvError.text = state.errorMuat
                    binding.tvKosong.isVisible = state.daftar.isEmpty() &&
                        !state.sedangMemuat && state.errorMuat == null
                    binding.rvBarang.isVisible = state.errorMuat == null

                    state.pesan?.let {
                        Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                        viewModel.pesanSudahDitampilkan()
                    }
                }
            }
        }
    }

    // Dimuat ulang setiap layar tampil, termasuk sepulang dari layar edit.
    override fun onResume() {
        super.onResume()
        viewModel.muat()
    }

    private fun konfirmasi(judul: Int, barang: Barang, tombol: Int, lanjut: () -> Unit) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(judul)
            .setMessage(barang.judul)
            .setNegativeButton(R.string.aksi_batal, null)
            .setPositiveButton(tombol) { _, _ -> lanjut() }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
