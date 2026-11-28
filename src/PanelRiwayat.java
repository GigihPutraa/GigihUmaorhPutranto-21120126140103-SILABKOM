package ui;

import model.User;
import struktur.StackAktivitas;
import util.Helper;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;

/**
 * Tab Riwayat Aktivitas. Menampilkan isi Stack: aktivitas TERBARU selalu di baris paling atas (LIFO).
 *
 * Modul 7: Stack (peek, pop, clear, size).
 * Modul 8: GUI (JList, DefaultListModel, JButton, event handling lambda).
 * Modul 3: for untuk mengisi list.
 */
public class PanelRiwayat extends JPanel {

    private final StackAktivitas stack;
    private final Runnable onDataBerubah;
    private final DefaultListModel<String> modelList = new DefaultListModel<>();
    private final JLabel labelJumlah = new JLabel(" ");

    public PanelRiwayat(StackAktivitas stack, User user, Runnable onDataBerubah) {
        this.stack = stack;
        this.onDataBerubah = onDataBerubah;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel judul = new JLabel("Riwayat aktivitas (terbaru di paling atas)");
        JPanel atas = new JPanel(new BorderLayout());
        atas.add(judul, BorderLayout.WEST);
        atas.add(labelJumlah, BorderLayout.EAST);
        add(atas, BorderLayout.NORTH);

        JList<String> daftar = new JList<>(modelList);
        daftar.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        add(new JScrollPane(daftar), BorderLayout.CENTER);

        JButton tombolPeek = new JButton("Lihat Terbaru (Peek)");
        JButton tombolPop = new JButton("Hapus Entri Terbaru (Pop)");
        JButton tombolKosong = new JButton("Kosongkan Riwayat");
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bawah.add(tombolPeek);
        bawah.add(tombolPop);
        bawah.add(tombolKosong);
        add(bawah, BorderLayout.SOUTH);

        // Menghapus riwayat hanya untuk role yang diizinkan (Admin)
        tombolPop.setEnabled(user.bolehKelolaStok());
        tombolKosong.setEnabled(user.bolehKelolaStok());

        tombolPeek.addActionListener(e -> {
            String teratas = stack.peek();
            if (teratas == null) {
                Helper.tampilkanPeringatan(this, "Riwayat masih kosong.");
            } else {
                Helper.tampilkanInfo(this, "Aktivitas terbaru:\n" + teratas);
            }
        });
        tombolPop.addActionListener(e -> {
            String dihapus = stack.pop();
            if (dihapus == null) {
                Helper.tampilkanPeringatan(this, "Riwayat masih kosong.");
            } else {
                Helper.tampilkanInfo(this, "Entri terbaru dihapus:\n" + dihapus);
            }
            onDataBerubah.run();
        });
        tombolKosong.addActionListener(e -> {
            stack.clear();
            onDataBerubah.run();
        });
    }

    public void muat() {
        String[] isi = stack.toArray();
        modelList.clear();
        for (int i = 0; i < isi.length; i++) {
            modelList.addElement(isi[i]);
        }
        labelJumlah.setText(stack.size() + " entri");
    }
}
