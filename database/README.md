# Database CLOUDWASH (PostgreSQL 14+)

| File | Isi |
|---|---|
| `schema.sql` | 7 tabel, PK, FK `ON DELETE RESTRICT`, UNIQUE, CHECK, trigger PCS, index |
| `seed.sql` | Data awal: 2 user (ADMIN, PETUGAS), 10 kategori, 10 parfum, 10 pelanggan, 11 layanan |
| `uji_transaksi.sql` | 6 nota uji (`UJI-xxx`) untuk menguji DashboardDao & LaporanDao |
| `uji_constraint.sql` | 14 pelanggaran aturan bisnis; semuanya harus ERROR lalu di-ROLLBACK |
| `business_rules.md` | Aturan bisnis |

## Setup dari nol

```bash
createdb -U postgres db_laundry_pbol
psql -U postgres -d db_laundry_pbol -v ON_ERROR_STOP=1 -f database/schema.sql
psql -U postgres -d db_laundry_pbol -v ON_ERROR_STOP=1 -f database/seed.sql
cp db.properties.example db.properties   # isi password lokal, JANGAN di-commit
```

`schema.sql` dan `seed.sql` aman dijalankan ulang dan **tidak menghapus data**:
tabel/index memakai `IF NOT EXISTS`, fungsi/trigger memakai `CREATE OR REPLACE`,
dan seed memakai `ON CONFLICT DO NOTHING`. Karena itu tabel yang sudah ada
tidak diubah; constraint baru hanya berlaku pada database yang dibuat dari nol.

## Pengujian

```bash
psql -U postgres -d db_laundry_pbol -v ON_ERROR_STOP=1 -f database/uji_transaksi.sql
psql -U postgres -d db_laundry_pbol -f database/uji_constraint.sql
```

Lalu jalankan `laundry.config.TestConnection` dan `laundry.dao.TestDao`
(driver `postgresql-42.x.jar` harus ada di classpath). `TestDao` harus
mencetak `Semua pengujian DAO LULUS`.

Sebaiknya jalankan data uji di database terpisah (misalnya `db_laundry_pbol_uji`).
Untuk membersihkan data uji sebelum demo, buat ulang database secara manual
(`dropdb` lalu `createdb`) kemudian jalankan `schema.sql` + `seed.sql`;
skrip SQL di folder ini sengaja tidak pernah menghapus data.

## Akun awal

| Username | Password | Role |
|---|---|---|
| admin | Admin123! | ADMIN |
| petugas | Petugas123! | PETUGAS |

Password disimpan sebagai SHA-256 hex huruf kecil.
