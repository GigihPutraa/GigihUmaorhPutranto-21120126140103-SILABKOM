package service;

import model.HasilAksi;
import model.Perangkat;
import model.PerangkatJaringan;
import model.PerangkatKomputer;
import model.PerangkatPendukung;
import model.PerangkatPeripheral;
import struktur.StackAktivitas;
import util.Helper;

/**
 * Pusat pengelolaan data inventaris perangkat laboratorium.
 * Seluruh perangkat disimpan dalam SATU array bertipe Perangkat
 * (isinya campuran PerangkatKomputer, PerangkatPeripheral, dst. = polymorphism).
 *
 * Modul 1: array, variabel, tipe data.
 * Modul 2: if / else, nested if, switch-case.
 * Modul 3: for, nested loop sederhana, while.
 * Modul 4: method dengan parameter dan return value, method private.
 * Modul 6: polymorphism, encapsulation.
 * Modul 7: mencatat setiap aksi ke Stack riwayat.
 */
public class InventarisService {

    public static final int MAKS_JENIS = 10;

    private final Perangkat[] daftar = new Perangkat[MAKS_JENIS];
    private int jumlahJenis = 0;
    private final StackAktivitas riwayat;

    public InventarisService(StackAktivitas riwayat) {
        this.riwayat = riwayat;
        isiDataAwal();
    }

    // Data awal: 7 jenis perangkat, tiap jenis maksimal 10 unit
    private void isiDataAwal() {
        tambahPerangkat(new PerangkatKomputer("PC-001", "PC Desktop", 10,
                "Intel Core i5, RAM 8 GB, SSD 256 GB"));
        tambahPerangkat(new PerangkatKomputer("MON-001", "Monitor LED 24 inci", 10,
                "Full HD 1920x1080, HDMI/VGA"));
        tambahPerangkat(new PerangkatPeripheral("KEY-001", "Keyboard", 10, "USB"));
        tambahPerangkat(new PerangkatPeripheral("MOU-001", "Mouse Optik", 9, "USB"));
        tambahPerangkat(new PerangkatJaringan("SWT-001", "Switch Jaringan", 2, 24));
        tambahPerangkat(new PerangkatPendukung("PRJ-001", "Proyektor", 2, 2));
        tambahPerangkat(new PerangkatPendukung("PRN-001", "Printer", 3, 1));

        // Contoh kondisi awal: ada beberapa unit yang rusak (memakai overloading tandaiRusak)
        cariByKode("PC-001").tandaiRusak();
        cariByKode("MON-001").tandaiRusak();
        cariByKode("KEY-001").tandaiRusak(2);
    }

    // ===== Data perangkat =====

    public HasilAksi tambahPerangkat(Perangkat baru) {
        if (jumlahJenis >= MAKS_JENIS) {
            return HasilAksi.gagal("Daftar perangkat sudah penuh (maksimal " + MAKS_JENIS + " jenis).");
        }
        if (cariByKode(baru.getKode()) != null) {
            return HasilAksi.gagal("Kode perangkat " + baru.getKode() + " sudah digunakan.");
        }
        daftar[jumlahJenis] = baru;
        jumlahJenis++;
        return HasilAksi.sukses("Perangkat " + baru.getNama() + " berhasil ditambahkan.");
    }

    public int getJumlahJenis() {
        return jumlahJenis;
    }

    // Mengembalikan salinan array yang hanya berisi data yang terisi (tanpa elemen null)
    public Perangkat[] getSemua() {
        Perangkat[] hasil = new Perangkat[jumlahJenis];
        for (int i = 0; i < jumlahJenis; i++) {
            hasil[i] = daftar[i];
        }
        return hasil;
    }

    // Pencarian berdasarkan kode (linear search). Mengembalikan null jika tidak ditemukan.
    public Perangkat cariByKode(String kode) {
        for (int i = 0; i < jumlahJenis; i++) {
            if (daftar[i].getKode().equalsIgnoreCase(kode)) {
                return daftar[i];
            }
        }
        return null;
    }

    // Pencarian berdasarkan kata kunci yang cocok dengan kode, nama, atau kategori
    public Perangkat[] cariByKata(String kata) {
        String kunci = kata.trim().toLowerCase();

        // Langkah 1: hitung dulu berapa data yang cocok agar ukuran array hasil tepat
        int cocok = 0;
        for (int i = 0; i < jumlahJenis; i++) {
            if (isCocok(daftar[i], kunci)) {
                cocok++;
            }
        }

        // Langkah 2: isi array hasil
        Perangkat[] hasil = new Perangkat[cocok];
        int indeks = 0;
        for (int i = 0; i < jumlahJenis; i++) {
            if (isCocok(daftar[i], kunci)) {
                hasil[indeks] = daftar[i];
                indeks++;
            }
        }
        return hasil;
    }

    private boolean isCocok(Perangkat p, String kunci) {
        return p.getKode().toLowerCase().contains(kunci)
                || p.getNama().toLowerCase().contains(kunci)
                || p.getKategori().toLowerCase().contains(kunci);
    }

    // ===== Pengelolaan stok =====

    public HasilAksi tambahStok(String kode, int jumlah) {
        Perangkat p = cariByKode(kode);
        if (p == null) {
            return HasilAksi.gagal("Perangkat tidak ditemukan.");
        } else {
            if (jumlah <= 0) {
                return HasilAksi.gagal("Jumlah harus lebih dari 0.");
            } else {
                if (p.tambahStok(jumlah)) {
                    catat("Tambah stok " + p.getNama() + " sebanyak " + jumlah
                            + " (total " + p.getJumlahTotal() + ")");
                    return HasilAksi.sukses("Stok " + p.getNama() + " bertambah " + jumlah
                            + ". Total sekarang " + p.getJumlahTotal() + " unit.");
                } else {
                    return HasilAksi.gagal("Stok " + p.getNama() + " tidak boleh melebihi "
                            + Perangkat.BATAS_MAKS_UNIT + " unit. Saat ini " + p.getJumlahTotal()
                            + " unit, sisa kapasitas " + (Perangkat.BATAS_MAKS_UNIT - p.getJumlahTotal()) + " unit.");
                }
            }
        }
    }

    public HasilAksi kurangiStok(String kode, int jumlah) {
        Perangkat p = cariByKode(kode);
        if (p == null) {
            return HasilAksi.gagal("Perangkat tidak ditemukan.");
        }
        if (jumlah <= 0) {
            return HasilAksi.gagal("Jumlah harus lebih dari 0.");
        }
        if (!p.kurangiStok(jumlah)) {
            return HasilAksi.gagal("Stok tidak bisa dikurangi. Unit yang tersedia hanya "
                    + p.getJumlahTersedia() + " (unit rusak atau sedang dipinjam tidak bisa dikurangi).");
        }
        catat("Kurangi stok " + p.getNama() + " sebanyak " + jumlah + " (total " + p.getJumlahTotal() + ")");
        return HasilAksi.sukses("Stok " + p.getNama() + " berkurang " + jumlah
                + ". Total sekarang " + p.getJumlahTotal() + " unit.");
    }

    public HasilAksi tandaiRusak(String kode, int jumlah) {
        Perangkat p = cariByKode(kode);
        if (p == null) {
            return HasilAksi.gagal("Perangkat tidak ditemukan.");
        }
        if (!p.tandaiRusak(jumlah)) {
            return HasilAksi.gagal("Gagal menandai rusak. Unit tersedia hanya " + p.getJumlahTersedia() + ".");
        }
        catat(jumlah + " unit " + p.getNama() + " ditandai RUSAK");
        return HasilAksi.sukses(jumlah + " unit " + p.getNama() + " ditandai rusak.");
    }

    public HasilAksi perbaiki(String kode, int jumlah) {
        Perangkat p = cariByKode(kode);
        if (p == null) {
            return HasilAksi.gagal("Perangkat tidak ditemukan.");
        }
        if (!p.perbaiki(jumlah)) {
            return HasilAksi.gagal("Gagal memperbaiki. Jumlah unit rusak hanya " + p.getJumlahRusak() + ".");
        }
        catat(jumlah + " unit " + p.getNama() + " selesai DIPERBAIKI");
        return HasilAksi.sukses(jumlah + " unit " + p.getNama() + " sudah diperbaiki dan siap dipakai.");
    }

    // Label status ketersediaan memakai switch-case
    public String getLabelKetersediaan(Perangkat p) {
        switch (p.getJumlahTersedia()) {
            case 0:
                return "HABIS";
            case 1:
            case 2:
                return "MENIPIS";
            default:
                return "AMAN";
        }
    }

    // Method private: hanya dipakai di dalam class ini
    private void catat(String aksi) {
        riwayat.push(Helper.waktuSekarang() + " | " + aksi);
    }
}