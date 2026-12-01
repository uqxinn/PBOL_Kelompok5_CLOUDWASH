-- =====================================================
-- CLOUDWASH - DATA UJI TRANSAKSI (BUKAN DATA PRODUKSI)
-- Jalankan setelah schema.sql + seed.sql.
-- Tanggal relatif terhadap CURRENT_DATE, jadi hasil yang diharapkan
-- tetap sama kapan pun dijalankan. Lihat bagian HASIL DIHARAPKAN.
-- =====================================================

BEGIN;

INSERT INTO pesanan (kode_nota, pelanggan_id, user_id, parfum_id,
    tgl_masuk, tgl_estimasi, tgl_diambil, status, status_bayar,
    tgl_bayar, metode_bayar, subtotal, diskon, total)
SELECT v.kode, pl.id, u.id, pf.id,
    CURRENT_DATE + v.masuk, CURRENT_DATE + v.estimasi,
    CURRENT_DATE + v.diambil, v.status, v.status_bayar,
    CURRENT_DATE + v.bayar, v.metode, v.subtotal, v.diskon, v.total
FROM (VALUES
 -- kode         no_hp           masuk est  ambil  status      bayar          tgl_bayar metode      subtotal diskon total
 ('UJI-001', '081200000001',  0,  3, NULL::int, 'DITERIMA', 'BELUM_LUNAS', NULL::int, NULL,       49500, 4950, 44550),
 ('UJI-002', '081200000003',  0,  2, NULL,      'DIPROSES', 'LUNAS',       0,         'TUNAI',    14000,    0, 14000),
 ('UJI-003', '081200000002', -2,  1, NULL,      'SELESAI',  'BELUM_LUNAS', NULL,      NULL,       85000, 8500, 76500),
 ('UJI-004', '081200000004', -3, -1, -1,        'DIAMBIL',  'LUNAS',       -1,        'QRIS',     39000, 3900, 35100),
 ('UJI-005', '081200000005',  0,  1, NULL,      'BATAL',    'BELUM_LUNAS', NULL,      NULL,       18750,    0, 18750),
 ('UJI-006', '081200000006', -1,  3, NULL,      'SELESAI',  'LUNAS',       0,         'TRANSFER', 50000,    0, 50000)
) AS v (kode, no_hp, masuk, estimasi, diambil, status, status_bayar,
        bayar, metode, subtotal, diskon, total)
JOIN pelanggan pl ON pl.no_hp = v.no_hp
JOIN users u ON u.username = 'petugas'
JOIN parfum pf ON pf.nama = 'Lavender';

INSERT INTO detail_pesanan (pesanan_id, layanan_id, jumlah,
    harga_satuan, subtotal)
SELECT p.id, l.id, v.jumlah, l.harga, ROUND(v.jumlah * l.harga, 0)
FROM (VALUES
 ('UJI-001', 'Cuci Setrika Reguler', 3.50),
 ('UJI-001', 'Cuci Bed Cover',       1),
 ('UJI-002', 'Cuci Kering Reguler',  2),
 ('UJI-003', 'Cuci Sepatu',          2),
 ('UJI-003', 'Cuci Tas',             1),
 ('UJI-004', 'Setrika Saja',         4),
 ('UJI-004', 'Setrika Kemeja',       3),
 ('UJI-005', 'Cuci Express',         1.25),
 ('UJI-006', 'Cuci Karpet',          1)
) AS v (kode, layanan, jumlah)
JOIN pesanan p ON p.kode_nota = v.kode
JOIN layanan l ON l.nama = v.layanan;

COMMIT;

-- =====================================================
-- HASIL DIHARAPKAN
-- DashboardDao
--   hitungPesananHariIni(today)   = 2      (UJI-001, UJI-002; UJI-005 BATAL)
--   hitungAntrean()               = 2      (UJI-001, UJI-002)
--   hitungPesananSiapDiambil()    = 2      (UJI-003, UJI-006)
--   hitungPendapatanHariIni(today)= 64000  (UJI-002 + UJI-006, per tgl_bayar)
-- LaporanDao
--   riwayat tanpa filter          = 6 nota
--   riwayat kategori 'Setrika'    = 1 nota (UJI-004, walau 2 detail Setrika)
--   riwayat status 'SELESAI'      = 2 nota
--   belum diambil                 = UJI-003 lalu UJI-006 (urut estimasi)
--   pendapatan harian today-7..today:
--       today-1 -> 1 transaksi, 35100
--       today   -> 2 transaksi, 64000
-- =====================================================
