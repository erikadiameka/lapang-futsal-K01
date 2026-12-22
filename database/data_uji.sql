USE db_futsal;

-- Password default: admin123 dan petugas123 (sudah di-hash SHA-256)
INSERT INTO pengguna (username, password_hash, nama_lengkap, role) VALUES
('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Administrator Utama', 'ADMIN'),
('petugas1', 'c65a6e6d687b56a9205b6d85a9881014252512080a4b6d85a988101425251208', 'Petugas Lapangan', 'PETUGAS')
ON DUPLICATE KEY UPDATE username = username;

INSERT INTO pelanggan (nama_pelanggan, no_hp) VALUES
('Budi Santoso', '081234567890'),
('Tim Garuda FC', '082198765432'),
('Rizky Pratama', '085211223344')
ON DUPLICATE KEY UPDATE no_hp = no_hp;

INSERT INTO lapangan (nama_lapangan, jenis_rumput) VALUES
('Lapangan A', 'Sintetis'),
('Lapangan B', 'Vinyl'),
('Lapangan C', 'Matras')
ON DUPLICATE KEY UPDATE nama_lapangan = nama_lapangan;

INSERT INTO tarif (id_lapangan, jenis_sesi, harga_per_jam) VALUES
(1, 'SIANG', 100000), (1, 'MALAM', 150000),
(2, 'SIANG', 120000), (2, 'MALAM', 175000),
(3, 'SIANG', 90000),  (3, 'MALAM', 130000);