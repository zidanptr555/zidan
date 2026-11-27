-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Waktu pembuatan: 27 Nov 2026 pada 03.07
-- Versi server: 10.4.32-MariaDB
-- Versi PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `lolok`
--

-- --------------------------------------------------------

--
-- Struktur dari tabel `revinfo`
--

CREATE TABLE `revinfo` (
  `REV` int(11) NOT NULL,
  `REVTSTMP` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Struktur dari tabel `tbl_laptop`
--

CREATE TABLE `tbl_laptop` (
  `id` bigint(20) NOT NULL,
  `merk` varchar(255) NOT NULL,
  `tipe` varchar(255) NOT NULL,
  `harga` decimal(15,2) NOT NULL,
  `po_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `tbl_laptop`
--

INSERT INTO `tbl_laptop` (`id`, `merk`, `tipe`, `harga`, `po_id`) VALUES
(2, 'asus', 'TUF A-15', 14000000.00, NULL),
(3, 'acer', 'nitro v15', 15000000.00, NULL),
(4, 'advan', 'workplus', 7000000.00, NULL);

-- --------------------------------------------------------

--
-- Struktur dari tabel `tbl_purchase_order`
--

CREATE TABLE `tbl_purchase_order` (
  `id` bigint(20) NOT NULL,
  `nomor_po` varchar(255) NOT NULL,
  `status` varchar(50) NOT NULL,
  `tanggal_dibuat` datetime DEFAULT current_timestamp(),
  `user_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Struktur dari tabel `tbl_purchase_order_aud`
--

CREATE TABLE `tbl_purchase_order_aud` (
  `id` bigint(20) NOT NULL,
  `REV` int(11) NOT NULL,
  `REVTYPE` tinyint(4) NOT NULL,
  `nomor_po` varchar(255) DEFAULT NULL,
  `status` varchar(50) DEFAULT NULL,
  `tanggal_dibuat` datetime DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Struktur dari tabel `tbl_user`
--

CREATE TABLE `tbl_user` (
  `id` bigint(20) NOT NULL,
  `username` varchar(255) NOT NULL,
  `password` varchar(255) NOT NULL,
  `nama_lengkap` varchar(255) NOT NULL,
  `role` varchar(50) NOT NULL,
  `aktif` tinyint(1) DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `tbl_user`
--

INSERT INTO `tbl_user` (`id`, `username`, `password`, `nama_lengkap`, `role`, `aktif`) VALUES
(1, 'admin1', 'password123', 'Budi Setiawan', 'ADMIN', 1),
(2, 'staff_po', 'laptop2026', 'Siti Aminah', 'PURCHASING', 1);

-- --------------------------------------------------------

--
-- Struktur dari tabel `tbl_user_aud`
--

CREATE TABLE `tbl_user_aud` (
  `id` bigint(20) NOT NULL,
  `REV` int(11) NOT NULL,
  `REVTYPE` tinyint(4) NOT NULL,
  `username` varchar(255) DEFAULT NULL,
  `nama_lengkap` varchar(255) DEFAULT NULL,
  `role` varchar(50) DEFAULT NULL,
  `aktif` tinyint(1) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Indexes for dumped tables
--

--
-- Indeks untuk tabel `revinfo`
--
ALTER TABLE `revinfo`
  ADD PRIMARY KEY (`REV`);

--
-- Indeks untuk tabel `tbl_laptop`
--
ALTER TABLE `tbl_laptop`
  ADD PRIMARY KEY (`id`),
  ADD KEY `fk_laptop_po` (`po_id`);

--
-- Indeks untuk tabel `tbl_purchase_order`
--
ALTER TABLE `tbl_purchase_order`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `nomor_po` (`nomor_po`),
  ADD KEY `fk_po_user` (`user_id`);

--
-- Indeks untuk tabel `tbl_purchase_order_aud`
--
ALTER TABLE `tbl_purchase_order_aud`
  ADD PRIMARY KEY (`id`,`REV`),
  ADD KEY `fk_po_aud_rev` (`REV`);

--
-- Indeks untuk tabel `tbl_user`
--
ALTER TABLE `tbl_user`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `username` (`username`);

--
-- Indeks untuk tabel `tbl_user_aud`
--
ALTER TABLE `tbl_user_aud`
  ADD PRIMARY KEY (`id`,`REV`),
  ADD KEY `fk_user_aud_rev` (`REV`);

--
-- AUTO_INCREMENT untuk tabel yang dibuang
--

--
-- AUTO_INCREMENT untuk tabel `revinfo`
--
ALTER TABLE `revinfo`
  MODIFY `REV` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT untuk tabel `tbl_laptop`
--
ALTER TABLE `tbl_laptop`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT untuk tabel `tbl_purchase_order`
--
ALTER TABLE `tbl_purchase_order`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT untuk tabel `tbl_user`
--
ALTER TABLE `tbl_user`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- Ketidakleluasaan untuk tabel pelimpahan (Dumped Tables)
--

--
-- Ketidakleluasaan untuk tabel `tbl_laptop`
--
ALTER TABLE `tbl_laptop`
  ADD CONSTRAINT `fk_laptop_po` FOREIGN KEY (`po_id`) REFERENCES `tbl_purchase_order` (`id`) ON DELETE CASCADE;

--
-- Ketidakleluasaan untuk tabel `tbl_purchase_order`
--
ALTER TABLE `tbl_purchase_order`
  ADD CONSTRAINT `fk_po_user` FOREIGN KEY (`user_id`) REFERENCES `tbl_user` (`id`) ON DELETE SET NULL;

--
-- Ketidakleluasaan untuk tabel `tbl_purchase_order_aud`
--
ALTER TABLE `tbl_purchase_order_aud`
  ADD CONSTRAINT `fk_po_aud_rev` FOREIGN KEY (`REV`) REFERENCES `revinfo` (`REV`);

--
-- Ketidakleluasaan untuk tabel `tbl_user_aud`
--
ALTER TABLE `tbl_user_aud`
  ADD CONSTRAINT `fk_user_aud_rev` FOREIGN KEY (`REV`) REFERENCES `revinfo` (`REV`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
