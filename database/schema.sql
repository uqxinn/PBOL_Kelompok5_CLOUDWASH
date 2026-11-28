
-- =====================================================
-- CLOUDWASH - DATABASE SCHEMA
-- DBMS: MariaDB 13.0.2
-- =====================================================

USE db_laundry_pbol;

-- 1. USERS
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nama VARCHAR(100) NOT NULL,
    role ENUM('ADMIN', 'PETUGAS') NOT NULL
) ENGINE=InnoDB;

-- 2. KATEGORI LAYANAN
CREATE TABLE IF NOT EXISTS kategori_layanan (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL UNIQUE,
    keterangan TEXT
) ENGINE=InnoDB;

-- 3. PARFUM
CREATE TABLE IF NOT EXISTS parfum (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL UNIQUE,
    keterangan TEXT
) ENGINE=InnoDB;

-- 4. PELANGGAN
CREATE TABLE IF NOT EXISTS pelanggan (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    no_hp VARCHAR(20) NOT NULL UNIQUE,
    alamat TEXT,
    is_member BOOLEAN NOT NULL DEFAULT FALSE
) ENGINE=InnoDB;

-- 5. LAYANAN
CREATE TABLE IF NOT EXISTS layanan (
    id INT AUTO_INCREMENT PRIMARY KEY,
    kategori_id INT NOT NULL,
    nama VARCHAR(100) NOT NULL UNIQUE,
    satuan ENUM('KG', 'PCS') NOT NULL,
    harga DECIMAL(12,0) NOT NULL,
    durasi_hari INT NOT NULL,
    CONSTRAINT chk_layanan_harga CHECK (harga > 0),
    CONSTRAINT chk_layanan_durasi CHECK (durasi_hari > 0),
    CONSTRAINT fk_layanan_kategori
        FOREIGN KEY (kategori_id)
        REFERENCES kategori_layanan(id)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- 6. PESANAN
CREATE TABLE IF NOT EXISTS pesanan (
    id INT AUTO_INCREMENT PRIMARY KEY,
    kode_nota VARCHAR(30) NOT NULL UNIQUE,
    pelanggan_id INT NOT NULL,
    user_id INT NOT NULL,
    parfum_id INT NOT NULL,
    tgl_masuk DATE NOT NULL,
    tgl_estimasi DATE NOT NULL,
    tgl_diambil DATE DEFAULT NULL,
    status ENUM(
        'DITERIMA', 'DIPROSES', 'SELESAI', 'DIAMBIL', 'BATAL'
    ) NOT NULL DEFAULT 'DITERIMA',
    status_bayar ENUM('BELUM_LUNAS', 'LUNAS')
        NOT NULL DEFAULT 'BELUM_LUNAS',
    tgl_bayar DATE DEFAULT NULL,
    metode_bayar ENUM('TUNAI', 'TRANSFER', 'QRIS') DEFAULT NULL,
    subtotal DECIMAL(12,0) NOT NULL DEFAULT 0,
    diskon DECIMAL(12,0) NOT NULL DEFAULT 0,
    total DECIMAL(12,0) NOT NULL DEFAULT 0,

    CONSTRAINT chk_pesanan_uang CHECK (
        subtotal >= 0 AND diskon >= 0 AND total >= 0
    ),
    CONSTRAINT chk_pesanan_total CHECK (
        total = subtotal - diskon
    ),
    CONSTRAINT chk_pesanan_tanggal CHECK (
        tgl_estimasi >= tgl_masuk
    ),
    CONSTRAINT chk_pesanan_pembayaran CHECK (
        (status_bayar = 'LUNAS'
            AND tgl_bayar IS NOT NULL
            AND metode_bayar IS NOT NULL)
        OR
        (status_bayar = 'BELUM_LUNAS'
            AND tgl_bayar IS NULL
            AND metode_bayar IS NULL)
    ),
    CONSTRAINT chk_pesanan_diambil CHECK (
        status <> 'DIAMBIL'
        OR (status_bayar = 'LUNAS' AND tgl_diambil IS NOT NULL)
    ),
    CONSTRAINT chk_pesanan_batal CHECK (
        status <> 'BATAL' OR status_bayar = 'BELUM_LUNAS'
    ),
    CONSTRAINT fk_pesanan_pelanggan
        FOREIGN KEY (pelanggan_id)
        REFERENCES pelanggan(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_pesanan_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_pesanan_parfum
        FOREIGN KEY (parfum_id)
        REFERENCES parfum(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,

    INDEX idx_pesanan_tgl_masuk (tgl_masuk),
    INDEX idx_pesanan_status (status),
    INDEX idx_pesanan_tgl_bayar (tgl_bayar)
) ENGINE=InnoDB;

-- 7. DETAIL PESANAN
CREATE TABLE IF NOT EXISTS detail_pesanan (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pesanan_id INT NOT NULL,
    layanan_id INT NOT NULL,
    jumlah DECIMAL(6,2) NOT NULL,
    harga_satuan DECIMAL(12,0) NOT NULL,
    subtotal DECIMAL(12,0) NOT NULL,

    CONSTRAINT uq_detail_pesanan_layanan
        UNIQUE (pesanan_id, layanan_id),
    CONSTRAINT chk_detail_jumlah CHECK (jumlah > 0),
    CONSTRAINT chk_detail_harga CHECK (harga_satuan > 0),
    CONSTRAINT chk_detail_subtotal CHECK (subtotal >= 0),

    CONSTRAINT fk_detail_pesanan
        FOREIGN KEY (pesanan_id)
        REFERENCES pesanan(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_detail_layanan
        FOREIGN KEY (layanan_id)
        REFERENCES layanan(id)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- SELESAI: 7 TABEL CLOUDWASH

