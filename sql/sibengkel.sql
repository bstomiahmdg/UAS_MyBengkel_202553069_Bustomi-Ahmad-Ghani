-- SIBengkel (NIM 202553069 -> varian 9: Bengkel Servis Motor)
-- Microsoft SQL Server (diuji pada sintaks T-SQL; jalankan di SSMS: File > Open > Execute / F5)
-- Script membuat ulang database 'sibengkel' beserta 5 tabel dan data contoh.
USE master;
GO
IF DB_ID('sibengkel') IS NOT NULL
BEGIN
    ALTER DATABASE sibengkel SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE sibengkel;
END
GO
CREATE DATABASE sibengkel;
GO
USE sibengkel;
GO

CREATE TABLE petugas (
    id         INT IDENTITY(1,1) PRIMARY KEY,
    username   NVARCHAR(30) NOT NULL UNIQUE,
    [password] VARCHAR(64)  NOT NULL,              -- SHA-256 hex
    nama       NVARCHAR(60) NOT NULL
);
GO

CREATE TABLE pelanggan (
    id        INT IDENTITY(1,1) PRIMARY KEY,
    nama      NVARCHAR(60)  NOT NULL,
    no_hp     VARCHAR(16)   NOT NULL UNIQUE,
    jenis     VARCHAR(10)   NOT NULL CHECK (jenis IN ('REGULER','MEMBER')),
    alamat    NVARCHAR(120) NULL,                  -- khusus REGULER
    no_member VARCHAR(12)   NULL                   -- khusus MEMBER
);
GO
-- UNIQUE yang mengizinkan banyak NULL (SQL Server hanya mengizinkan satu NULL pada UNIQUE biasa)
CREATE UNIQUE INDEX ux_pelanggan_no_member ON pelanggan(no_member) WHERE no_member IS NOT NULL;
GO

CREATE TABLE item_servis (
    id             INT IDENTITY(1,1) PRIMARY KEY,
    kode           VARCHAR(20)  NOT NULL UNIQUE,
    nama           NVARCHAR(80) NOT NULL,
    jenis          VARCHAR(10)  NOT NULL CHECK (jenis IN ('JASA','SPAREPART')),
    harga          INT          NOT NULL CHECK (harga > 0),
    stok           INT          NOT NULL DEFAULT 0 CHECK (stok >= 0),
    merk           NVARCHAR(40) NULL,              -- khusus SPAREPART
    estimasi_menit INT          NULL               -- khusus JASA
);
GO

CREATE TABLE servis (
    id           INT IDENTITY(1,1) PRIMARY KEY,
    no_servis    VARCHAR(20)  NOT NULL UNIQUE,
    tanggal      DATE         NOT NULL,
    pelanggan_id INT          NOT NULL,
    petugas_id   INT          NOT NULL,
    no_polisi    VARCHAR(12)  NOT NULL,
    keluhan      NVARCHAR(160) NULL,
    status       VARCHAR(10)  NOT NULL DEFAULT 'DIPROSES' CHECK (status IN ('DIPROSES','SELESAI','BATAL')),
    tgl_selesai  DATE         NULL,
    total_biaya  BIGINT       NOT NULL DEFAULT 0,
    diskon       BIGINT       NOT NULL DEFAULT 0,
    total_bayar  BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT fk_servis_pelanggan FOREIGN KEY (pelanggan_id) REFERENCES pelanggan(id),
    CONSTRAINT fk_servis_petugas   FOREIGN KEY (petugas_id)   REFERENCES petugas(id)
);
GO

CREATE TABLE detail_servis (
    id           INT IDENTITY(1,1) PRIMARY KEY,
    servis_id    INT    NOT NULL,
    item_id      INT    NOT NULL,
    jumlah       INT    NOT NULL CHECK (jumlah > 0),
    harga_satuan BIGINT NOT NULL,
    subtotal     BIGINT NOT NULL,
    CONSTRAINT fk_detail_servis FOREIGN KEY (servis_id) REFERENCES servis(id) ON DELETE CASCADE,
    CONSTRAINT fk_detail_item   FOREIGN KEY (item_id)   REFERENCES item_servis(id)
);
GO

-- ===================== DATA CONTOH =====================
-- Password: admin123 dan kasir123 (SHA-256 huruf kecil, sama dengan HashUtil di Java)
INSERT INTO petugas (username, [password], nama) VALUES
 ('admin', LOWER(CONVERT(VARCHAR(64), HASHBYTES('SHA2_256', 'admin123'), 2)), 'Admin Bengkel'),
 ('kasir', LOWER(CONVERT(VARCHAR(64), HASHBYTES('SHA2_256', 'kasir123'), 2)), 'Kasir Bengkel');
GO

INSERT INTO pelanggan (nama, no_hp, jenis, alamat, no_member) VALUES
 ('Budi Santoso',   '081234567890', 'REGULER', 'Jl. Sunan Muria No. 1, Kudus', NULL),
 ('Dewi Lestari',   '081298765432', 'REGULER', 'Jl. Ahmad Yani No. 12, Kudus', NULL),
 ('Rudi Hartono',   '085711223344', 'REGULER', NULL, NULL),
 ('Siti Aminah',    '082345678901', 'MEMBER',  NULL, 'MBR-001'),
 ('Agus Prasetyo',  '087855667788', 'MEMBER',  NULL, 'MBR-002'),
 ('Fitri Handayani','081355998877', 'MEMBER',  NULL, 'MBR-003');
GO

INSERT INTO item_servis (kode, nama, jenis, harga, stok, merk, estimasi_menit) VALUES
 ('JS-001', 'Ganti oli',         'JASA', 20000, 0, NULL, 15),
 ('JS-002', 'Servis ringan',     'JASA', 50000, 0, NULL, 60),
 ('JS-003', 'Tune up',           'JASA', 80000, 0, NULL, 90),
 ('JS-004', 'Ganti kampas rem',  'JASA', 25000, 0, NULL, 30),
 ('JS-005', 'Bongkar mesin',     'JASA', 250000, 0, NULL, 360),
 ('SP-001', 'Oli mesin 1 liter', 'SPAREPART', 55000, 40, 'Yamalube', NULL),
 ('SP-002', 'Kampas rem depan',  'SPAREPART', 45000, 20, 'Honda', NULL),
 ('SP-003', 'Busi',              'SPAREPART', 25000, 30, 'NGK', NULL),
 ('SP-004', 'Filter udara',      'SPAREPART', 40000, 15, 'Honda', NULL),
 ('SP-005', 'Rantai dan gir set','SPAREPART', 220000, 8, 'SSS', NULL);
GO

-- 3 transaksi contoh (sparepart = (harga+5000)*jumlah)
-- Servis 1: Budi (REGULER, diskon 0%) -> SELESAI
INSERT INTO servis (no_servis, tanggal, pelanggan_id, petugas_id, no_polisi, keluhan, status, tgl_selesai, total_biaya, diskon, total_bayar)
VALUES ('SRV-20261201-001', '2026-12-01', 1, 1, 'K 1234 AB', 'Ganti oli rutin', 'SELESAI', '2026-12-01', 80000, 0, 80000);
INSERT INTO detail_servis (servis_id, item_id, jumlah, harga_satuan, subtotal) VALUES
 (1, 1, 1, 20000, 20000), (1, 6, 1, 55000, 60000);
-- Servis 2: Siti (MEMBER, diskon 10%) -> SELESAI
INSERT INTO servis (no_servis, tanggal, pelanggan_id, petugas_id, no_polisi, keluhan, status, tgl_selesai, total_biaya, diskon, total_bayar)
VALUES ('SRV-20261203-001', '2026-12-03', 4, 1, 'K 5678 CD', 'Rem blong', 'SELESAI', '2026-12-03', 125000, 12500, 112500);
INSERT INTO detail_servis (servis_id, item_id, jumlah, harga_satuan, subtotal) VALUES
 (2, 4, 1, 25000, 25000), (2, 7, 2, 45000, 100000);
-- Servis 3: Agus (MEMBER) -> masih DIPROSES
INSERT INTO servis (no_servis, tanggal, pelanggan_id, petugas_id, no_polisi, keluhan, status, tgl_selesai, total_biaya, diskon, total_bayar)
VALUES ('SRV-20261205-001', '2026-12-05', 5, 2, 'K 9012 EF', 'Mesin brebet', 'DIPROSES', NULL, 160000, 16000, 144000);
INSERT INTO detail_servis (servis_id, item_id, jumlah, harga_satuan, subtotal) VALUES
 (3, 3, 1, 80000, 80000), (3, 8, 2, 25000, 60000), (3, 1, 1, 20000, 20000);
-- stok disesuaikan dengan servis contoh (SP-001 -1, SP-002 -2, SP-003 -2)
UPDATE item_servis SET stok = stok - 1 WHERE kode = 'SP-001';
UPDATE item_servis SET stok = stok - 2 WHERE kode = 'SP-002';
UPDATE item_servis SET stok = stok - 2 WHERE kode = 'SP-003';
GO

-- buat login khusus lewat New Query di SSMS
CREATE LOGIN sibengkel_app WITH PASSWORD = 'Sibengkel#2026', CHECK_POLICY = OFF;
USE sibengkel;
CREATE USER sibengkel_app FOR LOGIN sibengkel_app;
ALTER ROLE db_owner ADD MEMBER sibengkel_app;