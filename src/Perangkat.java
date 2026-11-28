package model;

/**
 * Class induk (abstract) untuk semua perangkat laboratorium.
 *
 * Modul 5 : class, constructor, inheritance (induk dari 4 class turunan)
 * Modul 6 : abstraction (abstract class + abstract method),
 *           encapsulation (atribut private + getter/setter),
 *           polymorphism (method abstract di-override tiap turunan),
 *           modifier public / protected / private
 * Modul 1 : variabel & tipe data (String, int, long, boolean)
 * Modul 2 : if / else untuk validasi stok
 */
public abstract class Perangkat {

    // Batas maksimal jumlah unit per jenis perangkat (aturan dari soal: tidak boleh > 10)
    public static final int BATAS_MAKS_UNIT = 10;

    // Encapsulation: semua atribut private, diakses lewat getter/setter
    private final String kode;
    private String nama;
    private final String kategori;
    private int jumlahTotal;
    private int jumlahDipinjam;
    private int jumlahRusak;

    // Constructor
    public Perangkat(String kode, String nama, String kategori, int jumlahTotal) {
        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;

        // Nested if/else: pastikan jumlah awal selalu 0 s.d. 10
        if (jumlahTotal < 0) {
            this.jumlahTotal = 0;
        } else if (jumlahTotal > BATAS_MAKS_UNIT) {
            this.jumlahTotal = BATAS_MAKS_UNIT;
        } else {
            this.jumlahTotal = jumlahTotal;
        }
        this.jumlahDipinjam = 0;
        this.jumlahRusak = 0;
    }

    // ===== Getter & Setter =====
    public String getKode() {
        return kode;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getKategori() {
        return kategori;
    }

    public int getJumlahTotal() {
        return jumlahTotal;
    }

    public int getJumlahDipinjam() {
        return jumlahDipinjam;
    }

    public int getJumlahRusak() {
        return jumlahRusak;
    }

    // Nilai turunan: dihitung dari atribut lain, jadi tidak perlu setter
    public int getJumlahTersedia() {
        return jumlahTotal - jumlahDipinjam - jumlahRusak;
    }

    // ===== Operasi stok (mengembalikan true jika berhasil) =====
    public boolean tambahStok(int jumlah) {
        if (jumlah <= 0 || jumlahTotal + jumlah > BATAS_MAKS_UNIT) {
            return false;
        }
        jumlahTotal += jumlah;
        return true;
    }

    public boolean kurangiStok(int jumlah) {
        if (jumlah <= 0 || jumlah > getJumlahTersedia()) {
            return false;
        }
        jumlahTotal -= jumlah;
        return true;
    }

    public boolean pinjam(int jumlah) {
        if (jumlah <= 0 || jumlah > getJumlahTersedia()) {
            return false;
        }
        jumlahDipinjam += jumlah;
        return true;
    }

    public boolean kembalikan(int jumlah) {
        if (jumlah <= 0 || jumlah > jumlahDipinjam) {
            return false;
        }
        jumlahDipinjam -= jumlah;
        return true;
    }

    // Polymorphism (overloading): nama sama, parameter berbeda
    public boolean tandaiRusak(int jumlah) {
        if (jumlah <= 0 || jumlah > getJumlahTersedia()) {
            return false;
        }
        jumlahRusak += jumlah;
        return true;
    }

    public boolean tandaiRusak() {
        return tandaiRusak(1);
    }

    public boolean perbaiki(int jumlah) {
        if (jumlah <= 0 || jumlah > jumlahRusak) {
            return false;
        }
        jumlahRusak -= jumlah;
        return true;
    }

    // Method return type long: estimasi biaya perbaikan seluruh unit yang rusak
    public long hitungEstimasiBiayaPerbaikan() {
        return getBiayaPerbaikanPerUnit() * jumlahRusak;
    }

    // ===== Abstraction: wajib di-override oleh class turunan =====
    public abstract String getDeskripsi();

    // protected: hanya class turunan (dan package yang sama) yang boleh mengakses
    protected abstract long getBiayaPerbaikanPerUnit();

    @Override
    public String toString() {
        return kode + " - " + nama;
    }
}
