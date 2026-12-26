-- Perbaikan struktur database audit_db, 26 Desember 2026.
-- Untuk database yang SUDAH ada. Jalankan satu kali, dan backup dulu.
-- Database baru cukup mengimpor audit_db.sql, karena perubahannya sudah termasuk.
-- Kalau sudah ada data ganda di audit_visit, movement, atau resep, hapus dulu data gandanya.

-- Kolom outlet untuk audit per outlet
ALTER TABLE receiving ADD outlet_id INT(11) NULL,
  ADD CONSTRAINT fk_receiving_outlet FOREIGN KEY (outlet_id) REFERENCES outlet (outlet_id) ON UPDATE CASCADE;
ALTER TABLE sales ADD outlet_id INT(11) NULL,
  ADD CONSTRAINT fk_sales_outlet FOREIGN KEY (outlet_id) REFERENCES outlet (outlet_id) ON UPDATE CASCADE;

-- Nama role tidak boleh sama
ALTER TABLE roles ADD UNIQUE KEY uq_role_name (role_name);

-- Hitung ulang waste resep
UPDATE resep SET waste = (initial_weight - final_weight) / initial_weight * 100
WHERE initial_weight > 0;

-- Perbaiki Extended Cost lama yang tersimpan 0
UPDATE receiving SET extended_cost = qty_shipped * unit_cost
WHERE extended_cost = 0 AND qty_invoiced = 0;

-- Tolak data ganda
ALTER TABLE audit_visit ADD UNIQUE KEY uq_audit (outlet_id, item_number, periode_bulan);
ALTER TABLE movement ADD UNIQUE KEY uq_movement (item_id, outlet_id, start_date, end_date, remark);
ALTER TABLE resep ADD UNIQUE KEY uq_resep (item_resep_code, item_id);

-- Nama outlet boleh lebih dari 20 huruf
ALTER TABLE receiving MODIFY outlet VARCHAR(100) NOT NULL;

-- Isi outlet untuk data lama, supaya ikut terhitung di audit.
-- Receiving yang nama outletnya sama dengan menu Outlets terisi otomatis:
UPDATE receiving r JOIN outlet o ON o.outlet_name = r.outlet COLLATE utf8mb4_general_ci
SET r.outlet_id = o.outlet_id WHERE r.outlet_id IS NULL;

-- Sisanya diisi manual. Hapus tanda -- dan ganti angka 1 dengan outlet_id yang benar:
-- UPDATE receiving SET outlet_id = 1 WHERE outlet = 'SHLMP';
-- UPDATE sales SET outlet_id = 1 WHERE outlet_id IS NULL;
