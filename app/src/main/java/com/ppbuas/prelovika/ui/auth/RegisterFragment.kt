package com.ppbuas.prelovika.ui.auth

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.ppbuas.prelovika.R
import com.ppbuas.prelovika.data.repository.FirebaseAuthRepository
import com.ppbuas.prelovika.databinding.FragmentRegisterBinding
import kotlinx.coroutines.launch

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuthViewModel by viewModels {
        AuthViewModelFactory(FirebaseAuthRepository())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.etNama.doAfterTextChanged { binding.tilNama.error = null }
        binding.etEmail.doAfterTextChanged { binding.tilEmail.error = null }
        binding.etPassword.doAfterTextChanged { binding.tilPassword.error = null }
        binding.etKonfirmasi.doAfterTextChanged { binding.tilKonfirmasi.error = null }

        binding.btnDaftar.setOnClickListener { kirim() }
        binding.etKonfirmasi.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                kirim()
                true
            } else {
                false
            }
        }
        // Layar Daftar selalu dibuka dari layar Masuk, jadi cukup kembali ke sana.
        binding.tvPindahMasuk.setOnClickListener {
            findNavController().popBackStack()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { tampilkan(it) }
            }
        }
    }

    private fun sembunyikanKeyboard() {
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.hideSoftInputFromWindow(requireView().windowToken, 0)
    }

    private fun kirim() {
        sembunyikanKeyboard()
        viewModel.daftar(
            nama = binding.etNama.text.toString(),
            email = binding.etEmail.text.toString(),
            password = binding.etPassword.text.toString(),
            konfirmasi = binding.etKonfirmasi.text.toString()
        )
    }

    private fun tampilkan(state: AuthUiState) {
        binding.tilNama.error = state.errorNama
        binding.tilEmail.error = state.errorEmail
        binding.tilPassword.error = state.errorPassword
        binding.tilKonfirmasi.error = state.errorKonfirmasi

        binding.progressDaftar.visibility = if (state.sedangMemuat) View.VISIBLE else View.GONE
        binding.btnDaftar.isEnabled = !state.sedangMemuat

        state.pesanError?.let {
            Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
            viewModel.statusSudahDitangani()
        }

        if (state.berhasil) {
            viewModel.statusSudahDitangani()
            // Setelah daftar, Firebase otomatis menganggap pengguna sudah masuk.
            // TODO: ganti tujuan ke Beranda setelah layar Beranda tersedia.
            findNavController().navigate(R.id.action_register_to_posting)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
