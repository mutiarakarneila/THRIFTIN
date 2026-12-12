-- Skrip basis data Thriftin. Jalankan lewat phpMyAdmin (tab SQL atau Import), bukan di terminal Java.
-- Sandi contoh kedua akun adalah 123456, disimpan sebagai hash SHA-256 (sama dengan LayananAkun.hash).
-- Catatan: skrip ini menghapus basis data thriftin lama bila ada, lalu membuatnya ulang.

DROP DATABASE IF EXISTS thriftin;
CREATE DATABASE thriftin DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE thriftin;

CREATE TABLE pengguna (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(30) NOT NULL UNIQUE,
  nama VARCHAR(60) NOT NULL,
  peran VARCHAR(10) NOT NULL,
  hash_sandi CHAR(64) NOT NULL
);

CREATE TABLE produk (
  id INT AUTO_INCREMENT PRIMARY KEY,
  id_penjual INT NOT NULL,
  nama VARCHAR(80) NOT NULL,
  kategori VARCHAR(20) NOT NULL,
  ukuran VARCHAR(10) NOT NULL,
  kondisi VARCHAR(20) NOT NULL,
  harga BIGINT NOT NULL,
  stok INT NOT NULL DEFAULT 1,
  deskripsi VARCHAR(255) NOT NULL DEFAULT '',
  foto VARCHAR(100) NOT NULL DEFAULT '',
  CONSTRAINT fk_produk_penjual FOREIGN KEY (id_penjual) REFERENCES pengguna(id)
);

CREATE TABLE pesanan (
  id INT AUTO_INCREMENT PRIMARY KEY,
  id_pembeli INT NOT NULL,
  id_penjual INT NOT NULL,
  penerima VARCHAR(60) NOT NULL,
  alamat VARCHAR(255) NOT NULL,
  tanggal DATETIME NOT NULL,
  metode VARCHAR(40) NOT NULL,
  biaya_tambahan BIGINT NOT NULL DEFAULT 0,
  kurir VARCHAR(20) NOT NULL DEFAULT '',
  berat_gram INT NOT NULL DEFAULT 0,
  ongkir BIGINT NOT NULL DEFAULT 0,
  total BIGINT NOT NULL,
  status VARCHAR(10) NOT NULL DEFAULT 'DIPROSES',
  no_resi VARCHAR(40) NOT NULL DEFAULT '',
  CONSTRAINT fk_pesanan_pembeli FOREIGN KEY (id_pembeli) REFERENCES pengguna(id),
  CONSTRAINT fk_pesanan_penjual FOREIGN KEY (id_penjual) REFERENCES pengguna(id)
);

CREATE TABLE detail_pesanan (
  id INT AUTO_INCREMENT PRIMARY KEY,
  id_pesanan INT NOT NULL,
  id_produk INT NOT NULL,
  nama_produk VARCHAR(80) NOT NULL,
  jumlah INT NOT NULL,
  harga_satuan BIGINT NOT NULL,
  CONSTRAINT fk_detail_pesanan FOREIGN KEY (id_pesanan) REFERENCES pesanan(id),
  CONSTRAINT fk_detail_produk FOREIGN KEY (id_produk) REFERENCES produk(id)
);

INSERT INTO pengguna (username, nama, peran, hash_sandi) VALUES
('lala_thrift', 'Lala Preloved', 'PENJUAL', SHA2('123456', 256)),
('budi', 'Budi Santoso', 'PEMBELI', SHA2('123456', 256));

INSERT INTO produk (id_penjual, nama, kategori, ukuran, kondisi, harga, stok, deskripsi, foto) VALUES
(1, 'Jaket denim vintage Levis', 'Jaket', 'L', 'SANGAT_BAIK', 185000, 1, 'Denim tebal, kancing lengkap, warna pudar alami.', 'contoh_jaket_denim.jpg'),
(1, 'Kemeja flanel kotak merah', 'Atasan', 'M', 'BAIK', 65000, 1, 'Flanel lembut, tanpa sobek.', 'contoh_kemeja_flanel.jpg'),
(1, 'Celana cargo army', 'Bawahan', 'L', 'BAIK', 90000, 1, 'Saku enam, ukuran pinggang 33.', 'contoh_celana_cargo.jpg'),
(1, 'Kaos band Nirvana 90an', 'Atasan', 'L', 'CUKUP', 120000, 1, 'Sablon retak halus, kain masih tebal.', 'contoh_kaos_nirvana.jpg'),
(1, 'Sepatu Converse Chuck Taylor', 'Sepatu', '42', 'BAIK', 210000, 1, 'Sol masih tebal, tali baru.', 'contoh_sepatu_converse.jpg'),
(1, 'Tas selempang kulit sintetis', 'Tas', 'All', 'SANGAT_BAIK', 75000, 1, 'Resleting lancar, dua sekat.', 'contoh_tas_selempang.jpg'),
(1, 'Sweater rajut krem', 'Atasan', 'M', 'BARU_DENGAN_LABEL', 95000, 2, 'Belum pernah dipakai, label masih ada.', 'contoh_sweater_rajut.jpg'),
(1, 'Topi baseball hitam polos', 'Aksesori', 'All', 'BAIK', 35000, 3, 'Tali belakang bisa diatur.', 'contoh_topi_baseball.jpg'),
(1, 'Rok plisket hijau sage', 'Bawahan', 'S', 'SANGAT_BAIK', 70000, 1, 'Panjang selutut, karet pinggang.', 'contoh_rok_plisket.jpg'),
(1, 'Jaket bomber olive', 'Jaket', 'M', 'BAIK', 150000, 1, 'Lapisan dalam oranye, zipper lancar.', 'contoh_jaket_bomber.jpg');
