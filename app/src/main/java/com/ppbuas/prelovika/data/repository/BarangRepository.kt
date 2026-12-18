package com.ppbuas.prelovika.data.repository

import com.ppbuas.prelovika.data.model.Barang

interface BarangRepository {
    suspend fun getBarangList(batas: Long = 20, setelahWaktu: Long? = null): Result<List<Barang>>
    suspend fun getBarangById(id: String): Result<Barang>
    suspend fun getBarangSaya(penjualId: String): Result<List<Barang>>
    suspend fun addBarang(barang: Barang): Result<Unit>
    suspend fun updateBarang(barang: Barang): Result<Unit>
    suspend fun deleteBarang(id: String): Result<Unit>
}