package model;

/**
 * Admin (Kepala Laboratorium): boleh mengelola stok, melihat laporan, dan mengelola riwayat.
 * Modul 5: inheritance. Modul 6: polymorphism (override method abstract milik User).
 */
public class Admin extends User {

    public Admin(String username, String password, String namaLengkap) {
        super(username, password, namaLengkap);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }

    @Override
    public boolean bolehKelolaStok() {
        return true;
    }
}
