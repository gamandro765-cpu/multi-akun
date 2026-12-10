# Multi Akun Simpel

APK Android multi-akun SIMPEL, dibuat baru dari nol (bukan RF7 Multi Account).

- Package: `com.rf7.simplemulti`
- Label: Multi Akun Simpel
- Version: 1.0.3 (versionCode 4)
- minSdk 28 (Android 9+), targetSdk 34
- Tema navy (`#0A1F44`) di semua layar, tanpa iklan, ringan (~110 KB)

## Perubahan 1.0.3

- Layar utama sekarang menu dua pilihan: "Multi Akun" (membuka layar daftar
  akun seperti biasa) dan "Chat Muse" (placeholder bertanda "Coming Soon",
  mengetuknya hanya menampilkan pesan "Coming Soon", belum ada fungsinya).

## Perubahan 1.0.2

- Setelah tambah akun baru lalu Simpan, aplikasi langsung membuka sesi login
  situsnya di WebView (tidak perlu mengetuk akunnya lagi di daftar).
- Perbaikan bug daftar akun: adapter ListView memakai list lama sehingga akun
  yang baru ditambah tidak muncul di daftar dan ketukan bisa membuka akun yang
  salah. Sekarang adapter selalu dibuat ulang dari daftar terbaru.

## Perubahan 1.0.1

- Latar utama aplikasi sekarang navy (`#0A1F44`) dengan teks terang, kartu akun
  navy lebih terang (`#132C5C`) — v1.0.0 latarnya masih putih/terang.
- Dialog tambah/ubah akun: situs bawaan URL-nya otomatis dari daftar, kolom
  link disembunyikan (user cukup isi nama). Kolom link hanya muncul kalau
  memilih "URL Custom".

## Fitur

- 50 slot akun. Tiap akun memilih situs dari daftar atau URL sendiri.
- Tiap slot jalan di proses sendiri (`:acct01`..`:acct50`) + `WebView.setDataDirectorySuffix`
  sendiri, jadi cookie/login tiap akun tidak saling timpa.
- Ketuk akun untuk membuka, tekan lama untuk Buka / Ubah Akun / Hapus Akun.
- Tiap pilihan situs menampilkan logonya (favicon dibundel di `res/drawable/logo_*.png`,
  diambil dengan `fetch_logos.py`). Kalau logo tidak ada, tampil huruf di kotak warna.
- Tanpa Muse Talk, tanpa baca token, tanpa Broadcast, tanpa Monitor, tanpa Sesi,
  tanpa jendela mengambang, tanpa notifikasi.

## Daftar situs

Muse, TikTok, Facebook, Instagram, X, YouTube, Threads, Dola, Canva, LinkedIn,
Pinterest, Reddit, Telegram Web, WhatsApp Web, Discord, CapCut, lynk.id, Zoyalink,
dan URL Custom.

## Build

```bash
bash build.sh
```

Toolchain: JDK 17 (`~/workspace/tools/android/jdk-17/`), build-tools 34,
plain `javac`/`aapt2`/`d8` (tanpa Gradle/Kotlin). `gen_slots.py` menghasilkan
50 activity slot + `AndroidManifest.xml` dari template. `make_icon.py` membuat
ikon launcher. `fetch_logos.py` mengunduh favicon tiap situs.

Hasil: `~/workspace/your_files/rf7-multi-akun-simpel-1.0.3.apk`

## Keystore

Keystore rilis (`release.keystore`, alias `simplemulti`) TIDAK disertakan di repo
ini demi keamanan — simpan sendiri dengan baik. Update APK di masa depan HARUS
ditandatangani dengan keystore yang sama supaya bisa menimpa versi lama tanpa
menghapus data login akun.

## Batasan yang perlu diketahui

- Login Google/Gmail TIDAK bisa di WebView (Google memblokir sign-in dari WebView),
  jadi Gmail tidak ada di daftar situs. Layanan yang cuma bisa login pakai Google
  (mis. Flow, Gemini) juga tidak bisa dipakai di aplikasi ini.
- Login web Dola kadang macet di WebView — perlu dites di HP.
- Login Zoyalink pakai email/password (tombol "Masuk dengan Google" tidak berfungsi
  di WebView).
- WhatsApp Web / Telegram Web di WebView HP kadang minta verifikasi tambahan.
