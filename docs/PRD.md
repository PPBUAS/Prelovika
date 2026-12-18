# PRD: Prelovika

Aplikasi marketplace barang preloved untuk mahasiswa UIKA. Versi 0.2, Desember 2026. Tim: [Muhammad Fadil Al Zabar,Arya Dwi Andika, Rijal Faqih, Muhammad Fauzan Al Hafidz].

## Riwayat Revisi

- **v0.1**: draf awal. Pembeli menghubungi penjual lewat WhatsApp.
- **v0.2**: atas masukan dosen, kontak lewat WhatsApp diganti **chat di dalam aplikasi** dengan alasan keamanan dan privasi (nomor pribadi tidak lagi ditampilkan ke pengguna lain). Perubahan utama: FR-14 dan FR-15 dihapus dan digantikan FR-18 sampai FR-22; kolom nomor WhatsApp dihapus dari FR-04 dan FR-05; FR-01 menambah nama tampilan; model data, aturan keamanan, risiko, dan jadwal disesuaikan.

Nomor FR tidak digeser agar tetap cocok dengan Issue yang sudah dibuat. FR yang dihapus tetap ditulis dengan keterangan.

## 1. Ringkasan

Prelovika adalah aplikasi Android tempat mahasiswa UIKA memposting barang preloved (bekas layak pakai) untuk dijual. Pembeli yang tertarik mengirim pesan ke penjual lewat **chat di dalam aplikasi**, jadi tidak ada nomor telepon atau kontak pribadi yang dibagikan. Tidak ada pembayaran di dalam aplikasi; kesepakatan harga dan pertemuan diatur pembeli dan penjual lewat chat.

Proyek ini dibuat sebagai tugas akhir mata kuliah Pemrograman Perangkat Bergerak (lab Software Engineering).

## 2. Latar Belakang dan Masalah

- Mahasiswa sering punya barang yang tidak terpakai lagi (buku, perabot kos, elektronik, pakaian), sementara mahasiswa lain membutuhkannya.
- Penawaran seperti ini biasanya tersebar di grup chat dan status media sosial, sehingga cepat tenggelam, sulit dicari, dan tidak punya format yang seragam (kategori, harga, kondisi).
- Menampilkan nomor WhatsApp di setiap postingan membuat data pribadi penjual terbuka bagi semua orang yang bisa mengakses aplikasi, sehingga rawan disalahgunakan.

Catatan: poin di atas masih asumsi. Validasi dengan survei singkat ke minimal 10 mahasiswa sebelum fitur dikunci.

## 3. Tujuan

Tujuan produk:

- Menyediakan satu tempat terstruktur untuk memposting dan mencari barang preloved sesama mahasiswa UIKA.
- Memungkinkan pembeli dan penjual berkomunikasi langsung di dalam aplikasi tanpa membagikan kontak pribadi.
- Membuat pembeli dapat memulai chat dalam maksimal dua ketukan dari halaman detail barang.

Tujuan tugas akhir:

- Menerapkan arsitektur MVVM dengan Repository dan Firebase, termasuk data real-time.
- Menghasilkan dokumentasi Software Engineering yang lengkap (PRD, use case, class diagram, rencana dan hasil pengujian).

## 4. Metrik Keberhasilan

Target untuk konteks tugas akhir:

- Alur utama (daftar, posting, cari, chat dengan penjual) berjalan tanpa crash di minimal 2 perangkat atau emulator berbeda.
- Pengguna uji dapat menyelesaikan satu posting barang dalam kurang dari 2 menit.
- Daftar barang tampil dalam kurang dari 3 detik pada koneksi normal.
- Pesan yang dikirim satu pengguna muncul di perangkat lawan bicara dalam kurang dari 3 detik pada koneksi normal, tanpa memuat ulang layar.
- Uji penerimaan pengguna (UAT) dengan minimal 5 mahasiswa menghasilkan skor kepuasan rata-rata 4 dari 5 atau lebih.
- Unit test lolos untuk validasi form dan logika ViewModel utama (termasuk chat).

## 5. Non-Tujuan (di Luar Cakupan)

- Pembayaran, keranjang, dan checkout.
- Fitur chat lanjutan: kirim foto atau berkas, notifikasi push, tanda sudah dibaca, status sedang mengetik, chat grup.
- Enkripsi ujung ke ujung. Isi chat tersimpan di Firestore dan dapat dibaca oleh administrator proyek Firebase; hal ini dicatat sebagai batasan yang diketahui.
- Rating dan ulasan, pengiriman atau ongkir.
- Moderasi otomatis.
- Versi iOS atau web.

Menulis apa yang tidak dikerjakan sama pentingnya dengan menulis yang dikerjakan: daftar ini melindungi tim dari penambahan fitur di tengah jalan.

## 6. Pengguna

Persona (fiktif, untuk pegangan tim):

- **Penjual:** Rina, mahasiswi semester 7 yang ingin menjual buku dan perabot kos sebelum lulus. Butuh posting yang cepat dan tidak ingin nomornya tersebar.
- **Pembeli:** Dimas, mahasiswa baru anak kos dengan budget terbatas. Butuh pencarian cepat, filter harga dan kategori, serta bisa bertanya ke penjual tanpa harus meminta nomor pribadinya.

## 7. User Story

- Sebagai pengguna baru, saya ingin mendaftar dengan nama tampilan dan masuk, agar bisa memposting barang dan chat.
- Sebagai penjual, saya ingin memposting barang dengan judul, harga, deskripsi, dan foto, agar pembeli paham kondisi barang.
- Sebagai pembeli, saya ingin melihat daftar barang terbaru dan mencarinya, agar cepat menemukan yang saya butuhkan.
- Sebagai pembeli, saya ingin mengirim pesan ke penjual dari halaman barang, agar bisa bertanya tanpa membagikan nomor pribadi.
- Sebagai penjual, saya ingin melihat daftar percakapan dan membalas pesan dari calon pembeli, agar tidak ada pertanyaan yang terlewat.
- Sebagai penjual, saya ingin mengedit, menghapus, atau menandai barang terjual, agar daftar tetap akurat.
- Sebagai pembeli, saya ingin menyimpan barang favorit, agar bisa dilihat lagi nanti (opsional).

## 8. Kebutuhan Fungsional

Prioritas memakai MoSCoW: Must (wajib), Should (sebaiknya ada), Could (kalau waktu cukup).

**Autentikasi**

- FR-01 (Must): Daftar dengan nama tampilan, email, dan password. *(diubah di v0.2: menambah nama tampilan, dipakai di detail barang dan chat)*
- FR-02 (Must): Masuk dan keluar; sesi login tetap tersimpan saat aplikasi ditutup.
- FR-03 (Could): Pembatasan pendaftaran ke email kampus, jika tersedia.

**Posting barang**

- FR-04 (Must): Form posting berisi judul, deskripsi, harga, kategori, dan kondisi. *(diubah di v0.2: kolom nomor WhatsApp dihapus)*
- FR-05 (Must): Validasi form: kolom wajib terisi dan harga berupa angka lebih dari 0. *(diubah di v0.2: validasi nomor WhatsApp dihapus)*
- FR-06 (Should): Satu foto per barang. Mekanismenya bergantung pada keputusan di bagian Pertanyaan Terbuka.
- FR-07 (Must): Penjual dapat mengedit dan menghapus barang miliknya sendiri.
- FR-08 (Must): Penjual dapat menandai barang terjual; barang terjual tidak tampil di beranda.
- FR-09 (Must): Halaman Barang Saya menampilkan semua postingan milik pengguna.

**Pencarian dan daftar**

- FR-10 (Must): Beranda menampilkan daftar barang terbaru, 20 item per muatan.
- FR-11 (Must): Pencarian berdasarkan kata kunci judul.
- FR-12 (Should): Filter berdasarkan kategori dan rentang harga.

**Detail**

- FR-13 (Must): Halaman detail menampilkan semua informasi barang dan nama penjual.
- FR-14: *Dihapus di v0.2 (tombol Hubungi via WhatsApp). Digantikan FR-18.*
- FR-15: *Dihapus di v0.2 (penanganan WhatsApp tidak terpasang). Tidak diperlukan lagi.*

**Tambahan**

- FR-16 (Could): Favorit, disimpan lokal di Room.
- FR-17 (Could): Laporkan postingan atau percakapan yang tidak pantas.

**Chat (baru di v0.2)**

- FR-18 (Must): Tombol Chat Penjual di halaman detail membuka percakapan antara pembeli dan penjual untuk barang tersebut. Satu pasangan pembeli dan barang hanya punya satu percakapan (menekan tombol berulang membuka percakapan yang sama). Tombol tidak tampil pada barang milik sendiri, dan percakapan baru tidak bisa dimulai untuk barang yang sudah terjual.
- FR-19 (Must): Layar chat menampilkan pesan berurutan waktu, dengan kolom input teks dan tombol kirim. Pesan baru muncul secara real-time tanpa memuat ulang.
- FR-20 (Must): Daftar Percakapan menampilkan lawan bicara, judul barang, pesan terakhir, dan waktunya, diurutkan dari yang terbaru.
- FR-21 (Must): Hanya dua peserta percakapan yang dapat membaca dan menulis pesannya, ditegakkan oleh aturan keamanan Firestore.
- FR-22 (Should): Pesan yang gagal terkirim menampilkan status gagal dan tombol coba lagi.

## 9. Kebutuhan Non-Fungsional

- **Kinerja:** daftar barang tampil kurang dari 3 detik; pesan chat tampil di perangkat lawan bicara kurang dari 3 detik; muat bertahap agar hemat data.
- **Keamanan:** aturan Firestore hanya mengizinkan pemilik mengedit atau menghapus barangnya, dan hanya peserta yang boleh mengakses sebuah percakapan; membaca data butuh login. Password dikelola Firebase Auth, tidak disimpan sendiri.
- **Privasi:** tidak ada nomor telepon atau email pengguna yang ditampilkan ke pengguna lain; hanya nama tampilan.
- **Kegunaan:** antarmuka berbahasa Indonesia; input form dan pesan yang sedang diketik tidak hilang saat layar diputar; setiap daftar punya tampilan loading, kosong, dan error.
- **Ketahanan:** kegagalan jaringan ditangani dengan pesan jelas dan tombol coba lagi. Listener real-time dihentikan saat layar tidak aktif agar hemat baterai dan kuota Firestore.
- **Kompatibilitas:** Android, minSdk diusulkan 24 (dikonfirmasi tim).
- **Kualitas kode:** logika berada di ViewModel dan Repository, bukan di Activity; ada unit test.

## 10. Alur Pengguna Utama

1. Buka aplikasi, jika belum login masuk atau daftar, lalu tiba di Beranda.
2. Penjual: Beranda, tombol Posting, isi form, simpan, barang muncul di Beranda dan Barang Saya.
3. Pembeli: Beranda, cari atau filter, buka detail, Chat Penjual, kirim pesan.
4. Penjual: Percakapan, buka percakapan, balas pesan.
5. Penjual: Barang Saya, pilih barang, edit, hapus, atau tandai terjual.

## 11. Model Data (Ringkas)

- **Pengguna:** uid, nama, email.
- **Barang:** id, judul, deskripsi, harga, kategori, kondisi, fotoUrl (opsional), penjualId, namaPenjual, status (tersedia atau terjual), dibuatPada. *(kolom noWa dihapus di v0.2)*
- **Percakapan (baru):** id (dibentuk dari id barang dan id pembeli, sehingga tidak ada percakapan ganda), barangId, judulBarang, penjualId, pembeliId, namaPenjual, namaPembeli, pesertaIds (berisi penjualId dan pembeliId), pesanTerakhir, waktuPesanTerakhir.
- **Pesan (baru, subkoleksi dari Percakapan):** id, pengirimId, isi, dibuatPada.
- **Kategori (usulan):** Buku dan Alat Kuliah, Elektronik, Perabot Kos, Pakaian, Lainnya.

## 12. Keputusan Teknologi Awal

- Bahasa dan UI: Kotlin, XML dengan ViewBinding.
- Arsitektur: MVVM dengan Repository; state diekspos lewat StateFlow.
- Backend: Firebase Authentication dan Cloud Firestore.
- Chat: listener real-time Firestore yang dibungkus menjadi Flow di Repository dan dikumpulkan di ViewModel mengikuti lifecycle layar. Notifikasi push tidak dipakai.
- Lainnya: Navigation Component, Coroutines, Git dengan alur branch dan pull request.

Bagian ini sengaja singkat. Detail teknis lanjutan sebaiknya ada di dokumen desain terpisah, karena PRD menjawab apa dan mengapa, sedangkan dokumen desain menjawab bagaimana.

## 13. Kriteria Penerimaan (Contoh Fitur Kunci)

- **FR-18:** Diberikan pembeli di halaman detail barang milik pengguna lain. Ketika menekan Chat Penjual dua kali pada barang yang sama. Maka yang terbuka adalah percakapan yang sama, tidak terbentuk percakapan ganda.
- **FR-19:** Diberikan pembeli dan penjual yang sama-sama membuka satu percakapan di dua perangkat. Ketika pembeli mengirim pesan. Maka pesan muncul di perangkat penjual dalam kurang dari 3 detik tanpa memuat ulang layar.
- **FR-21:** Diberikan pengguna yang bukan peserta suatu percakapan. Ketika mencoba membaca atau menulis pesannya lewat Firestore. Maka permintaan ditolak oleh aturan keamanan.
- **FR-05:** Diberikan form posting dengan harga kosong atau 0. Ketika menekan Simpan. Maka muncul pesan kesalahan pada kolom harga dan data tidak terkirim.
- **FR-07:** Diberikan pengguna B membuka barang milik pengguna A. Maka tombol edit dan hapus tidak tampil, dan percobaan menghapus lewat Firestore ditolak oleh aturan keamanan.
- **FR-11:** Diberikan daftar berisi barang bertajuk Kipas Angin dan Buku Kalkulus. Ketika mencari kipas. Maka hanya Kipas Angin yang tampil, tanpa memperhatikan huruf besar atau kecil.

## 14. Risiko dan Asumsi

Risiko:

- Belajar Firebase memakan waktu. Mitigasi: setup dan autentikasi diselesaikan lebih dulu; fitur Should dan Could dikorbankan lebih dulu jika jadwal mundur.
- Chat menambah beban jadwal. Mitigasi: cakupan dipotong (satu lawan satu, hanya teks) dan chat dikerjakan setelah alur posting dan daftar barang berjalan.
- Unggah foto di Firebase memerlukan paket berbayar (Blaze). Mitigasi: putuskan secepatnya; siapkan cadangan berupa MVP tanpa foto.
- Aturan keamanan Firestore untuk chat salah atau terlalu longgar. Mitigasi: diuji dengan Rules Playground dan dengan tiga akun berbeda (dua peserta dan satu orang luar).
- Pesan spam atau tidak pantas. Mitigasi: aturan penggunaan singkat dan fitur lapor (FR-17).
- Biaya baca Firestore membengkak karena listener berlebihan. Mitigasi: listener hanya aktif saat layar chat atau daftar percakapan terlihat; kuota gratis cukup untuk skala tugas ini.

Asumsi:

- Mahasiswa UIKA umumnya memakai Android.
- Ada kebutuhan nyata jual beli barang bekas antar mahasiswa (divalidasi lewat survei).
- Chat di dalam aplikasi diterima sebagai pengganti WhatsApp oleh pengguna.

## 15. Linimasa dan Pembagian Tugas

Jadwal disesuaikan setelah penambahan chat. Sisa waktu diperkirakan sekitar tiga minggu dari pertengahan Desember (sesuaikan dengan tenggat sebenarnya).

- **Minggu 2 (berjalan):** gabungkan setup Firebase, autentikasi (dengan nama tampilan), model dan repository barang, form posting, dan beranda; aturan Firestore dasar.
- **Minggu 3:** detail barang, edit, hapus, tandai terjual, Barang Saya, pencarian; seluruh fitur chat (model, repository, aturan keamanan, layar chat, daftar percakapan); unit test. Targetkan alur lengkap (daftar, posting, lihat, chat) selesai di akhir minggu ini.
- **Minggu 4:** fitur dibekukan di awal minggu; filter dan foto hanya jika sempat; polish, UAT, perbaikan bug, laporan dan presentasi.

Pembagian (usulan, dikonfirmasi tim):

- **A:** autentikasi, aturan Firestore, model dan ChatRepository.
- **B:** model dan repository barang, form posting dan validasi, layar chat.
- **C:** beranda, pencarian, detail barang, tombol Chat Penjual.
- **D:** Barang Saya, daftar percakapan, dokumentasi SE, dan QA.

## 16. Pertanyaan Terbuka

- Foto barang: memakai paket Blaze, menyimpan foto kecil sebagai teks di Firestore, memakai layanan hosting gambar lain, atau menunda foto?
- Apakah chat di dalam aplikasi wajib atau hanya rekomendasi dosen? Apakah dosen atau lab mewajibkan fitur lain (misalnya sensor atau notifikasi)?
- Apakah pendaftaran dibatasi untuk email kampus?
- Daftar kategori final yang disepakati tim.
- Apakah perlu aturan penggunaan yang ditampilkan saat pertama kali memakai aplikasi (perilaku di chat, barang terlarang)?
