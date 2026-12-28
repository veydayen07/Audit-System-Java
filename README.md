# Stock Audit System (NetBeans Java Desktop)

Aplikasi desktop Java Swing (Apache NetBeans Ant Project) yang diselaraskan penuh dengan aplikasi web **Audit System (PHP)** baik dari sisi **skema database (`audit_db`)**, **alur kerja (flow)**, **fitur**, maupun **tampilan antarmuka**.

## Prasyarat

- **Laragon / XAMPP (MySQL/MariaDB)**: database `audit_db` aktif di `localhost:3306`
- **Apache NetBeans 21+** dengan **JDK 21**
- Semua library sudah tersedia di folder `lib/`:
  - `mysql-connector-j-9.7.0.jar`
  - `flatlaf-3.6.2.jar`
  - `jbcrypt-0.4.jar.zip` (kompatibel dengan hash `$2y$` PHP dan `$2a$` Java)
  - `itextpdf-5.5.13.3.jar` (ekspor PDF Master Item, Outlet, dan Dashboard Report)
  - `poi-5.3.0.jar` & `poi-ooxml-5.3.0.jar` beserta dependensinya (impor Excel `.xlsx`, `.xls`, dan `.csv`)

## Koneksi Database

Konfigurasi koneksi berada di `src/db/DBConnection.java` dan terhubung ke database yang sama dengan aplikasi PHP:
- URL: `jdbc:mysql://localhost:3306/audit_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta`
- User: `root`
- Password: *(kosong)*

Jika database `audit_db` belum dibuat, impor berkas `db/audit_db.sql`.

Jika database `audit_db` sudah ada dari versi sebelumnya, backup dulu, lalu jalankan `db/perbaikan.sql` satu kali. Data Receiving dan Sales yang lama perlu diisi `outlet_id`, supaya ikut terhitung di audit. Contohnya ada di bagian akhir berkas itu.

## Menjalankan di Apache NetBeans

1. **File > Open Project** > pilih folder `Project-Netbeans/stock-audit-system`.
2. Klik **Clean and Build** (`Shift+F11`).
3. Klik **Run** (`F6`).
4. Login menggunakan akun yang terdaftar di tabel `users` pada `audit_db` (misalnya `dayendels`). Pembuatan akun baru dilakukan oleh **Superadmin** melalui menu **User Management**. Registrasi awal hanya tersedia selama belum ada akun di tabel `users`.

## Modul & Fitur

- **Autentikasi (`FormLoginFrame`, `RegisterFrame`)**: Login dengan verifikasi BCrypt yang kompatibel dengan PHP (`$2y$` / `$2a$`) dan cek status `Active`. Registrasi awal hanya dapat membuat superadmin pertama.
- **Manajemen User dan Role**: Superadmin mengelola akun dengan role/outlet/status; Auditor mendapat akses aplikasi selain manajemen user dan role. Staff Outlet hanya dapat mengelola Stock on Hand pada outlet akunnya.
- **Dashboard (`DashboardPanel`)**: 4 kartu ringkasan KPI (`Total Sales Amount`, `Total Receiving Value`, `Audit Records`, `Stock On Hand Qty`), filter modul laporan + rentang tanggal, paginasi, serta **Print / Export Report** ke PDF.
- **Master Data (Dropdown Sidebar)**:
  - **Master Items (`MasterItemPanel`)**: CRUD lengkap + pencarian + paginasi + **Export PDF**.
  - **Item Category (`ItemCategoryPanel`)**: CRUD + pencarian + paginasi.
  - **Item Class (`ItemClassPanel`)**: CRUD + pencarian + paginasi.
  - **Outlets (`OutletsPanel`)**: CRUD + pencarian + paginasi + **Export PDF**.
  - **Unit of Measure (`UomPanel`)**: CRUD + pencarian + paginasi.
- **Receiving (`ReceivingPanel`)**: Pencatatan penerimaan PO (21 atribut), kalkulasi otomatis *Extended Cost*, pencarian, paginasi, dan **Import Excel/CSV** transaksional. Item dan outlet dipilih dari data master. Isi kolom Outlet di berkas impor harus sama dengan nama di menu Outlets.
- **Stock on Hand (`StockOnHandPanel`)**: Mekanisme **Stock In** (`+`) dan **Stock Out** (`-`) per kombinasi unik `(item_id, outlet_id)`, otomatis terdaftar dengan qty default `0` saat item baru dibuat di Master Items, pembatasan outlet untuk Staff Outlet tanpa dropdown Outlet, serta penguncian form dengan peringatan apabila memilih Stock Out saat qty masih `0`.
- **Recipe (`RecipePanel`)**: Menghubungkan kode menu pada `sales` dengan bahan baku di `master_item`, menghitung otomatis `Waste (%) = (Initial - Final) / Initial x 100`, `Qty Sold`, dan `Ext Qty`.
- **Sales (`SalesPanel`)**: Pencatatan penjualan per faktur, tanggal dan outlet, kalkulasi otomatis `Extended Price`, pencarian, paginasi, dan **Import Excel/CSV** transaksional. Berkas impor membutuhkan kolom Outlet (kolom H).
- **Audit (`AuditPanel`)**: Rekonsiliasi stok akhir bulanan (`End Balance`, `Receiving`, `Sales`, input manual `Pemakaian` & `Waste`, `SOH Sistem`, dan `Audit Qty`).
- **Reports (`ReportsPanel`)**: 5 jenis laporan cetak berbasis JasperReports (`JasperViewer`) dan grafik interaktif `XChart`.
- **About Us (`AboutUsPanel`)**: Informasi profil tim pengembang.
