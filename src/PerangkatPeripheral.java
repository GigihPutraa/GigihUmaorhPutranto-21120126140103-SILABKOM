package model;

/**
 * Turunan Perangkat untuk perangkat masukan/keluaran kecil (Keyboard dan Mouse).
 * Modul 5: inheritance. Modul 6: polymorphism.
 */
public class PerangkatPeripheral extends Perangkat {

    private String jenisKoneksi;

    public PerangkatPeripheral(String kode, String nama, int jumlahTotal, String jenisKoneksi) {
        super(kode, nama, "Peripheral", jumlahTotal);
        this.jenisKoneksi = jenisKoneksi;
    }

    public String getJenisKoneksi() {
        return jenisKoneksi;
    }

    public void setJenisKoneksi(String jenisKoneksi) {
        this.jenisKoneksi = jenisKoneksi;
    }

    @Override
    public String getDeskripsi() {
        return "Perangkat peripheral | Koneksi: " + jenisKoneksi;
    }

    @Override
    protected long getBiayaPerbaikanPerUnit() {
        return 50000;
    }
}