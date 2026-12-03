-- Skema basis data Tugas 4: Persistensi Inventaris Barang melalui JDBC
CREATE DATABASE IF NOT EXISTS inventaris_243040011
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE inventaris_243040011;

CREATE TABLE IF NOT EXISTS barang (
    kode VARCHAR(32) NOT NULL,
    nama VARCHAR(120) NOT NULL,
    kategori VARCHAR(60) NOT NULL,
    jumlah INT NOT NULL,
    harga DECIMAL(15, 2) NOT NULL,
    PRIMARY KEY (kode),
    CONSTRAINT chk_barang_kode_tidak_kosong CHECK (CHAR_LENGTH(TRIM(kode)) > 0),
    CONSTRAINT chk_barang_nama_tidak_kosong CHECK (CHAR_LENGTH(TRIM(nama)) > 0),
    CONSTRAINT chk_barang_kategori_tidak_kosong CHECK (CHAR_LENGTH(TRIM(kategori)) > 0),
    CONSTRAINT chk_barang_jumlah_nonnegatif CHECK (jumlah >= 0),
    CONSTRAINT chk_barang_harga_nonnegatif CHECK (harga >= 0)
);

-- Data awal minimal 10 barang dengan 3 kategori
INSERT IGNORE INTO barang (kode, nama, kategori, jumlah, harga) VALUES
    ('ELK-001', 'Laptop Kerja 14"', 'Elektronik', 4, 7500000.00),
    ('ELK-002', 'Mouse Wireless', 'Elektronik', 15, 125000.00),
    ('ELK-003', 'Keyboard Mekanikal', 'Elektronik', 8, 450000.00),
    ('ELK-004', 'Monitor LED 24"', 'Elektronik', 5, 1850000.00),
    ('ATK-001', 'Kertas A4 80gsm (Rim)', 'Alat Tulis', 25, 52000.00),
    ('ATK-002', 'Pulpen Gel Hitam (Box)', 'Alat Tulis', 18, 36000.00),
    ('ATK-003', 'Spidol Whiteboard', 'Alat Tulis', 30, 11000.00),
    ('PRL-001', 'Kursi Ergonomis', 'Perlengkapan', 6, 1250000.00),
    ('PRL-002', 'Meja Kerja Minimalis', 'Perlengkapan', 3, 1600000.00),
    ('PRL-003', 'Rak Arsip Besi', 'Perlengkapan', 2, 980000.00);
