-- =====================================================
--  DATABASE APLIKASI MANAJEMEN BENGKEL MOBIL
--  Jalankan di phpMyAdmin (XAMPP) atau MySQL CLI
-- =====================================================

CREATE DATABASE IF NOT EXISTS db_bengkel;
USE db_bengkel;

-- ---------- TABEL USER (untuk login) ----------
CREATE TABLE IF NOT EXISTS user (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50)  NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    nama     VARCHAR(100) NOT NULL,
    role     VARCHAR(20)  NOT NULL DEFAULT 'kasir'   -- 'admin' atau 'kasir'
);

-- ---------- TABEL PELANGGAN ----------
CREATE TABLE IF NOT EXISTS pelanggan (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    nama    VARCHAR(100) NOT NULL,
    alamat  VARCHAR(200),
    telepon VARCHAR(20)
);

-- ---------- TABEL KENDARAAN (milik pelanggan) ----------
CREATE TABLE IF NOT EXISTS kendaraan (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    id_pelanggan INT NOT NULL,
    no_polisi    VARCHAR(15) NOT NULL,
    merk         VARCHAR(50),
    tipe         VARCHAR(50),
    tahun        INT,
    warna        VARCHAR(30),
    FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id) ON DELETE CASCADE
);

-- ---------- TABEL SPAREPART (stok) ----------
CREATE TABLE IF NOT EXISTS sparepart (
    id    INT AUTO_INCREMENT PRIMARY KEY,
    nama  VARCHAR(100) NOT NULL,
    harga DOUBLE NOT NULL DEFAULT 0,
    stok  INT    NOT NULL DEFAULT 0
);

-- ---------- TABEL SERVIS (header transaksi) ----------
CREATE TABLE IF NOT EXISTS servis (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    id_kendaraan    INT NOT NULL,
    tanggal         DATE NOT NULL,
    keluhan         TEXT,
    biaya_jasa      DOUBLE NOT NULL DEFAULT 0,
    total_sparepart DOUBLE NOT NULL DEFAULT 0,
    total           DOUBLE NOT NULL DEFAULT 0,
    status          VARCHAR(20) NOT NULL DEFAULT 'Proses',  -- 'Proses' / 'Selesai'
    FOREIGN KEY (id_kendaraan) REFERENCES kendaraan(id)
);

-- ---------- TABEL DETAIL SERVIS (sparepart yang dipakai) ----------
CREATE TABLE IF NOT EXISTS detail_servis (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    id_servis    INT NOT NULL,
    id_sparepart INT NOT NULL,
    qty          INT    NOT NULL,
    harga        DOUBLE NOT NULL,
    subtotal     DOUBLE NOT NULL,
    FOREIGN KEY (id_servis)    REFERENCES servis(id) ON DELETE CASCADE,
    FOREIGN KEY (id_sparepart) REFERENCES sparepart(id)
);

-- =====================================================
--  DATA AWAL (contoh)
-- =====================================================

-- User default. CATATAN: password disimpan plaintext HANYA untuk belajar.
-- Di aplikasi nyata WAJIB di-hash (mis. BCrypt). Lihat catatan di README.
INSERT INTO user (username, password, nama, role) VALUES
    ('admin', 'admin123', 'Administrator', 'admin'),
    ('kasir', 'kasir123', 'Budi Kasir',    'kasir');

INSERT INTO pelanggan (nama, alamat, telepon) VALUES
    ('Andi Saputra', 'Jl. Merdeka No. 10, Bandung', '081234567890'),
    ('Siti Rahma',   'Jl. Asia Afrika No. 5, Bandung', '082198765432');

INSERT INTO kendaraan (id_pelanggan, no_polisi, merk, tipe, tahun, warna) VALUES
    (1, 'D 1234 ABC', 'Toyota', 'Avanza',  2018, 'Hitam'),
    (2, 'D 5678 XYZ', 'Honda',  'Brio',    2020, 'Putih');

INSERT INTO sparepart (nama, harga, stok) VALUES
    ('Oli Mesin 1L',   55000,  50),
    ('Filter Oli',     35000,  30),
    ('Kampas Rem',     120000, 20),
    ('Busi',           25000,  40),
    ('Aki 12V',        750000, 10);
