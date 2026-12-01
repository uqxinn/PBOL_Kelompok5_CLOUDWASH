-- =====================================================
-- CLOUDWASH - UJI CONSTRAINT (setiap blok HARUS GAGAL)
-- Jalankan setelah uji_transaksi.sql:
--   psql -U postgres -d db_laundry_pbol -f database/uji_constraint.sql
-- Setiap blok memakai SAVEPOINT, jadi error tidak menghentikan skrip
-- dan seluruhnya di-ROLLBACK di akhir (data tidak berubah).
-- =====================================================

\set ON_ERROR_ROLLBACK on
BEGIN;

\echo '1. DIAMBIL tapi BELUM_LUNAS -> chk_pesanan_diambil'
UPDATE pesanan SET status = 'DIAMBIL', tgl_diambil = CURRENT_DATE
WHERE kode_nota = 'UJI-003';

\echo '2. BATAL tapi sudah LUNAS -> chk_pesanan_batal'
UPDATE pesanan SET status = 'BATAL' WHERE kode_nota = 'UJI-002';

\echo '3. LUNAS tanpa tgl_bayar/metode -> chk_pesanan_pembayaran'
UPDATE pesanan SET status_bayar = 'LUNAS' WHERE kode_nota = 'UJI-001';

\echo '4. total <> subtotal - diskon -> chk_pesanan_total'
UPDATE pesanan SET total = 1 WHERE kode_nota = 'UJI-001';

\echo '5. Status tidak valid -> chk_pesanan_status'
UPDATE pesanan SET status = 'HILANG' WHERE kode_nota = 'UJI-001';

\echo '6. Hapus layanan yang dipakai -> fk_detail_layanan (23503)'
DELETE FROM layanan WHERE nama = 'Cuci Karpet';

\echo '7. Hapus parfum yang dipakai -> fk_pesanan_parfum (23503)'
DELETE FROM parfum WHERE nama = 'Lavender';

\echo '8. no_hp ganda -> uq_pelanggan_no_hp (23505)'
INSERT INTO pelanggan (nama, no_hp) VALUES ('Ganda', '081200000001');

\echo '9. Layanan sama dua kali di satu nota -> uq_detail_pesanan_layanan'
INSERT INTO detail_pesanan (pesanan_id, layanan_id, jumlah, harga_satuan, subtotal)
SELECT p.id, l.id, 1, 25000, 25000 FROM pesanan p, layanan l
WHERE p.kode_nota = 'UJI-001' AND l.nama = 'Cuci Bed Cover';

\echo '10. KG 0.5 -> chk_detail_jumlah'
INSERT INTO detail_pesanan (pesanan_id, layanan_id, jumlah, harga_satuan, subtotal)
SELECT p.id, l.id, 0.5, 7000, 3500 FROM pesanan p, layanan l
WHERE p.kode_nota = 'UJI-002' AND l.nama = 'Cuci Setrika Reguler';

\echo '11. PCS 1.5 -> trigger trg_detail_jumlah_pcs (23514)'
INSERT INTO detail_pesanan (pesanan_id, layanan_id, jumlah, harga_satuan, subtotal)
SELECT p.id, l.id, 1.5, 20000, 30000 FROM pesanan p, layanan l
WHERE p.kode_nota = 'UJI-002' AND l.nama = 'Cuci Boneka';

\echo '12. Subtotal detail salah hitung -> chk_detail_subtotal'
INSERT INTO detail_pesanan (pesanan_id, layanan_id, jumlah, harga_satuan, subtotal)
SELECT p.id, l.id, 2, 20000, 1000 FROM pesanan p, layanan l
WHERE p.kode_nota = 'UJI-002' AND l.nama = 'Cuci Boneka';

\echo '13. kode_nota ganda -> uq_pesanan_kode_nota'
INSERT INTO pesanan (kode_nota, pelanggan_id, user_id, parfum_id,
    tgl_estimasi, subtotal, diskon, total)
SELECT 'UJI-001', pelanggan_id, user_id, parfum_id, tgl_estimasi,
    subtotal, diskon, total
FROM pesanan WHERE kode_nota = 'UJI-001';

\echo '14. Pesanan dengan subtotal 0 -> chk_pesanan_uang'
INSERT INTO pesanan (kode_nota, pelanggan_id, user_id, parfum_id,
    tgl_estimasi, subtotal, total)
SELECT 'UJI-NOL', pelanggan_id, user_id, parfum_id, tgl_estimasi, 0, 0
FROM pesanan WHERE kode_nota = 'UJI-001';

ROLLBACK;
\echo 'Selesai: ke-14 blok di atas harus menampilkan ERROR.'
