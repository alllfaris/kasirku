package com.kasir.gui.panel;

import com.formdev.flatlaf.FlatClientProperties;
import com.kasir.config.DatabaseConfig;
import com.kasir.gui.MainFrame;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.NumberFormat;
import java.util.Locale;

public class DashboardPanel extends JPanel {

    private MainFrame mainFrame;
    private JLabel lblTotalProduk;
    private JLabel lblTotalPelanggan;
    private JLabel lblTotalPendapatan;

    public DashboardPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        initComponents();
        refreshData();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setOpaque(false);

        // Header Panel
        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(10, 10, 20, 10));

        JLabel titleLabel = new JLabel("Beranda Utama");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(new Color(40, 40, 40));

        JLabel subTitleLabel = new JLabel("Ringkasan aktivitas penjualan dan operasional sistem kasir");
        subTitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subTitleLabel.setForeground(Color.GRAY);

        headerPanel.add(titleLabel);
        headerPanel.add(subTitleLabel);
        add(headerPanel, BorderLayout.NORTH);

        // Content Panel (Cards Grid)
        JPanel contentPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        contentPanel.setOpaque(false);
        contentPanel.setBorder(new EmptyBorder(0, 10, 20, 10));

        // 1. Card Total Produk
        JPanel cardProduk = createStatCard("Total Produk", "0", new Color(51, 153, 255));
        lblTotalProduk = (JLabel) cardProduk.getClientProperty("valLabel");

        // 2. Card Total Pelanggan
        JPanel cardPelanggan = createStatCard("Total Pelanggan", "0", new Color(46, 204, 113));
        lblTotalPelanggan = (JLabel) cardPelanggan.getClientProperty("valLabel");

        // 3. Card Total Pendapatan
        JPanel cardPendapatan = createStatCard("Total Pendapatan", "Rp 0", new Color(155, 89, 182));
        lblTotalPendapatan = (JLabel) cardPendapatan.getClientProperty("valLabel");

        contentPanel.add(cardProduk);
        contentPanel.add(cardPelanggan);
        contentPanel.add(cardPendapatan);

        // Wrap Cards & Quick Actions
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        centerPanel.add(contentPanel, BorderLayout.NORTH);

        // Quick Actions Panel
        JPanel actionPanel = new JPanel();
        actionPanel.setLayout(new BoxLayout(actionPanel, BoxLayout.Y_AXIS));
        actionPanel.setBackground(Color.WHITE);
        actionPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
                new EmptyBorder(25, 25, 25, 25)
        ));
        actionPanel.putClientProperty(FlatClientProperties.STYLE, "arc: 12");

        JLabel lblActionTitle = new JLabel("Akses Cepat (Quick Actions)");
        lblActionTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblActionTitle.setForeground(new Color(50, 50, 50));
        lblActionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblActionTitle.setBorder(new EmptyBorder(0, 0, 15, 0));
        actionPanel.add(lblActionTitle);

        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        btnGroup.setOpaque(false);
        btnGroup.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnNewTrans = createActionButton("Mulai Transaksi Baru", new Color(51, 102, 204));
        btnNewTrans.addActionListener(e -> mainFrame.showCard("TRANSAKSI"));

        JButton btnManageProd = createActionButton("Kelola Stok Produk", new Color(100, 110, 120));
        btnManageProd.addActionListener(e -> mainFrame.showCard("PRODUK"));

        JButton btnViewReport = createActionButton("Lihat Laporan Penjualan", new Color(100, 110, 120));
        btnViewReport.addActionListener(e -> mainFrame.showCard("LAPORAN"));

        btnGroup.add(btnNewTrans);
        btnGroup.add(btnManageProd);
        btnGroup.add(btnViewReport);
        actionPanel.add(btnGroup);

        centerPanel.add(actionPanel, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel createStatCard(String title, String defaultValue, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
                new EmptyBorder(20, 20, 20, 20)
        ));
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 12");

        // Top Accent Line
        JPanel accent = new JPanel();
        accent.setBackground(color);
        accent.setPreferredSize(new Dimension(5, 5));
        card.add(accent, BorderLayout.NORTH);

        JPanel infoPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        infoPanel.setOpaque(false);
        infoPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(Color.GRAY);

        JLabel valLabel = new JLabel(defaultValue);
        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valLabel.setForeground(new Color(50, 50, 50));

        infoPanel.add(titleLabel);
        infoPanel.add(valLabel);
        card.add(infoPanel, BorderLayout.CENTER);

        // Simpan label nilai di client property agar bisa diakses nanti
        card.putClientProperty("valLabel", valLabel);

        return card;
    }

    private JButton createActionButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setPreferredSize(new Dimension(180, 40));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderWidth: 0; focusWidth: 0");
        return btn;
    }

    public void refreshData() {
        new Thread(() -> {
            int totalProduk = 0;
            int totalPelanggan = 0;
            double totalPendapatan = 0;

            String sqlProduk = "SELECT COUNT(*) FROM produk";
            String sqlPelanggan = "SELECT COUNT(*) FROM pelanggan";
            String sqlPendapatan = "SELECT SUM(total_harga) FROM transaksi";

            try (Connection conn = DatabaseConfig.getConnection();
                 Statement stmt = conn.createStatement()) {

                // 1. Get total produk
                try (ResultSet rs = stmt.executeQuery(sqlProduk)) {
                    if (rs.next()) totalProduk = rs.getInt(1);
                }

                // 2. Get total pelanggan
                try (ResultSet rs = stmt.executeQuery(sqlPelanggan)) {
                    if (rs.next()) totalPelanggan = rs.getInt(1);
                }

                // 3. Get total pendapatan
                try (ResultSet rs = stmt.executeQuery(sqlPendapatan)) {
                    if (rs.next()) totalPendapatan = rs.getDouble(1);
                }

            } catch (Exception e) {
                System.out.println("Error Loading Dashboard Stats: " + e.getMessage());
            }

            final int countProd = totalProduk;
            final int countPel = totalPelanggan;
            final double sumRev = totalPendapatan;

            // Update UI on Event Dispatch Thread
            SwingUtilities.invokeLater(() -> {
                lblTotalProduk.setText(String.valueOf(countProd) + " Item");
                lblTotalPelanggan.setText(String.valueOf(countPel) + " Orang");
                
                // Format rupiah
                NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("in", "ID"));
                lblTotalPendapatan.setText(formatRupiah.format(sumRev).replace(",00", ""));
            });
        }).start();
    }
}
