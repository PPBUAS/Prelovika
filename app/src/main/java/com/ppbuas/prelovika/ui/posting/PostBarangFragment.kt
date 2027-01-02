package com.ppbuas.prelovika.ui.posting

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.firebase.auth.FirebaseAuth
import com.ppbuas.prelovika.data.repository.FirestoreBarangRepository
import com.ppbuas.prelovika.databinding.FragmentPostBarangBinding
import kotlinx.coroutines.launch
import androidx.core.os.bundleOf
import androidx.fragment.app.setFragmentResult
import androidx.navigation.fragment.findNavController
import com.ppbuas.prelovika.ui.home.HomeFragment

class PostBarangFragment : Fragment() {

    private var _binding: FragmentPostBarangBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PostBarangViewModel by viewModels {
        // Sementara membaca akun langsung dari FirebaseAuth.
        // Ganti dengan repository autentikasi buatan peran A setelah tersedia.
        val pengguna = FirebaseAuth.getInstance().currentUser
        PostBarangViewModelFactory(
            repository = FirestoreBarangRepository(),
            penjualId = pengguna?.uid.orEmpty(),
            namaPenjual = pengguna?.displayName ?: "Pengguna"
        )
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

        binding.btnPosting.setOnClickListener {
            sembunyikanKeyboard()
            if (FirebaseAuth.getInstance().currentUser == null) {
                Toast.makeText(requireContext(), "Silakan masuk terlebih dahulu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.kirim(
                judul = binding.etJudul.text.toString(),
                deskripsi = binding.etDeskripsi.text.toString(),
                harga = binding.etHarga.text.toString(),
                kategori = binding.actKategori.text.toString(),
                kondisi = binding.actKondisi.text.toString()
            )
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { tampilkan(it) }
            }
        }
    }

    private fun tampilkan(state: PostBarangUiState) {
        val validasi = state.hasilValidasi
        binding.tilJudul.error = validasi.errorJudul
        binding.tilDeskripsi.error = validasi.errorDeskripsi
        binding.tilHarga.error = validasi.errorHarga
        binding.tilKategori.error = validasi.errorKategori
        binding.tilKondisi.error = validasi.errorKondisi

        binding.progressPosting.visibility = if (state.sedangMengirim) View.VISIBLE else View.GONE
        binding.btnPosting.isEnabled = !state.sedangMengirim

        state.pesanError?.let {
            Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
            viewModel.statusSudahDitangani()
        }

        if (state.berhasil) {
            Toast.makeText(requireContext(), "Barang berhasil diposting", Toast.LENGTH_SHORT).show()
            kosongkanForm()
            viewModel.statusSudahDitangani()
            setFragmentResult(HomeFragment.KUNCI_POSTING_SELESAI, bundleOf())
            findNavController().popBackStack()
        }
    }

    private fun sembunyikanKeyboard() {
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.hideSoftInputFromWindow(requireView().windowToken, 0)
    }

    private fun kosongkanForm() {
        binding.etJudul.text?.clear()
        binding.etDeskripsi.text?.clear()
        binding.etHarga.text?.clear()
        binding.actKategori.setText("", false)
        binding.actKondisi.setText("", false)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}