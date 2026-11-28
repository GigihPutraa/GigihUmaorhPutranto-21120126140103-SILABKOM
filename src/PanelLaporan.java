package ui;

import service.LaporanService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;

/**
 * Tab Laporan (khusus Admin): menampilkan teks laporan dari LaporanService.
 *
 * Modul 8: GUI (JTextArea, JScrollPane, JButton, event handling lambda).
 */
public class PanelLaporan extends JPanel {

    private final LaporanService service;
    private final JTextArea areaLaporan = new JTextArea();

    public PanelLaporan(LaporanService service) {
        this.service = service;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        areaLaporan.setEditable(false);
        areaLaporan.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        add(new JScrollPane(areaLaporan), BorderLayout.CENTER);

        JButton tombolSegarkan = new JButton("Segarkan Laporan");
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bawah.add(tombolSegarkan);
        add(bawah, BorderLayout.SOUTH);

        tombolSegarkan.addActionListener(e -> muat());
    }

    public void muat() {
        areaLaporan.setText(service.buatLaporan());
        areaLaporan.setCaretPosition(0);   // kembali ke baris paling atas
    }
}