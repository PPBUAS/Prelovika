package com.ppbuas.prelovika.ui.barangsaya

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ppbuas.prelovika.R
import com.ppbuas.prelovika.data.model.Barang
import com.ppbuas.prelovika.databinding.ItemBarangSayaBinding
import java.text.NumberFormat
import java.util.Locale

class BarangSayaAdapter(
    private val saatTerjual: (Barang) -> Unit,
    private val saatEdit: (Barang) -> Unit,
    private val saatHapus: (Barang) -> Unit
) : ListAdapter<Barang, BarangSayaAdapter.Holder>(PEMBANDING) {

    // Tombol dimatikan selama ada aksi yang sedang diproses.
    var tombolAktif = true
        set(nilai) {
            if (field == nilai) return
            field = nilai
            notifyItemRangeChanged(0, itemCount)
        }

    private val formatHarga = NumberFormat.getIntegerInstance(Locale("id", "ID"))

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = Holder(
        ItemBarangSayaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: Holder, position: Int) = holder.isi(getItem(position))

    inner class Holder(private val binding: ItemBarangSayaBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun isi(barang: Barang) {
            val terjual = barang.status == Barang.STATUS_TERJUAL
            val konteks = binding.root.context

            binding.tvJudul.text = barang.judul
            binding.tvHarga.text =
                konteks.getString(R.string.barang_saya_harga, formatHarga.format(barang.harga))
            binding.tvStatus.setText(
                if (terjual) R.string.status_terjual else R.string.status_tersedia
            )

            binding.btnTerjual.isVisible = !terjual
            // Barang terjual bersifat final: tidak bisa diedit atau dihapus.
            binding.btnEdit.isVisible = !terjual
            binding.btnHapus.isVisible = !terjual
            binding.btnTerjual.isEnabled = tombolAktif
            binding.btnEdit.isEnabled = tombolAktif
            binding.btnHapus.isEnabled = tombolAktif

            binding.btnTerjual.setOnClickListener { saatTerjual(barang) }
            binding.btnEdit.setOnClickListener { saatEdit(barang) }
            binding.btnHapus.setOnClickListener { saatHapus(barang) }
        }
    }

    private companion object {
        val PEMBANDING = object : DiffUtil.ItemCallback<Barang>() {
            override fun areItemsTheSame(oldItem: Barang, newItem: Barang) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Barang, newItem: Barang) = oldItem == newItem
        }
    }
}
