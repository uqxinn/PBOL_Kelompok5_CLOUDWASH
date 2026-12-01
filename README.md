# PBOL_Kelompok5_CLOUDWASH

CLOUDWASH adalah aplikasi desktop sistem manajemen laundry berbasis Java Swing dan JDBC.

## Status fitur


| Bagian | Status saat README ditulis |
| --- | --- |
| Skema 7 tabel dan data contoh | File SQL tersedia |
| Backend Kategori Layanan, Parfum, Layanan, Pelanggan | Kode tersedia |
| Backend pesanan, status, pembayaran, dashboard, laporan | Kode tersedia |
| Halaman Dashboard | Statistik dan pesanan terbaru dibaca dari database |
| Halaman Kategori Layanan dan Parfum | Tambah, ubah, hapus, dan pencarian terhubung ke database |
| Halaman Pelanggan, Layanan, Pesanan, Status, Laporan | Kode tersedia |

## Kebutuhan

- JDK 17 atau lebih baru
- IntelliJ IDEA
- PostgreSQL 14 atau lebih baru
- Driver JDBC PostgreSQL `lib/postgresql-42.7.14.jar`

## Menyiapkan database

1. Masuk sebagai superuser PostgreSQL (misalnya `psql -U postgres`), lalu buat
   user dan database. Ganti passwordnya.

```sql
CREATE USER cloudwash WITH PASSWORD 'passwordLokalmu';
CREATE DATABASE db_laundry_pbol OWNER cloudwash;
```

2. Jalankan skema dan data contoh memakai user `cloudwash`:

```
psql -U cloudwash -d db_laundry_pbol -f database/schema.sql
psql -U cloudwash -d db_laundry_pbol -f database/seed.sql
```

`seed.sql` hanya dijalankan satu kali pada database yang masih kosong.

## Konfigurasi koneksi

Salin `db.properties.example` menjadi `db.properties` di folder utama proyek,
lalu isi password lokal. File ini tidak boleh di-commit.

## Menjalankan aplikasi

1. Buka folder proyek di IntelliJ IDEA.
2. Pilih SDK JDK 17 atau lebih baru.
3. Klik kanan `src`, pilih **Mark Directory as > Sources Root**.
4. Klik kanan file `.jar` di `lib/`, pilih **Add as Library**.
5. Jalankan `src/laundry/Main.java`. Working directory harus folder utama proyek.

## Akun contoh

Akun ini hanya data contoh dari `seed.sql`.

| Role | Username | Password |
| --- | --- | --- |
| Admin | admin | Admin123! |
| Petugas | petugas | Petugas123! |

## Struktur folder

```
src/laundry/
  Main.java     titik awal aplikasi
  config/       koneksi database
  model/        entitas dan enum
  dao/          akses database (SQL)
  service/      aturan bisnis
  exception/    custom exception
  util/         format dan ekspor CSV
  view/         tampilan Swing
database/       schema.sql, seed.sql, ERD, aturan bisnis
lib/            driver JDBC
```

Alur yang dituju: View -> Service -> DAO -> Database.

## Anggota

| Kode | Nama | Nim | Role |
| --- | --- | --- | --- |
| A1 | Dian Indriani |251402040| Project Manager, Backend |
| A2 | Quinsha Ilmi Azzahra |251402137| System Analyst, Database Engineer |
| A3 | Indah Ayu Gemilang |251402087| Backend, Quality Assurance |
| A4 | Jihan Fadhillah |251402098| Frontend, UI/UX |
| A5 | Keizya Azalea Azka |251402131| Frontend |


## Task Board Kelompok
Link Task Board (Notion Public): https://heathered-impulse-596.notion.site/CLOUDWASH-S-BOARD-bdea665899a183c2b542818369a5babf
