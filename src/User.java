package model;

/**
 * Class induk (abstract) untuk pengguna aplikasi. Turunannya: Admin.
 *
 * Modul 5: inheritance (pola yang sama dengan User -> Mahasiswa/Dosen pada modul).
 * Modul 6: abstraction, encapsulation (password private), getter.
 */
public abstract class User {

    private final String username;
    private final String password;
    private String namaLengkap;

    public User(String username, String password, String namaLengkap) {
        this.username = username;
        this.password = password;
        this.namaLengkap = namaLengkap;
    }

    public String getUsername() {
        return username;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }

    // Password tidak punya getter agar tidak bisa dibaca dari luar; hanya bisa dicocokkan
    public boolean cocok(String usernameInput, String passwordInput) {
        return username.equals(usernameInput) && password.equals(passwordInput);
    }

    // Abstraction: tiap jenis user menentukan sendiri perannya
    public abstract String getRole();

    public abstract boolean bolehKelolaStok();
}
