package service;

import struktur.StackAktivitas;

/**
 * Penampung semua service dan data bersama. Dibuat SATU kali di Main, lalu dibagikan ke
 * jendela Login dan jendela Utama. Dengan begitu data tidak hilang ketika user logout lalu login lagi.
 *
 * Modul 5: class, constructor, object.
 * Modul 6: encapsulation (atribut private + getter).
 */
public class LabContext {

    private final StackAktivitas riwayat;
    private final AuthService authService;
    private final InventarisService inventarisService;
    private final PeminjamanService peminjamanService;
    private final LaporanService laporanService;

    public LabContext() {
        riwayat = new StackAktivitas(100);
        authService = new AuthService();
        inventarisService = new InventarisService(riwayat);
        peminjamanService = new PeminjamanService(inventarisService, riwayat);
        laporanService = new LaporanService(inventarisService, peminjamanService);
    }

    public StackAktivitas getRiwayat() {
        return riwayat;
    }

    public AuthService getAuthService() {
        return authService;
    }

    public InventarisService getInventarisService() {
        return inventarisService;
    }

    public PeminjamanService getPeminjamanService() {
        return peminjamanService;
    }

    public LaporanService getLaporanService() {
        return laporanService;
    }
}