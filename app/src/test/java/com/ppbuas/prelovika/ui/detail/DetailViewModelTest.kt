package com.ppbuas.prelovika.ui.detail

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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FakeBarangDetail : BarangRepository {
    var hasil: Result<Barang> = Result.success(Barang(id = "b1", judul = "Kipas Angin"))
    var idTerakhir: String? = null

    override suspend fun getBarangById(id: String): Result<Barang> {
        idTerakhir = id
        return hasil
    }

    override suspend fun getBarangList(batas: Long, setelahWaktu: Long?): Result<List<Barang>> =
        Result.success(emptyList())

    override suspend fun getBarangSaya(penjualId: String): Result<List<Barang>> =
        Result.success(emptyList())

    override suspend fun addBarang(barang: Barang): Result<Unit> = Result.success(Unit)
    override suspend fun updateBarang(barang: Barang): Result<Unit> = Result.success(Unit)
    override suspend fun deleteBarang(id: String): Result<Unit> = Result.success(Unit)
}

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun awalnyaLangsungMemuat() = runTest {
        val vm = DetailViewModel(FakeBarangDetail(), "b1")
        assertTrue(vm.uiState.value.sedangMemuat)
        advanceUntilIdle()
        assertFalse(vm.uiState.value.sedangMemuat)
    }

    @Test
    fun muat_berhasil_menampilkanBarang_danMemakaiIdYangBenar() = runTest {
        val repo = FakeBarangDetail()
        val vm = DetailViewModel(repo, "b1")
        advanceUntilIdle()

        assertEquals("Kipas Angin", vm.uiState.value.barang?.judul)
        assertEquals("b1", repo.idTerakhir)
        assertNull(vm.uiState.value.pesanError)
    }

    @Test
    fun muat_gagal_menampilkanError() = runTest {
        val repo = FakeBarangDetail().apply { hasil = Result.failure(RuntimeException("x")) }
        val vm = DetailViewModel(repo, "b1")
        advanceUntilIdle()

        assertNull(vm.uiState.value.barang)
        assertNotNull(vm.uiState.value.pesanError)
    }

    @Test
    fun muat_barangTidakAda_pesanBerbeda() = runTest {
        val repo = FakeBarangDetail().apply {
            hasil = Result.failure(NoSuchElementException("hilang"))
        }
        val vm = DetailViewModel(repo, "b1")
        advanceUntilIdle()

        assertTrue(vm.uiState.value.pesanError!!.contains("tidak ditemukan"))
    }

    @Test
    fun cobaLagi_setelahGagal_berhasil() = runTest {
        val repo = FakeBarangDetail().apply { hasil = Result.failure(RuntimeException("x")) }
        val vm = DetailViewModel(repo, "b1")
        advanceUntilIdle()

        repo.hasil = Result.success(Barang(id = "b1", judul = "Kipas Angin"))
        vm.muat()
        advanceUntilIdle()

        assertNull(vm.uiState.value.pesanError)
        assertNotNull(vm.uiState.value.barang)
    }

    @Test
    fun barangTerjual_ditandaiTerjual() = runTest {
        val repo = FakeBarangDetail().apply {
            hasil = Result.success(Barang(id = "b1", status = Barang.STATUS_TERJUAL))
        }
        val vm = DetailViewModel(repo, "b1")
        advanceUntilIdle()

        assertTrue(vm.uiState.value.terjual)
    }
}