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
import com.ppbuas.prelovika.databinding.FragmentLoginBinding
import kotlinx.coroutines.launch

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuthViewModel by viewModels {
        AuthViewModelFactory(FirebaseAuthRepository())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Sesi tersimpan: kalau sudah login, langsung lanjut tanpa mengisi form lagi.
        if (viewModel.sudahMasuk()) {
            keLayarUtama()
            return
        }

        binding.etEmail.doAfterTextChanged { binding.tilEmail.error = null }
        binding.etPassword.doAfterTextChanged { binding.tilPassword.error = null }

        binding.btnMasuk.setOnClickListener { kirim() }
        binding.etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                kirim()
                true
            } else {
                false
            }
        }
        binding.tvPindahDaftar.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_register)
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
        viewModel.masuk(
            email = binding.etEmail.text.toString(),
            password = binding.etPassword.text.toString()
        )
    }

    private fun tampilkan(state: AuthUiState) {
        binding.tilEmail.error = state.errorEmail
        binding.tilPassword.error = state.errorPassword

        binding.progressMasuk.visibility = if (state.sedangMemuat) View.VISIBLE else View.GONE
        binding.btnMasuk.isEnabled = !state.sedangMemuat

        state.pesanError?.let {
            Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
            viewModel.statusSudahDitangani()
        }

        if (state.berhasil) {
            viewModel.statusSudahDitangani()
            keLayarUtama()
        }
    }

    // TODO: ganti tujuan ke Beranda setelah layar Beranda tersedia.
    private fun keLayarUtama() {
        findNavController().navigate(R.id.action_login_to_posting)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
