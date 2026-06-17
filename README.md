# Aplikasi Manajemen Bengkel Mobil (Java + MySQL)

Aplikasi desktop (Java Swing) untuk mengelola data bengkel mobil: pelanggan,
kendaraan, sparepart, transaksi servis, dan user/login. Dibangun untuk
dijalankan dengan **Apache NetBeans 30** + **MySQL (XAMPP)**.

---

## 1. Yang harus disiapkan
- JDK 17 atau lebih baru
- Apache NetBeans 30
- XAMPP (untuk MySQL) — atau MySQL Server biasa

## 2. Siapkan database
1. Jalankan **XAMPP**, nyalakan modul **Apache** dan **MySQL**.
2. Buka phpMyAdmin: http://localhost/phpmyadmin
3. Masuk ke tab **Import**, pilih file `database/db_bengkel.sql`, klik **Go/Kirim**.
   - Atau buka tab **SQL** lalu paste isi file tersebut dan jalankan.
4. Database `db_bengkel` beserta tabel dan data contoh akan terbuat.

> Jika MySQL kamu pakai password untuk user `root`, ubah di file:
> `src/main/java/com/bengkel/koneksi/Koneksi.java` (variabel `USER` dan `PASS`).

## 3. Buka & jalankan di NetBeans
Project ini berbasis **Maven**, jadi NetBeans akan otomatis mengunduh driver MySQL.
1. NetBeans → **File > Open Project** → pilih folder `bengkel-mobil`.
2. Tunggu NetBeans selesai mengunduh dependency (lihat progress bar kanan bawah).
3. Klik kanan project → **Run** (atau tekan F6).
4. Class utama: `com.bengkel.Main`.

## 4. Login default
| Username | Password  | Role  |
|----------|-----------|-------|
| admin    | admin123  | admin |
| kasir    | kasir123  | kasir |

> Tab **User** hanya muncul untuk role `admin`.

---

## 5. Struktur project (arsitektur berlapis)
```
com.bengkel
├── Main.java              -> titik masuk aplikasi
├── koneksi/Koneksi.java   -> satu pintu koneksi database
├── model/                 -> objek data (POJO): User, Pelanggan, dll
├── dao/                   -> Data Access Object: semua query SQL ada di sini
└── view/                  -> tampilan Swing (Login, MainFrame, panel per modul)
```
Pola ini memisahkan **tampilan (view)**, **logika data (dao)**, dan **data (model)**.
Tujuannya: kalau suatu saat ganti database atau ganti tampilan, perubahannya
terlokalisir dan tidak berantakan.

## 6. Alur transaksi servis
1. Pilih kendaraan + isi tanggal, keluhan, biaya jasa.
2. Tambahkan sparepart yang dipakai (stok dicek otomatis).
3. Klik **Simpan Servis** → data servis + detail tersimpan, dan **stok sparepart
   otomatis berkurang** dalam satu transaksi database (commit/rollback).
4. Pilih baris di Riwayat → **Cetak Struk** untuk melihat nota.

---

## 7. Catatan penting (dibaca ya, ini untuk belajar)
- **Password masih plaintext.** Ini SENGAJA dibuat sederhana untuk belajar.
  Di aplikasi nyata WAJIB di-hash, misalnya pakai BCrypt (`jbcrypt`).
- **Koneksi pakai satu connection statis.** Cukup untuk aplikasi desktop 1 user.
  Untuk skala lebih besar, gunakan connection pool (HikariCP).
- **Hapus servis tidak mengembalikan stok.** Sengaja dibiarkan agar kamu bisa
  latihan menambah fitur ini sendiri (lihat bagian Pengembangan).

## 8. Ide pengembangan lanjutan
- Laporan/rekap servis per periode (filter tanggal) + export PDF.
- Kembalikan stok saat servis dihapus.
- Status servis "Proses" → "Selesai" yang bisa diubah.
- Hash password + fitur ganti password.
- Cetak struk langsung ke printer (java.awt.print).
