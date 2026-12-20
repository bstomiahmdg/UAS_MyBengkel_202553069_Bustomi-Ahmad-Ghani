# MyBengkel - Sistem Informasi Bengkel Servis Motor

UAS Praktek Pemrograman Berorientasi Objek (SOB213), Universitas Muria Kudus.
NIM **202553069** -> digit akhir **9** -> varian **Bengkel servis motor**.

| Pola soal | Varian ini |
|---|---|
| Hierarki aktor | `Pelanggan` (abstract) -> `Reguler`, `Member` (diskon) |
| Hierarki objek | `ItemServis` (abstract) -> `Jasa`, `Sparepart` |
| Transaksi | `Servis` + `DetailServis` |

Teknologi: Java 17, Swing, JDBC murni (tanpa ORM), SQL Server (alternatif MySQL), Maven, JUnit 5.

## Aturan bisnis (di-override per subclass)

| Class | Batas unit per nota | Diskon | Biaya per unit | Garansi |
|---|---|---|---|---|
| Reguler | 5 | 0% | - | - |
| Member | 10 | 10% | - | - |
| Jasa | - | - | tarif x jumlah (tanpa stok) | 7 hari |
| Sparepart | - | - | (harga + ongkos pasang Rp5.000) x jumlah (mengurangi stok) | 30 hari |

## Keterangan per hari

### Hari 1 - Rancangan dan model OOP (commit `hari-1`)
- Setup proyek Maven (`pom.xml`, Java 17) dan repositori Git.
- Rancangan: Class Diagram, diagram layer, dan ERD 5 tabel di folder `docs/`.
- Package `model`: `Pelanggan`/`Reguler`/`Member`, `ItemServis`/`Jasa`/`Sparepart`, `Petugas`,
  `Servis`, `DetailServis`, `StatusServis`, serta `PelangganFactory` dan `ItemServisFactory`.
- Konsep OOP: constructor kosong dan berparameter, overloading (`hitungBiaya(int)` dan
  `hitungBiaya(int, int)`), encapsulation dengan validasi di setter, inheritance dengan `super(...)`,
  polymorphism (override `getPersenDiskon`, `getBatasItem`, `hitungBiaya`, `isMemakaiStok`).
- Relasi: Petugas-Servis association, Servis-Pelanggan aggregation, Servis-DetailServis composition.
- Demo konsol polymorphism: `java -jar target/mybengkel.jar --demo`.

### Hari 2 - Database, koneksi, login, CRUD Pelanggan (commit `hari-2`)
- Script SQL 5 tabel (`petugas`, `pelanggan`, `item_servis`, `servis`, `detail_servis`) beserta data contoh
  di `sql/sibengkel_sqlserver.sql` (versi MySQL: `sql/sibengkel_mysql.sql`).
- `util.Koneksi`: satu-satunya pembuka koneksi JDBC, konfigurasi dari `db.properties`.
- `dao.Dao<T>` (interface CRUD generik), `PelangganDao` (PreparedStatement, try-with-resources,
  cek duplikat no. HP / no. member, pencarian dengan overloading `cari(kata)` dan `cari(kata, jenis)`),
  `PetugasDao` (login dengan password SHA-256).
- Tampilan: `LoginForm`, `MenuUtama`, `FormPelanggan` (tambah, ubah, hapus, cari, filter jenis).
- Penanganan kesalahan: `PesanError` mengubah exception teknis menjadi pesan yang mudah dipahami.

### Hari 3 - CRUD Item Servis (commit `hari-3`)
- `dao.ItemServisDao`: simpan, ubah, hapus, cari kode/nama dengan filter jenis (overloading),
  cek kode duplikat, pemetaan JASA/SPAREPART lewat `ItemServisFactory`.
- `view.FormItem`: CRUD Jasa dan Sparepart; kolom stok otomatis nonaktif untuk Jasa;
  kolom khusus berganti antara "Estimasi (menit)" dan "Merk".
- Validasi: kode wajib dan berformat benar, nama wajib, harga angka lebih dari 0, stok angka tidak negatif.
- Pengujian: `ItemServisDaoTest` (simpan, kode duplikat, pencarian, ubah, hapus).
- Menu utama mendapat tombol **Data Item Servis**.

### Hari 4 - Transaksi servis (commit `hari-4`) - belum dikerjakan
- Rencana: `ServisDao` dengan transaksi JDBC (commit dan rollback), `ServisService` untuk aturan bisnis
  (batas unit, stok cukup), form transaksi master-detail, serta Selesai dan Batal (stok dikembalikan).

### Hari 5 - Laporan, pengujian, perapian (commit `hari-5`) - belum dikerjakan
- Rencana: laporan L1 (nota per nomor) dan L2 (rekap per periode) berupa PDF, uji integrasi,
  refactoring, dan dokumen akhir.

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
