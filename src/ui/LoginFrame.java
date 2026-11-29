package ui;

import model.User;
import service.AuthService;
import service.LabContext;
import util.Helper;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Jendela login. Maksimal 3 kali salah, setelah itu tombol login dikunci.
 *
 * Modul 8: GUI (JFrame, JPanel, JLabel, JTextField, JPasswordField, JButton, layout, event handling lambda).
 * Modul 5: inheritance (extends JFrame).
 * Modul 2: if / else.
 */
public class LoginFrame extends JFrame {

    private final LabContext ctx;
    private final JTextField inputUsername = new JTextField(16);
    private final JPasswordField inputPassword = new JPasswordField(16);
    private final JLabel labelInfo = new JLabel(" ");
    private final JButton tombolLogin = new JButton("Login");

    public LoginFrame(LabContext ctx) {
        this.ctx = ctx;

        setTitle("Login - Inventaris Lab Komputer");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Header
        JLabel judul = new JLabel("<html><div style='text-align:center'>Sistem Informasi Inventaris<br>"
                + "dan Manajemen Perangkat<br>Laboratorium Komputer</div></html>", JLabel.CENTER);
        judul.setFont(new Font("SansSerif", Font.BOLD, 16));
        judul.setForeground(Color.WHITE);
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(20, 50, 90));
        header.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        header.add(judul, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(15, 20, 5, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(new JLabel("Username"), gbc);
        gbc.gridx = 1;
        form.add(inputUsername, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        form.add(new JLabel("Password"), gbc);
        gbc.gridx = 1;
        form.add(inputPassword, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        form.add(tombolLogin, gbc);

        gbc.gridy = 3;
        labelInfo.setForeground(new Color(180, 30, 30));
        form.add(labelInfo, gbc);

        gbc.gridy = 4;
        JLabel petunjuk = new JLabel("<html><center><small>Admin: admin / admin123</small></center></html>", JLabel.CENTER);

        petunjuk.setForeground(Color.GRAY);
        form.add(petunjuk, gbc);

        add(form, BorderLayout.CENTER);

        // Event handling dengan lambda (tombol diklik atau Enter ditekan)
        tombolLogin.addActionListener(e -> prosesLogin());
        inputPassword.addActionListener(e -> prosesLogin());
        getRootPane().setDefaultButton(tombolLogin);

        pack();
        setLocationRelativeTo(null);
    }

    private void prosesLogin() {
        String username = inputUsername.getText().trim();
        String password = new String(inputPassword.getPassword());

        if (Helper.isKosong(username) || Helper.isKosong(password)) {
            labelInfo.setText("Username dan password wajib diisi.");
            return;
        }

        AuthService auth = ctx.getAuthService();
        User user = auth.login(username, password);

        if (user != null) {
            dispose();
            new MainFrame(ctx, user).setVisible(true);
        } else {
            if (auth.isTerkunci()) {
                labelInfo.setText("Login terkunci. Tutup lalu jalankan ulang aplikasi.");
                tombolLogin.setEnabled(false);
            } else {
                labelInfo.setText("Login gagal. Sisa percobaan: " + auth.getSisaPercobaan());
            }
            inputPassword.setText("");
        }
    }
}