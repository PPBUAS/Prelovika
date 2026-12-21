package com.ppbuas.prelovika.ui.auth

import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.ppbuas.prelovika.data.model.Pengguna
import com.ppbuas.prelovika.data.repository.AuthRepository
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

// Repository palsu: tidak memakai Firebase, hanya mencatat panggilan yang masuk.
private class FakeAuthRepository : AuthRepository {
    var penggunaLogin: Pengguna? = null
    var hasil: Result<Pengguna> = Result.success(Pengguna("uid-1", "Fadil", "fadil@gmail.com"))
    var jumlahPanggilan = 0
    var namaTerakhir: String? = null
    var emailTerakhir: String? = null

    override fun penggunaSaatIni(): Pengguna? = penggunaLogin

    override suspend fun daftar(nama: String, email: String, password: String): Result<Pengguna> {
        jumlahPanggilan++
        namaTerakhir = nama
        emailTerakhir = email
        return hasil
    }

    override suspend fun masuk(email: String, password: String): Result<Pengguna> {
        jumlahPanggilan++
        emailTerakhir = email
        return hasil
    }

    override fun keluar() {
        penggunaLogin = null
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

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
    fun daftar_dataValid_berhasilDanDataDibersihkan() = runTest(dispatcher) {
        val repo = FakeAuthRepository()
        val vm = AuthViewModel(repo)

        vm.daftar("  Fadil ", " fadil@gmail.com ", "abc123", "abc123")
        advanceUntilIdle()

        val state = vm.uiState.value
        assertTrue(state.berhasil)
        assertFalse(state.sedangMemuat)
        assertEquals(1, repo.jumlahPanggilan)
        assertEquals("Fadil", repo.namaTerakhir)
        assertEquals("fadil@gmail.com", repo.emailTerakhir)
    }

    @Test
    fun daftar_saatProses_sedangMemuatTrue() = runTest(dispatcher) {
        val vm = AuthViewModel(FakeAuthRepository())

        vm.daftar("Fadil", "fadil@gmail.com", "abc123", "abc123")

        assertTrue(vm.uiState.value.sedangMemuat)
        advanceUntilIdle()
        assertFalse(vm.uiState.value.sedangMemuat)
    }

    @Test
    fun daftar_isianKosong_errorMunculDanRepositoryTidakDipanggil() = runTest(dispatcher) {
        val repo = FakeAuthRepository()
        val vm = AuthViewModel(repo)

        vm.daftar("", "", "", "")
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals("Nama wajib diisi", state.errorNama)
        assertEquals("Email wajib diisi", state.errorEmail)
        assertEquals("Password wajib diisi", state.errorPassword)
        assertFalse(state.berhasil)
        assertEquals(0, repo.jumlahPanggilan)
    }

    @Test
    fun daftar_konfirmasiBeda_errorKonfirmasi() = runTest(dispatcher) {
        val repo = FakeAuthRepository()
        val vm = AuthViewModel(repo)

        vm.daftar("Fadil", "fadil@gmail.com", "abc123", "abc124")
        advanceUntilIdle()

        assertEquals("Konfirmasi password tidak sama", vm.uiState.value.errorKonfirmasi)
        assertEquals(0, repo.jumlahPanggilan)
    }

    @Test
    fun daftar_emailSudahTerdaftar_pesanErrorTampil() = runTest(dispatcher) {
        val repo = FakeAuthRepository()
        repo.hasil = Result.failure(
            FirebaseAuthUserCollisionException("ERROR_EMAIL_ALREADY_IN_USE", "x")
        )
        val vm = AuthViewModel(repo)

        vm.daftar("Fadil", "fadil@gmail.com", "abc123", "abc123")
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals("Email sudah terdaftar", state.pesanError)
        assertFalse(state.berhasil)
        assertFalse(state.sedangMemuat)
    }

    @Test
    fun daftar_dipanggilDuaKaliSaatProses_hanyaSekaliKeRepository() = runTest(dispatcher) {
        val repo = FakeAuthRepository()
        val vm = AuthViewModel(repo)

        vm.daftar("Fadil", "fadil@gmail.com", "abc123", "abc123")
        vm.daftar("Fadil", "fadil@gmail.com", "abc123", "abc123")
        advanceUntilIdle()

        assertEquals(1, repo.jumlahPanggilan)
    }

    @Test
    fun masuk_dataValid_berhasil() = runTest(dispatcher) {
        val repo = FakeAuthRepository()
        val vm = AuthViewModel(repo)

        vm.masuk(" fadil@gmail.com ", "abc123")
        advanceUntilIdle()

        assertTrue(vm.uiState.value.berhasil)
        assertEquals("fadil@gmail.com", repo.emailTerakhir)
    }

    @Test
    fun masuk_emailTidakValid_errorEmailDanRepositoryTidakDipanggil() = runTest(dispatcher) {
        val repo = FakeAuthRepository()
        val vm = AuthViewModel(repo)

        vm.masuk("bukan-email", "abc123")
        advanceUntilIdle()

        assertEquals("Format email tidak valid", vm.uiState.value.errorEmail)
        assertEquals(0, repo.jumlahPanggilan)
    }

    @Test
    fun masuk_kredensialSalah_pesanErrorTampil() = runTest(dispatcher) {
        val repo = FakeAuthRepository()
        repo.hasil = Result.failure(
            FirebaseAuthInvalidCredentialsException("ERROR_INVALID_CREDENTIAL", "x")
        )
        val vm = AuthViewModel(repo)

        vm.masuk("fadil@gmail.com", "abc123")
        advanceUntilIdle()

        assertEquals("Email atau password salah", vm.uiState.value.pesanError)
    }

    @Test
    fun statusSudahDitangani_membersihkanPesanErrorDanBerhasil() = runTest(dispatcher) {
        val repo = FakeAuthRepository()
        repo.hasil = Result.failure(IllegalStateException("x"))
        val vm = AuthViewModel(repo)

        vm.masuk("fadil@gmail.com", "abc123")
        advanceUntilIdle()
        assertNotNull(vm.uiState.value.pesanError)

        vm.statusSudahDitangani()

        assertNull(vm.uiState.value.pesanError)
        assertFalse(vm.uiState.value.berhasil)
    }

    @Test
    fun sudahMasuk_mengikutiStatusRepository() {
        val repo = FakeAuthRepository()
        val vm = AuthViewModel(repo)

        assertFalse(vm.sudahMasuk())
        repo.penggunaLogin = Pengguna("uid-1", "Fadil", "fadil@gmail.com")
        assertTrue(vm.sudahMasuk())

        vm.keluar()
        assertFalse(vm.sudahMasuk())
    }

    @Test
    fun masuk_passwordKosong_errorPasswordDanRepositoryTidakDipanggil() = runTest(dispatcher) {
        val repo = FakeAuthRepository()
        val vm = AuthViewModel(repo)

        vm.masuk("fadil@gmail.com", "")
        advanceUntilIdle()

        assertEquals("Password wajib diisi", vm.uiState.value.errorPassword)
        assertEquals(0, repo.jumlahPanggilan)
    }

    @Test
    fun masuk_passwordPendek_tetapDiteruskanKeRepository() = runTest(dispatcher) {
        val repo = FakeAuthRepository()
        val vm = AuthViewModel(repo)

        vm.masuk("fadil@gmail.com", "abc")
        advanceUntilIdle()

        assertNull(vm.uiState.value.errorPassword)
        assertEquals(1, repo.jumlahPanggilan)
    }

    @Test
    fun statusSudahDitangani_membersihkanBerhasilSetelahSukses() = runTest(dispatcher) {
        val vm = AuthViewModel(FakeAuthRepository())

        vm.masuk("fadil@gmail.com", "abc123")
        advanceUntilIdle()
        assertTrue(vm.uiState.value.berhasil)

        vm.statusSudahDitangani()

        assertFalse(vm.uiState.value.berhasil)
    }
}
