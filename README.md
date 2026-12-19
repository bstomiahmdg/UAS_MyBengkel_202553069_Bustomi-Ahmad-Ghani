# MyBengkel (NIM 202553069) - Snapshot Hari 1 sampai 3

Hari 1: model OOP, Class Diagram, ERD, demo polymorphism (`--demo`).
Hari 2: script SQL 5 tabel, Koneksi, Dao<T>, PelangganDao, login, menu, CRUD Pelanggan.
Hari 3: ItemServisDao dan form Data Item Servis (CRUD, validasi, cek kode duplikat, cari + filter jenis).

## Menjalankan (SQL Server / SSMS)
1. Buka `sql/sibengkel_sqlserver.sql` di SSMS lalu Execute (F5). Cek: `SELECT * FROM sibengkel.dbo.petugas;`
2. Pastikan login SQL Server ada (lihat di bawah), lalu sesuaikan `src/main/resources/db.properties`
   (`db.user`, `db.password`). Aplikasi membaca salinan di `target/`, jadi BUILD ULANG setiap file ini diubah.
3. `mvn clean package` lalu `java -jar target/mybengkel.jar`.
4. Login aplikasi: `admin` / `admin123`.

Login SQL Server (jalankan di SSMS SETELAH script database, mode SQL Server and Windows Authentication aktif):
```sql
CREATE LOGIN sibengkel_app WITH PASSWORD = 'Sibengkel#2026', CHECK_POLICY = OFF;
USE sibengkel;
CREATE USER sibengkel_app FOR LOGIN sibengkel_app;
ALTER ROLE db_owner ADD MEMBER sibengkel_app;
```
