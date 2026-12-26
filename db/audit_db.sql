-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Aug 06, 2026 at 08:18 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `audit_db`
--

-- --------------------------------------------------------

--
-- Table structure for table `audit_visit`
--

CREATE TABLE `audit_visit` (
  `audit_id` int(11) NOT NULL,
  `outlet_id` int(11) NOT NULL,
  `item_number` varchar(50) NOT NULL,
  `periode_bulan` date NOT NULL COMMENT 'Gunakan tanggal 1 setiap bulannya, misal 2026-01-01 untuk Januari 2026',
  `periode_start` date NOT NULL COMMENT 'Awal periode pemakaian, misal 2026-01-01',
  `periode_end` date NOT NULL COMMENT 'Akhir periode pemakaian, misal 2026-01-31',
  `end_balance` decimal(18,4) NOT NULL DEFAULT 0.0000,
  `receiving` decimal(18,4) NOT NULL DEFAULT 0.0000,
  `sales` decimal(18,4) NOT NULL DEFAULT 0.0000,
  `qty_pemakaian` decimal(18,4) NOT NULL DEFAULT 0.0000,
  `qty_waste` decimal(18,4) NOT NULL DEFAULT 0.0000,
  `soh_system` decimal(18,4) NOT NULL DEFAULT 0.0000,
  `audit_qty` decimal(18,4) NOT NULL DEFAULT 0.0000,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `data_usage`
--

CREATE TABLE `data_usage` (
  `du_id` int(11) NOT NULL,
  `item_id` int(11) NOT NULL,
  `outlet_id` int(11) NOT NULL,
  `qty` decimal(18,2) NOT NULL DEFAULT 0.00,
  `usage_date` date NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `data_usage`
--

INSERT INTO `data_usage` (`du_id`, `item_id`, `outlet_id`, `qty`, `usage_date`, `created_at`, `updated_at`) VALUES
(11, 1, 1, 10.00, '2026-08-01', '2026-08-05 13:53:13', '2026-08-05 13:53:13'),
(12, 2, 1, 5.00, '2026-08-01', '2026-08-05 13:53:13', '2026-08-05 13:53:13'),
(13, 3, 2, 20.00, '2026-08-01', '2026-08-05 13:53:13', '2026-08-05 13:53:13'),
(14, 4, 3, 8.00, '2026-08-01', '2026-08-05 13:53:13', '2026-08-05 13:53:13'),
(15, 5, 2, 15.00, '2026-08-02', '2026-08-05 13:53:13', '2026-08-05 13:53:13'),
(16, 6, 4, 12.00, '2026-08-02', '2026-08-05 13:53:13', '2026-08-05 13:53:13'),
(17, 7, 1, 30.00, '2026-08-02', '2026-08-05 13:53:13', '2026-08-05 13:53:13'),
(18, 8, 3, 25.00, '2026-08-02', '2026-08-05 13:53:13', '2026-08-05 13:53:13'),
(19, 1, 2, 18.00, '2026-08-03', '2026-08-05 13:53:13', '2026-08-05 13:53:13'),
(20, 2, 4, 7.00, '2026-08-03', '2026-08-05 13:53:13', '2026-08-05 13:53:13'),
(21, 3, 3, 40.00, '2026-08-03', '2026-08-05 13:53:13', '2026-08-05 13:53:13'),
(22, 4, 1, 9.00, '2026-08-03', '2026-08-05 13:53:13', '2026-08-05 13:53:13'),
(23, 5, 4, 14.00, '2026-08-04', '2026-08-05 13:53:13', '2026-08-05 13:53:13'),
(24, 6, 2, 11.00, '2026-08-04', '2026-08-05 13:53:13', '2026-08-05 13:53:13'),
(25, 7, 3, 22.00, '2026-08-04', '2026-08-05 13:53:13', '2026-08-05 13:53:13'),
(26, 8, 1, 16.00, '2026-08-04', '2026-08-05 13:53:13', '2026-08-05 13:53:13'),
(27, 1, 4, 13.00, '2026-08-05', '2026-08-05 13:53:13', '2026-08-05 13:53:13'),
(28, 2, 3, 6.00, '2026-08-05', '2026-08-05 13:53:13', '2026-08-05 13:53:13'),
(29, 7, 1, 19.00, '2026-08-05', '2026-08-05 13:53:13', '2026-08-05 14:34:57'),
(31, 1, 1, 8000.00, '2026-08-04', '2026-08-05 15:33:34', '2026-08-05 15:33:34');

-- --------------------------------------------------------

--
-- Table structure for table `item_category`
--

CREATE TABLE `item_category` (
  `item_category_id` int(11) NOT NULL,
  `item_category_name` varchar(100) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `item_category`
--

INSERT INTO `item_category` (`item_category_id`, `item_category_name`, `created_at`, `updated_at`) VALUES
(1, 'MBG', '2026-07-19 18:39:27', '2026-07-31 16:56:51'),
(2, 'Beverage', '2026-07-19 18:39:27', '2026-07-19 18:39:27'),
(3, 'Packaging', '2026-07-19 18:39:27', '2026-07-19 18:39:27'),
(4, 'Cleaning Supplies', '2026-07-26 18:10:38', '2026-07-26 18:10:38'),
(5, 'Merchandise hero', '2026-07-26 18:10:38', '2026-07-31 16:56:26');

-- --------------------------------------------------------

--
-- Table structure for table `item_class`
--

CREATE TABLE `item_class` (
  `itemclass_id` int(11) NOT NULL,
  `itemclass_name` varchar(100) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `item_class`
--

INSERT INTO `item_class` (`itemclass_id`, `itemclass_name`, `created_at`, `updated_at`) VALUES
(1, 'Raw Materialjdjjdl', '2026-07-19 18:39:27', '2026-07-30 16:55:41'),
(2, 'Finished Goods', '2026-07-19 18:39:27', '2026-07-19 18:39:27'),
(3, 'Suppliesjj', '2026-07-19 18:39:27', '2026-07-30 17:01:48'),
(4, 'Consumables', '2026-07-26 18:10:38', '2026-07-26 18:10:38'),
(5, 'Assets', '2026-07-26 18:10:38', '2026-07-26 18:10:38'),
(6, 'test', '2026-07-27 14:10:17', '2026-07-27 14:10:17'),
(10, 'mmmddxx', '2026-07-27 17:22:27', '2026-07-27 18:18:48');

-- --------------------------------------------------------

--
-- Table structure for table `master_item`
--

CREATE TABLE `master_item` (
  `item_id` int(11) NOT NULL,
  `item_number` varchar(50) NOT NULL,
  `item_desc` varchar(255) NOT NULL,
  `itemclass_id` int(11) NOT NULL,
  `base_uom_id` int(11) NOT NULL,
  `purch_uom_id` int(11) NOT NULL,
  `standart_cost` decimal(18,2) DEFAULT 0.00,
  `current_cost` decimal(18,2) DEFAULT 0.00,
  `qty_purch_uom` int(11) DEFAULT 1,
  `price_list` decimal(18,2) DEFAULT 0.00,
  `item_category_id` int(11) NOT NULL,
  `outlet_id` int(11) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `master_item`
--

INSERT INTO `master_item` (`item_id`, `item_number`, `item_desc`, `itemclass_id`, `base_uom_id`, `purch_uom_id`, `standart_cost`, `current_cost`, `qty_purch_uom`, `price_list`, `item_category_id`, `outlet_id`, `created_at`, `updated_at`) VALUES
(1, 'ITM-001', 'Beras Premium', 1, 2, 2, 15000.00, 15500.00, 1, 18000.00, 1, 1, '2026-07-19 18:39:27', '2026-07-19 18:39:27'),
(2, 'ITM-002', 'Sirup Vanilla', 1, 3, 4, 80000.00, 85000.00, 12, 100000.00, 2, 1, '2026-07-19 18:39:27', '2026-07-19 18:39:27'),
(3, 'ITM-003', 'Gelas Plastik 16oz', 3, 1, 4, 500.00, 550.00, 1000, 750.00, 3, 2, '2026-07-19 18:39:27', '2026-07-19 18:39:27'),
(4, 'ITM-004', 'Biji Kopi Arabica 1Kg', 1, 6, 2, 120000.00, 125000.00, 1, 150000.00, 2, 2, '2026-07-26 18:10:39', '2026-08-02 17:40:31'),
(5, 'ITM-005', 'Sabun Cuci Piring 5L', 4, 3, 3, 45000.00, 46000.00, 1, 50000.00, 4, 3, '2026-07-26 18:10:39', '2026-07-26 18:10:39'),
(6, 'ITM-006', 'Kaos Seragam Karyawan', 5, 1, 1, 75000.00, 75000.00, 1, 0.00, 5, 4, '2026-07-26 18:10:39', '2026-07-26 18:10:39'),
(7, 'ITM-007', 'Gula Pasir 1 Kg', 1, 2, 5, 14000.00, 14500.00, 20, 16000.00, 1, 3, '2026-07-26 18:10:39', '2026-07-26 18:10:39'),
(8, 'MBG-001', 'MBG Makan Bergiji GoodGame', 4, 6, 4, 0.00, 0.00, 990, 0.00, 1, 2, '2026-08-02 17:42:45', '2026-08-02 17:42:45');

-- --------------------------------------------------------

--
-- Table structure for table `movement`
--

CREATE TABLE `movement` (
  `movement_id` int(11) NOT NULL,
  `item_id` int(11) NOT NULL,
  `outlet_id` int(11) NOT NULL,
  `start_date` date NOT NULL,
  `end_date` date NOT NULL,
  `qty` decimal(18,2) NOT NULL DEFAULT 0.00,
  `note` text DEFAULT NULL,
  `remark` enum('Waste','Pemakaian') NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `movement`
--

INSERT INTO `movement` (`movement_id`, `item_id`, `outlet_id`, `start_date`, `end_date`, `qty`, `note`, `remark`, `created_at`, `updated_at`) VALUES
(1, 1, 1, '2026-08-01', '2026-08-05', 2.50, 'Beras rusak terpapar air', 'Waste', '2026-08-05 12:46:20', '2026-08-05 12:46:20'),
(2, 2, 1, '2026-08-01', '2026-08-05', 1.00, 'Pemakaian botol sirup vanilla untuk operasional', 'Pemakaian', '2026-08-05 12:46:20', '2026-08-05 12:46:20'),
(3, 3, 2, '2026-08-01', '2026-08-05', 50.00, 'Gelas plastik cacat pabrik/penyet', 'Waste', '2026-08-05 12:46:20', '2026-08-05 12:46:20'),
(4, 4, 2, '2026-08-01', '2026-08-05', 500.00, 'Pemakaian biji kopi operasional mingguan', 'Pemakaian', '2026-08-05 12:46:20', '2026-08-05 12:46:20'),
(5, 5, 3, '2026-08-01', '2026-08-05', 0.50, 'Sabun tumpah saat penanganan', 'Waste', '2026-08-05 12:46:20', '2026-08-05 12:46:20'),
(7, 1, 1, '2026-08-01', '2026-08-05', 8010.00, 'Pemakaian akumulasi periode Agustus', 'Pemakaian', '2026-08-05 15:34:18', '2026-08-05 15:34:18');

-- --------------------------------------------------------

--
-- Table structure for table `outlet`
--

CREATE TABLE `outlet` (
  `outlet_id` int(11) NOT NULL,
  `outlet_name` varchar(100) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `outlet`
--

INSERT INTO `outlet` (`outlet_id`, `outlet_name`, `created_at`, `updated_at`) VALUES
(1, 'Outlet Jakarta Pusat', '2026-07-19 18:39:27', '2026-07-19 18:39:27'),
(2, 'Outlet Bekasi Barat hiu', '2026-07-19 18:39:27', '2026-07-31 16:37:30'),
(3, 'Outlet Bandung', '2026-07-26 18:10:38', '2026-07-26 18:10:38'),
(4, 'Outlet Surabaya', '2026-07-26 18:10:38', '2026-07-26 18:10:38');

-- --------------------------------------------------------

--
-- Table structure for table `receiving`
--

CREATE TABLE `receiving` (
  `receiving_id` int(11) NOT NULL,
  `pop_receipt_number` varchar(30) NOT NULL,
  `pop_type` varchar(30) NOT NULL,
  `receipt_date` date NOT NULL,
  `po_number` varchar(30) NOT NULL,
  `item_number` varchar(50) NOT NULL,
  `item_description` varchar(255) NOT NULL,
  `qty_shipped` decimal(12,4) DEFAULT 0.0000,
  `qty_invoiced` decimal(12,4) DEFAULT 0.0000,
  `u_of_m` varchar(15) NOT NULL,
  `unit_cost` decimal(15,2) DEFAULT 0.00,
  `extended_cost` decimal(15,2) DEFAULT 0.00,
  `vendor_id` varchar(20) NOT NULL,
  `vendor_name` varchar(150) NOT NULL,
  `posting_status` varchar(20) NOT NULL,
  `posted_user_id` varchar(50) NOT NULL,
  `item_class_code` varchar(30) DEFAULT NULL,
  `clas_flag` varchar(30) DEFAULT NULL,
  `item_category` varchar(50) DEFAULT NULL,
  `qty_uom` decimal(12,4) DEFAULT 1.0000,
  `outlet` varchar(20) NOT NULL,
  `qty_return` decimal(12,4) DEFAULT 0.0000
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `receiving`
--

INSERT INTO `receiving` (`receiving_id`, `pop_receipt_number`, `pop_type`, `receipt_date`, `po_number`, `item_number`, `item_description`, `qty_shipped`, `qty_invoiced`, `u_of_m`, `unit_cost`, `extended_cost`, `vendor_id`, `vendor_name`, `posting_status`, `posted_user_id`, `item_class_code`, `clas_flag`, `item_category`, `qty_uom`, `outlet`, `qty_return`) VALUES
(1, '2412SH00000090764', 'Shipment/Invoice', '2025-11-11', '2411SH0000004221', 'SUPPLIES-0001', 'ES BATU OKT\'25', 1.0000, 1.0000, 'PAK', 2420000.00, 2420000.00, 'M080', 'MAHKOTA ES', 'Posted', 'rini.trianggi', 'SUPPLIES', 'FOOD', 'DIRECT ITEM', 1.0000, 'SHLMP', 0.0000),
(2, '2412SH00000091060', 'Shipment', '2025-11-11', '2411SH0000031862', 'SOFTDRINK-0013', 'AQUA 330 ML', 8.0000, 0.0000, 'DUS', 35000.00, 280000.00, 'T132', 'TIRTA VARIA INTIPRATAMA PT.', 'Posted', 'asep.s', 'SOFTDRINK', 'FOOD', 'DIRECT ITEM', 24.0000, 'SHLMP', 0.0000),
(3, '2412SH00000091062', 'Shipment', '2025-11-11', '2411SH0000032688', 'IKAN-0042', 'SALMON TROUT', 156.0000, 0.0000, 'KG', 205000.00, 31936950.00, 'I010', 'INDOGUNA UTAMA PT', 'Posted', 'asep.s', 'IKAN', 'FOOD', 'DIRECT ITEM', 1000.0000, 'SHLMP', 0.0000),
(4, '2412SH00000091068', 'Shipment', '2025-11-11', '2411SH0000031864', 'DRYGOODS-0514', 'FIRST LOVE', 14.0000, 0.0000, 'PCS', 28450.00, 398300.00, 'F013', 'FIRST LOVE PATTISERIE', 'Posted', 'asep.s', 'DRY GOODS', 'FOOD', 'DIRECT ITEM', 1.0000, 'SHLMP', 0.0000),
(6, '2412SH00000109200', 'Shipment', '2025-12-29', '2411SH0000040455', 'SUPPLIES-0023', 'TISSUE ROLL KITCHEN MAXI', 96.0000, 0.0000, 'ROLL', 9038.14, 0.00, 'S035', 'SUPARMA Tbk.', 'Posted', 'asep.s', 'SUPPLIES', 'NON FOOD', 'DIRECT ITEM', 1.0000, 'SHLMP', 0.0000);

-- --------------------------------------------------------

--
-- Table structure for table `resep`
--

CREATE TABLE `resep` (
  `resep_id` int(11) NOT NULL,
  `item_resep_code` varchar(50) NOT NULL,
  `resep_desc` varchar(255) DEFAULT NULL,
  `item_id` int(11) NOT NULL,
  `final_weight` decimal(12,4) NOT NULL DEFAULT 0.0000,
  `initial_weight` decimal(12,4) NOT NULL DEFAULT 0.0000,
  `waste` decimal(5,2) DEFAULT 0.00,
  `uom_id` int(11) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `resep`
--

INSERT INTO `resep` (`resep_id`, `item_resep_code`, `resep_desc`, `item_id`, `final_weight`, `initial_weight`, `waste`, `uom_id`, `created_at`, `updated_at`) VALUES
(1, 'SH00008', 'KANI SALAD', 2, 40.0000, 500.0000, 4.60, 4, '2026-08-06 17:37:34', '2026-08-06 17:37:34');

-- --------------------------------------------------------

--
-- Table structure for table `roles`
--

CREATE TABLE `roles` (
  `role_id` int(11) NOT NULL,
  `role_name` varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `roles`
--

INSERT INTO `roles` (`role_id`, `role_name`) VALUES
(1, 'Superadmin'),
(2, 'Auditor'),
(3, 'Staff Outlet');

-- --------------------------------------------------------

--
-- Table structure for table `sales`
--

CREATE TABLE `sales` (
  `sales_id` int(11) NOT NULL,
  `no_invoice` varchar(30) NOT NULL,
  `item_number` varchar(30) NOT NULL,
  `item_description` varchar(255) NOT NULL,
  `quantity` int(11) NOT NULL DEFAULT 0,
  `unit_price` decimal(15,2) NOT NULL DEFAULT 0.00,
  `extended_price` decimal(15,2) NOT NULL DEFAULT 0.00,
  `tanggal` date NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `sales`
--

INSERT INTO `sales` (`sales_id`, `no_invoice`, `item_number`, `item_description`, `quantity`, `unit_price`, `extended_price`, `tanggal`) VALUES
(1, 'SHLMP250039434', 'SH00500', 'TEST BAR', 1, 0.00, 0.00, '2026-08-06'),
(2, 'SHLMP250039434', 'SH00499', 'TEST KITCHEN', 1, 0.00, 0.00, '2026-08-06'),
(3, 'SHLMP250039434', 'SH00501', 'TEST SUSHI', 1, 0.00, 0.00, '2026-08-06'),
(4, 'SHLMP250039434', 'SH00501', 'TEST SUSHI', 1, 0.00, 0.00, '2026-08-06'),
(5, 'SHLMP250039434', 'SH00499', 'TEST KITCHEN', 1, 0.00, 0.00, '2026-08-06'),
(6, 'SHLMP250039434', 'SH00500', 'TEST BAR', 1, 0.00, 0.00, '2026-08-06'),
(7, 'SHLMP250039435', 'SH00522', 'TA BOX SALAD', 1, 0.00, 0.00, '2026-08-06'),
(8, 'SHLMP250039435', 'SH00517', 'TA BOX A20', 2, 0.00, 0.00, '2026-08-06'),
(9, 'SHLMP250039435', 'SH00515', 'TAKE AWAY PACKAGING LARGE', 1, 5.00, 5.00, '2026-08-06'),
(10, 'SHLMP250039435', 'SH00328', 'ATAMA SALMON TERIYAKI', 1, 84.00, 84.00, '2026-08-06'),
(11, 'SHLMP250039435', 'SH00265', 'SALMON MAKI', 2, 48.00, 96.00, '2026-08-06'),
(12, 'SHLMP250039435', 'SH00350', 'CHICKEN KARAAGE', 1, 54.00, 54.00, '2026-08-06'),
(13, 'SHLMP250039436', 'SH00515', 'TAKE AWAY PACKAGING LARGE', 1, 5.00, 5.00, '2026-08-06'),
(14, 'SHLMP250039436', 'SH00522', 'TA BOX SALAD', 1, 0.00, 0.00, '2026-08-06'),
(15, 'SHLMP250039436', 'SH00530', 'SUSHI ROLL BOX', 1, 0.00, 0.00, '2026-08-06'),
(16, 'SHLMP250039436', 'SH00356', 'SALMON SKIN FRIED', 1, 66.00, 66.00, '2026-08-06'),
(17, 'SHLMP250039436', 'SH00295', 'SHIOK MAKI', 1, 168.00, 168.00, '2026-08-06'),
(18, 'SHLMP250039437', 'SH00730', 'SALMON VOLCANO GUNKAN 25K', 1, 25.00, 25.00, '2026-08-06'),
(19, 'SHLMP250039437', 'SH00072', 'SALMON AVOCADO SALAD SESAME DRESSING', 1, 70.00, 70.00, '2026-08-06'),
(20, 'SHLMP250039437', 'SH00063', 'MISO SOUP', 1, 20.00, 20.00, '2026-08-06'),
(21, 'SHLMP250039437', 'SH00478', 'HOT OCHA', 1, 15.00, 15.00, '2026-08-06'),
(22, 'SHLMP250039438', 'SH00321', 'SALMON SHIOYAKI', 1, 90.00, 90.00, '2026-08-06'),
(23, 'SHLMP250039438', 'SH00048', 'SALMON TACOS', 1, 40.00, 40.00, '2026-08-06'),
(24, 'SHLMP250039438', 'SH00050', 'SALMON AVOCADO TACOS', 1, 40.00, 40.00, '2026-08-06'),
(25, 'SHLMP250039438', 'SH00566', 'KAISEN SALAD HIRO DRESSING', 1, 75.00, 75.00, '2026-08-06'),
(26, 'SHLMP250039438', 'SH00313', 'BEEF YAKINIKU', 1, 90.00, 90.00, '2026-08-06'),
(27, 'SHLMP250039438', 'SH00328', 'ATAMA SALMON TERIYAKI', 1, 70.00, 70.00, '2026-08-06'),
(28, 'SHLMP250039438', 'SH00446', 'HOKKAIDO MILK PUDDING', 4, 28.00, 112.00, '2026-08-06'),
(29, 'SHLMP250039438', 'SH00515', 'TAKE AWAY PACKAGING LARGE', 1, 4.00, 4.00, '2026-08-06'),
(30, 'SHLMP250039439', 'SH00057', 'CHAWAN MUSHI', 1, 35.00, 35.00, '2026-08-06'),
(31, 'SHLMP250039439', 'SH00396', 'KITSUNE UDON', 1, 65.00, 65.00, '2026-08-06'),
(32, 'SHLMP250039439', 'SH00295', 'SHIOK MAKI', 1, 140.00, 140.00, '2026-08-06'),
(33, 'SHLMP250039439', 'SH00008', 'KANI SALAD', 1, 45.00, 45.00, '2026-08-06'),
(34, 'SHLMP250039439', 'SH00262', 'CALIFORNIA MAKI', 1, 40.00, 40.00, '2026-08-06'),
(35, 'SHLMP250039439', 'SH00236', 'KANI KAMA SALAD INARI', 1, 35.00, 35.00, '2026-08-06'),
(36, 'SHLMP250039439', 'SH00477', 'ICED OCHA', 1, 15.00, 15.00, '2026-08-06'),
(37, 'SHLMP250039439', 'SH00114', 'BARA CHIRASHI', 1, 180.00, 180.00, '2026-08-06'),
(38, 'SHLMP250039439', 'SH00288', 'SALMON MENTAI ROLL', 1, 120.00, 120.00, '2026-08-06'),
(39, 'SHLMP250039440', 'SH00477', 'ICED OCHA', 1, 15.00, 15.00, '2026-08-06'),
(40, 'SHLMP250039440', 'SH00296', 'TSUNAMI ROLL', 1, 150.00, 150.00, '2026-08-06'),
(41, 'SHLMP250039440', 'SH00317', 'GYU ENOKI ROLL', 1, 60.00, 60.00, '2026-08-06'),
(42, 'SHLMP250039440', 'SH00309', 'CHICKEN TERIYAKI', 1, 55.00, 55.00, '2026-08-06'),
(43, 'SHLMP250039440', 'SH00580', 'GOHAN', 1, 10.00, 10.00, '2026-08-06'),
(44, 'SHLMP250039440', 'SH00365', 'YASAI TEMPURA', 1, 40.00, 40.00, '2026-08-06'),
(45, 'SHLMP250039441', 'SH00946', 'BEEF KIMCHI RICE WITH GARLIC CHESEE 45K', 1, 45.00, 45.00, '2026-08-06'),
(46, 'SHLMP250039441', 'SH00947', 'CHICKEN SPICY DRY RAMEN 45K', 1, 45.00, 45.00, '2026-08-06'),
(47, 'SHLMP250039441', 'SH00862', 'JUNGLE CRAB MAKI 35K', 1, 35.00, 35.00, '2026-08-06'),
(48, 'SHLMP250039441', 'SH00864', 'SALMON FIRE ROLL 45K', 1, 45.00, 45.00, '2026-08-06'),
(49, 'SHLMP250039441', 'SH00862', 'JUNGLE CRAB MAKI 35K', 1, 35.00, 35.00, '2026-08-06'),
(50, 'SHLMP250039441', 'SH00909', 'ATAMA SALMON TERIYAKI 20K', 1, 20.00, 20.00, '2026-08-06'),
(51, 'SHLMP250039442', 'SH00478', 'HOT OCHA', 2, 15.00, 30.00, '2026-08-06'),
(52, 'SHLMP250039442', 'SH00145', 'LOBSTER SALAD GUNKAN', 1, 35.00, 35.00, '2026-08-06'),
(53, 'SHLMP250039442', 'SH00141', 'IKURA GUNKAN', 1, 55.00, 55.00, '2026-08-06'),
(54, 'SHLMP250039442', 'SH00147', 'SALMON GUNKAN', 1, 35.00, 35.00, '2026-08-06'),
(55, 'SHLMP250039442', 'SH00143', 'CHUKA KURAGE GUNKAN', 1, 40.00, 40.00, '2026-08-06'),
(56, 'SHLMP250039442', 'SH00387', 'NIKU UDON', 1, 80.00, 80.00, '2026-08-06'),
(57, 'SHLMP250039442', 'SH00402', 'BEEF CURRY UDON', 1, 90.00, 90.00, '2026-08-06'),
(58, 'SHLMP250039443', 'SH00072', 'SALMON AVOCADO SALAD SESAME DRESSING', 1, 84.00, 84.00, '2026-08-06'),
(59, 'SHLMP250039443', 'SH00287', 'SALMON ABURI ROLL', 1, 144.00, 144.00, '2026-08-06'),
(60, 'SHLMP250039443', 'SH00580', 'GOHAN', 1, 12.00, 12.00, '2026-08-06'),
(61, 'SHLMP250039443', 'SH00329', 'ATAMA SALMON SHIOYAKI', 1, 84.00, 84.00, '2026-08-06'),
(62, 'SHLMP250039443', 'SH00521', 'TA BOWL BENTO', 1, 0.00, 0.00, '2026-08-06'),
(63, 'SHLMP250039443', 'SH00530', 'SUSHI ROLL BOX', 1, 0.00, 0.00, '2026-08-06'),
(64, 'SHLMP250039443', 'SH00522', 'TA BOX SALAD', 1, 0.00, 0.00, '2026-08-06'),
(65, 'SHLMP250039443', 'SH00517', 'TA BOX A20', 1, 0.00, 0.00, '2026-08-06'),
(66, 'SHLMP250039443', 'SH00532', 'SAUCER 50ML', 1, 0.00, 0.00, '2026-08-06'),
(67, 'SHLMP250039443', 'SH00515', 'TAKE AWAY PACKAGING LARGE', 1, 5.00, 5.00, '2026-08-06'),
(68, 'SHLMP250039444', 'SH00477', 'ICED OCHA', 1, 15.00, 15.00, '2026-08-06'),
(69, 'SHLMP250039444', 'SH00070', 'BEEF YAKINIKU SALAD SESAME DRESSING', 1, 70.00, 70.00, '2026-08-06'),
(70, 'SHLMP250039444', 'SH00944', 'ABURI SALMON TRUFFLE SUSHI 25K', 2, 25.00, 50.00, '2026-08-06'),
(71, 'SHLMP250039444', 'SH00862', 'JUNGLE CRAB MAKI 35K', 1, 35.00, 35.00, '2026-08-06'),
(72, 'SHLMP250039444', 'SH00740', 'GYOZA 35K', 1, 35.00, 35.00, '2026-08-06'),
(73, 'SHLMP250039444', 'SH00735', 'EBI FURAI 35K', 2, 35.00, 70.00, '2026-08-06'),
(74, 'SHLMP250039444', 'SH00864', 'SALMON FIRE ROLL 45K', 1, 45.00, 45.00, '2026-08-06'),
(75, 'SHLMP250039444', 'SH00946', 'BEEF KIMCHI RICE WITH GARLIC CHESEE 45K', 1, 45.00, 45.00, '2026-08-06'),
(76, 'SHLMP250039444', 'SH00947', 'CHICKEN SPICY DRY RAMEN 45K', 1, 45.00, 45.00, '2026-08-06'),
(77, 'SHLMP250039445', 'SH00477', 'ICED OCHA', 1, 15.00, 15.00, '2026-08-06'),
(78, 'SHLMP250039445', 'SH00169', 'ABURI SALMON SUSHI', 1, 28.00, 28.00, '2026-08-06'),
(79, 'SHLMP250039445', 'SH00012', 'CHIKUWA CREAM CHEESE', 1, 45.00, 45.00, '2026-08-06'),
(80, 'SHLMP250039445', 'SH00580', 'GOHAN', 1, 10.00, 10.00, '2026-08-06'),
(81, 'SHLMP250039445', 'SH00477', 'ICED OCHA', 1, 15.00, 15.00, '2026-08-06'),
(82, 'SHLMP250039445', 'SH00429', 'SMOKED DUCK DON', 1, 95.00, 95.00, '2026-08-06'),
(83, 'SHLMP250039445', 'SH00013', 'AGEDASHI TOFU', 1, 30.00, 30.00, '2026-08-06'),
(84, 'SHLMP250039446', 'SH00477', 'ICED OCHA', 1, 15.00, 15.00, '2026-08-06'),
(85, 'SHLMP250039446', 'SH00864', 'SALMON FIRE ROLL 45K', 2, 45.00, 90.00, '2026-08-06'),
(86, 'SHLMP250039447', 'SH00864', 'SALMON FIRE ROLL 45K', 2, 45.00, 90.00, '2026-08-06'),
(87, 'SHLMP250039448', 'SH00478', 'HOT OCHA', 2, 15.00, 30.00, '2026-08-06'),
(88, 'SHLMP250039448', 'SH00288', 'SALMON MENTAI ROLL', 1, 120.00, 120.00, '2026-08-06'),
(89, 'SHLMP250039448', 'SH00032', 'TIGER ROLL CHEESE', 1, 130.00, 130.00, '2026-08-06'),
(90, 'SHLMP250039448', 'SH00006', 'CHUKA KURAGE', 1, 45.00, 45.00, '2026-08-06'),
(91, 'SHLMP250039448', 'SH00016', 'GYOZA', 1, 45.00, 45.00, '2026-08-06'),
(92, 'SHLMP250039448', 'SH00057', 'CHAWAN MUSHI', 1, 35.00, 35.00, '2026-08-06'),
(93, 'SHLMP250039448', 'SH00118', 'HIRO SALMON SERIES', 1, 95.00, 95.00, '2026-08-06'),
(94, 'SHLMP250039448', 'SH00499', 'TEST KITCHEN', 1, 0.00, 0.00, '2026-08-06'),
(95, 'SHLMP250039449', 'SH00477', 'ICED OCHA', 1, 15.00, 15.00, '2026-08-06'),
(96, 'SHLMP250039449', 'SH00944', 'ABURI SALMON TRUFFLE SUSHI 25K', 2, 25.00, 50.00, '2026-08-06'),
(97, 'SHLMP250039449', 'SH00740', 'GYOZA 35K', 1, 35.00, 35.00, '2026-08-06'),
(98, 'SHLMP250039449', 'SH00730', 'SALMON VOLCANO GUNKAN 25K', 1, 25.00, 25.00, '2026-08-06'),
(99, 'SHLMP250039449', 'SH00087', 'SALMON SASHIMI', 1, 28.00, 28.00, '2026-08-06'),
(100, 'SHLMP250039449', 'SH00088', 'SALMON BELLY SASHIMI', 1, 32.00, 32.00, '2026-08-06'),
(101, 'SHLMP250039450', 'SH00944', 'ABURI SALMON TRUFFLE SUSHI 25K', 1, 25.00, 25.00, '2026-08-06'),
(102, 'SHLMP250039450', 'SH00864', 'SALMON FIRE ROLL 45K', 1, 45.00, 45.00, '2026-08-06'),
(103, 'SHLMP250039450', 'SH00947', 'CHICKEN SPICY DRY RAMEN 45K', 1, 45.00, 45.00, '2026-08-06'),
(104, 'SHLMP250039450', 'SH00477', 'ICED OCHA', 1, 15.00, 15.00, '2026-08-06'),
(105, 'SHLMP250039450', 'SH00735', 'EBI FURAI 35K', 1, 35.00, 35.00, '2026-08-06'),
(106, 'SHLMP250039451', 'SH00477', 'ICED OCHA', 1, 15.00, 15.00, '2026-08-06'),
(107, 'SHLMP250039451', 'SH00864', 'SALMON FIRE ROLL 45K', 2, 45.00, 90.00, '2026-08-06');

-- --------------------------------------------------------

--
-- Table structure for table `soh`
--

CREATE TABLE `soh` (
  `soh_id` int(11) NOT NULL,
  `item_id` int(11) NOT NULL,
  `outlet_id` int(11) NOT NULL,
  `qty` decimal(18,2) NOT NULL DEFAULT 0.00,
  `date_soh` date NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `soh`
--

INSERT INTO `soh` (`soh_id`, `item_id`, `outlet_id`, `qty`, `date_soh`, `created_at`, `updated_at`) VALUES
(7, 3, 1, 8.00, '2026-08-15', '2026-08-05 12:42:08', '2026-08-05 12:42:14'),
(28, 1, 1, 50.00, '2026-08-05', '2026-08-05 13:15:21', '2026-08-05 13:15:21'),
(29, 1, 2, 35.00, '2026-08-05', '2026-08-05 13:15:21', '2026-08-05 13:15:21'),
(30, 1, 3, 20.00, '2026-08-05', '2026-08-05 13:15:21', '2026-08-05 13:15:21'),
(31, 1, 4, 15.00, '2026-08-05', '2026-08-05 13:15:21', '2026-08-05 13:15:21'),
(32, 2, 1, 12.00, '2026-08-05', '2026-08-05 13:15:21', '2026-08-05 13:15:21'),
(33, 2, 2, 8.00, '2026-08-05', '2026-08-05 13:15:21', '2026-08-05 13:15:21'),
(34, 2, 3, 10.00, '2026-08-05', '2026-08-05 13:15:21', '2026-08-05 13:15:21'),
(35, 2, 4, 5.00, '2026-08-05', '2026-08-05 13:15:21', '2026-08-05 13:15:21'),
(36, 3, 2, 500.00, '2026-08-05', '2026-08-05 13:15:21', '2026-08-05 13:15:21'),
(37, 3, 3, 250.00, '2026-08-05', '2026-08-05 13:15:21', '2026-08-05 13:15:21'),
(38, 3, 4, 300.00, '2026-08-05', '2026-08-05 13:15:21', '2026-08-05 13:15:21'),
(39, 4, 1, 25.00, '2026-08-05', '2026-08-05 13:15:21', '2026-08-05 13:15:21'),
(40, 4, 2, 18.00, '2026-08-05', '2026-08-05 13:15:21', '2026-08-05 13:15:21'),
(41, 4, 3, 12.00, '2026-08-05', '2026-08-05 13:15:21', '2026-08-05 13:15:21'),
(42, 4, 4, 10.00, '2026-08-05', '2026-08-05 13:15:21', '2026-08-05 13:15:21'),
(43, 5, 1, 14.00, '2026-08-05', '2026-08-05 13:15:21', '2026-08-05 13:15:21'),
(44, 5, 2, 9.00, '2026-08-05', '2026-08-05 13:15:21', '2026-08-05 13:15:21'),
(45, 5, 3, 16.00, '2026-08-05', '2026-08-05 13:15:21', '2026-08-05 13:15:21'),
(46, 5, 4, 7.00, '2026-08-05', '2026-08-05 13:15:21', '2026-08-05 13:15:21'),
(47, 6, 1, 30.00, '2026-08-05', '2026-08-05 13:15:21', '2026-08-05 13:15:21');

-- --------------------------------------------------------

--
-- Table structure for table `uom`
--

CREATE TABLE `uom` (
  `uom_id` int(11) NOT NULL,
  `uom_name` varchar(30) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `uom`
--

INSERT INTO `uom` (`uom_id`, `uom_name`, `created_at`, `updated_at`) VALUES
(1, 'PCS', '2026-07-19 18:39:27', '2026-07-19 18:39:27'),
(2, 'KG', '2026-07-19 18:39:27', '2026-07-19 18:39:27'),
(3, 'LITER', '2026-07-19 18:39:27', '2026-07-19 18:39:27'),
(4, 'BOX', '2026-07-19 18:39:27', '2026-07-19 18:39:27'),
(5, 'PACK', '2026-07-26 18:10:38', '2026-07-26 18:10:38'),
(6, 'GRAM', '2026-07-26 18:10:38', '2026-07-26 18:10:38'),
(8, 'ompreng MBG', '2026-07-31 17:00:26', '2026-07-31 17:00:37');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `user_id` int(11) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `role_id` int(11) NOT NULL,
  `outlet_id` int(11) DEFAULT NULL,
  `status` enum('Active','Inactive') NOT NULL DEFAULT 'Active'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`user_id`, `username`, `password`, `full_name`, `role_id`, `outlet_id`, `status`) VALUES
(17, 'dayendels', '$2y$10$AfmaHl0gRtjmyjtU0OAuNuLyS7QVSa0QWUpOPZKU4SfR7lNWVqlZ.', 'Veydayen Fatzla Al Fiansyach', 1, NULL, 'Active');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `audit_visit`
--
ALTER TABLE `audit_visit`
  ADD PRIMARY KEY (`audit_id`),
  ADD KEY `fk_auditvisit_outlet` (`outlet_id`),
  ADD KEY `fk_auditvisit_item` (`item_number`);

--
-- Indexes for table `data_usage`
--
ALTER TABLE `data_usage`
  ADD PRIMARY KEY (`du_id`),
  ADD KEY `fk_usage_item` (`item_id`),
  ADD KEY `fk_usage_outlet` (`outlet_id`);

--
-- Indexes for table `item_category`
--
ALTER TABLE `item_category`
  ADD PRIMARY KEY (`item_category_id`),
  ADD UNIQUE KEY `item_category_name` (`item_category_name`);

--
-- Indexes for table `item_class`
--
ALTER TABLE `item_class`
  ADD PRIMARY KEY (`itemclass_id`),
  ADD UNIQUE KEY `itemclass_name` (`itemclass_name`);

--
-- Indexes for table `master_item`
--
ALTER TABLE `master_item`
  ADD PRIMARY KEY (`item_id`),
  ADD UNIQUE KEY `item_number` (`item_number`),
  ADD KEY `fk_masteritem_itemclass` (`itemclass_id`),
  ADD KEY `fk_masteritem_baseuom` (`base_uom_id`),
  ADD KEY `fk_masteritem_purchuom` (`purch_uom_id`),
  ADD KEY `fk_masteritem_category` (`item_category_id`),
  ADD KEY `fk_masteritem_outlet` (`outlet_id`);

--
-- Indexes for table `movement`
--
ALTER TABLE `movement`
  ADD PRIMARY KEY (`movement_id`),
  ADD KEY `fk_movement_item` (`item_id`),
  ADD KEY `fk_movement_outlet` (`outlet_id`);

--
-- Indexes for table `outlet`
--
ALTER TABLE `outlet`
  ADD PRIMARY KEY (`outlet_id`),
  ADD UNIQUE KEY `outlet_name` (`outlet_name`);

--
-- Indexes for table `receiving`
--
ALTER TABLE `receiving`
  ADD PRIMARY KEY (`receiving_id`);

--
-- Indexes for table `resep`
--
ALTER TABLE `resep`
  ADD PRIMARY KEY (`resep_id`),
  ADD KEY `fk_resep_itemcode` (`item_id`),
  ADD KEY `fk_resep_uom` (`uom_id`);

--
-- Indexes for table `roles`
--
ALTER TABLE `roles`
  ADD PRIMARY KEY (`role_id`);

--
-- Indexes for table `sales`
--
ALTER TABLE `sales`
  ADD PRIMARY KEY (`sales_id`);

--
-- Indexes for table `soh`
--
ALTER TABLE `soh`
  ADD PRIMARY KEY (`soh_id`),
  ADD UNIQUE KEY `uq_soh` (`item_id`,`outlet_id`),
  ADD KEY `fk_soh_outlet` (`outlet_id`);

--
-- Indexes for table `uom`
--
ALTER TABLE `uom`
  ADD PRIMARY KEY (`uom_id`),
  ADD UNIQUE KEY `uom_name` (`uom_name`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`user_id`),
  ADD UNIQUE KEY `idx_username` (`username`),
  ADD KEY `fk_users_role` (`role_id`),
  ADD KEY `fk_users_outlet` (`outlet_id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `audit_visit`
--
ALTER TABLE `audit_visit`
  MODIFY `audit_id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `data_usage`
--
ALTER TABLE `data_usage`
  MODIFY `du_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=32;

--
-- AUTO_INCREMENT for table `item_category`
--
ALTER TABLE `item_category`
  MODIFY `item_category_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `item_class`
--
ALTER TABLE `item_class`
  MODIFY `itemclass_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=36;

--
-- AUTO_INCREMENT for table `master_item`
--
ALTER TABLE `master_item`
  MODIFY `item_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT for table `movement`
--
ALTER TABLE `movement`
  MODIFY `movement_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT for table `outlet`
--
ALTER TABLE `outlet`
  MODIFY `outlet_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `receiving`
--
ALTER TABLE `receiving`
  MODIFY `receiving_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `resep`
--
ALTER TABLE `resep`
  MODIFY `resep_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `roles`
--
ALTER TABLE `roles`
  MODIFY `role_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `sales`
--
ALTER TABLE `sales`
  MODIFY `sales_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=108;

--
-- AUTO_INCREMENT for table `soh`
--
ALTER TABLE `soh`
  MODIFY `soh_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=48;

--
-- AUTO_INCREMENT for table `uom`
--
ALTER TABLE `uom`
  MODIFY `uom_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `user_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=18;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `audit_visit`
--
ALTER TABLE `audit_visit`
  ADD CONSTRAINT `fk_auditvisit_item` FOREIGN KEY (`item_number`) REFERENCES `master_item` (`item_number`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_auditvisit_outlet` FOREIGN KEY (`outlet_id`) REFERENCES `outlet` (`outlet_id`) ON UPDATE CASCADE;

--
-- Constraints for table `data_usage`
--
ALTER TABLE `data_usage`
  ADD CONSTRAINT `fk_usage_item` FOREIGN KEY (`item_id`) REFERENCES `master_item` (`item_id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_usage_outlet` FOREIGN KEY (`outlet_id`) REFERENCES `outlet` (`outlet_id`) ON UPDATE CASCADE;

--
-- Constraints for table `master_item`
--
ALTER TABLE `master_item`
  ADD CONSTRAINT `fk_masteritem_baseuom` FOREIGN KEY (`base_uom_id`) REFERENCES `uom` (`uom_id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_masteritem_category` FOREIGN KEY (`item_category_id`) REFERENCES `item_category` (`item_category_id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_masteritem_itemclass` FOREIGN KEY (`itemclass_id`) REFERENCES `item_class` (`itemclass_id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_masteritem_outlet` FOREIGN KEY (`outlet_id`) REFERENCES `outlet` (`outlet_id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_masteritem_purchuom` FOREIGN KEY (`purch_uom_id`) REFERENCES `uom` (`uom_id`) ON UPDATE CASCADE;

--
-- Constraints for table `movement`
--
ALTER TABLE `movement`
  ADD CONSTRAINT `fk_movement_item` FOREIGN KEY (`item_id`) REFERENCES `master_item` (`item_id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_movement_outlet` FOREIGN KEY (`outlet_id`) REFERENCES `outlet` (`outlet_id`) ON UPDATE CASCADE;

--
-- Constraints for table `resep`
--
ALTER TABLE `resep`
  ADD CONSTRAINT `fk_resep_item_id` FOREIGN KEY (`item_id`) REFERENCES `master_item` (`item_id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_resep_uom` FOREIGN KEY (`uom_id`) REFERENCES `uom` (`uom_id`) ON UPDATE CASCADE;

--
-- Constraints for table `soh`
--
ALTER TABLE `soh`
  ADD CONSTRAINT `fk_soh_item` FOREIGN KEY (`item_id`) REFERENCES `master_item` (`item_id`),
  ADD CONSTRAINT `fk_soh_outlet` FOREIGN KEY (`outlet_id`) REFERENCES `outlet` (`outlet_id`);

--
-- Constraints for table `users`
--
ALTER TABLE `users`
  ADD CONSTRAINT `fk_users_outlet` FOREIGN KEY (`outlet_id`) REFERENCES `outlet` (`outlet_id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_users_role` FOREIGN KEY (`role_id`) REFERENCES `roles` (`role_id`) ON UPDATE CASCADE;

--
-- Perbaikan struktur, 26 Desember 2026 (sama dengan perbaikan.sql)
--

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
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
