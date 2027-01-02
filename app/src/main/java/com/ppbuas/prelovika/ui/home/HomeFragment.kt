package com.ppbuas.prelovika.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import com.ppbuas.prelovika.ui.detail.DetailFragment
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ppbuas.prelovika.R
import com.ppbuas.prelovika.data.repository.FirestoreBarangRepository
import com.ppbuas.prelovika.databinding.FragmentHomeBinding
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels {
        HomeViewModelFactory(FirestoreBarangRepository())
    }

    private val barangAdapter = BarangAdapter { barang ->
        findNavController().navigate(
            R.id.action_home_to_detail,
            bundleOf(DetailFragment.ARG_BARANG_ID to barang.id)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Dikirim oleh layar Posting setelah barang berhasil disimpan,
        // supaya daftar langsung memuat barang baru.
        setFragmentResultListener(KUNCI_POSTING_SELESAI) { _, _ -> viewModel.muatAwal() }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvBarang.layoutManager = LinearLayoutManager(requireContext())
        binding.rvBarang.adapter = barangAdapter
        // Saat pengguna menggulir mendekati ujung bawah, muat 20 barang berikutnya.
        binding.rvBarang.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy <= 0) return
                val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                val terakhirTerlihat = layoutManager.findLastVisibleItemPosition()
                if (terakhirTerlihat >= barangAdapter.itemCount - AMBANG_MUAT_LAGI) {
                    viewModel.muatLagi()
                }
            }
        })

        binding.swipeRefresh.setOnRefreshListener { viewModel.muatAwal() }
        binding.btnCobaLagi.setOnClickListener { viewModel.muatAwal() }
        binding.fabPosting.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_posting)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { tampilkan(it) }
            }
        }
    }

    private fun tampilkan(state: HomeUiState) {
        barangAdapter.submitList(state.daftar)

        // Muat pertama kali: lingkaran di tengah. Muat ulang saat sudah ada data: indikator tarik-segarkan.
        binding.progressHome.isVisible = state.sedangMemuat && state.daftar.isEmpty()
        binding.swipeRefresh.isRefreshing = state.sedangMemuat && state.daftar.isNotEmpty()
        binding.progressMuatLagi.isVisible = state.sedangMemuatLagi

        binding.tvKosong.isVisible = state.kosong
        binding.layoutError.isVisible = state.pesanError != null && state.daftar.isEmpty()
        binding.tvError.text = state.pesanError

        state.pesanToast?.let {
            Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
            viewModel.pesanToastSudahDitampilkan()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvBarang.adapter = null
        _binding = null
    }

    companion object {
        const val KUNCI_POSTING_SELESAI = "posting_selesai"
        private const val AMBANG_MUAT_LAGI = 3
    }
}