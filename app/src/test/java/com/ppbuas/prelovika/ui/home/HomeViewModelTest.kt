package com.ppbuas.prelovika.ui.home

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

// Repository palsu: tidak memakai Firebase.
private class FakeBarangHome : BarangRepository {
    var hasil: Result<List<Barang>> = Result.success(emptyList())
    var jumlahPanggilan = 0
    var setelahWaktuTerakhir: Long? = null

    override suspend fun getBarangList(batas: Long, setelahWaktu: Long?): Result<List<Barang>> {
        jumlahPanggilan++
        setelahWaktuTerakhir = setelahWaktu
        return hasil
    }

    override suspend fun getBarangById(id: String): Result<Barang> =
        Result.failure(NoSuchElementException())

    override suspend fun getBarangSaya(penjualId: String): Result<List<Barang>> =
        Result.success(emptyList())

    override suspend fun addBarang(barang: Barang): Result<Unit> = Result.success(Unit)
    override suspend fun updateBarang(barang: Barang): Result<Unit> = Result.success(Unit)
    override suspend fun deleteBarang(id: String): Result<Unit> = Result.success(Unit)
}

private fun daftarBarang(jumlah: Int, mulai: Int = 1): List<Barang> =
    (mulai until mulai + jumlah).map {
        Barang(id = "b$it", judul = "Barang $it", dibuatPada = 10_000L - it)
    }

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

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
        val vm = HomeViewModel(FakeBarangHome())
        assertTrue(vm.uiState.value.sedangMemuat)
        advanceUntilIdle()
        assertFalse(vm.uiState.value.sedangMemuat)
    }

    @Test
    fun muatAwal_berhasil_menampilkanDaftar() = runTest {
        val repo = FakeBarangHome().apply { hasil = Result.success(daftarBarang(3)) }
        val vm = HomeViewModel(repo)
        advanceUntilIdle()

        assertEquals(3, vm.uiState.value.daftar.size)
        assertTrue(vm.uiState.value.sudahHabis) // kurang dari 20 berarti sudah habis
        assertFalse(vm.uiState.value.kosong)
    }

    @Test
    fun muatAwal_kosong_menandaiKosong() = runTest {
        val vm = HomeViewModel(FakeBarangHome())
        advanceUntilIdle()
        assertTrue(vm.uiState.value.kosong)
    }

    @Test
    fun muatAwal_gagal_menampilkanErrorLayarPenuh() = runTest {
        val repo = FakeBarangHome().apply { hasil = Result.failure(RuntimeException("x")) }
        val vm = HomeViewModel(repo)
        advanceUntilIdle()

        assertNotNull(vm.uiState.value.pesanError)
        assertFalse(vm.uiState.value.kosong)
    }

    @Test
    fun coba_lagi_setelahGagal_berhasil() = runTest {
        val repo = FakeBarangHome().apply { hasil = Result.failure(RuntimeException("x")) }
        val vm = HomeViewModel(repo)
        advanceUntilIdle()

        repo.hasil = Result.success(daftarBarang(2))
        vm.muatAwal()
        advanceUntilIdle()

        assertNull(vm.uiState.value.pesanError)
        assertEquals(2, vm.uiState.value.daftar.size)
    }

    @Test
    fun muatLagi_menambahDaftar_danMemakaiWaktuBarangTerakhir() = runTest {
        val repo = FakeBarangHome().apply { hasil = Result.success(daftarBarang(20)) }
        val vm = HomeViewModel(repo)
        advanceUntilIdle()
        assertFalse(vm.uiState.value.sudahHabis)

        repo.hasil = Result.success(daftarBarang(5, mulai = 21))
        vm.muatLagi()
        advanceUntilIdle()

        assertEquals(25, vm.uiState.value.daftar.size)
        assertTrue(vm.uiState.value.sudahHabis)
        assertEquals(10_000L - 20, repo.setelahWaktuTerakhir)
    }

    @Test
    fun muatLagi_saatSudahHabis_tidakMemanggilRepository() = runTest {
        val repo = FakeBarangHome().apply { hasil = Result.success(daftarBarang(3)) }
        val vm = HomeViewModel(repo)
        advanceUntilIdle()
        val panggilanSebelum = repo.jumlahPanggilan

        vm.muatLagi()
        advanceUntilIdle()

        assertEquals(panggilanSebelum, repo.jumlahPanggilan)
    }

    @Test
    fun muatLagi_gagal_daftarTetapAda_danMuncuISToast() = runTest {
        val repo = FakeBarangHome().apply { hasil = Result.success(daftarBarang(20)) }
        val vm = HomeViewModel(repo)
        advanceUntilIdle()

        repo.hasil = Result.failure(RuntimeException("x"))
        vm.muatLagi()
        advanceUntilIdle()

        assertEquals(20, vm.uiState.value.daftar.size)
        assertNotNull(vm.uiState.value.pesanToast)
        assertFalse(vm.uiState.value.sedangMemuatLagi)
    }
}