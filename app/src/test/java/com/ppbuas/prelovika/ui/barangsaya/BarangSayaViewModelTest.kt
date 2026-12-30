package com.ppbuas.prelovika.ui.barangsaya

import com.ppbuas.prelovika.data.model.Barang
import com.ppbuas.prelovika.data.repository.BarangRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class RepoPalsu : BarangRepository {
    val barang = Barang(
        id = "b1", judul = "Kipas", deskripsi = "Baik", harga = 50000,
        kategori = "Elektronik", kondisi = "Bekas, baik", penjualId = "uid-1", dibuatPada = 123
    )
    var hasilUbah: Result<Unit> = Result.success(Unit)
    var diubah: Barang? = null

    override suspend fun getBarangList(batas: Long, setelahWaktu: Long?) =
        Result.success(emptyList<Barang>())
    override suspend fun getBarangById(id: String) = Result.success(barang)
    override suspend fun getBarangSaya(penjualId: String) = Result.success(listOf(barang))
    override suspend fun addBarang(barang: Barang) = Result.success(Unit)
    override suspend fun updateBarang(barang: Barang): Result<Unit> {
        diubah = barang
        return hasilUbah
    }
    override suspend fun deleteBarang(id: String) = hasilUbah
}

@OptIn(ExperimentalCoroutinesApi::class)
class BarangSayaViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun tandaiTerjual_berhasil_statusBerubah() = runTest(dispatcher) {
        val repo = RepoPalsu()
        val vm = BarangSayaViewModel(repo, "uid-1")
        vm.muat()
        advanceUntilIdle()

        vm.tandaiTerjual(repo.barang)
        advanceUntilIdle()

        assertEquals(Barang.STATUS_TERJUAL, vm.uiState.value.daftar.single().status)
    }

    @Test
    fun hapus_berhasil_hilangDariDaftar() = runTest(dispatcher) {
        val repo = RepoPalsu()
        val vm = BarangSayaViewModel(repo, "uid-1")
        vm.muat()
        advanceUntilIdle()

        vm.hapus(repo.barang)
        advanceUntilIdle()

        assertTrue(vm.uiState.value.daftar.isEmpty())
    }

    @Test
    fun hapus_gagal_barangTetapAda() = runTest(dispatcher) {
        val repo = RepoPalsu()
        repo.hasilUbah = Result.failure(Exception("putus"))
        val vm = BarangSayaViewModel(repo, "uid-1")
        vm.muat()
        advanceUntilIdle()

        vm.hapus(repo.barang)
        advanceUntilIdle()

        assertEquals(1, vm.uiState.value.daftar.size)
        assertNotNull(vm.uiState.value.pesan)
    }

    @Test
    fun simpan_valid_dataLamaTetapTerjaga() = runTest(dispatcher) {
        val repo = RepoPalsu()
        val vm = EditBarangViewModel(repo, "b1", "uid-1")
        advanceUntilIdle()

        vm.simpan("Kipas Angin", "Baik", "40000", "Elektronik", "Bekas, baik")
        advanceUntilIdle()

        assertTrue(vm.uiState.value.berhasil)
        assertEquals(40000L, repo.diubah?.harga)
        assertEquals(123L, repo.diubah?.dibuatPada)
        assertEquals("b1", repo.diubah?.id)
    }

    @Test
    fun edit_barangOrangLain_ditolak() = runTest(dispatcher) {
        val vm = EditBarangViewModel(RepoPalsu(), "b1", "uid-lain")
        advanceUntilIdle()

        assertNull(vm.uiState.value.barang)
        assertNotNull(vm.uiState.value.errorMuat)
    }
}
