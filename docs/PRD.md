# PRD: Prelovika

Aplikasi marketplace barang preloved untuk mahasiswa UIKA. Versi 0.1, Desember 2026. Tim: [Muhammad Fadil Al Zabar,Arya Dwi Andika, Rijal Faqih, Muhammad Fauzan Al Hafidz].

## 1. Ringkasan

Prelovika adalah aplikasi Android tempat mahasiswa UIKA memposting barang preloved (bekas layak pakai) untuk dijual. Aplikasi ini hanya berfungsi sebagai papan postingan: tidak ada pembayaran atau chat di dalam aplikasi. Pembeli yang tertarik menghubungi penjual langsung lewat WhatsApp.

Proyek ini dibuat sebagai tugas akhir mata kuliah Pemrograman Perangkat Bergerak (lab Software Engineering).

## 2. Latar Belakang dan Masalah

- Mahasiswa sering punya barang yang tidak terpakai lagi (buku, perabot kos, elektronik, pakaian), sementara mahasiswa lain membutuhkannya.
- Penawaran seperti ini biasanya tersebar di grup chat dan status media sosial, sehingga cepat tenggelam, sulit dicari, dan tidak punya format yang seragam (kategori, harga, kondisi).
- Pembeli sulit membandingkan barang, dan penjual harus mengulang posting yang sama.

Catatan: poin di atas masih asumsi. Validasi dengan survei singkat ke minimal 10 mahasiswa sebelum fitur dikunci.

## 3. Tujuan

Tujuan produk:

- Menyediakan satu tempat terstruktur untuk memposting dan mencari barang preloved sesama mahasiswa UIKA.
- Membuat pembeli bisa menghubungi penjual dalam maksimal dua ketukan dari halaman detail barang.

Tujuan tugas akhir:

- Menerapkan arsitektur MVVM dengan Repository dan Firebase.
- Menghasilkan dokumentasi Software Engineering yang lengkap (PRD, use case, class diagram, rencana dan hasil pengujian).

## 4. Metrik Keberhasilan

Target untuk konteks tugas akhir:

- Alur utama (daftar, posting, cari, hubungi penjual) berjalan tanpa crash di minimal 2 perangkat atau emulator berbeda.
- Pengguna uji dapat menyelesaikan satu posting barang dalam kurang dari 2 menit.
- Daftar barang tampil dalam kurang dari 3 detik pada koneksi normal.
- Uji penerimaan pengguna (UAT) dengan minimal 5 mahasiswa menghasilkan skor kepuasan rata-rata 4 dari 5 atau lebih.
- Unit test lolos untuk validasi form dan logika ViewModel utama.

## 5. Non-Tujuan (di Luar Cakupan)

- Pembayaran, keranjang, dan checkout.
- Chat di dalam aplikasi.
- Rating dan ulasan, notifikasi push, pengiriman atau ongkir.
- Moderasi otomatis.
- Versi iOS atau web.

Menulis apa yang tidak dikerjakan sama pentingnya dengan menulis yang dikerjakan: daftar ini melindungi tim dari penambahan fitur di tengah jalan.

## 6. Pengguna

Persona (fiktif, untuk pegangan tim):

- **Penjual:** Rina, mahasiswi semester 7 yang ingin menjual buku dan perabot kos sebelum lulus. Butuh posting yang cepat dan tidak ribet.
- **Pembeli:** Dimas, mahasiswa baru anak kos dengan budget terbatas. Butuh pencarian cepat, filter harga dan kategori, serta cara menghubungi penjual yang mudah.

## 7. User Story

- Sebagai pengguna baru, saya ingin mendaftar dan masuk, agar bisa memposting barang.
- Sebagai penjual, saya ingin memposting barang dengan judul, harga, deskripsi, dan foto, agar pembeli paham kondisi barang.
- Sebagai pembeli, saya ingin melihat daftar barang terbaru dan mencarinya, agar cepat menemukan yang saya butuhkan.
- Sebagai pembeli, saya ingin menghubungi penjual lewat WhatsApp dengan pesan yang sudah terisi, agar tidak perlu mengetik ulang.
- Sebagai penjual, saya ingin mengedit, menghapus, atau menandai barang terjual, agar daftar tetap akurat.
- Sebagai pembeli, saya ingin menyimpan barang favorit, agar bisa dilihat lagi nanti (opsional).

## 8. Kebutuhan Fungsional

Prioritas memakai MoSCoW: Must (wajib), Should (sebaiknya ada), Could (kalau waktu cukup).

**Autentikasi**

- FR-01 (Must): Daftar dengan email dan password.
- FR-02 (Must): Masuk dan keluar; sesi login tetap tersimpan saat aplikasi ditutup.
- FR-03 (Could): Pembatasan pendaftaran ke email kampus, jika tersedia.

**Posting barang**

- FR-04 (Must): Form posting berisi judul, deskripsi, harga, kategori, kondisi, dan nomor WhatsApp.
- FR-05 (Must): Validasi form: kolom wajib terisi, harga berupa angka lebih dari 0, nomor WhatsApp valid dan dinormalisasi ke format 62xxx.
- FR-06 (Should): Satu foto per barang. Mekanismenya bergantung pada keputusan di bagian Pertanyaan Terbuka.
- FR-07 (Must): Penjual dapat mengedit dan menghapus barang miliknya sendiri.
- FR-08 (Must): Penjual dapat menandai barang terjual; barang terjual tidak tampil di beranda.
- FR-09 (Must): Halaman Barang Saya menampilkan semua postingan milik pengguna.

**Pencarian dan daftar**

- FR-10 (Must): Beranda menampilkan daftar barang terbaru, 20 item per muatan.
- FR-11 (Must): Pencarian berdasarkan kata kunci judul.
- FR-12 (Should): Filter berdasarkan kategori dan rentang harga.

**Detail dan kontak**

- FR-13 (Must): Halaman detail menampilkan semua informasi barang dan nama penjual.
- FR-14 (Must): Tombol Hubungi via WhatsApp membuka tautan wa.me ke nomor penjual dengan pesan otomatis berisi judul barang.
- FR-15 (Must): Jika WhatsApp tidak terpasang, tampilkan pesan yang jelas atau buka lewat browser.

**Tambahan**

- FR-16 (Could): Favorit, disimpan lokal di Room.
- FR-17 (Could): Laporkan postingan yang tidak pantas.

## 9. Kebutuhan Non-Fungsional

- **Kinerja:** daftar barang tampil kurang dari 3 detik; muat bertahap agar hemat data.
- **Keamanan:** aturan Firestore hanya mengizinkan pemilik mengedit atau menghapus barangnya; membaca data butuh login. Password dikelola Firebase Auth, tidak disimpan sendiri.
- **Privasi:** nomor WhatsApp hanya terlihat oleh pengguna yang sudah login, dan penjual diberi tahu hal itu saat mengisinya.
- **Kegunaan:** antarmuka berbahasa Indonesia; input form tidak hilang saat layar diputar; setiap daftar punya tampilan loading, kosong, dan error.
- **Ketahanan:** kegagalan jaringan ditangani dengan pesan jelas dan tombol coba lagi.
- **Kompatibilitas:** Android, minSdk diusulkan 24 (dikonfirmasi tim).
- **Kualitas kode:** logika berada di ViewModel dan Repository, bukan di Activity; ada unit test.

## 10. Alur Pengguna Utama

1. Buka aplikasi, jika belum login masuk atau daftar, lalu tiba di Beranda.
2. Penjual: Beranda, tombol Posting, isi form, simpan, barang muncul di Beranda dan Barang Saya.
3. Pembeli: Beranda, cari atau filter, buka detail, Hubungi via WhatsApp, WhatsApp terbuka dengan pesan terisi.
4. Penjual: Barang Saya, pilih barang, edit, hapus, atau tandai terjual.

## 11. Model Data (Ringkas)

- **Pengguna:** uid, nama, email.
- **Barang:** id, judul, deskripsi, harga, kategori, kondisi, fotoUrl (opsional), noWa, penjualId, namaPenjual, status (tersedia atau terjual), dibuatPada.
- **Kategori (usulan):** Buku dan Alat Kuliah, Elektronik, Perabot Kos, Pakaian, Lainnya.

## 12. Keputusan Teknologi Awal

- Bahasa dan UI: Kotlin, XML dengan ViewBinding.
- Arsitektur: MVVM dengan Repository; state diekspos lewat StateFlow.
- Backend: Firebase Authentication dan Cloud Firestore.
- Lainnya: Navigation Component, Coroutines, Git dengan alur branch dan pull request.

Bagian ini sengaja singkat. Detail teknis lanjutan sebaiknya ada di dokumen desain terpisah, karena PRD menjawab apa dan mengapa, sedangkan dokumen desain menjawab bagaimana.

## 13. Kriteria Penerimaan (Contoh Fitur Kunci)

- **FR-14:** Diberikan pengguna di halaman detail barang dengan nomor 6281234567890. Ketika menekan Hubungi via WhatsApp. Maka WhatsApp terbuka ke percakapan dengan nomor tersebut dan kolom pesan berisi sapaan dengan judul barang.
- **FR-05:** Diberikan form posting dengan harga kosong atau 0. Ketika menekan Simpan. Maka muncul pesan kesalahan pada kolom harga dan data tidak terkirim.
- **FR-07:** Diberikan pengguna B membuka barang milik pengguna A. Maka tombol edit dan hapus tidak tampil, dan percobaan menghapus lewat Firestore ditolak oleh aturan keamanan.
- **FR-11:** Diberikan daftar berisi barang bertajuk Kipas Angin dan Buku Kalkulus. Ketika mencari kipas. Maka hanya Kipas Angin yang tampil, tanpa memperhatikan huruf besar atau kecil.

## 14. Risiko dan Asumsi

Risiko:

- Belajar Firebase memakan waktu. Mitigasi: minggu 1 dipakai khusus untuk setup dan autentikasi; fitur Should dan Could dipotong lebih dulu jika jadwal mundur.
- Unggah foto di Firebase memerlukan paket berbayar (Blaze). Mitigasi: putuskan di akhir minggu 1; siapkan cadangan berupa MVP tanpa foto.
- Konten tidak pantas atau barang terlarang. Mitigasi: aturan penggunaan singkat dan tombol lapor (FR-17).
- Penyalahgunaan nomor WhatsApp. Mitigasi: nomor hanya terlihat setelah login.

Asumsi:

- Mahasiswa UIKA umumnya memakai Android dan WhatsApp.
- Ada kebutuhan nyata jual beli barang bekas antar mahasiswa (divalidasi lewat survei).

## 15. Linimasa dan Pembagian Tugas

- **Minggu 1:** PRD final, wireframe, setup repo dan Firebase, autentikasi.
- **Minggu 2:** posting barang dan daftar barang; alur utama berjalan ujung ke ujung.
- **Minggu 3:** detail dan WhatsApp, pencarian dan filter, edit, hapus, tandai terjual, Barang Saya, unit test.
- **Minggu 4:** polish, UAT, perbaikan bug, laporan dan presentasi. Fitur dibekukan di awal minggu ini.

Pembagian: Anggota A autentikasi; B posting dan repository; C beranda, pencarian, detail, dan WhatsApp; D Barang Saya, dokumentasi SE, dan QA.

## 16. Pertanyaan Terbuka

- Foto barang: memakai paket Blaze, menyimpan foto kecil sebagai teks di Firestore, memakai layanan hosting gambar lain, atau menunda foto?
- Apakah dosen atau lab mewajibkan fitur tertentu (misalnya data online, sensor, atau notifikasi)?
- Apakah pendaftaran dibatasi untuk email kampus?
- Daftar kategori final yang disepakati tim.
