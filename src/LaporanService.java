package service;

import model.Peminjaman;
import model.Perangkat;
import util.Helper;

/**
 * Membuat laporan teks ringkasan inventaris.
 *
 * Modul 1: array dua dimensi (int[][]) untuk matriks stok.
 * Modul 3: nested loop (for di dalam for) dan perulangan for biasa.
 * Modul 4: method dengan return value (String, int[][]).
 * Modul 6: polymorphism (hitungEstimasiBiayaPerbaikan berbeda tiap jenis perangkat).
 */
public class LaporanService {

    private static final String[] KATEGORI = {"Komputer", "Peripheral", "Jaringan", "Pendukung"};

    private final InventarisService inventaris;
    private final PeminjamanService peminjaman;

    public LaporanService(InventarisService inventaris, PeminjamanService peminjaman) {
        this.inventaris = inventaris;
        this.peminjaman = peminjaman;
    }

    // Matriks stok: tiap baris = satu perangkat, kolom = {total, dipinjam, rusak, tersedia}
    public int[][] buatMatriksStok() {
        Perangkat[] data = inventaris.getSemua();
        int[][] matriks = new int[data.length][4];
        for (int i = 0; i < data.length; i++) {
            matriks[i][0] = data[i].getJumlahTotal();
            matriks[i][1] = data[i].getJumlahDipinjam();
            matriks[i][2] = data[i].getJumlahRusak();
            matriks[i][3] = data[i].getJumlahTersedia();
        }
        return matriks;
    }

    public String buatLaporan() {
        Perangkat[] data = inventaris.getSemua();
        int[][] matriks = buatMatriksStok();
        StringBuilder sb = new StringBuilder();
        String garis = Helper.ulang('=', 78);

        sb.append(garis).append("\n");
        sb.append("LAPORAN INVENTARIS LABORATORIUM KOMPUTER\n");
        sb.append("Dibuat pada: ").append(Helper.waktuSekarang()).append("\n");
        sb.append(garis).append("\n\n");

        // --- Bagian 1: tabel stok (nested loop: baris perangkat x kolom angka) ---
        sb.append("1. RINCIAN STOK PERANGKAT\n");
        sb.append(String.format("%-9s %-22s %8s %9s %7s %9s%n",
                "Kode", "Nama", "Total", "Dipinjam", "Rusak", "Tersedia"));
        sb.append(Helper.ulang('-', 78)).append("\n");
        for (int i = 0; i < matriks.length; i++) {
            sb.append(String.format("%-9s %-22s", data[i].getKode(), data[i].getNama()));
            for (int j = 0; j < matriks[i].length; j++) {
                int lebar = (j == 0) ? 8 : (j == 1) ? 10 : (j == 2) ? 8 : 10;
                sb.append(String.format("%" + lebar + "d", matriks[i][j]));
            }
            sb.append("\n");
        }
        sb.append("\n");

        // --- Bagian 2: ringkasan per kategori (nested loop: kategori x perangkat) ---
        sb.append("2. RINGKASAN PER KATEGORI\n");
        sb.append(String.format("%-12s %8s %9s %7s %9s %12s%n",
                "Kategori", "Total", "Dipinjam", "Rusak", "Tersedia", "Tersedia (%)"));
        sb.append(Helper.ulang('-', 78)).append("\n");
        int semuaTotal = 0;
        int semuaTersedia = 0;
        for (int k = 0; k < KATEGORI.length; k++) {
            int total = 0;
            int dipinjam = 0;
            int rusak = 0;
            int tersedia = 0;
            for (int i = 0; i < data.length; i++) {
                if (data[i].getKategori().equals(KATEGORI[k])) {
                    total += matriks[i][0];
                    dipinjam += matriks[i][1];
                    rusak += matriks[i][2];
                    tersedia += matriks[i][3];
                }
            }
            semuaTotal += total;
            semuaTersedia += tersedia;
            sb.append(String.format("%-12s %8d %9d %7d %9d %11.1f%%%n",
                    KATEGORI[k], total, dipinjam, rusak, tersedia, Helper.hitungPersen(tersedia, total)));
        }
        sb.append(Helper.ulang('-', 78)).append("\n");
        sb.append(String.format("%-12s %8d %29s %11.1f%%%n", "SEMUA", semuaTotal, "",
                Helper.hitungPersen(semuaTersedia, semuaTotal)));
        sb.append("\n");

        // --- Bagian 3: estimasi biaya perbaikan (polymorphism) ---
        sb.append("3. ESTIMASI BIAYA PERBAIKAN UNIT RUSAK\n");
        long totalBiaya = 0;
        for (int i = 0; i < data.length; i++) {
            if (data[i].getJumlahRusak() > 0) {
                long biaya = data[i].hitungEstimasiBiayaPerbaikan();
                totalBiaya += biaya;
                sb.append(String.format("   %-22s %2d unit rusak  %s%n",
                        data[i].getNama(), data[i].getJumlahRusak(), Helper.formatRupiah(biaya)));
            }
        }
        sb.append("   TOTAL ESTIMASI: ").append(Helper.formatRupiah(totalBiaya)).append("\n\n");

        // --- Bagian 4: peringatan stok ---
        sb.append("4. PERINGATAN STOK (HABIS / MENIPIS)\n");
        boolean adaPeringatan = false;
        for (int i = 0; i < data.length; i++) {
            String label = inventaris.getLabelKetersediaan(data[i]);
            if (!label.equals("AMAN")) {
                sb.append(String.format("   %-22s tersedia %d unit  [%s]%n",
                        data[i].getNama(), data[i].getJumlahTersedia(), label));
                adaPeringatan = true;
            }
        }
        if (!adaPeringatan) {
            sb.append("   Semua stok dalam kondisi aman.\n");
        }
        sb.append("\n");

        // --- Bagian 5: statistik peminjaman ---
        sb.append("5. STATISTIK PEMINJAMAN\n");
        sb.append("   Menunggu di antrian : ").append(peminjaman.getJumlahAntrian()).append("\n");
        sb.append("   Sedang dipinjam     : ").append(peminjaman.hitungByStatus(Peminjaman.DIPINJAM)).append("\n");
        sb.append("   Sudah dikembalikan  : ").append(peminjaman.hitungByStatus(Peminjaman.DIKEMBALIKAN)).append("\n");
        sb.append("   Ditolak             : ").append(peminjaman.hitungByStatus(Peminjaman.DITOLAK)).append("\n");
        sb.append(garis).append("\n");

        return sb.toString();
    }
}