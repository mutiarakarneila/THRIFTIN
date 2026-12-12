-- Migrasi untuk basis data thriftin yang SUDAH ada (dibuat sebelum fitur jasa pengiriman).
-- Menambah kolom berat dan ongkos kirim pada tabel pesanan tanpa menghapus data lama.
-- Pesanan lama tetap valid: berat_gram dan ongkir bernilai 0 (total lama sudah benar).
-- Jalankan sekali lewat phpMyAdmin (tab SQL). Bila basis data dibuat ulang dengan thriftin.sql, tidak perlu.

USE thriftin;

ALTER TABLE pesanan
  ADD COLUMN berat_gram INT NOT NULL DEFAULT 0 AFTER kurir,
  ADD COLUMN ongkir BIGINT NOT NULL DEFAULT 0 AFTER berat_gram;
