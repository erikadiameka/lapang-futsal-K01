CREATE DATABASE IF NOT EXISTS db_futsal;
USE db_futsal;

CREATE TABLE pengguna (
    id_pengguna INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nama_lengkap VARCHAR(100) NOT NULL,
    role ENUM('ADMIN', 'PETUGAS') NOT NULL DEFAULT 'PETUGAS'
);

CREATE TABLE pelanggan (
    id_pelanggan INT AUTO_INCREMENT PRIMARY KEY,
    nama_pelanggan VARCHAR(100) NOT NULL,
    no_hp VARCHAR(20) NOT NULL UNIQUE
);

CREATE TABLE lapangan (
    id_lapangan INT AUTO_INCREMENT PRIMARY KEY,
    nama_lapangan VARCHAR(50) NOT NULL UNIQUE,
    jenis_rumput VARCHAR(50) NOT NULL
);

CREATE TABLE tarif (
    id_tarif INT AUTO_INCREMENT PRIMARY KEY,
    id_lapangan INT NOT NULL,
    jenis_sesi ENUM('SIANG', 'MALAM') NOT NULL,
    harga_per_jam DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (id_lapangan) REFERENCES lapangan(id_lapangan)
);

CREATE TABLE booking (
    id_booking INT AUTO_INCREMENT PRIMARY KEY,
    id_pengguna INT NOT NULL,
    id_pelanggan INT NOT NULL,
    id_lapangan INT NOT NULL,
    tanggal_main DATE NOT NULL,
    jam_mulai TIME NOT NULL,
    jam_selesai TIME NOT NULL,
    durasi_jam INT NOT NULL,
    total_bayar DECIMAL(10,2) NOT NULL,
    status_booking ENUM('PENDING', 'TERKONFIRMASI', 'SELESAI', 'BATAL') NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna),
    FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id_pelanggan),
    FOREIGN KEY (id_lapangan) REFERENCES lapangan(id_lapangan)
);

CREATE TABLE pembayaran (
    id_pembayaran INT AUTO_INCREMENT PRIMARY KEY,
    id_booking INT NOT NULL,
    jenis_bayar ENUM('DP', 'PELUNASAN', 'REFUND') NOT NULL,
    jumlah_bayar DECIMAL(10,2) NOT NULL,
    tanggal_bayar TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_booking) REFERENCES booking(id_booking)
);

CREATE TABLE pembatalan (
    id_pembatalan INT AUTO_INCREMENT PRIMARY KEY,
    id_booking INT NOT NULL,
    alasan VARCHAR(255) NOT NULL,
    jumlah_refund DECIMAL(10,2) NOT NULL DEFAULT 0,
    tanggal_batal TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_booking) REFERENCES booking(id_booking)
);