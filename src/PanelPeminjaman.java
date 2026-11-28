package ui;

import model.HasilAksi;
import model.Peminjaman;
import model.Perangkat;
import service.InventarisService;
import service.PeminjamanService;
import util.Helper;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;

/**
 * Tab Peminjaman: form pengajuan, tabel antrian (Queue), dan tabel peminjaman yang sudah diproses.
 *
 * Modul 8: GUI (JComboBox, JSpinner, JTable, GridBagLayout, GridLayout, event handling lambda).
 * Modul 7: menampilkan isi Queue dan memanggil enqueue/dequeue lewat PeminjamanService.
 * Modul 3: for untuk mengisi combo dan tabel.
 */
public class PanelPeminjaman extends JPanel {

    private final InventarisService inventaris;
    private final PeminjamanService service;
    private final Runnable onDataBerubah;

    private final JTextField inputNama = new JTextField(16);
    private final JTextField inputNim = new JTextField(12);
    private final JComboBox<String> comboPerangkat = new JComboBox<>();
    private final JSpinner spinnerJumlah = new JSpinner(new SpinnerNumberModel(1, 1, Perangkat.BATAS_MAKS_UNIT, 1));
    private final JLabel labelAntrian = new JLabel("Antrian pengajuan (FIFO)");

    private final DefaultTableModel modelAntrian = buatModel(
            new String[]{"No", "ID", "Peminjam", "NIM", "Perangkat", "Jumlah", "Waktu Ajuan"});
    private final DefaultTableModel modelProses = buatModel(
            new String[]{"ID", "Peminjam", "NIM", "Perangkat", "Jumlah", "Status"});
    private final JTable tabelAntrian = new JTable(modelAntrian);
    private final JTable tabelProses = new JTable(modelProses);

    // Array paralel: kodePerangkat[i] adalah kode untuk item ke-i pada combo box
    private String[] kodePerangkat;

    public PanelPeminjaman(InventarisService inventaris, PeminjamanService service, Runnable onDataBerubah) {
        this.inventaris = inventaris;
        this.service = service;
        this.onDataBerubah = onDataBerubah;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        isiComboPerangkat();
        add(buatForm(), BorderLayout.NORTH);

        // Dua tabel ditumpuk vertikal
        JPanel tengah = new JPanel(new GridLayout(2, 1, 0, 8));
        tengah.add(buatPanelAntrian());
        tengah.add(buatPanelProses());
        add(tengah, BorderLayout.CENTER);
    }

    private JPanel buatForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Ajukan Peminjaman Baru"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(new JLabel("Nama Peminjam"), gbc);
        gbc.gridx = 1;
        form.add(inputNama, gbc);
        gbc.gridx = 2;
        form.add(new JLabel("NIM"), gbc);
        gbc.gridx = 3;
        form.add(inputNim, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        form.add(new JLabel("Perangkat"), gbc);
        gbc.gridx = 1;
        form.add(comboPerangkat, gbc);
        gbc.gridx = 2;
        form.add(new JLabel("Jumlah"), gbc);
        gbc.gridx = 3;
        form.add(spinnerJumlah, gbc);

        JButton tombolAjukan = new JButton("Ajukan ke Antrian");
        gbc.gridx = 4;
        gbc.gridy = 0;
        gbc.gridheight = 2;
        form.add(tombolAjukan, gbc);

        tombolAjukan.addActionListener(e -> ajukan());
        return form;
    }

    private JPanel buatPanelAntrian() {
        JButton tombolProses = new JButton("Proses Antrian Terdepan");
        JButton tombolSemua = new JButton("Proses Semua Antrian");
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(tombolProses);
        tombol.add(tombolSemua);

        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.add(labelAntrian, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabelAntrian), BorderLayout.CENTER);
        panel.add(tombol, BorderLayout.SOUTH);

        tombolProses.addActionListener(e -> {
            HasilAksi hasil = service.prosesAntrianTerdepan();
            Helper.tampilkanHasil(this, hasil);
            onDataBerubah.run();
        });
        tombolSemua.addActionListener(e -> {
            int sebelum = service.getJumlahAntrian();
            int diproses = service.prosesSemua();
            int menunggu = service.getJumlahAntrian();
            if (sebelum == 0) {
                Helper.tampilkanPeringatan(this, "Antrian kosong, tidak ada yang diproses.");
            } else if (diproses == 0) {
                Helper.tampilkanPeringatan(this, "Belum ada pengajuan yang bisa diproses karena stok belum tersedia. "
                        + "Semua pengajuan tetap berada di antrian.");
            } else if (menunggu > 0) {
                Helper.tampilkanPeringatan(this, diproses + " pengajuan diproses. " + menunggu
                        + " pengajuan tetap di antrian karena stok belum tersedia.");
            } else {
                Helper.tampilkanInfo(this, diproses + " pengajuan telah diproses. Lihat statusnya pada tabel di bawah.");
            }
            onDataBerubah.run();
        });
        return panel;
    }

    private JPanel buatPanelProses() {
        JButton tombolKembali = new JButton("Kembalikan Perangkat");
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(tombolKembali);

        tabelProses.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.add(new JLabel("Data peminjaman yang sudah diproses"), BorderLayout.NORTH);
        panel.add(new JScrollPane(tabelProses), BorderLayout.CENTER);
        panel.add(tombol, BorderLayout.SOUTH);

        tombolKembali.addActionListener(e -> {
            int baris = tabelProses.getSelectedRow();
            if (baris < 0) {
                Helper.tampilkanPeringatan(this, "Pilih data peminjaman pada tabel terlebih dahulu.");
                return;
            }
            String id = (String) modelProses.getValueAt(baris, 0);
            Helper.tampilkanHasil(this, service.kembalikan(id));
            onDataBerubah.run();
        });
        return panel;
    }

    private void isiComboPerangkat() {
        Perangkat[] data = inventaris.getSemua();
        kodePerangkat = new String[data.length];
        for (int i = 0; i < data.length; i++) {
            kodePerangkat[i] = data[i].getKode();
            comboPerangkat.addItem(data[i].getKode() + " - " + data[i].getNama());
        }
    }

    private void ajukan() {
        int indeks = comboPerangkat.getSelectedIndex();
        int jumlah = (Integer) spinnerJumlah.getValue();

        HasilAksi hasil = service.ajukan(inputNama.getText(), inputNim.getText(), kodePerangkat[indeks], jumlah);
        Helper.tampilkanHasil(this, hasil);

        if (hasil.isBerhasil()) {
            inputNama.setText("");
            inputNim.setText("");
            spinnerJumlah.setValue(1);
        }
        onDataBerubah.run();
    }

    // Mengisi ulang kedua tabel dari data service
    public void muat() {
        Peminjaman[] antrian = service.getAntrian();
        modelAntrian.setRowCount(0);
        for (int i = 0; i < antrian.length; i++) {
            Peminjaman p = antrian[i];
            modelAntrian.addRow(new Object[]{
                    i + 1, p.getId(), p.getNamaPeminjam(), p.getNim(),
                    p.getNamaPerangkat(), p.getJumlah(), p.getWaktuAjuan()
            });
        }
        labelAntrian.setText("Antrian pengajuan (FIFO) - " + service.getJumlahAntrian()
                + " dari " + PeminjamanService.KAPASITAS_ANTRIAN);

        Peminjaman[] diproses = service.getDiproses();
        modelProses.setRowCount(0);
        for (int i = 0; i < diproses.length; i++) {
            Peminjaman p = diproses[i];
            modelProses.addRow(new Object[]{
                    p.getId(), p.getNamaPeminjam(), p.getNim(), p.getNamaPerangkat(),
                    p.getJumlah(), service.getLabelStatus(p.getStatus())
            });
        }
    }

    private static DefaultTableModel buatModel(String[] kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }
}