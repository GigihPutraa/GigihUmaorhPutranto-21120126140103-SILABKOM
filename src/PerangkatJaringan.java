package model;

/**
 * Turunan Perangkat untuk perangkat jaringan (Switch).
 * Modul 5: inheritance. Modul 6: polymorphism.
 */
public class PerangkatJaringan extends Perangkat {

    private int jumlahPort;

    public PerangkatJaringan(String kode, String nama, int jumlahTotal, int jumlahPort) {
        super(kode, nama, "Jaringan", jumlahTotal);
        this.jumlahPort = jumlahPort;
    }

    public int getJumlahPort() {
        return jumlahPort;
    }

    public void setJumlahPort(int jumlahPort) {
        this.jumlahPort = jumlahPort;
    }

    @Override
    public String getDeskripsi() {
        return "Perangkat jaringan | Jumlah port: " + jumlahPort;
    }

    @Override
    protected long getBiayaPerbaikanPerUnit() {
        return 200000;
    }
}
