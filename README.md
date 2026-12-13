# Prelovika

Aplikasi Android marketplace barang preloved untuk mahasiswa UIKA. Penjual memposting barang, pembeli yang tertarik menghubungi penjual langsung lewat WhatsApp.

Proyek tugas akhir mata kuliah Pemrograman Perangkat Bergerak (lab Software Engineering).

## Status

Tahap perencanaan. PRD versi 0.1 ada di [docs/PRD.md](docs/PRD.md).

## Fitur Utama (MVP)

- Daftar dan masuk dengan email
- Posting barang (judul, deskripsi, harga, kategori, kondisi, nomor WhatsApp)
- Daftar barang terbaru, pencarian, dan filter
- Detail barang dengan tombol Hubungi via WhatsApp
- Barang Saya: edit, hapus, tandai terjual

Daftar lengkap kebutuhan dan prioritasnya ada di PRD.

## Teknologi

- Kotlin, XML dengan ViewBinding
- Arsitektur MVVM dengan Repository
- Firebase Authentication dan Cloud Firestore
- Navigation Component, Coroutines, StateFlow

## Struktur Repository

```
prelovika/
├─ README.md
├─ .gitignore
├─ docs/            dokumentasi (PRD, use case, class diagram, test plan)
├─ app/             kode aplikasi Android
└─ (file Gradle lainnya)
```

## Cara Menjalankan

1. Clone repository ini.
2. Buka folder hasil clone di Android Studio, lalu tunggu Gradle sync selesai.
3. Tambahkan file `google-services.json` (dari Firebase Console proyek Prelovika) ke folder `app/`. Minta file ini ke ketua tim.
4. Jalankan di emulator atau perangkat Android.

## Alur Kerja Git

- Jangan push langsung ke `main`.
- Buat branch dari `main` untuk setiap pekerjaan, dengan nama seperti `feature/login`, `feature/posting-barang`, atau `fix/validasi-harga`.
- Buka Pull Request ke `main`. Minimal satu anggota lain me-review sebelum digabung.
- Tulis pesan commit dengan format `jenis(FR-xx): deskripsi singkat`, misalnya:
  - `feat(FR-14): tambah tombol Hubungi via WhatsApp`
  - `fix(FR-05): perbaiki validasi harga kosong`
  - `docs: perbarui PRD`

## Tim

| Nama | NIM | Peran |
|---|---|---|
| [Muhammad Fadil Al Zabar] | [241106041296] | Autentikasi |
| [Arya Dwi Andika] | [241106041329] | Posting barang dan repository |
| [Rijal Faqih] | [241106041289] | Beranda, pencarian, detail, WhatsApp |
| [Muhammad Fauzan Al Hafidz] | [241106041294] | Barang Saya, dokumentasi, QA |

## Dokumentasi

- [PRD](docs/PRD.md)
