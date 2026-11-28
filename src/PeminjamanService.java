package service;

import model.HasilAksi;
import model.Peminjaman;
import model.Perangkat;
import struktur.QueuePeminjaman;
import struktur.StackAktivitas;
import util.Helper;

/**
 * Mengelola alur peminjaman perangkat:
 * ajukan (masuk Queue) -> proses antrian (dequeue) -> dipinjam -> dikembalikan.
 *
 * Modul 7: Queue (antrian pengajuan) dan Stack (pencatatan riwayat).
 * Modul 2: nested if untuk validasi bertingkat, switch-case untuk label status.
 * Modul 3: while (proses semua antrian), do-while (membuat ID unik), for (mencari data).
 * Modul 1: array untuk menyimpan seluruh data peminjaman.
 * Modul 4: method dengan return value dan method private.
 * Modul 6: memakai UDT Peminjaman dan HasilAksi.
 */
public class PeminjamanService {

    public static final int KAPASITAS_ANTRIAN = 20;
    public static final int KAPASITAS_DATA = 100;

    private final InventarisService inventaris;
    private final StackAktivitas riwayat;
    private final QueuePeminjaman antrian = new QueuePeminjaman(KAPASITAS_ANTRIAN);
    private final Peminjaman[] semuaData = new Peminjaman[KAPASITAS_DATA];
    private int jumlahData = 0;
    private int nomorBerikut = 0;
    private Peminjaman terakhirDiproses;   // dipakai untuk menyusun pesan setelah proses

    public PeminjamanService(InventarisService inventaris, StackAktivitas riwayat) {
        this.inventaris = inventaris;
        this.riwayat = riwayat;
    }

    // ===== 1. Mengajukan peminjaman (masuk antrian) =====
    public HasilAksi ajukan(String nama, String nim, String kodePerangkat, int jumlah) {
        if (Helper.isKosong(nama)) {
            return HasilAksi.gagal("Nama peminjam tidak boleh kosong.");
        }
        if (Helper.isKosong(nim)) {
            return HasilAksi.gagal("NIM tidak boleh kosong.");
        }
        if (!Helper.isAngka(nim)) {
            return HasilAksi.gagal("NIM hanya boleh berisi angka.");
        }

        Perangkat p = inventaris.cariByKode(kodePerangkat);
        if (p == null) {
            return HasilAksi.gagal("Perangkat tidak ditemukan.");
        } else {
            if (jumlah < 1 || jumlah > Perangkat.BATAS_MAKS_UNIT) {
                return HasilAksi.gagal("Jumlah pinjam harus 1 sampai " + Perangkat.BATAS_MAKS_UNIT + ".");
            } else {
                if (antrian.isFull()) {
                    return HasilAksi.gagal("Antrian penuh (maksimal " + KAPASITAS_ANTRIAN
                            + "). Proses antrian terlebih dahulu.");
                } else if (jumlahData >= KAPASITAS_DATA) {
                    return HasilAksi.gagal("Penyimpanan data peminjaman penuh.");
                }
            }
        }

        // Semua validasi lolos: buat objek Peminjaman dan masukkan ke antrian
        Peminjaman baru = new Peminjaman(buatIdBaru(), nama.trim(), nim.trim(), p.getKode(),
                p.getNama(), jumlah, Helper.waktuSekarang());
        antrian.enqueue(baru);
        semuaData[jumlahData] = baru;
        jumlahData++;
        catat("Pengajuan " + baru.getId() + " oleh " + baru.getNamaPeminjam()
                + " untuk " + jumlah + " " + p.getNama());
        return HasilAksi.sukses("Pengajuan " + baru.getId() + " masuk antrian nomor " + antrian.size() + ".");
    }

    // ===== 2. Memproses antrian =====

    // Memproses pengajuan PERTAMA yang stoknya sudah tersedia. Pengajuan yang stoknya
// belum cukup tetap berada di antrian (status MENUNGGU).
    public HasilAksi prosesAntrianTerdepan() {
        Peminjaman depan = antrian.peek();
        if (depan == null) {
            return HasilAksi.gagal("Antrian kosong, tidak ada yang diproses.");
        }
        if (prosesPutaran(1) == 0) {
            return HasilAksi.gagal("Stok " + depan.getNamaPerangkat() + " belum tersedia untuk "
                    + depan.getNamaPeminjam() + " (" + depan.getId() + "). "
                    + "Pengajuan tetap berada di antrian.");
        }
        return HasilAksi.sukses(terakhirDiproses.getId() + " disetujui. " + terakhirDiproses.getNamaPeminjam()
                + " meminjam " + terakhirDiproses.getJumlah() + " " + terakhirDiproses.getNamaPerangkat() + ".");
    }

    // Memproses semua pengajuan yang stoknya tersedia. Sisanya tetap di antrian.
// Mengembalikan jumlah pengajuan yang berhasil diproses.
    public int prosesSemua() {
        return prosesPutaran(antrian.size());
    }

    // Satu putaran penuh melewati seluruh isi antrian (dequeue, lalu enqueue kembali bila belum bisa).
// Karena setiap pengajuan dilewati tepat satu kali, urutan pengajuan yang tersisa tidak berubah.
    private int prosesPutaran(int batas) {
        int diproses = 0;
        int jumlahAwal = antrian.size();
        for (int i = 0; i < jumlahAwal; i++) {
            Peminjaman p = antrian.dequeue();
            Perangkat perangkat = inventaris.cariByKode(p.getKodePerangkat());
            if (diproses < batas && perangkat != null && perangkat.pinjam(p.getJumlah())) {
                p.setStatus(Peminjaman.DIPINJAM);
                terakhirDiproses = p;
                catat(p.getId() + " DISETUJUI: " + p.getNamaPeminjam() + " meminjam "
                        + p.getJumlah() + " " + p.getNamaPerangkat());
                diproses++;
            } else {
                antrian.enqueue(p);     // stok belum cukup: kembali ke antrian
            }
        }
        return diproses;
    }

    // ===== 3. Pengembalian =====
    public HasilAksi kembalikan(String idPeminjaman) {
        Peminjaman p = cariById(idPeminjaman);
        if (p == null) {
            return HasilAksi.gagal("Data peminjaman tidak ditemukan.");
        }
        if (!p.getStatus().equals(Peminjaman.DIPINJAM)) {
            return HasilAksi.gagal(p.getId() + " berstatus " + p.getStatus()
                    + ", hanya yang berstatus DIPINJAM yang bisa dikembalikan.");
        }
        Perangkat perangkat = inventaris.cariByKode(p.getKodePerangkat());
        perangkat.kembalikan(p.getJumlah());
        p.setStatus(Peminjaman.DIKEMBALIKAN);
        catat(p.getId() + " DIKEMBALIKAN oleh " + p.getNamaPeminjam());
        return HasilAksi.sukses(p.getId() + " berhasil dikembalikan.");
    }

    // ===== Data untuk ditampilkan =====
    public Peminjaman[] getAntrian() {
        return antrian.toArray();
    }

    public int getJumlahAntrian() {
        return antrian.size();
    }

    // Data peminjaman yang sudah diproses (status bukan MENUNGGU)
    public Peminjaman[] getDiproses() {
        int cocok = 0;
        for (int i = 0; i < jumlahData; i++) {
            if (!semuaData[i].getStatus().equals(Peminjaman.MENUNGGU)) {
                cocok++;
            }
        }
        Peminjaman[] hasil = new Peminjaman[cocok];
        int indeks = 0;
        for (int i = 0; i < jumlahData; i++) {
            if (!semuaData[i].getStatus().equals(Peminjaman.MENUNGGU)) {
                hasil[indeks] = semuaData[i];
                indeks++;
            }
        }
        return hasil;
    }

    // Menghitung jumlah peminjaman dengan status tertentu
    public int hitungByStatus(String status) {
        int total = 0;
        for (int i = 0; i < jumlahData; i++) {
            if (semuaData[i].getStatus().equals(status)) {
                total++;
            }
        }
        return total;
    }

    // Label status yang ramah dibaca, memakai switch-case
    public String getLabelStatus(String status) {
        switch (status) {
            case Peminjaman.MENUNGGU:
                return "Menunggu";
            case Peminjaman.DIPINJAM:
                return "Sedang dipinjam";
            case Peminjaman.DIKEMBALIKAN:
                return "Sudah kembali";
            case Peminjaman.DITOLAK:
                return "Ditolak";
            default:
                return "Tidak diketahui";
        }
    }

    // ===== Method private =====
    private Peminjaman cariById(String id) {
        for (int i = 0; i < jumlahData; i++) {
            if (semuaData[i].getId().equalsIgnoreCase(id)) {
                return semuaData[i];
            }
        }
        return null;
    }

    // do-while: nomor dinaikkan minimal satu kali, diulang selama ID tersebut sudah ada
    private String buatIdBaru() {
        String id;
        do {
            nomorBerikut++;
            id = "PJM-" + String.format("%03d", nomorBerikut);
        } while (cariById(id) != null);
        return id;
    }

    private void catat(String aksi) {
        riwayat.push(Helper.waktuSekarang() + " | " + aksi);
    }
}