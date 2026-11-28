package model;

/**
 * UDT (User Data Type) untuk satu transaksi peminjaman perangkat.
 * Banyak data (id, peminjam, perangkat, jumlah, status) dibungkus menjadi satu objek
 * sehingga mudah dikirim antar class, dimasukkan ke Queue, dan disimpan di array.
 *
 * Modul 6: UDT, encapsulation, getter & setter.
 * Modul 5: class dan constructor.
 */
public class Peminjaman {

    // Konstanta status (Modul 1: variabel/konstanta bertipe String)
    public static final String MENUNGGU = "MENUNGGU";
    public static final String DIPINJAM = "DIPINJAM";
    public static final String DIKEMBALIKAN = "DIKEMBALIKAN";
    public static final String DITOLAK = "DITOLAK";

    private final String id;
    private final String namaPeminjam;
    private final String nim;
    private final String kodePerangkat;
    private final String namaPerangkat;
    private final int jumlah;
    private final String waktuAjuan;
    private String status;

    public Peminjaman(String id, String namaPeminjam, String nim, String kodePerangkat,
                      String namaPerangkat, int jumlah, String waktuAjuan) {
        this.id = id;
        this.namaPeminjam = namaPeminjam;
        this.nim = nim;
        this.kodePerangkat = kodePerangkat;
        this.namaPerangkat = namaPerangkat;
        this.jumlah = jumlah;
        this.waktuAjuan = waktuAjuan;
        this.status = MENUNGGU;   // setiap pengajuan baru selalu berstatus MENUNGGU
    }

    // Getter
    public String getId() {
        return id;
    }

    public String getNamaPeminjam() {
        return namaPeminjam;
    }

    public String getNim() {
        return nim;
    }

    public String getKodePerangkat() {
        return kodePerangkat;
    }

    public String getNamaPerangkat() {
        return namaPerangkat;
    }

    public int getJumlah() {
        return jumlah;
    }

    public String getWaktuAjuan() {
        return waktuAjuan;
    }

    public String getStatus() {
        return status;
    }

    // Setter: hanya status yang boleh berubah setelah objek dibuat
    public void setStatus(String status) {
        this.status = status;
    }
}
