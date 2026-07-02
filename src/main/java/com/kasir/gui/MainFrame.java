package com.kasir.gui;

import com.formdev.flatlaf.FlatClientProperties;
import com.kasir.model.Admin;
import com.kasir.gui.panel.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class MainFrame extends JFrame {

    private Admin adminAktif;
    private JPanel mainContentPanel;
    private CardLayout cardLayout;
    private JPanel sidebarPanel;

    // Map untuk menampung tombol navigasi berdasarkan nama kartu
    private Map<String, JButton> navButtons;
    private String activeCardName = "DASHBOARD";

    public MainFrame(Admin admin) {
        this.adminAktif = admin;
        this.navButtons = new HashMap<>();
        initComponents();
    }

    private void initComponents() {
        setTitle("KasirKu - Sistem Point of Sales");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 650));
        setSize(1100, 720);
        setLocationRelativeTo(null);

        // Main Layout: BorderLayout
        JPanel rootPanel = new JPanel(new BorderLayout());
        add(rootPanel);

        // ==========================================
        // 1. SIDEBAR PANEL (SEBELAH KIRI)
        // ==========================================
        sidebarPanel = new JPanel();
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setBackground(new Color(24, 30, 48)); // Dark Navy Blue
        sidebarPanel.setPreferredSize(new Dimension(240, getHeight()));
        sidebarPanel.setBorder(new EmptyBorder(20, 15, 20, 15));

        // --- Logo / Info Aplikasi ---
        JLabel lblApp = new JLabel("KasirKu");
        lblApp.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblApp.setForeground(Color.WHITE);
        lblApp.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblUser = new JLabel("Admin: " + adminAktif.getNamaAdmin());
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblUser.setForeground(new Color(170, 180, 200));
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblUser.setBorder(new EmptyBorder(5, 0, 30, 0));

        sidebarPanel.add(lblApp);
        sidebarPanel.add(lblUser);

        // --- Navigasi Buttons ---
        addNavigationButton("DASHBOARD", "Beranda / Dashboard");
        addNavigationButton("PRODUK", "Kelola Produk");
        addNavigationButton("PELANGGAN", "Kelola Pelanggan");
        addNavigationButton("TRANSAKSI", "Transaksi Baru (Kasir)");
        addNavigationButton("LAPORAN", "Laporan Penjualan");

        // Spacer agar tombol Logout berada di paling bawah
        sidebarPanel.add(Box.createVerticalGlue());

        // --- Logout Button ---
        JButton btnLogout = new JButton("Keluar / Logout");
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLogout.setForeground(new Color(255, 102, 102));
        btnLogout.setBackground(new Color(40, 20, 20));
        btnLogout.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogout.setMaximumSize(new Dimension(210, 35));
        btnLogout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogout.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderWidth: 0; focusWidth: 0");
        btnLogout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, 
                    "Apakah Anda yakin ingin keluar?", "Konfirmasi Keluar", 
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                this.dispose();
                SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
            }
        });
        sidebarPanel.add(btnLogout);

        rootPanel.add(sidebarPanel, BorderLayout.WEST);

        // ==========================================
        // 2. MAIN CONTENT AREA (SEBELAH KANAN)
        // ==========================================
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        mainContentPanel.setBackground(new Color(245, 246, 248)); // Abu-abu terang bersih

        // Inisialisasi Panel Konten
        mainContentPanel.add(new DashboardPanel(this), "DASHBOARD");
        mainContentPanel.add(new ProdukPanel(), "PRODUK");
        mainContentPanel.add(new PelangganPanel(), "PELANGGAN");
        mainContentPanel.add(new TransaksiPanel(adminAktif), "TRANSAKSI");
        mainContentPanel.add(new LaporanPanel(), "LAPORAN");

        rootPanel.add(mainContentPanel, BorderLayout.CENTER);

        // Set default active tab style
        setActiveTab(activeCardName);
    }

    private void addNavigationButton(String cardName, String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setForeground(new Color(190, 200, 220));
        btn.setBackground(new Color(24, 30, 48)); // Menyatu dengan sidebar
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(210, 40));
        btn.setPreferredSize(new Dimension(210, 40));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(0, 15, 0, 0));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        // Hilangkan border bawaan Swing dan buat membulat dikit
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderWidth: 0; focusWidth: 0");

        btn.addActionListener(e -> {
            showCard(cardName);
        });

        sidebarPanel.add(btn);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 8))); // Jeda antar tombol

        navButtons.put(cardName, btn);
    }

    public void showCard(String cardName) {
        cardLayout.show(mainContentPanel, cardName);
        activeCardName = cardName;
        setActiveTab(cardName);
        
        // Refresh panel saat dibuka untuk memperbarui data
        Component[] comps = mainContentPanel.getComponents();
        for (Component c : comps) {
            if (c instanceof DashboardPanel && cardName.equals("DASHBOARD")) {
                ((DashboardPanel) c).refreshData();
            } else if (c instanceof ProdukPanel && cardName.equals("PRODUK")) {
                ((ProdukPanel) c).loadDataProduk();
            } else if (c instanceof PelangganPanel && cardName.equals("PELANGGAN")) {
                ((PelangganPanel) c).loadDataPelanggan();
            } else if (c instanceof TransaksiPanel && cardName.equals("TRANSAKSI")) {
                ((TransaksiPanel) c).resetForm();
            } else if (c instanceof LaporanPanel && cardName.equals("LAPORAN")) {
                ((LaporanPanel) c).loadDataLaporan();
            }
        }
    }

    private void setActiveTab(String cardName) {
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            JButton btn = entry.getValue();
            if (entry.getKey().equals(cardName)) {
                btn.setBackground(new Color(51, 102, 204)); // Tombol aktif berwarna biru premium
                btn.setForeground(Color.WHITE);
                btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
            } else {
                btn.setBackground(new Color(24, 30, 48)); // Warna default sidebar
                btn.setForeground(new Color(190, 200, 220));
                btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            }
        }
    }
}
