package com.ppbuas.prelovika.ui.detail

import com.ppbuas.prelovika.data.model.Barang
import com.ppbuas.prelovika.data.model.Pengguna
import com.ppbuas.prelovika.data.model.Percakapan
import com.ppbuas.prelovika.data.model.Pesan
import com.ppbuas.prelovika.data.repository.AuthRepository
import com.ppbuas.prelovika.data.repository.BarangRepository
import com.ppbuas.prelovika.data.repository.ChatRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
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
    var hasil: Result<Barang> = Result.success(
        Barang(id = "b1", judul = "Kipas Angin", penjualId = "penjual")
    )
    var idTerakhir: String? = null
    var jumlahPanggilan = 0

    override suspend fun getBarangById(id: String): Result<Barang> {
        idTerakhir = id
        jumlahPanggilan++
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

private class FakeChatDetail : ChatRepository {
    var hasil: Result<Percakapan> = Result.success(Percakapan(id = "b1_pembeli"))
    var jumlahPanggilan = 0
    var pembeliIdTerakhir: String? = null
    var namaPembeliTerakhir: String? = null

    override suspend fun bukaAtauBuatPercakapan(
        barang: Barang,
        pembeliId: String,
        namaPembeli: String
    ): Result<Percakapan> {
        jumlahPanggilan++
        pembeliIdTerakhir = pembeliId
        namaPembeliTerakhir = namaPembeli
        return hasil
    }

    override fun amatiPercakapanSaya(penggunaId: String): Flow<List<Percakapan>> = emptyFlow()
    override fun amatiPesan(percakapanId: String): Flow<List<Pesan>> = emptyFlow()
    override suspend fun ambilPercakapan(percakapanId: String): Result<Percakapan> =
        Result.failure(NoSuchElementException())

    override suspend fun kirimPesan(
        percakapanId: String,
        pengirimId: String,
        isi: String
    ): Result<Unit> = Result.success(Unit)
}

private class FakeAuthDetail(var pengguna: Pengguna?) : AuthRepository {
    override fun penggunaSaatIni(): Pengguna? = pengguna
    override suspend fun daftar(nama: String, email: String, password: String): Result<Pengguna> =
        Result.failure(UnsupportedOperationException())

    override suspend fun masuk(email: String, password: String): Result<Pengguna> =
        Result.failure(UnsupportedOperationException())

    override fun keluar() = Unit
}

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val pembeli = Pengguna(uid = "pembeli", nama = "Dimas", email = "d@x.com")

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun buatVm(
        barang: FakeBarangDetail = FakeBarangDetail(),
        chat: FakeChatDetail = FakeChatDetail(),
        pengguna: Pengguna? = pembeli
    ) = DetailViewModel(barang, chat, FakeAuthDetail(pengguna), "b1")

    private fun repoBarang(penjualId: String = "penjual", status: String = Barang.STATUS_TERSEDIA) =
        FakeBarangDetail().apply {
            hasil = Result.success(
                Barang(id = "b1", judul = "Kipas Angin", penjualId = penjualId, status = status)
            )
        }

    // ---- FR-13: memuat detail ----

    @Test
    fun awalnyaLangsungMemuat() = runTest {
        val vm = buatVm()
        assertTrue(vm.uiState.value.sedangMemuat)
        advanceUntilIdle()
        assertFalse(vm.uiState.value.sedangMemuat)
    }

    @Test
    fun muat_berhasil_menampilkanBarang_danMemakaiIdYangBenar() = runTest {
        val repo = FakeBarangDetail()
        val vm = buatVm(barang = repo)
        advanceUntilIdle()

        assertEquals("Kipas Angin", vm.uiState.value.barang?.judul)
        assertEquals("b1", repo.idTerakhir)
        assertNull(vm.uiState.value.pesanError)
    }

    @Test
    fun muat_gagal_menampilkanError() = runTest {
        val repo = FakeBarangDetail().apply { hasil = Result.failure(RuntimeException("x")) }
        val vm = buatVm(barang = repo)
        advanceUntilIdle()

        assertNull(vm.uiState.value.barang)
        assertNotNull(vm.uiState.value.pesanError)
        assertFalse(vm.uiState.value.tombolChatTampil)
    }

    @Test
    fun muat_barangTidakAda_pesanBerbeda() = runTest {
        val repo = FakeBarangDetail().apply {
            hasil = Result.failure(NoSuchElementException("hilang"))
        }
        val vm = buatVm(barang = repo)
        advanceUntilIdle()

        assertTrue(vm.uiState.value.pesanError!!.contains("tidak ditemukan"))
    }

    @Test
    fun cobaLagi_setelahGagal_berhasil() = runTest {
        val repo = FakeBarangDetail().apply { hasil = Result.failure(RuntimeException("x")) }
        val vm = buatVm(barang = repo)
        advanceUntilIdle()

        repo.hasil = Result.success(Barang(id = "b1", judul = "Kipas Angin"))
        vm.muat()
        advanceUntilIdle()

        assertNull(vm.uiState.value.pesanError)
        assertNotNull(vm.uiState.value.barang)
    }

    @Test
    fun muat_saatSedangMemuat_tidakMemanggilRepositoryLagi() = runTest {
        val repo = FakeBarangDetail()
        val vm = buatVm(barang = repo)

        vm.muat() // masih memuat dari init, harus diabaikan
        vm.muat()
        advanceUntilIdle()

        assertEquals(1, repo.jumlahPanggilan)
    }

    @Test
    fun barangTerjual_ditandaiTerjual() = runTest {
        val vm = buatVm(barang = repoBarang(status = Barang.STATUS_TERJUAL))
        advanceUntilIdle()

        assertTrue(vm.uiState.value.terjual)
    }

    // ---- FR-18: tombol Chat Penjual ----

    @Test
    fun barangOrangLain_tombolChatTampil() = runTest {
        val vm = buatVm(barang = repoBarang(penjualId = "penjual"))
        advanceUntilIdle()

        assertTrue(vm.uiState.value.tombolChatTampil)
        assertFalse(vm.uiState.value.milikSendiri)
    }

    @Test
    fun barangSendiri_tombolChatTidakTampil() = runTest {
        val vm = buatVm(barang = repoBarang(penjualId = "pembeli"))
        advanceUntilIdle()

        assertFalse(vm.uiState.value.tombolChatTampil)
        assertTrue(vm.uiState.value.milikSendiri)
    }

    @Test
    fun barangTerjualMilikOrangLain_tombolTetapTampil() = runTest {
        // Percakapan yang sudah ada tetap boleh dibuka; percakapan baru ditolak repository.
        val vm = buatVm(barang = repoBarang(status = Barang.STATUS_TERJUAL))
        advanceUntilIdle()

        assertTrue(vm.uiState.value.tombolChatTampil)
    }

    @Test
    fun chatPenjual_berhasil_mengisiPercakapanId_denganDataPengguna() = runTest {
        val chat = FakeChatDetail()
        val vm = buatVm(chat = chat)
        advanceUntilIdle()

        vm.chatPenjual()
        advanceUntilIdle()

        assertEquals("b1_pembeli", vm.uiState.value.percakapanId)
        assertEquals("pembeli", chat.pembeliIdTerakhir)
        assertEquals("Dimas", chat.namaPembeliTerakhir)
        assertFalse(vm.uiState.value.sedangMembukaChat)

        vm.chatSudahDibuka()
        assertNull(vm.uiState.value.percakapanId)
    }

    @Test
    fun chatPenjual_ditekanDuaKali_hanyaMemanggilRepositorySekali() = runTest {
        val chat = FakeChatDetail()
        val vm = buatVm(chat = chat)
        advanceUntilIdle()

        vm.chatPenjual()
        vm.chatPenjual()
        advanceUntilIdle()

        assertEquals(1, chat.jumlahPanggilan)
    }

    @Test
    fun chatPenjual_gagalAturan_menampilkanPesanAturan() = runTest {
        val chat = FakeChatDetail().apply {
            hasil = Result.failure(IllegalStateException("Barang ini sudah terjual"))
        }
        val vm = buatVm(chat = chat)
        advanceUntilIdle()

        vm.chatPenjual()
        advanceUntilIdle()

        assertEquals("Barang ini sudah terjual", vm.uiState.value.pesanChat)
        assertNull(vm.uiState.value.percakapanId)
        assertFalse(vm.uiState.value.sedangMembukaChat)
    }

    @Test
    fun chatPenjual_gagalJaringan_menampilkanPesanUmum() = runTest {
        val chat = FakeChatDetail().apply { hasil = Result.failure(RuntimeException("timeout")) }
        val vm = buatVm(chat = chat)
        advanceUntilIdle()

        vm.chatPenjual()
        advanceUntilIdle()

        assertTrue(vm.uiState.value.pesanChat!!.startsWith("Gagal membuka chat"))

        vm.pesanChatSudahDitampilkan()
        assertNull(vm.uiState.value.pesanChat)
    }

    @Test
    fun chatPenjual_belumLogin_tidakMemanggilRepository() = runTest {
        val chat = FakeChatDetail()
        val vm = buatVm(chat = chat, pengguna = null)
        advanceUntilIdle()

        vm.chatPenjual()
        advanceUntilIdle()

        assertEquals(0, chat.jumlahPanggilan)
        assertEquals("Silakan masuk terlebih dahulu", vm.uiState.value.pesanChat)
    }

    @Test
    fun chatPenjual_sebelumBarangTermuat_tidakMelakukanApaApa() = runTest {
        val chat = FakeChatDetail()
        val vm = buatVm(chat = chat)

        vm.chatPenjual() // barang belum termuat
        advanceUntilIdle()

        assertEquals(0, chat.jumlahPanggilan)
    }
}