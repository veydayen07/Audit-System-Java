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
-- Constraints for table `master_item`
--
ALTER TABLE `master_item`
  ADD CONSTRAINT `fk_masteritem_baseuom` FOREIGN KEY (`base_uom_id`) REFERENCES `uom` (`uom_id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_masteritem_category` FOREIGN KEY (`item_category_id`) REFERENCES `item_category` (`item_category_id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_masteritem_itemclass` FOREIGN KEY (`itemclass_id`) REFERENCES `item_class` (`itemclass_id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_masteritem_outlet` FOREIGN KEY (`outlet_id`) REFERENCES `outlet` (`outlet_id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_masteritem_purchuom` FOREIGN KEY (`purch_uom_id`) REFERENCES `uom` (`uom_id`) ON UPDATE CASCADE;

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
ALTER TABLE resep ADD UNIQUE KEY uq_resep (item_resep_code, item_id);

-- Nama outlet boleh lebih dari 20 huruf
ALTER TABLE receiving MODIFY outlet VARCHAR(100) NOT NULL;

-- --------------------------------------------------------
-- Demo Seed Data Hiro Group (lengkap di semua tabel & sesuai flow aplikasi)
-- Password seluruh akun demo = sama dengan password akun Superadmin (BCrypt $2y$10$...)
-- --------------------------------------------------------

-- 1. Outlets Hiro Group (ID 1-4 eksisting + 5-10 outlet baru)
INSERT IGNORE INTO `outlet` (`outlet_id`, `outlet_name`) VALUES
(5, 'Sushi Hiro Senopati'),
(6, 'Sushi Hiro PIK Pantjoran'),
(7, 'Sushi Hiro Grand Indonesia'),
(8, 'Sushi Hiro Kelapa Gading'),
(9, 'Sushi Hiro Pondok Indah Mall'),
(10, 'Sushi Hiro Kota Kasablanka');

-- 2. Item Category (ID 1-5 eksisting + 6-10 kategori F&B)
INSERT IGNORE INTO `item_category` (`item_category_id`, `item_category_name`) VALUES
(6, 'Fresh Seafood & Fish'),
(7, 'Rice & Nori'),
(8, 'Sauces & Seasoning'),
(9, 'Dairy & Dessert Base'),
(10, 'Takeaway Packaging');

-- 3. Item Class (ID 1-6,10 eksisting + 11-16 kelas operasional)
INSERT IGNORE INTO `item_class` (`itemclass_id`, `itemclass_name`) VALUES
(11, 'Sushi Grade Fish'),
(12, 'Fresh Produce'),
(13, 'Dry Condiments'),
(14, 'Beverage Concentrates'),
(15, 'Kitchen Supplies'),
(16, 'Operational Assets');

-- 4. Unit of Measure / UoM (ID 1-6,8 eksisting + 9-14)
INSERT IGNORE INTO `uom` (`uom_id`, `uom_name`) VALUES
(9, 'BOTOL'),
(10, 'KALENG'),
(11, 'ROLL'),
(12, 'TRAY'),
(13, 'SACHET'),
(14, 'ML');

-- 5. Users Multi-Role (Superadmin, Auditor, dan Staff Outlet terikat ke outlet_id masing-masing)
INSERT IGNORE INTO `users` (`user_id`, `username`, `password`, `full_name`, `role_id`, `outlet_id`, `status`) VALUES
(18, 'auditor_hiro', '$2y$10$AfmaHl0gRtjmyjtU0OAuNuLyS7QVSa0QWUpOPZKU4SfR7lNWVqlZ.', 'Auditor Pusat Hiro Group', 2, NULL, 'Active'),
(19, 'auditor_ops', '$2y$10$AfmaHl0gRtjmyjtU0OAuNuLyS7QVSa0QWUpOPZKU4SfR7lNWVqlZ.', 'Raka Pratama (Auditor)', 2, NULL, 'Active'),
(20, 'staff_jakpus', '$2y$10$AfmaHl0gRtjmyjtU0OAuNuLyS7QVSa0QWUpOPZKU4SfR7lNWVqlZ.', 'Staff Outlet Jakarta Pusat', 3, 1, 'Active'),
(21, 'staff_bekasi', '$2y$10$AfmaHl0gRtjmyjtU0OAuNuLyS7QVSa0QWUpOPZKU4SfR7lNWVqlZ.', 'Staff Outlet Bekasi Barat', 3, 2, 'Active'),
(22, 'staff_bandung', '$2y$10$AfmaHl0gRtjmyjtU0OAuNuLyS7QVSa0QWUpOPZKU4SfR7lNWVqlZ.', 'Staff Outlet Bandung', 3, 3, 'Active'),
(23, 'staff_surabaya', '$2y$10$AfmaHl0gRtjmyjtU0OAuNuLyS7QVSa0QWUpOPZKU4SfR7lNWVqlZ.', 'Staff Outlet Surabaya', 3, 4, 'Active'),
(24, 'staff_senopati', '$2y$10$AfmaHl0gRtjmyjtU0OAuNuLyS7QVSa0QWUpOPZKU4SfR7lNWVqlZ.', 'Staff Sushi Hiro Senopati', 3, 5, 'Active'),
(25, 'staff_pik', '$2y$10$AfmaHl0gRtjmyjtU0OAuNuLyS7QVSa0QWUpOPZKU4SfR7lNWVqlZ.', 'Staff Sushi Hiro PIK', 3, 6, 'Active'),
(26, 'staff_inactive', '$2y$10$AfmaHl0gRtjmyjtU0OAuNuLyS7QVSa0QWUpOPZKU4SfR7lNWVqlZ.', 'Akun Nonaktif Demo', 3, 1, 'Inactive');

-- 6. Master Item (ID 1-8 eksisting + 9-22 bahan makanan & perlengkapan Sushi Hiro)
INSERT IGNORE INTO `master_item` (`item_id`, `item_number`, `item_desc`, `itemclass_id`, `base_uom_id`, `purch_uom_id`, `standart_cost`, `current_cost`, `qty_purch_uom`, `price_list`, `item_category_id`, `outlet_id`) VALUES
(9, 'ITM-008', 'Salmon Trout Fillet', 11, 2, 4, 205000.00, 210000.00, 10, 240000.00, 6, 1),
(10, 'ITM-009', 'Tuna Akami Sashimi Grade', 11, 2, 4, 185000.00, 190000.00, 10, 220000.00, 6, 1),
(11, 'ITM-010', 'Kani Stick (Imitation Crab)', 11, 5, 4, 38000.00, 40000.00, 20, 48000.00, 6, 1),
(12, 'ITM-011', 'Roasted Sushi Nori (100 Sheets)', 13, 5, 4, 95000.00, 98000.00, 10, 115000.00, 7, 1),
(13, 'ITM-012', 'Kikkoman Soy Sauce 1.8L', 13, 9, 4, 68000.00, 70000.00, 6, 82000.00, 8, 2),
(14, 'ITM-013', 'Kewpie Mayonnaise 1Kg', 13, 5, 4, 48000.00, 50000.00, 12, 60000.00, 8, 2),
(15, 'ITM-014', 'Avocado Hass Import', 12, 2, 4, 72000.00, 75000.00, 5, 90000.00, 6, 5),
(16, 'ITM-015', 'Tobiko Orange Roe 500gr', 11, 5, 4, 145000.00, 150000.00, 10, 175000.00, 6, 5),
(17, 'ITM-016', 'Ocha Green Tea Leaves 1Kg', 14, 5, 4, 85000.00, 88000.00, 10, 105000.00, 2, 1),
(18, 'ITM-017', 'Fresh Milk Horeca 1L', 14, 3, 4, 21000.00, 22500.00, 12, 26000.00, 9, 3),
(19, 'ITM-018', 'Takeaway Sushi Roll Box', 15, 1, 4, 1800.00, 1950.00, 200, 2500.00, 10, 6),
(20, 'ITM-019', 'Unagi Kabayaki Roasted Eel', 11, 2, 4, 265000.00, 275000.00, 10, 315000.00, 6, 6),
(21, 'ITM-020', 'Miso Paste Shiro 1Kg', 13, 5, 4, 52000.00, 55000.00, 10, 65000.00, 8, 4),
(22, 'ITM-021', 'Tempura Flour Batter Mix 1Kg', 13, 5, 4, 32000.00, 34000.00, 20, 42000.00, 7, 7);

-- 7. Receiving (update outlet_id lama + tambah transaksi receiving multi-bulan & multi-outlet)
UPDATE receiving SET outlet_id = 1 WHERE outlet_id IS NULL;

INSERT IGNORE INTO `receiving` (`receiving_id`, `pop_receipt_number`, `pop_type`, `receipt_date`, `po_number`, `item_number`, `item_description`, `qty_shipped`, `qty_invoiced`, `u_of_m`, `unit_cost`, `extended_cost`, `vendor_id`, `vendor_name`, `posting_status`, `posted_user_id`, `item_class_code`, `clas_flag`, `item_category`, `qty_uom`, `outlet`, `qty_return`, `outlet_id`) VALUES
(7, '2608SH0000010001', 'Shipment/Invoice', '2026-08-03', '2608PO0000101', 'ITM-001', 'Beras Premium', 100.0000, 100.0000, 'KG', 15500.00, 1550000.00, 'V001', 'PT Pangan Nusantara', 'Posted', 'dayendels', 'RAW MATERIAL', 'FOOD', 'MBG', 1.0000, 'Outlet Jakarta Pusat', 0.0000, 1),
(8, '2608SH0000010002', 'Shipment/Invoice', '2026-08-04', '2608PO0000102', 'ITM-002', 'Sirup Vanilla', 12.0000, 12.0000, 'BOX', 85000.00, 1020000.00, 'V002', 'CV Rasa Sentosa', 'Posted', 'dayendels', 'RAW MATERIAL', 'FOOD', 'Beverage', 12.0000, 'Outlet Jakarta Pusat', 0.0000, 1),
(9, '2608SH0000010003', 'Shipment/Invoice', '2026-08-05', '2608PO0000103', 'ITM-003', 'Gelas Plastik 16oz', 500.0000, 500.0000, 'PCS', 550.00, 275000.00, 'V003', 'PT Kemasan Prima', 'Posted', 'dayendels', 'SUPPLIES', 'NON FOOD', 'Packaging', 1000.0000, 'Outlet Bekasi Barat hiu', 0.0000, 2),
(10, '2608SH0000010004', 'Shipment/Invoice', '2026-08-05', '2608PO0000104', 'ITM-004', 'Biji Kopi Arabica 1Kg', 20.0000, 20.0000, 'KG', 125000.00, 2500000.00, 'V004', 'PT Kopi Nusantara', 'Posted', 'dayendels', 'RAW MATERIAL', 'FOOD', 'Beverage', 1.0000, 'Outlet Bandung', 0.0000, 3),
(11, '2608SH0000010005', 'Shipment/Invoice', '2026-08-06', '2608PO0000105', 'ITM-007', 'Gula Pasir 1 Kg', 40.0000, 40.0000, 'PACK', 14500.00, 580000.00, 'V001', 'PT Pangan Nusantara', 'Posted', 'dayendels', 'RAW MATERIAL', 'FOOD', 'MBG', 20.0000, 'Outlet Jakarta Pusat', 0.0000, 1),
(12, '2610SH0000010006', 'Shipment/Invoice', '2026-10-08', '2610PO0000201', 'ITM-001', 'Beras Premium', 80.0000, 80.0000, 'KG', 15500.00, 1240000.00, 'V001', 'PT Pangan Nusantara', 'Posted', 'auditor_hiro', 'RAW MATERIAL', 'FOOD', 'MBG', 1.0000, 'Outlet Jakarta Pusat', 0.0000, 1),
(13, '2610SH0000010007', 'Shipment/Invoice', '2026-10-12', '2610PO0000202', 'ITM-008', 'Salmon Trout Fillet', 35.0000, 35.0000, 'KG', 210000.00, 7350000.00, 'I010', 'INDOGUNA UTAMA PT', 'Posted', 'auditor_hiro', 'SUSHI GRADE', 'FOOD', 'Fresh Seafood & Fish', 10.0000, 'Outlet Jakarta Pusat', 0.0000, 1),
(14, '2610SH0000010008', 'Shipment/Invoice', '2026-10-15', '2610PO0000203', 'ITM-010', 'Kani Stick (Imitation Crab)', 25.0000, 25.0000, 'PACK', 40000.00, 1000000.00, 'I010', 'INDOGUNA UTAMA PT', 'Posted', 'auditor_hiro', 'SUSHI GRADE', 'FOOD', 'Fresh Seafood & Fish', 20.0000, 'Outlet Jakarta Pusat', 0.0000, 1),
(15, '2611SH0000010009', 'Shipment/Invoice', '2026-11-04', '2611PO0000301', 'ITM-001', 'Beras Premium', 120.0000, 120.0000, 'KG', 15500.00, 1860000.00, 'V001', 'PT Pangan Nusantara', 'Posted', 'dayendels', 'RAW MATERIAL', 'FOOD', 'MBG', 1.0000, 'Outlet Jakarta Pusat', 0.0000, 1),
(16, '2611SH0000010010', 'Shipment/Invoice', '2026-11-07', '2611PO0000302', 'ITM-008', 'Salmon Trout Fillet', 45.0000, 45.0000, 'KG', 210000.00, 9450000.00, 'I010', 'INDOGUNA UTAMA PT', 'Posted', 'dayendels', 'SUSHI GRADE', 'FOOD', 'Fresh Seafood & Fish', 10.0000, 'Outlet Jakarta Pusat', 0.0000, 1),
(17, '2611SH0000010011', 'Shipment/Invoice', '2026-11-10', '2611PO0000303', 'ITM-016', 'Ocha Green Tea Leaves 1Kg', 15.0000, 15.0000, 'PACK', 88000.00, 1320000.00, 'V005', 'PT Teh Matcha Jaya', 'Posted', 'dayendels', 'BEVERAGE', 'FOOD', 'Beverage', 10.0000, 'Outlet Jakarta Pusat', 0.0000, 1),
(18, '2611SH0000010012', 'Shipment/Invoice', '2026-11-14', '2611PO0000304', 'ITM-008', 'Salmon Trout Fillet', 30.0000, 30.0000, 'KG', 210000.00, 6300000.00, 'I010', 'INDOGUNA UTAMA PT', 'Posted', 'auditor_hiro', 'SUSHI GRADE', 'FOOD', 'Fresh Seafood & Fish', 10.0000, 'Sushi Hiro Senopati', 0.0000, 5),
(19, '2611SH0000010013', 'Shipment/Invoice', '2026-11-18', '2611PO0000305', 'ITM-014', 'Avocado Hass Import', 20.0000, 20.0000, 'KG', 75000.00, 1500000.00, 'V006', 'PT Segar Buah Indo', 'Posted', 'auditor_hiro', 'PRODUCE', 'FOOD', 'Fresh Seafood & Fish', 5.0000, 'Sushi Hiro Senopati', 0.0000, 5),
(20, '2611SH0000010014', 'Shipment/Invoice', '2026-11-22', '2611PO0000306', 'ITM-018', 'Takeaway Sushi Roll Box', 400.0000, 400.0000, 'PCS', 1950.00, 780000.00, 'V003', 'PT Kemasan Prima', 'Posted', 'dayendels', 'SUPPLIES', 'NON FOOD', 'Takeaway Packaging', 200.0000, 'Sushi Hiro PIK Pantjoran', 0.0000, 6),
(21, '2612SH0000010015', 'Shipment/Invoice', '2026-12-03', '2612PO0000401', 'ITM-001', 'Beras Premium', 90.0000, 90.0000, 'KG', 15500.00, 1395000.00, 'V001', 'PT Pangan Nusantara', 'Posted', 'dayendels', 'RAW MATERIAL', 'FOOD', 'MBG', 1.0000, 'Outlet Jakarta Pusat', 0.0000, 1),
(22, '2612SH0000010016', 'Shipment/Invoice', '2026-12-06', '2612PO0000402', 'ITM-008', 'Salmon Trout Fillet', 50.0000, 50.0000, 'KG', 210000.00, 10500000.00, 'I010', 'INDOGUNA UTAMA PT', 'Posted', 'dayendels', 'SUSHI GRADE', 'FOOD', 'Fresh Seafood & Fish', 10.0000, 'Outlet Jakarta Pusat', 0.0000, 1),
(23, '2612SH0000010017', 'Shipment/Invoice', '2026-12-09', '2612PO0000403', 'ITM-011', 'Roasted Sushi Nori (100 Sheets)', 30.0000, 30.0000, 'PACK', 98000.00, 2940000.00, 'V007', 'PT Lautan Nori', 'Posted', 'auditor_hiro', 'DRY GOODS', 'FOOD', 'Rice & Nori', 10.0000, 'Outlet Jakarta Pusat', 0.0000, 1),
(24, '2612SH0000010018', 'Shipment/Invoice', '2026-12-12', '2612PO0000404', 'ITM-012', 'Kikkoman Soy Sauce 1.8L', 18.0000, 18.0000, 'BOTOL', 70000.00, 1260000.00, 'V008', 'PT Bumbu Asia', 'Posted', 'auditor_hiro', 'CONDIMENT', 'FOOD', 'Sauces & Seasoning', 6.0000, 'Outlet Bekasi Barat hiu', 0.0000, 2),
(25, '2612SH0000010019', 'Shipment/Invoice', '2026-12-15', '2612PO0000405', 'ITM-016', 'Ocha Green Tea Leaves 1Kg', 20.0000, 20.0000, 'PACK', 88000.00, 1760000.00, 'V005', 'PT Teh Matcha Jaya', 'Posted', 'dayendels', 'BEVERAGE', 'FOOD', 'Beverage', 10.0000, 'Outlet Bandung', 0.0000, 3),
(26, '2612SH0000010020', 'Shipment/Invoice', '2026-12-18', '2612PO0000406', 'ITM-019', 'Unagi Kabayaki Roasted Eel', 25.0000, 25.0000, 'KG', 275000.00, 6875000.00, 'I010', 'INDOGUNA UTAMA PT', 'Posted', 'dayendels', 'SUSHI GRADE', 'FOOD', 'Fresh Seafood & Fish', 10.0000, 'Sushi Hiro PIK Pantjoran', 0.0000, 6);

-- 8. Sales (update outlet_id lama + tambah transaksi sales Okt/Nov/Des 2026 di berbagai outlet)
UPDATE sales SET outlet_id = 1 WHERE outlet_id IS NULL;

INSERT IGNORE INTO `sales` (`sales_id`, `no_invoice`, `item_number`, `item_description`, `quantity`, `unit_price`, `extended_price`, `tanggal`, `outlet_id`) VALUES
(108, 'SHJP26100001', 'SH00580', 'GOHAN', 4, 12.00, 48.00, '2026-10-10', 1),
(109, 'SHJP26100001', 'SH00295', 'SHIOK MAKI', 2, 168.00, 336.00, '2026-10-10', 1),
(110, 'SHJP26100002', 'SH00265', 'SALMON MAKI', 5, 48.00, 240.00, '2026-10-14', 1),
(111, 'SHJP26100002', 'SH00008', 'KANI SALAD', 6, 45.00, 270.00, '2026-10-14', 1),
(112, 'SHJP26100003', 'SH00477', 'ICED OCHA', 10, 15.00, 150.00, '2026-10-20', 1),
(113, 'SHJP26110001', 'SH00580', 'GOHAN', 3, 12.00, 36.00, '2026-11-05', 1),
(114, 'SHJP26110001', 'SH00295', 'SHIOK MAKI', 2, 168.00, 336.00, '2026-11-05', 1),
(115, 'SHJP26110002', 'SH00265', 'SALMON MAKI', 6, 48.00, 288.00, '2026-11-12', 1),
(116, 'SHJP26110002', 'SH00477', 'ICED OCHA', 8, 15.00, 120.00, '2026-11-12', 1),
(117, 'SHJP26110003', 'SH00478', 'HOT OCHA', 4, 15.00, 60.00, '2026-11-18', 1),
(118, 'SHJP26110004', 'SH00288', 'SALMON MENTAI ROLL', 10, 120.00, 1200.00, '2026-11-22', 1),
(119, 'SHJP26110004', 'SH00008', 'KANI SALAD', 5, 45.00, 225.00, '2026-11-22', 1),
(120, 'SHSN26110001', 'SH00288', 'SALMON MENTAI ROLL', 8, 120.00, 960.00, '2026-11-15', 5),
(121, 'SHSN26110001', 'SH00072', 'SALMON AVOCADO SALAD SESAME DRESSING', 6, 70.00, 420.00, '2026-11-15', 5),
(122, 'SHJP26120001', 'SH00580', 'GOHAN', 5, 12.00, 60.00, '2026-12-04', 1),
(123, 'SHJP26120001', 'SH00295', 'SHIOK MAKI', 2, 168.00, 336.00, '2026-12-04', 1),
(124, 'SHJP26120002', 'SH00265', 'SALMON MAKI', 4, 48.00, 192.00, '2026-12-08', 1),
(125, 'SHJP26120002', 'SH00477', 'ICED OCHA', 12, 15.00, 180.00, '2026-12-08', 1),
(126, 'SHJP26120003', 'SH00288', 'SALMON MENTAI ROLL', 6, 120.00, 720.00, '2026-12-12', 1),
(127, 'SHJP26120003', 'SH00446', 'HOKKAIDO MILK PUDDING', 8, 28.00, 224.00, '2026-12-12', 1),
(128, 'SHBB26120001', 'SH00008', 'KANI SALAD', 4, 45.00, 180.00, '2026-12-14', 2),
(129, 'SHBB26120001', 'SH00032', 'TIGER ROLL CHEESE', 3, 130.00, 390.00, '2026-12-14', 2),
(130, 'SHBD26120001', 'SH00477', 'ICED OCHA', 10, 15.00, 150.00, '2026-12-16', 3),
(131, 'SHPI26120001', 'SH00530', 'SUSHI ROLL BOX', 25, 5.00, 125.00, '2026-12-19', 6);

-- 9. Resep bahan baku menu Sushi Hiro terhubung ke item sales (waste = (initial - final) / initial * 100)
INSERT IGNORE INTO `resep` (`resep_id`, `item_resep_code`, `resep_desc`, `item_id`, `final_weight`, `initial_weight`, `waste`, `uom_id`) VALUES
(2, 'SH00580', 'GOHAN', 1, 1.8000, 2.0000, 10.00, 2),
(3, 'SH00295', 'SHIOK MAKI', 1, 2.5000, 3.0000, 16.67, 2),
(4, 'SH00265', 'SALMON MAKI', 9, 1.6000, 2.0000, 20.00, 2),
(5, 'SH00288', 'SALMON MENTAI ROLL', 9, 1.8000, 2.2500, 20.00, 2),
(6, 'SH00072', 'SALMON AVOCADO SALAD SESAME DRESSING', 15, 1.2000, 1.5000, 20.00, 2),
(7, 'SH00008', 'KANI SALAD', 11, 0.9000, 1.0000, 10.00, 5),
(8, 'SH00477', 'ICED OCHA', 17, 0.4500, 0.5000, 10.00, 5),
(9, 'SH00478', 'HOT OCHA', 17, 0.4500, 0.5000, 10.00, 5),
(10, 'SH00446', 'HOKKAIDO MILK PUDDING', 18, 0.8500, 1.0000, 15.00, 3),
(11, 'SH00032', 'TIGER ROLL CHEESE', 12, 0.9000, 1.0000, 10.00, 5),
(12, 'SH00530', 'SUSHI ROLL BOX', 19, 1.0000, 1.0000, 0.00, 1),
(13, 'SH00063', 'MISO SOUP', 21, 0.4500, 0.5000, 10.00, 5),
(14, 'SH00365', 'YASAI TEMPURA', 22, 0.8000, 1.0000, 20.00, 5);

-- 10. Stock on Hand (soh): lengkapi seluruh outlet + baris default 0 qty (termasuk untuk test Stock Out warning)
INSERT IGNORE INTO `soh` (`item_id`, `outlet_id`, `qty`, `date_soh`) VALUES
(6, 4, 15.00, '2026-12-20'),
(7, 1, 55.00, '2026-12-20'),
(7, 2, 30.00, '2026-12-20'),
(7, 3, 25.00, '2026-12-20'),
(8, 2, 0.00, '2026-12-20'),
(9, 1, 32.00, '2026-12-20'),
(9, 5, 24.00, '2026-12-20'),
(9, 6, 18.00, '2026-12-20'),
(10, 1, 14.00, '2026-12-20'),
(10, 5, 11.00, '2026-12-20'),
(11, 1, 22.00, '2026-12-20'),
(11, 2, 16.00, '2026-12-20'),
(12, 1, 45.00, '2026-12-20'),
(12, 2, 28.00, '2026-12-20'),
(13, 2, 20.00, '2026-12-20'),
(14, 2, 0.00, '2026-12-20'),
(15, 5, 15.00, '2026-12-20'),
(16, 5, 9.00, '2026-12-20'),
(17, 1, 18.00, '2026-12-20'),
(17, 3, 22.00, '2026-12-20'),
(18, 3, 36.00, '2026-12-20'),
(19, 6, 350.00, '2026-12-20'),
(20, 6, 20.00, '2026-12-20'),
(21, 4, 15.00, '2026-12-20'),
(22, 7, 0.00, '2026-12-20');

-- 11. Audit Visit (riwayat Agustus, Oktober, dan November 2026; Desember 2026 siap diaudit live!)
-- Rumus: soh_system = (end_balance + receiving) - (sales + qty_pemakaian + qty_waste)
--        audit_qty  = Qty Stock on Hand (soh.qty)
--        Variance (di UI & Report) = audit_qty - soh_system
INSERT IGNORE INTO `audit_visit` (`audit_id`, `outlet_id`, `item_number`, `periode_bulan`, `periode_start`, `periode_end`, `end_balance`, `receiving`, `sales`, `qty_pemakaian`, `qty_waste`, `soh_system`, `audit_qty`) VALUES
-- Periode Agustus 2026
(1, 1, 'ITM-001', '2026-08-01', '2026-08-01', '2026-08-31', 40.0000, 100.0000, 16.0000, 70.0000, 2.5000, 51.5000, 50.0000),
(2, 1, 'ITM-002', '2026-08-01', '2026-08-01', '2026-08-31', 10.0000, 12.0000, 4.0000, 5.0000, 1.0000, 12.0000, 12.0000),
(3, 2, 'ITM-003', '2026-08-01', '2026-08-01', '2026-08-31', 120.0000, 500.0000, 0.0000, 100.0000, 10.0000, 510.0000, 500.0000),
(4, 3, 'ITM-004', '2026-08-01', '2026-08-01', '2026-08-31', 8.0000, 20.0000, 0.0000, 14.0000, 1.5000, 12.5000, 12.0000),
-- Periode Oktober 2026
(5, 1, 'ITM-001', '2026-10-01', '2026-10-01', '2026-10-31', 35.0000, 80.0000, 14.0000, 48.0000, 3.0000, 50.0000, 50.0000),
(6, 1, 'ITM-008', '2026-10-01', '2026-10-01', '2026-10-31', 12.0000, 35.0000, 10.0000, 5.5000, 1.5000, 30.0000, 32.0000),
(7, 1, 'ITM-010', '2026-10-01', '2026-10-01', '2026-10-31', 10.0000, 25.0000, 6.0000, 6.0000, 0.5000, 22.5000, 22.0000),
-- Periode November 2026 (otomatis mengisi End Balance saat Audit Desember 2026 dibuka)
(8, 1, 'ITM-001', '2026-11-01', '2026-11-01', '2026-11-30', 50.0000, 120.0000, 12.0000, 103.0000, 4.0000, 51.0000, 50.0000),
(9, 1, 'ITM-008', '2026-11-01', '2026-11-01', '2026-11-30', 32.0000, 45.0000, 34.5000, 8.5000, 1.5000, 32.5000, 32.0000),
(10, 1, 'ITM-016', '2026-11-01', '2026-11-01', '2026-11-30', 12.0000, 15.0000, 6.0000, 2.5000, 0.5000, 18.0000, 18.0000),
(11, 5, 'ITM-014', '2026-11-01', '2026-11-01', '2026-11-30', 8.0000, 20.0000, 9.0000, 3.0000, 0.5000, 15.5000, 15.0000),
(12, 6, 'ITM-018', '2026-11-01', '2026-11-01', '2026-11-30', 50.0000, 400.0000, 0.0000, 90.0000, 5.0000, 355.0000, 350.0000),
(13, 4, 'ITM-005', '2026-11-01', '2026-11-01', '2026-11-30', 12.0000, 0.0000, 0.0000, 4.5000, 0.5000, 7.0000, 7.0000),
(14, 5, 'ITM-008', '2026-11-01', '2026-11-01', '2026-11-30', 20.0000, 30.0000, 18.0000, 6.5000, 1.0000, 24.5000, 24.0000);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
