package ui;

import model.HasilAksi;
import model.Perangkat;
import model.User;
import service.InventarisService;
import util.Helper;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

/**
 * Tab Inventaris: tabel perangkat, pencarian, dan tombol pengelolaan stok (khusus Admin).
 *
 * Modul 8: GUI (JTable, JTextField, JButton, JSpinner, JOptionPane, event handling lambda).
 * Modul 3: for untuk mengisi tabel.
 * Modul 2: switch-case untuk menentukan aksi stok.
 * Modul 6: polymorphism (getDeskripsi() berbeda tiap jenis perangkat).
 */
public class PanelInventaris extends JPanel {

    private final InventarisService service;
    private final Runnable onDataBerubah;

    private final DefaultTableModel modelTabel = new DefaultTableModel(
            new String[]{"Kode", "Nama Perangkat", "Kategori", "Total", "Dipinjam", "Rusak", "Tersedia", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;   // tabel hanya untuk dibaca
        }
    };
    private final JTable tabel = new JTable(modelTabel);
    private final JTextField inputCari = new JTextField(18);
    private final JTextArea areaDetail = new JTextArea(3, 40);

    public PanelInventaris(InventarisService service, User user, Runnable onDataBerubah) {
        this.service = service;
        this.onDataBerubah = onDataBerubah;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- Bagian atas: pencarian ---
        JButton tombolCari = new JButton("Cari");
        JButton tombolReset = new JButton("Reset");
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        atas.add(new JLabel("Cari (kode / nama / kategori):"));
        atas.add(inputCari);
        atas.add(tombolCari);
        atas.add(tombolReset);
        add(atas, BorderLayout.NORTH);

        // --- Bagian tengah: tabel ---
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setRowHeight(24);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        // --- Bagian bawah: detail + tombol stok ---
        areaDetail.setEditable(false);
        areaDetail.setLineWrap(true);
        areaDetail.setWrapStyleWord(true);
        areaDetail.setBorder(BorderFactory.createTitledBorder("Detail perangkat terpilih"));

        JButton tombolTambah = new JButton("Tambah Stok");
        JButton tombolKurangi = new JButton("Kurangi Stok");
        JButton tombolRusak = new JButton("Tandai Rusak");
        JButton tombolPerbaiki = new JButton("Tandai Diperbaiki");
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelTombol.add(tombolTambah);
        panelTombol.add(tombolKurangi);
        panelTombol.add(tombolRusak);
        panelTombol.add(tombolPerbaiki);

        // Hak akses: hanya role yang bolehKelolaStok() yang bisa memakai tombol
        boolean boleh = user.bolehKelolaStok();
        tombolTambah.setEnabled(boleh);
        tombolKurangi.setEnabled(boleh);
        tombolRusak.setEnabled(boleh);
        tombolPerbaiki.setEnabled(boleh);
        if (!boleh) {
            panelTombol.add(new JLabel("(Pengelolaan stok hanya untuk Admin)"));
        }

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(new JScrollPane(areaDetail), BorderLayout.CENTER);
        bawah.add(panelTombol, BorderLayout.SOUTH);
        add(bawah, BorderLayout.SOUTH);

        // --- Event handling (lambda) ---
        tombolCari.addActionListener(e -> muatTabel());
        inputCari.addActionListener(e -> muatTabel());
        tombolReset.addActionListener(e -> {
            inputCari.setText("");
            muatTabel();
        });
        tombolTambah.addActionListener(e -> ubahStok("TAMBAH"));
        tombolKurangi.addActionListener(e -> ubahStok("KURANGI"));
        tombolRusak.addActionListener(e -> ubahStok("RUSAK"));
        tombolPerbaiki.addActionListener(e -> ubahStok("PERBAIKI"));
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                tampilDetail();
            }
        });
    }

    // Mengisi ulang tabel sesuai kata pencarian, dan mempertahankan baris yang sedang dipilih
    public void muatTabel() {
        String kodeTerpilih = getKodeTerpilih();
        String kata = inputCari.getText();
        Perangkat[] data = Helper.isKosong(kata) ? service.getSemua() : service.cariByKata(kata);

        modelTabel.setRowCount(0);
        for (int i = 0; i < data.length; i++) {
            Perangkat p = data[i];
            modelTabel.addRow(new Object[]{
                    p.getKode(), p.getNama(), p.getKategori(),
                    p.getJumlahTotal(), p.getJumlahDipinjam(), p.getJumlahRusak(),
                    p.getJumlahTersedia(), service.getLabelKetersediaan(p)
            });
        }

        if (kodeTerpilih != null) {
            for (int i = 0; i < modelTabel.getRowCount(); i++) {
                if (modelTabel.getValueAt(i, 0).equals(kodeTerpilih)) {
                    tabel.setRowSelectionInterval(i, i);
                    break;
                }
            }
        }
        tampilDetail();
    }

    private String getKodeTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            return null;
        }
        return (String) modelTabel.getValueAt(baris, 0);
    }

    private void tampilDetail() {
        String kode = getKodeTerpilih();
        if (kode == null) {
            areaDetail.setText("Pilih salah satu baris pada tabel untuk melihat detail.");
            return;
        }
        Perangkat p = service.cariByKode(kode);
        areaDetail.setText(p.getNama() + " (" + p.getKode() + ")\n" + p.getDeskripsi()
                + "\nEstimasi biaya perbaikan unit rusak: " + Helper.formatRupiah(p.hitungEstimasiBiayaPerbaikan()));
    }

    // Satu method untuk empat aksi; pilihan aksi ditentukan dengan switch-case
    private void ubahStok(String jenisAksi) {
        String kode = getKodeTerpilih();
        if (kode == null) {
            Helper.tampilkanPeringatan(this, "Pilih perangkat pada tabel terlebih dahulu.");
            return;
        }

        int jumlah = mintaJumlah("Jumlah unit");
        if (jumlah == 0) {
            return;     // user menekan Cancel
        }

        HasilAksi hasil;
        switch (jenisAksi) {
            case "TAMBAH":
                hasil = service.tambahStok(kode, jumlah);
                break;
            case "KURANGI":
                hasil = service.kurangiStok(kode, jumlah);
                break;
            case "RUSAK":
                hasil = service.tandaiRusak(kode, jumlah);
                break;
            case "PERBAIKI":
                hasil = service.perbaiki(kode, jumlah);
                break;
            default:
                hasil = HasilAksi.gagal("Aksi tidak dikenal.");
                break;
        }
        Helper.tampilkanHasil(this, hasil);
        onDataBerubah.run();
    }

    // Dialog kecil berisi spinner 1..10. Mengembalikan 0 jika dibatalkan.
    private int mintaJumlah(String judul) {
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(1, 1, Perangkat.BATAS_MAKS_UNIT, 1));
        int pilihan = JOptionPane.showConfirmDialog(this, spinner, judul,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (pilihan == JOptionPane.OK_OPTION) {
            return (Integer) spinner.getValue();
        }
        return 0;
    }
}