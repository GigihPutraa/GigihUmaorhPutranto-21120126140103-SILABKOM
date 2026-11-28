package model;

/**
 * Turunan Perangkat untuk unit komputer (PC dan Monitor).
 * Modul 5: inheritance (extends) dan constructor memanggil super().
 * Modul 6: polymorphism (override getDeskripsi dan getBiayaPerbaikanPerUnit).
 */
public class PerangkatKomputer extends Perangkat {

    private String spesifikasi;

    public PerangkatKomputer(String kode, String nama, int jumlahTotal, String spesifikasi) {
        super(kode, nama, "Komputer", jumlahTotal);
        this.spesifikasi = spesifikasi;
    }

    public String getSpesifikasi() {
        return spesifikasi;
    }

    public void setSpesifikasi(String spesifikasi) {
        this.spesifikasi = spesifikasi;
    }

    @Override
    public String getDeskripsi() {
        return "Perangkat komputer | Spesifikasi: " + spesifikasi;
    }

    @Override
    protected long getBiayaPerbaikanPerUnit() {
        return 350000;
    }
}
