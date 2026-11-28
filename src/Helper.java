package util;

import model.HasilAksi;

import javax.swing.JOptionPane;
import java.awt.Component;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Kumpulan FUNCTION bantu (static) yang dipakai berulang oleh class lain.
 * Dipanggil langsung lewat nama class, mis. Helper.isKosong(teks), tanpa membuat objek.
 *
 * Modul 4: function dengan return type (non-void), function void,
 *          parameter dan argumen, modifier public static.
 * Modul 3: perulangan for.
 * Modul 2: if / else.
 */
public class Helper {

    // ===== Function dengan return value =====

    // Mengecek apakah teks null atau hanya berisi spasi
    public static boolean isKosong(String teks) {
        return teks == null || teks.trim().isEmpty();
    }

    // Mengecek apakah seluruh karakter teks adalah angka 0-9
    public static boolean isAngka(String teks) {
        if (isKosong(teks)) {
            return false;
        }
        for (int i = 0; i < teks.length(); i++) {
            char c = teks.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }

    // Mengubah angka menjadi format rupiah, contoh: 1250000 -> "Rp 1.250.000"
    public static String formatRupiah(long angka) {
        String digit = Long.toString(angka);
        StringBuilder hasil = new StringBuilder();
        int hitung = 0;
        for (int i = digit.length() - 1; i >= 0; i--) {
            hasil.insert(0, digit.charAt(i));
            hitung++;
            if (hitung % 3 == 0 && i > 0) {
                hasil.insert(0, '.');
            }
        }
        return "Rp " + hasil;
    }

    // Menghitung persentase bagian terhadap total
    public static double hitungPersen(int bagian, int total) {
        if (total == 0) {
            return 0;
        }
        return (bagian * 100.0) / total;
    }

    // Mengulang sebuah karakter sebanyak n kali (dipakai untuk garis pemisah laporan)
    public static String ulang(char karakter, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sb.append(karakter);
        }
        return sb.toString();
    }

    // Waktu sekarang dalam format tanggal-bulan-tahun jam:menit:detik
    public static String waktuSekarang() {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        return LocalDateTime.now().format(format);
    }

    // ===== Function void (tidak mengembalikan nilai, hanya menjalankan aksi) =====

    public static void tampilkanInfo(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void tampilkanPeringatan(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    // Menampilkan hasil aksi: dialog informasi bila berhasil, dialog peringatan bila gagal
    public static void tampilkanHasil(Component induk, HasilAksi hasil) {
        if (hasil.isBerhasil()) {
            tampilkanInfo(induk, hasil.getPesan());
        } else {
            tampilkanPeringatan(induk, hasil.getPesan());
        }
    }
}
