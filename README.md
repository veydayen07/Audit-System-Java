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

## Menjalankan di Apache NetBeans

1. **File > Open Project** > pilih folder `Project-Netbeans/stock-audit-system`.
2. Klik **Clean and Build** (`Shift+F11`).
3. Klik **Run** (`F6`).
4. Login menggunakan akun yang terdaftar di tabel `users` pada `audit_db` (misalnya `dayendels`), atau klik **Register** pada form login untuk mendaftarkan akun baru sebagai `Superadmin`.

## Modul & Fitur

- **Autentikasi (`FormLoginFrame`, `RegisterFrame`)**: Login dengan verifikasi BCrypt yang kompatibel dengan PHP (`$2y$` / `$2a$`), cek status `Active`, serta registrasi akun baru.
- **Dashboard (`DashboardPanel`)**: 4 kartu ringkasan KPI (`Total Sales Amount`, `Total Receiving Value`, `Stock Movements`, `Stock On Hand Qty`), filter modul laporan + rentang tanggal, paginasi, serta **Print / Export Report** ke PDF.
- **Master Data (Dropdown Sidebar)**:
  - **Master Items (`MasterItemPanel`)**: CRUD lengkap + pencarian + paginasi + **Export PDF**.
  - **Item Category (`ItemCategoryPanel`)**: CRUD + pencarian + paginasi.
  - **Item Class (`ItemClassPanel`)**: CRUD + pencarian + paginasi.
  - **Outlets (`OutletsPanel`)**: CRUD + pencarian + paginasi + **Export PDF**.
  - **Unit of Measure (`UomPanel`)**: CRUD + pencarian + paginasi.
- **Receiving (`ReceivingPanel`)**: Pencatatan penerimaan PO (21 atribut), kalkulasi otomatis *Extended Cost*, pencarian, paginasi, dan **Import Excel/CSV** transaksional.
- **Movement (`MovementPanel`)**: Pencatatan pergerakan barang (`Waste` / `Pemakaian`), auto-fill deskripsi & UOM, serta penarikan total `qty` otomatis dari tabel `data_usage` sesuai item, outlet, dan rentang tanggal.
- **Stock on Hand (`StockOnHandPanel`)**: Pencatatan stok per kombinasi unik `(item_id, outlet_id)` dengan validasi anti-duplikasi dan modal Edit.
- **Recipe (`RecipePanel`)**: Menghubungkan kode menu pada `sales` dengan bahan baku di `master_item`, menghitung otomatis `Waste (%) = (Initial - Final) / 100`, `Qty Sold`, dan `Ext Qty`.
- **Sales (`SalesPanel`)**: Pencatatan penjualan per faktur, kalkulasi otomatis `Extended Price`, pencarian, paginasi, dan **Import Excel/CSV** transaksional.
- **Data Usage (`DataUsagePanel`)**: Pencatatan pemakaian harian per item, outlet, dan tanggal.
- **About Us (`AboutUsPanel`)**: Informasi profil tim pengembang.
