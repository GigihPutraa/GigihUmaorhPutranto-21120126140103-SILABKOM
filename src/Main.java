import service.LabContext;
import ui.LoginFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Titik awal program. Jalankan class inilah yang di-Run di IntelliJ IDEA.
 *
 * Modul 4: method main() sebagai function utama.
 * Modul 5: pembuatan object (new LabContext(), new LoginFrame()).
 * Modul 8: GUI diluncurkan lewat SwingUtilities.invokeLater (thread khusus GUI).
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Memakai tampilan bawaan sistem operasi agar komponen terlihat lebih natural
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Jika gagal, tetap pakai tampilan default Swing
            }
            LabContext ctx = new LabContext();      // semua service dibuat sekali di sini
            new LoginFrame(ctx).setVisible(true);
        });
    }
}