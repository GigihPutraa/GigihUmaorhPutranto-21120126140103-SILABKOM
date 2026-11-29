package ui;

import model.User;
import service.LabContext;
import util.Helper;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

/**
 * Jendela utama aplikasi. Berisi header, tab-tab fitur, dan tombol logout.
 * Tab yang tampil bergantung pada role user (Admin).
 *
 * Modul 8: GUI (JFrame, JTabbedPane, BorderLayout, event handling).
 * Modul 2: switch-case berdasarkan role.
 * Modul 4: method refreshSemua() dipanggil ulang dari banyak tempat.
 */
public class MainFrame extends JFrame {

    private final LabContext ctx;
    private final User user;

    private final PanelInventaris panelInventaris;
    private final PanelPeminjaman panelPeminjaman;
    private final PanelRiwayat panelRiwayat;
    private final PanelLaporan panelLaporan;

    public MainFrame(LabContext ctx, User user) {
        this.ctx = ctx;
        this.user = user;

        setTitle("Sistem Informasi Inventaris dan Manajemen Perangkat Laboratorium Komputer");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1050, 680);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        ctx.getRiwayat().push(Helper.waktuSekarang() + " | Login: " + user.getNamaLengkap()
                + " (" + user.getRole() + ")");

        // Callback agar panel mana pun bisa meminta seluruh tampilan diperbarui
        Runnable onDataBerubah = this::refreshSemua;

        panelInventaris = new PanelInventaris(ctx.getInventarisService(), user, onDataBerubah);
        panelPeminjaman = new PanelPeminjaman(ctx.getInventarisService(), ctx.getPeminjamanService(), onDataBerubah);
        panelRiwayat = new PanelRiwayat(ctx.getRiwayat(), user, onDataBerubah);
        panelLaporan = new PanelLaporan(ctx.getLaporanService());

        add(buatHeader(), BorderLayout.NORTH);
        add(buatTab(), BorderLayout.CENTER);

        refreshSemua();
    }

    private JPanel buatHeader() {
        JLabel judul = new JLabel("Inventaris & Manajemen Perangkat Laboratorium Komputer");
        judul.setFont(new Font("SansSerif", Font.BOLD, 17));
        judul.setForeground(Color.WHITE);

        JLabel info = new JLabel(user.getNamaLengkap() + "  [" + user.getRole() + "]");
        info.setForeground(new Color(200, 220, 245));

        JButton tombolLogout = new JButton("Logout");
        tombolLogout.addActionListener(e -> logout());

        JPanel kanan = new JPanel();
        kanan.setOpaque(false);
        kanan.add(info);
        kanan.add(tombolLogout);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(20, 50, 90));
        header.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        header.add(judul, BorderLayout.WEST);
        header.add(kanan, BorderLayout.EAST);
        return header;
    }

    // Switch-case: Admin melihat 4 tab
    private JTabbedPane buatTab() {
        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Inventaris", panelInventaris);
        tab.addTab("Peminjaman", panelPeminjaman);
        tab.addTab("Riwayat Aktivitas", panelRiwayat);

        switch (user.getRole()) {
            case "ADMIN":
                tab.addTab("Laporan", panelLaporan);
                break;
            default:
                break;
        }
        return tab;
    }

    // Dipanggil setiap ada perubahan data agar semua tab menampilkan data terbaru
    public void refreshSemua() {
        panelInventaris.muatTabel();
        panelPeminjaman.muat();
        panelRiwayat.muat();
        panelLaporan.muat();
    }

    private void logout() {
        int pilihan = JOptionPane.showConfirmDialog(this, "Yakin ingin logout?", "Logout",
                JOptionPane.YES_NO_OPTION);
        if (pilihan == JOptionPane.YES_OPTION) {
            ctx.getRiwayat().push(Helper.waktuSekarang() + " | Logout: " + user.getNamaLengkap());
            dispose();
            new LoginFrame(ctx).setVisible(true);
        }
    }
}