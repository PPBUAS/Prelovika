package com.ppbuas.prelovika

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.ppbuas.prelovika.data.repository.FirebaseAuthRepository
import com.ppbuas.prelovika.ui.auth.AuthViewModel
import com.ppbuas.prelovika.ui.auth.AuthViewModelFactory

class MainActivity : AppCompatActivity() {

    private val authViewModel: AuthViewModel by viewModels {
        AuthViewModelFactory(FirebaseAuthRepository())
    }

    private lateinit var navController: NavController
    private lateinit var toolbar: MaterialToolbar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            // Sertakan tinggi keyboard (ime) supaya isi layar menyempit saat keyboard muncul
            // dan bisa digeser, bukan tertutup keyboard.
            val ruang = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(ruang.left, ruang.top, ruang.right, ruang.bottom)
            insets
        }

        toolbar = findViewById(R.id.toolbar)
        val navHost = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHost.navController

        // Layar tingkat atas tidak menampilkan panah kembali.
        // TODO: tambahkan Beranda ke daftar ini setelah layar Beranda tersedia.
        val konfigurasi = AppBarConfiguration(
            setOf(R.id.loginFragment, R.id.postBarangFragment)
        )
        toolbar.setupWithNavController(navController, konfigurasi)

        toolbar.inflateMenu(R.menu.menu_utama)
        toolbar.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.action_keluar) {
                tampilkanDialogKeluar()
                true
            } else if (item.itemId == R.id.action_barang_saya) {
                navController.navigate(R.id.action_global_ke_barang_saya)
                true
            } else {
                false
            }
        }

        navController.addOnDestinationChangedListener { _, tujuan, _ ->
            val layarMasuk = tujuan.id == R.id.loginFragment
            val layarAuth = layarMasuk || tujuan.id == R.id.registerFragment
            // Layar Masuk tanpa bilah atas. Menu Keluar hanya untuk pengguna yang sudah masuk.
            toolbar.visibility = if (layarMasuk) View.GONE else View.VISIBLE
            toolbar.menu.findItem(R.id.action_keluar)?.isVisible = !layarAuth
            // Untuk sementara Barang Saya dibuka dari layar Posting (Beranda belum ada).
            toolbar.menu.findItem(R.id.action_barang_saya)?.isVisible =
                !layarAuth && tujuan.id == R.id.postBarangFragment
        }
    }

    private fun tampilkanDialogKeluar() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.keluar_judul)
            .setMessage(R.string.keluar_pesan)
            .setNegativeButton(R.string.keluar_batal, null)
            .setPositiveButton(R.string.keluar_ya) { _, _ ->
                authViewModel.keluar()
                navController.navigate(R.id.action_global_ke_masuk)
            }
            .show()
    }
}
