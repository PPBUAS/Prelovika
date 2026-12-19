package com.ppbuas.prelovika.ui.posting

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

// Repository palsu: tidak memakai Firebase, hanya mencatat barang yang "disimpan".
private class FakeBarangRepository : BarangRepository {
    val tersimpan = mutableListOf<Barang>()
    var hasilTambah: Result<Unit> = Result.success(Unit)

    override suspend fun getBarangList(batas: Long, setelahWaktu: Long?): Result<List<Barang>> =
        Result.success(emptyList())

    override suspend fun getBarangById(id: String): Result<Barang> =
        Result.failure(NoSuchElementException())

    override suspend fun getBarangSaya(penjualId: String): Result<List<Barang>> =
        Result.success(emptyList())

    override suspend fun addBarang(barang: Barang): Result<Unit> {
        if (hasilTambah.isSuccess) tersimpan.add(barang)
        return hasilTambah
    }

    override suspend fun updateBarang(barang: Barang): Result<Unit> = Result.success(Unit)

    override suspend fun deleteBarang(id: String): Result<Unit> = Result.success(Unit)
}

@OptIn(ExperimentalCoroutinesApi::class)
class PostBarangViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun buatViewModel(repo: FakeBarangRepository) =
        PostBarangViewModel(repo, penjualId = "uid-123", namaPenjual = "Rina")

    private fun PostBarangViewModel.kirimValid(judul: String = "Kipas Angin") =
        kirim(judul, "Masih berfungsi baik", "50000", "Elektronik", "Bekas, baik")

    @Test
    fun kirim_dataValid_barangTersimpanDanBerhasil() = runTest(dispatcher) {
        val repo = FakeBarangRepository()
        val vm = buatViewModel(repo)

        vm.kirimValid()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertTrue(state.berhasil)
        assertFalse(state.sedangMengirim)
        assertEquals(1, repo.tersimpan.size)
        val barang = repo.tersimpan.first()
        assertEquals("Kipas Angin", barang.judul)
        assertEquals(50000L, barang.harga)
        assertEquals("uid-123", barang.penjualId)
        assertEquals("Rina", barang.namaPenjual)
        assertEquals(Barang.STATUS_TERSEDIA, barang.status)
    }

    @Test
    fun kirim_saatProses_sedangMengirimTrue() = runTest(dispatcher) {
        val vm = buatViewModel(FakeBarangRepository())

        vm.kirimValid()

        assertTrue(vm.uiState.value.sedangMengirim)
        advanceUntilIdle()
        assertFalse(vm.uiState.value.sedangMengirim)
    }

    @Test
    fun kirim_dataTidakValid_repositoryTidakDipanggil() = runTest(dispatcher) {
        val repo = FakeBarangRepository()
        val vm = buatViewModel(repo)

        vm.kirim("", "Masih berfungsi baik", "50000", "Elektronik", "Bekas, baik")
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals("Judul wajib diisi", state.hasilValidasi.errorJudul)
        assertFalse(state.berhasil)
        assertFalse(state.sedangMengirim)
        assertTrue(repo.tersimpan.isEmpty())
    }

    @Test
    fun kirim_repositoryGagal_pesanErrorTampil() = runTest(dispatcher) {
        val repo = FakeBarangRepository()
        repo.hasilTambah = Result.failure(Exception("jaringan putus"))
        val vm = buatViewModel(repo)

        vm.kirimValid()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertNotNull(state.pesanError)
        assertFalse(state.berhasil)
        assertFalse(state.sedangMengirim)
    }

    @Test
    fun kirim_ditekanDuaKaliSaatProses_hanyaTersimpanSekali() = runTest(dispatcher) {
        val repo = FakeBarangRepository()
        val vm = buatViewModel(repo)

        vm.kirimValid()
        vm.kirimValid()
        advanceUntilIdle()

        assertEquals(1, repo.tersimpan.size)
    }

    @Test
    fun kirim_judulBerspasi_disimpanTanpaSpasiDiUjung() = runTest(dispatcher) {
        val repo = FakeBarangRepository()
        val vm = buatViewModel(repo)

        vm.kirimValid(judul = "  Kipas Angin  ")
        advanceUntilIdle()

        assertEquals("Kipas Angin", repo.tersimpan.first().judul)
    }

    @Test
    fun kirim_setelahGagalValidasi_laluDiperbaiki_errorHilang() = runTest(dispatcher) {
        val repo = FakeBarangRepository()
        val vm = buatViewModel(repo)

        vm.kirim("Kipas Angin", "Masih berfungsi baik", "0", "Elektronik", "Bekas, baik")
        assertEquals("Harga harus lebih dari 0", vm.uiState.value.hasilValidasi.errorHarga)

        vm.kirimValid()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertNull(state.hasilValidasi.errorHarga)
        assertTrue(state.berhasil)
    }
    @Test
    fun statusSudahDitangani_membersihkanPesanDanStatusBerhasil() = runTest(dispatcher) {
        val vm = buatViewModel(FakeBarangRepository())
        vm.kirimValid()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.berhasil)

        vm.statusSudahDitangani()

        assertFalse(vm.uiState.value.berhasil)
        assertNull(vm.uiState.value.pesanError)
    }
}