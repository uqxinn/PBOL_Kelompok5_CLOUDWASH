
-- =====================================================
-- CLOUDWASH - SEED DATA
-- DBMS: PostgreSQL 14 atau lebih baru
-- Jalankan satu kali pada database kosong setelah schema.sql:
--   psql -U cloudwash -d db_laundry_pbol -f database/seed.sql
-- =====================================================

BEGIN;

-- 1. USERS
-- Password contoh disimpan sebagai SHA-256 hex huruf kecil.
-- Java (laundry.util.PasswordHasher) memakai algoritma yang sama
-- saat melakukan verifikasi password.
INSERT INTO users (id, username, password, nama, role) VALUES
(1, 'admin', encode(sha256(convert_to('Admin123!', 'UTF8')), 'hex'),
    'Administrator CLOUDWASH', 'ADMIN'),
(2, 'petugas', encode(sha256(convert_to('Petugas123!', 'UTF8')), 'hex'),
    'Petugas CLOUDWASH', 'PETUGAS');

-- 2. KATEGORI LAYANAN
INSERT INTO kategori_layanan (id, nama, keterangan) VALUES
(1, 'Cuci Kering', 'Layanan pencucian dan pengeringan'),
(2, 'Cuci Setrika', 'Pencucian dan penyetrikaan pakaian'),
(3, 'Setrika', 'Layanan penyetrikaan pakaian'),
(4, 'Dry Cleaning', 'Pembersihan pakaian tanpa proses cuci air biasa'),
(5, 'Cuci Express', 'Layanan pencucian dengan waktu cepat'),
(6, 'Bed Cover', 'Pencucian perlengkapan tempat tidur'),
(7, 'Laundry Sepatu', 'Pembersihan sepatu'),
(8, 'Laundry Tas', 'Pembersihan tas'),
(9, 'Laundry Boneka', 'Pembersihan boneka'),
(10, 'Cuci Karpet', 'Pencucian karpet');

-- 3. PARFUM
INSERT INTO parfum (id, nama, keterangan) VALUES
(1, 'Lavender', 'Aroma lavender yang menenangkan'),
(2, 'Rose', 'Aroma bunga mawar'),
(3, 'Ocean Fresh', 'Aroma segar seperti lautan'),
(4, 'Vanilla', 'Aroma manis vanilla'),
(5, 'Sakura', 'Aroma bunga sakura'),
(6, 'Lemon', 'Aroma citrus yang segar'),
(7, 'Green Tea', 'Aroma teh hijau'),
(8, 'Baby Fresh', 'Aroma lembut dan bersih'),
(9, 'Floral', 'Aroma perpaduan bunga'),
(10, 'Blue Sky', 'Aroma segar dan ringan');

-- 4. PELANGGAN
INSERT INTO pelanggan (id, nama, no_hp, alamat, is_member) VALUES
(1, 'Andi Pratama', '081200000001', 'Medan', TRUE),
(2, 'Siti Rahma', '081200000002', 'Medan', TRUE),
(3, 'Budi Santoso', '081200000003', 'Binjai', FALSE),
(4, 'Dewi Anggraini', '081200000004', 'Medan', TRUE),
(5, 'Rizky Saputra', '081200000005', 'Deli Serdang', FALSE),
(6, 'Nadia Putri', '081200000006', 'Medan', FALSE),
(7, 'Fajar Ramadhan', '081200000007', 'Binjai', TRUE),
(8, 'Aulia Safitri', '081200000008', 'Medan', FALSE),
(9, 'Dimas Kurniawan', '081200000009', 'Deli Serdang', TRUE),
(10, 'Maya Lestari', '081200000010', 'Medan', FALSE);

-- 5. LAYANAN
INSERT INTO layanan
(id, kategori_id, nama, satuan, harga, durasi_hari) VALUES
(1, 1, 'Cuci Kering Reguler', 'KG', 7000, 2),
(2, 2, 'Cuci Setrika Reguler', 'KG', 10000, 3),
(3, 3, 'Setrika Saja', 'KG', 6000, 2),
(4, 5, 'Cuci Express', 'KG', 15000, 1),
(5, 6, 'Cuci Bed Cover', 'PCS', 25000, 3),
(6, 7, 'Cuci Sepatu', 'PCS', 30000, 3),
(7, 8, 'Cuci Tas', 'PCS', 25000, 3),
(8, 9, 'Cuci Boneka', 'PCS', 20000, 3),
(9, 10, 'Cuci Karpet', 'PCS', 50000, 4),
(10, 4, 'Dry Cleaning Jas', 'PCS', 40000, 4);

-- 6. SINKRONKAN SEQUENCE ID
-- ID di atas diisi manual, jadi sequence IDENTITY harus dimajukan
-- agar INSERT berikutnya dari aplikasi tidak bentrok dengan ID 1.
SELECT setval(pg_get_serial_sequence('users', 'id'), MAX(id)) FROM users;
SELECT setval(pg_get_serial_sequence('kategori_layanan', 'id'), MAX(id)) FROM kategori_layanan;
SELECT setval(pg_get_serial_sequence('parfum', 'id'), MAX(id)) FROM parfum;
SELECT setval(pg_get_serial_sequence('pelanggan', 'id'), MAX(id)) FROM pelanggan;
SELECT setval(pg_get_serial_sequence('layanan', 'id'), MAX(id)) FROM layanan;

COMMIT;

-- =====================================================
-- SELESAI: DATA AWAL CLOUDWASH
-- =====================================================

