package service;

import model.Admin;
import model.User;

/**
 * Mengelola proses login. Data akun disimpan dalam array bertipe User (induk),
 * tetapi isinya objek Admin (polymorphism).
 *
 * Modul 1: array satu dimensi.
 * Modul 2: if / else.
 * Modul 3: perulangan for.
 * Modul 5: object dari class turunan disimpan sebagai tipe induk.
 */
public class AuthService {

    public static final int MAKS_PERCOBAAN = 3;

    private final User[] daftarUser = {
            new Admin("admin", "admin123", "Kepala Laboratorium")
    };

    private int gagalBeruntun = 0;

    // Mengembalikan objek User jika login benar, atau null jika salah / sedang terkunci
    public User login(String username, String password) {
        if (isTerkunci()) {
            return null;
        }
        for (int i = 0; i < daftarUser.length; i++) {
            if (daftarUser[i].cocok(username, password)) {
                gagalBeruntun = 0;
                return daftarUser[i];
            }
        }
        gagalBeruntun++;
        return null;
    }

    public boolean isTerkunci() {
        return gagalBeruntun >= MAKS_PERCOBAAN;
    }

    public int getSisaPercobaan() {
        return MAKS_PERCOBAAN - gagalBeruntun;
    }
}