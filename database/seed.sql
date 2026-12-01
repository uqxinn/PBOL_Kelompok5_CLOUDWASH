-- =====================================================
-- CLOUDWASH - SEED DATA
-- DBMS : PostgreSQL 14 atau lebih baru
-- Jalankan SETELAH schema.sql:
--   psql -U postgres -d db_laundry_pbol -v ON_ERROR_STOP=1 -f database/seed.sql
-- ID tidak diisi manual (IDENTITY), FK dicari lewat nama
-- supaya sequence tidak bentrok saat aplikasi INSERT data baru.
-- ON CONFLICT DO NOTHING: aman dijalankan ulang, baris yang sudah
-- ada (berdasarkan kolom UNIQUE) dilewati, tidak ditimpa.
-- =====================================================

BEGIN;

-- 1. USERS
-- Password = SHA-256 hex huruf kecil dari teks UTF-8.
-- Sama persis dengan laundry.util.PasswordHasher di Java:
--   encode(sha256(convert_to(teks, 'UTF8')), 'hex')
INSERT INTO users (username, password, nama, role) VALUES
('admin',   encode(sha256(convert_to('Admin123!', 'UTF8')), 'hex'),
            'Administrator CLOUDWASH', 'ADMIN'),
('petugas', encode(sha256(convert_to('Petugas123!', 'UTF8')), 'hex'),
            'Petugas CLOUDWASH', 'PETUGAS')
ON CONFLICT (username) DO NOTHING;

-- 2. KATEGORI LAYANAN (10)
INSERT INTO kategori_layanan (nama, keterangan) VALUES
('Cuci Kering',    'Layanan pencucian dan pengeringan'),
('Cuci Setrika',   'Pencucian dan penyetrikaan pakaian'),
('Setrika',        'Layanan penyetrikaan pakaian'),
('Dry Cleaning',   'Pembersihan pakaian tanpa proses cuci air biasa'),
('Cuci Express',   'Layanan pencucian dengan waktu cepat'),
('Bed Cover',      'Pencucian perlengkapan tempat tidur'),
('Laundry Sepatu', 'Pembersihan sepatu'),
('Laundry Tas',    'Pembersihan tas'),
('Laundry Boneka', 'Pembersihan boneka'),
('Cuci Karpet',    'Pencucian karpet')
ON CONFLICT (nama) DO NOTHING;

-- 3. PARFUM (10)
INSERT INTO parfum (nama, keterangan) VALUES
('Lavender',    'Aroma lavender yang menenangkan'),
('Rose',        'Aroma bunga mawar'),
('Ocean Fresh', 'Aroma segar seperti lautan'),
('Vanilla',     'Aroma manis vanilla'),
('Sakura',      'Aroma bunga sakura'),
('Lemon',       'Aroma citrus yang segar'),
('Green Tea',   'Aroma teh hijau'),
('Baby Fresh',  'Aroma lembut dan bersih'),
('Floral',      'Aroma perpaduan bunga'),
('Blue Sky',    'Aroma segar dan ringan')
ON CONFLICT (nama) DO NOTHING;

-- 4. PELANGGAN (10)
INSERT INTO pelanggan (nama, no_hp, alamat, is_member) VALUES
('Andi Pratama',    '081200000001', 'Medan',        TRUE),
('Siti Rahma',      '081200000002', 'Medan',        TRUE),
('Budi Santoso',    '081200000003', 'Binjai',       FALSE),
('Dewi Anggraini',  '081200000004', 'Medan',        TRUE),
('Rizky Saputra',   '081200000005', 'Deli Serdang', FALSE),
('Nadia Putri',     '081200000006', 'Medan',        FALSE),
('Fajar Ramadhan',  '081200000007', 'Binjai',       TRUE),
('Aulia Safitri',   '081200000008', 'Medan',        FALSE),
('Dimas Kurniawan', '081200000009', 'Deli Serdang', TRUE),
('Maya Lestari',    '081200000010', 'Medan',        FALSE)
ON CONFLICT (no_hp) DO NOTHING;

-- 5. LAYANAN (11)
-- Cuci Setrika Reguler = Rp7.000 / 2 hari dan Cuci Bed Cover = Rp25.000 /
-- 3 hari, sesuai skenario TEST_CHECKLIST.md (subtotal Rp49.500).
-- 'Setrika Kemeja' sengaja satu kategori dengan 'Setrika Saja' untuk
-- menguji filter kategori di riwayat (nota tidak boleh muncul dobel).
INSERT INTO layanan (kategori_id, nama, satuan, harga, durasi_hari)
SELECT k.id, v.nama, v.satuan, v.harga, v.durasi
FROM (VALUES
    ('Cuci Kering',    'Cuci Kering Reguler',  'KG',   7000, 2),
    ('Cuci Setrika',   'Cuci Setrika Reguler', 'KG',   7000, 2),
    ('Setrika',        'Setrika Saja',         'KG',   6000, 2),
    ('Setrika',        'Setrika Kemeja',       'PCS',  5000, 1),
    ('Cuci Express',   'Cuci Express',         'KG',  15000, 1),
    ('Bed Cover',      'Cuci Bed Cover',       'PCS', 25000, 3),
    ('Laundry Sepatu', 'Cuci Sepatu',          'PCS', 30000, 3),
    ('Laundry Tas',    'Cuci Tas',             'PCS', 25000, 3),
    ('Laundry Boneka', 'Cuci Boneka',          'PCS', 20000, 3),
    ('Cuci Karpet',    'Cuci Karpet',          'PCS', 50000, 4),
    ('Dry Cleaning',   'Dry Cleaning Jas',     'PCS', 40000, 4)
) AS v (kategori, nama, satuan, harga, durasi)
JOIN kategori_layanan k ON k.nama = v.kategori
ON CONFLICT (nama) DO NOTHING;

-- Tidak perlu setval(): semua ID dibuat oleh IDENTITY sendiri,
-- jadi sequence sudah sinkron.

COMMIT;

-- =====================================================
-- SELESAI: DATA AWAL CLOUDWASH
-- =====================================================
