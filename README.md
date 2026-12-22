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

### Hari 4 - Transaksi servis (commit `hari-4`)
- `dao.ServisDao`: satu transaksi JDBC (`setAutoCommit(false)`, `commit`, `rollback`) yang menyimpan nomor nota
  otomatis (`SRV-yyyyMMdd-001`), header `servis`, seluruh baris `detail_servis`, dan mengurangi stok sparepart.
  Bila satu langkah gagal, semuanya dibatalkan. Termasuk `perbaruiStatus` (SELESAI/BATAL; BATAL mengembalikan
  stok dalam transaksi yang sama), pencarian gabungan (kata, status, rentang tanggal), dan pemuatan nota beserta detail.
- `service.ServisService`: aturan bisnis sebelum menyimpan: minimal satu item, total unit tidak melebihi
  `pelanggan.getBatasItem()` (Reguler 5, Member 10), dan stok sparepart cukup. Selesaikan dan batalkan nota
  hanya untuk status DIPROSES.
- Polymorphism pada perhitungan: `DetailServis` menghitung subtotal lewat `item.hitungBiaya()`, `Servis.getDiskon()`
  lewat `pelanggan.getPersenDiskon()`, stok lewat `item.isMemakaiStok()`, tanpa `instanceof` atau `if jenis`.
- `view.FormServis` (master-detail): tab **Nota Servis Baru** (pilih pelanggan, no. polisi, keluhan, tambah/hapus item,
  ringkasan total, diskon, total bayar) dan tab **Daftar Servis** (filter, detail nota, Selesaikan, Batalkan).
- Pengujian: `ServisServiceTest` (simpan header+detail+stok, diskon member, batas item, stok kurang,
  rollback di tengah transaksi, batal mengembalikan stok, selesai, filter gabungan).
- Menu utama mendapat tombol **Transaksi Servis**.

### Hari 5 - Laporan, pengujian, perapian (commit `hari-5`)
- `dao.LaporanDao`: query rekap L2 dengan JOIN 3 tabel (`servis`, `pelanggan`, `detail_servis`),
  `COUNT(DISTINCT)`, `SUM`, `GROUP BY`; diskon diambil lewat subquery agar tidak terhitung ganda.
- `report.PdfLaporan` (OpenPDF): **L1** nota servis per nomor transaksi dan **L2** rekap per pelanggan pada
  rentang tanggal (nota BATAL tidak dihitung), lengkap dengan baris total.
- `view.PreviewDialog` (Apache PDFBox): preview PDF di dalam aplikasi, tombol **Simpan PDF** dan **Cetak** ke printer.
- `view.FormLaporan`: cari nota per nomor (L1) dan rekap per periode (L2); tombol **Cetak Nota** juga ada di Daftar Servis.
- Refactoring: (1) query daftar nota N+1 diganti satu query `IN (...)`; (2) method `aksi()` yang terduplikasi
  di tiga form dipusatkan menjadi `UiUtil.tombol()`.
- Pengujian: 29 uji (`ModelTest`, `PelangganDaoTest`, `ItemServisDaoTest`, `ServisServiceTest`, `LaporanTest`).
- Dokumen: `docs/Template-Pengerjaan-UAS-PBO-202553069.docx`, `docs/screenshots/`, `docs/laporan/` (contoh PDF L1 dan L2).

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

## Struktur package

```
mybengkel
 |- Main                  titik masuk (GUI atau --demo)
 |- model                 Pelanggan, Reguler, Member, ItemServis, Jasa, Sparepart,
 |                        Petugas, Servis, DetailServis, StatusServis, *Factory
 |- dao                   Dao<T>, PelangganDao, ItemServisDao, ServisDao, PetugasDao, LaporanDao
 |- service               ServisService (aturan bisnis transaksi)
 |- view                  LoginForm, MenuUtama, FormPelanggan, FormItem, FormServis,
 |                        FormLaporan, PreviewDialog, UiUtil   (tanpa SQL)
 |- report                PdfLaporan (OpenPDF), RekapPelanggan
 `- util                  Koneksi, HashUtil, Rupiah, PesanError, *Exception
```
