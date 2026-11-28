package model;

/**
 * UDT (User Data Type) sederhana untuk membawa hasil sebuah aksi.
 * Dengan satu objek ini, service dapat mengirim dua informasi sekaligus
 * (berhasil atau tidak + pesannya) ke tampilan GUI. (Modul 6: UDT)
 */
public class HasilAksi {

    private final boolean berhasil;
    private final String pesan;

    // Constructor dibuat private: objek hanya boleh dibuat lewat sukses() / gagal()
    private HasilAksi(boolean berhasil, String pesan) {
        this.berhasil = berhasil;
        this.pesan = pesan;
    }

    public static HasilAksi sukses(String pesan) {
        return new HasilAksi(true, pesan);
    }

    public static HasilAksi gagal(String pesan) {
        return new HasilAksi(false, pesan);
    }

    // Getter
    public boolean isBerhasil() {
        return berhasil;
    }

    public String getPesan() {
        return pesan;
    }
}
