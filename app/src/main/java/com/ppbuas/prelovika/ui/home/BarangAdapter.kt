package com.ppbuas.prelovika.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ppbuas.prelovika.data.model.Barang
import com.ppbuas.prelovika.databinding.ItemBarangBinding
import com.ppbuas.prelovika.ui.common.keRupiah

class BarangAdapter(
    private val onItemClick: (Barang) -> Unit
) : ListAdapter<Barang, BarangAdapter.BarangViewHolder>(Diff) {

    class BarangViewHolder(val binding: ItemBarangBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BarangViewHolder {
        val binding = ItemBarangBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BarangViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BarangViewHolder, position: Int) {
        val barang = getItem(position)
        with(holder.binding) {
            tvJudul.text = barang.judul
            tvHarga.text = barang.harga.keRupiah()
            tvMeta.text = "${barang.kategori} • ${barang.kondisi}"
            tvPenjual.text = "Penjual: ${barang.namaPenjual}"
            root.setOnClickListener { onItemClick(barang) }
        }
    }

    private object Diff : DiffUtil.ItemCallback<Barang>() {
        override fun areItemsTheSame(a: Barang, b: Barang) = a.id == b.id
        override fun areContentsTheSame(a: Barang, b: Barang) = a == b
    }
}