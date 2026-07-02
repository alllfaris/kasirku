package com.kasir.gui;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLightLaf;
import com.kasir.model.Admin;
import com.kasir.repository.AdminRepository;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;

public class LoginForm extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnExit;
    private AdminRepository adminRepository;

    public LoginForm() {
        adminRepository = new AdminRepository();
        initComponents();
    }

    private void initComponents() {
        setTitle("KasirKu - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setSize(400, 480);
        setLocationRelativeTo(null);

        // Root Panel dengan background abu-abu halus
        JPanel rootPanel = new JPanel(new GridBagLayout());
        rootPanel.setBackground(new Color(245, 246, 248));
        add(rootPanel);

        // Card Panel di bagian tengah
        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
                new EmptyBorder(30, 30, 30, 30)
        ));
        
        // Atur agar cardPanel memiliki sudut agak membulat (dilakukan otomatis oleh FlatLaf jika diatur dengan client property)
        cardPanel.putClientProperty(FlatClientProperties.STYLE, "arc: 12");

        // --- Logo / Judul ---
        JLabel lblTitle = new JLabel("KasirKu");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(new Color(51, 102, 204));
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSub = new JLabel("Masuk ke Sistem Kasir");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSub.setForeground(Color.GRAY);
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblSub.setBorder(new EmptyBorder(0, 0, 20, 0));

        // --- Input Fields ---
        JLabel lblUsername = new JLabel("Username");
        lblUsername.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUsername.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtUsername = new JTextField();
        txtUsername.setMaximumSize(new Dimension(340, 35));
        txtUsername.setPreferredSize(new Dimension(340, 35));
        txtUsername.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Masukkan username");
        txtUsername.putClientProperty(FlatClientProperties.STYLE, "arc: 8");

        JLabel lblPassword = new JLabel("Password");
        lblPassword.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblPassword.setBorder(new EmptyBorder(15, 0, 0, 0));

        txtPassword = new JPasswordField();
        txtPassword.setMaximumSize(new Dimension(340, 35));
        txtPassword.setPreferredSize(new Dimension(340, 35));
        txtPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Masukkan password");
        txtPassword.putClientProperty(FlatClientProperties.STYLE, "arc: 8; showRevealButton: true");

        // --- Tombol ---
        btnLogin = new JButton("Login");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setBackground(new Color(51, 102, 204));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setMaximumSize(new Dimension(340, 40));
        btnLogin.setPreferredSize(new Dimension(340, 40));
        btnLogin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogin.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        btnLogin.addActionListener(this::performLogin);

        btnExit = new JButton("Keluar");
        btnExit.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnExit.setContentAreaFilled(false);
        btnExit.setBorderPainted(false);
        btnExit.setForeground(new Color(150, 150, 150));
        btnExit.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnExit.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnExit.addActionListener(e -> System.exit(0));

        // Susun komponen ke dalam cardPanel
        cardPanel.add(lblTitle);
        cardPanel.add(lblSub);
        cardPanel.add(lblUsername);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        cardPanel.add(txtUsername);
        cardPanel.add(lblPassword);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        cardPanel.add(txtPassword);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 25)));
        cardPanel.add(btnLogin);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        cardPanel.add(btnExit);

        // Tambah cardPanel ke root dengan constraints GridBag agar berada di tengah
        rootPanel.add(cardPanel, new GridBagConstraints());

        // Default enter key triggers login
        getRootPane().setDefaultButton(btnLogin);
    }

    private void performLogin(ActionEvent e) {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                    "Username dan Password tidak boleh kosong!", 
                    "Peringatan", 
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Tampilkan loading cursor
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        
        // Lakukan login
        Admin admin = adminRepository.login(username, password);
        
        setCursor(Cursor.getDefaultCursor());

        if (admin != null) {
            // Login sukses, buka MainFrame
            JOptionPane.showMessageDialog(this, 
                    "Selamat Datang, " + admin.getNamaAdmin() + "!", 
                    "Login Sukses", 
                    JOptionPane.INFORMATION_MESSAGE);
            
            this.dispose(); // Tutup form login
            
            // Buka halaman utama
            SwingUtilities.invokeLater(() -> {
                MainFrame mainFrame = new MainFrame(admin);
                mainFrame.setVisible(true);
            });
        } else {
            // Login gagal
            JOptionPane.showMessageDialog(this, 
                    "Login Gagal! Username atau password salah.", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
