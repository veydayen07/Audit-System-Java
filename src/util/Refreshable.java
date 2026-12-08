package util;

/**
 * Kontrak bagi panel konten agar dapat memuat ulang data terbaru saat dibuka dari navigasi.
 */
public interface Refreshable {
    void refreshData();
}
