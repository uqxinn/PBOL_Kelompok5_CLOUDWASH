# Checklist Pengujian CLOUDWASH

## Persiapan

1. Pastikan `db.properties` menunjuk ke database yang benar.
2. Jalankan `schema.sql` dan data seed.
3. Pastikan tersedia pelanggan member, pelanggan non-member, parfum, kategori,
   dan layanan `Cuci Setrika` (KG, Rp7.000, 2 hari) serta `Bed Cover`
   (PCS, Rp25.000, 3 hari).

## Pengujian service pesanan

- Masukkan jumlah KG `0,5`: harus ditolak karena minimal 1.
- Masukkan jumlah PCS `1,5`: harus ditolak karena PCS harus bilangan bulat.
- Simpan pesanan tanpa detail layanan: harus ditolak.
- Member, 3,5 KG Cuci Setrika + 1 PCS Bed Cover:
  subtotal `Rp49.500`, diskon `Rp4.950`, total `Rp44.550`, estimasi 1 Des 2026.
- Non-member dengan detail yang sama: total `Rp49.500`.
- Tambahkan layanan yang sama dua kali: harus ditolak.
- Ubah harga layanan setelah nota tersimpan: nota lama tetap memakai harga pada detail.

## Pengujian DAO transaksi

Panggil `PesananDao.simpanDenganDetailGagal(pesanan)`. Method ini sengaja
memasukkan `layanan_id` yang tidak valid. Setelah exception muncul, cek database:

```sql
SELECT * FROM pesanan WHERE kode_nota = 'kode-uji';
```

Header tidak boleh ada karena transaksi sudah di-rollback.

## Pengujian foreign key

Coba hapus layanan yang sudah dipakai detail pesanan. Aplikasi harus menampilkan:

`Data sudah dipakai di transaksi, tidak bisa dihapus`
