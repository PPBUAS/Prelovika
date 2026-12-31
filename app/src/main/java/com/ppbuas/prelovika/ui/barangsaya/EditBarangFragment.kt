package com.ppbuas.prelovika.ui.barangsaya

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import com.ppbuas.prelovika.R
import com.ppbuas.prelovika.data.model.Barang
import com.ppbuas.prelovika.data.repository.FirestoreBarangRepository
import com.ppbuas.prelovika.databinding.FragmentPostBarangBinding
import kotlinx.coroutines.launch

// Memakai layout yang sama dengan form posting.
class EditBarangFragment : Fragment() {

    private var _binding: FragmentPostBarangBinding? = null
    private val binding get() = _binding!!

    // Mencegah ketikan pengguna tertimpa data lama setelah layar diputar.
    private var formSudahDiisi = false

    private val viewModel: EditBarangViewModel by viewModels {
        BarangSayaViewModelFactory(
            repository = FirestoreBarangRepository(),
            penjualId = FirebaseAuth.getInstance().currentUser?.uid.orEmpty(),
            barangId = requireArguments().getString(ARG_BARANG_ID).orEmpty()
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        formSudahDiisi = savedInstanceState?.getBoolean(KUNCI_TERISI) ?: false
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPostBarangBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnPosting.setText(R.string.edit_tombol_simpan)
        binding.btnPosting.setOnClickListener {
            // Jika data gagal dimuat, tombol berfungsi sebagai "Coba lagi".
            if (viewModel.uiState.value.errorMuat != null) {
                viewModel.muat()
            } else {
                viewModel.simpan(
                    judul = binding.etJudul.text.toString(),
                    deskripsi = binding.etDeskripsi.text.toString(),
                    harga = binding.etHarga.text.toString(),
                    kategori = binding.actKategori.text.toString(),
                    kondisi = binding.actKondisi.text.toString()
                )
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { tampilkan(it) }
            }
        }
    }

    private fun tampilkan(state: EditBarangUiState) {
        state.barang?.let { if (!formSudahDiisi) isiForm(it) }

        val validasi = state.hasilValidasi
        binding.tilJudul.error = validasi.errorJudul ?: state.errorMuat
        binding.tilDeskripsi.error = validasi.errorDeskripsi
        binding.tilHarga.error = validasi.errorHarga
        binding.tilKategori.error = validasi.errorKategori
        binding.tilKondisi.error = validasi.errorKondisi

        binding.progressPosting.isVisible = state.sedangMemuat || state.sedangMenyimpan
        binding.btnPosting.isEnabled =
            !state.sedangMenyimpan && (state.barang != null || state.errorMuat != null)
        binding.btnPosting.setText(
            if (state.errorMuat != null) R.string.aksi_coba_lagi else R.string.edit_tombol_simpan
        )

        state.pesanError?.let {
            Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
            viewModel.statusSudahDitangani()
        }

        if (state.berhasil) {
            Toast.makeText(requireContext(), R.string.edit_berhasil, Toast.LENGTH_SHORT).show()
            viewModel.statusSudahDitangani()
            findNavController().popBackStack()
        }
    }

    private fun isiForm(barang: Barang) {
        binding.etJudul.setText(barang.judul)
        binding.etDeskripsi.setText(barang.deskripsi)
        binding.etHarga.setText(barang.harga.toString())
        binding.actKategori.setText(barang.kategori, false)
        binding.actKondisi.setText(barang.kondisi, false)
        formSudahDiisi = true
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KUNCI_TERISI, formSudahDiisi)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val ARG_BARANG_ID = "barangId"
        private const val KUNCI_TERISI = "formSudahDiisi"
    }
}
