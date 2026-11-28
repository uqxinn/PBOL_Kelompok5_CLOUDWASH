# BUSINESS RULES
## Sistem Manajemen Laundry CLOUDWASH

### 1. Ketentuan Pengguna
1. Sistem memiliki dua jenis pengguna, yaitu ADMIN dan PETUGAS.
2. Setiap pengguna harus memiliki username yang unik.
3. Pengguna harus melakukan login sebelum mengakses fitur sistem.
4. Setiap pesanan dicatat oleh satu pengguna yang sedang bertugas.

### 2. Ketentuan Data Pelanggan
1. Setiap pelanggan memiliki nama dan nomor telepon.
2. Nomor telepon pelanggan harus unik.
3. Pelanggan dapat berstatus member atau non-member.
4. Pelanggan yang berstatus member memperoleh diskon sebesar 10%.
5. Pelanggan non-member tidak memperoleh diskon.

### 3. Ketentuan Kategori dan Layanan
1. Setiap layanan harus memiliki satu kategori layanan.
2. Satu kategori dapat memiliki banyak layanan.
3. Setiap layanan memiliki nama, satuan, harga, dan estimasi durasi pengerjaan.
4. Satuan layanan hanya terdiri dari KG dan PCS.
5. Harga dan durasi layanan harus bernilai lebih dari nol.
6. Data layanan yang sudah digunakan dalam transaksi tidak boleh dihapus.

### 4. Ketentuan Parfum
1. Setiap pesanan harus menggunakan satu jenis parfum.
2. Satu jenis parfum dapat digunakan pada banyak pesanan.
3. Data parfum yang sudah digunakan dalam transaksi tidak boleh dihapus.

### 5. Ketentuan Pesanan
1. Setiap pesanan harus memiliki satu pelanggan, satu petugas, dan satu jenis parfum.
2. Setiap pesanan harus memiliki minimal satu detail layanan.
3. Setiap pesanan memiliki kode nota yang unik.
4. Setiap pesanan memiliki tanggal masuk dan tanggal estimasi selesai.
5. Tanggal estimasi selesai ditentukan berdasarkan tanggal masuk ditambah durasi layanan terlama dalam pesanan.
6. Pesanan yang sudah disimpan tidak boleh diubah data transaksi utamanya secara sembarangan.
7. Setiap pesanan memiliki status pengerjaan dan status pembayaran.

### 6. Ketentuan Detail Pesanan
1. Satu pesanan dapat memiliki banyak detail layanan.
2. Satu layanan dapat digunakan dalam banyak detail pesanan.
3. Layanan yang sama tidak boleh dimasukkan lebih dari satu kali dalam satu pesanan.
4. Jumlah layanan harus lebih dari nol.
5. Untuk layanan satuan KG, berat minimal adalah 1 kg dan maksimal dua angka di belakang koma.
6. Untuk layanan satuan PCS, jumlah harus berupa bilangan bulat minimal 1.
7. Harga satuan disimpan sebagai salinan harga layanan pada saat pesanan dibuat.
8. Subtotal detail dihitung dari jumlah dikalikan harga satuan, kemudian dibulatkan menggunakan metode HALF_UP.

### 7. Ketentuan Perhitungan Pembayaran
1. Subtotal pesanan merupakan jumlah seluruh subtotal detail pesanan.
2. Pelanggan member memperoleh diskon sebesar 10% dari subtotal.
3. Pelanggan non-member memperoleh diskon sebesar 0%.
4. Nilai diskon dibulatkan menggunakan metode HALF_UP.
5. Total pembayaran dihitung dengan rumus:

   **Total = Subtotal - Diskon**

6. Nilai subtotal, diskon, dan total tidak boleh negatif.
7. Pembayaran dilakukan sekaligus dan tidak menerima pembayaran uang muka (DP).

### 8. Ketentuan Status Pesanan
1. Status awal pesanan adalah DITERIMA.
2. Urutan status pengerjaan adalah:
   - DITERIMA
   - DIPROSES
   - SELESAI
   - DIAMBIL
3. Status tidak boleh dilewati atau dikembalikan ke status sebelumnya.
4. Pesanan hanya dapat dibatalkan ketika berstatus DITERIMA dan belum lunas.
5. Pesanan berstatus BATAL tidak dapat dilanjutkan kembali.
6. Pesanan hanya dapat berstatus DIAMBIL jika pengerjaan sudah SELESAI dan pembayaran sudah LUNAS.
7. Tanggal pengambilan dicatat ketika pesanan diambil pelanggan.

### 9. Ketentuan Pembayaran
1. Status pembayaran awal adalah BELUM_LUNAS.
2. Pembayaran hanya dapat dilakukan satu kali secara penuh.
3. Setelah pembayaran berhasil, status pembayaran berubah menjadi LUNAS.
4. Pembayaran yang sudah lunas harus memiliki tanggal pembayaran dan metode pembayaran.
5. Metode pembayaran yang tersedia adalah TUNAI, TRANSFER, dan QRIS.
6. Pesanan yang belum lunas tidak boleh ditandai sebagai DIAMBIL.
7. Pesanan yang dibatalkan harus berstatus BELUM_LUNAS.

### 10. Ketentuan Integritas Data
1. Setiap tabel memiliki primary key sebagai identitas data.
2. Hubungan antartabel menggunakan foreign key.
3. Data master yang sudah digunakan dalam transaksi tidak boleh dihapus.
4. Penghapusan data yang masih memiliki hubungan dengan transaksi harus ditolak.
5. Penyimpanan data pesanan dan detail pesanan harus dilakukan dalam satu transaksi database.
6. Jika terjadi kegagalan penyimpanan, seluruh perubahan dalam transaksi harus dibatalkan (ROLLBACK).
7. Jika seluruh proses berhasil, perubahan disimpan secara permanen (COMMIT).

### 11. Ketentuan Laporan
1. Dashboard menampilkan jumlah pesanan masuk pada hari ini, tidak termasuk pesanan BATAL.
2. Antrean pengerjaan menampilkan pesanan berstatus DITERIMA dan DIPROSES.
3. Daftar laundry siap diambil menampilkan pesanan berstatus SELESAI.
4. Pendapatan harian dihitung dari transaksi berstatus LUNAS berdasarkan tanggal pembayaran.
5. Riwayat pesanan dapat difilter berdasarkan tanggal masuk, status pesanan, dan kategori layanan.
6. Filter kategori layanan tidak boleh menyebabkan satu pesanan muncul berulang kali.
7. Laporan laundry belum diambil menampilkan pesanan berstatus SELESAI.
8. Laporan pendapatan harian dikelompokkan berdasarkan tanggal pembayaran.
9. Laporan dapat diekspor dalam format CSV.

---

**Dokumen:** Business Rules CLOUDWASH  
**Kelompok:** PBOL Kelompok 5  
**Peran:** A2 – System Analyst dan Database Engineer