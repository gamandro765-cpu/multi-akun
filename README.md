# Multi Akun

APK Android multi-akun, dibuat baru dari nol (bukan RF7 Multi Account).

- Package: `com.rf7.simplemulti`
- Label: Multi Akun
- Version: 1.0.6 (versionCode 7)
- minSdk 28 (Android 9+), targetSdk 34
- Tema navy (`#0A1F44`) di semua layar, tanpa iklan, ringan (~110 KB)

## Perubahan 1.0.6

- Nama aplikasi berubah dari "Multi Akun Simpel" menjadi "Multi Akun" (label
  launcher, judul menu, dan README). Package tetap `com.rf7.simplemulti`
  supaya update menimpa versi lama tanpa menghapus data login.
- Baru: kartu Monitor keempat di baris menu, di antara "Multi Akun" dan
  "Chat Muse" (urutan: Multi Akun | Monitor | Chat Muse | Siaran). Mengetuk
  kartu Monitor membuka layar Monitor — bar RAM (terpakai dari total +
  persentase, dari ActivityManager.MemoryInfo) dan bar penyimpanan internal
  (terpakai dari total + persentase, dari StatFs). Angka diperbarui setiap
  kali layar Monitor ditampilkan (onResume). Supaya 4 kartu muat, judul kartu
  13sp, teks kecil 10sp, padding kartu 8dp.

## Perubahan 1.0.5

- Menu utama sekarang tiga kartu berdampingan secara horizontal: "Multi Akun",
  "Chat Muse" (Coming Soon), dan "Siaran". Judul 15sp, teks kecil 11sp supaya
  ketiga kartu tetap terbaca di layar HP.
- Baru: Siaran — kirim satu pesan yang sama ke chat Muse di beberapa akun Muse
  yang dipilih (checkbox, tombol "Pilih semua", progres + ringkasan
  "Terkirim: X, Gagal: Y" per akun). Tiap akun dibuka satu per satu di
  activity slot-nya sendiri (cookie login akun itu), di balik overlay
  "Mengirim...", lalu pesan dimasukkan ke komposer dan dikirim lewat
  JavaScript. Tanpa foreground service; layar Siaran harus tetap terbuka
  sampai selesai.

## Perubahan 1.0.4

- Dua kartu menu di layar utama sekarang berdampingan secara horizontal
  (kiri-kanan), bukan lagi menurun atas-bawah. Judul 17sp, teks kecil 12sp,
  lencana "Coming Soon" pindah ke bawah judul supaya tidak terpotong di kartu
  yang lebih sempit. Perilaku tetap sama: "Multi Akun" membuka daftar akun,
  "Chat Muse" hanya menampilkan pesan "Coming Soon".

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
- Siaran: pilih beberapa akun Muse, tulis satu pesan, kirim ke chat Muse di
  tiap akun yang dipilih (lihat "Perubahan 1.0.5").
- Monitor: layar RAM dan penyimpanan internal (bar + persentase), dibuka
  dari kartu Monitor di menu utama, diperbarui setiap kali layar ditampilkan
  (lihat "Perubahan 1.0.6").
- Tanpa Muse Talk, tanpa baca token, tanpa Sesi,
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

Hasil: `~/workspace/your_files/rf7-multi-akun-1.0.6.apk`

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
- Siaran mengirim ke chat Muse yang sedang terbuka di tiap akun (tidak bisa
  memilih chat tertentu). Akun harus sudah login ke Muse; kalau belum login,
  pengiriman akun itu gagal ("belum login"). Verifikasi hanya komposer kosong
  setelah kirim — "tidak terverifikasi" kadang berarti pesan sudah terkirim
  tapi komposer tidak kosong; cek chat-nya. Layar Siaran harus tetap terbuka
  sampai selesai (tanpa foreground service).
