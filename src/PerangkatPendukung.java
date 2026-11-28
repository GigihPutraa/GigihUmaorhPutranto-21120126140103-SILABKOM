package model;

/**
 * Turunan Perangkat untuk perangkat pendukung perkuliahan (Proyektor dan Printer).
 * Modul 5: inheritance. Modul 6: polymorphism.
 */
public class PerangkatPendukung extends Perangkat {

    private int garansiTahun;

    public PerangkatPendukung(String kode, String nama, int jumlahTotal, int garansiTahun) {
        super(kode, nama, "Pendukung", jumlahTotal);
        this.garansiTahun = garansiTahun;
    }

    public int getGaransiTahun() {
        return garansiTahun;
    }

    public void setGaransiTahun(int garansiTahun) {
        this.garansiTahun = garansiTahun;
    }

    @Override
    public String getDeskripsi() {
        return "Perangkat pendukung | Garansi: " + garansiTahun + " tahun";
    }

    @Override
    protected long getBiayaPerbaikanPerUnit() {
        return 400000;
    }
}
