# MyBengkel (NIM 202553069) - Snapshot Hari 1 dan 2

Isi: model OOP, Class Diagram + ERD (`docs/`), script SQL 5 tabel + data contoh, Koneksi (`db.properties`),
`Dao<T>`, `PelangganDao`, login, menu utama, dan form CRUD Pelanggan.

## Menjalankan (SQL Server / SSMS)
1. Buka `sql/sibengkel_sqlserver.sql` di SSMS lalu Execute (F5). Cek: `SELECT * FROM sibengkel.dbo.petugas;`
2. Isi `src/main/resources/db.properties` (user, password SQL Server; jangan biarkan `GANTI_PASSWORD_ANDA`).
3. `mvn clean package` lalu `java -jar target/mybengkel.jar`  (demo konsol Hari 1: tambahkan `--demo`).
4. Login aplikasi: `admin` / `admin123`.
