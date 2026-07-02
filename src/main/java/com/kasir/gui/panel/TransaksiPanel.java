package com.kasir.gui.panel;

import com.formdev.flatlaf.FlatClientProperties;
import com.kasir.model.Admin;
import com.kasir.model.Pelanggan;
import com.kasir.model.Produk;
import com.kasir.model.Transaksi;
import com.kasir.repository.PelangganRepository;
import com.kasir.repository.ProdukRepository;
import com.kasir.repository.TransaksiRepository;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TransaksiPanel extends JPanel {

    private Admin adminAktif;
    private JComboBox<Pelanggan> cmbPelanggan;
    private JComboBox<Produk> cmbProduk;
    private JLabel lblStok;
    private JLabel lblHarga;
    private JTextField txtJumlah;
    private JLabel lblTotal;
    private JButton btnBayar;

    private PelangganRepository pelangganRepo;
    private ProdukRepository produkRepo;
    private TransaksiRepository transaksiRepo;

    public TransaksiPanel(Admin admin) {
        this.adminAktif = admin;
        this.pelangganRepo = new PelangganRepository();
        this.produkRepo = new ProdukRepository();
        this.transaksiRepo = new TransaksiRepository();
        initComponents();
        resetForm();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setOpaque(false);

        // Header Panel
        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(10, 10, 20, 10));

        JLabel titleLabel = new JLabel("Transaksi Baru (Kasir)");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(new Color(40, 40, 40));

        JLabel subTitleLabel = new JLabel("Input transaksi penjualan produk toko Anda");
        subTitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subTitleLabel.setForeground(Color.GRAY);

        headerPanel.add(titleLabel);
        headerPanel.add(subTitleLabel);
        add(headerPanel, BorderLayout.NORTH);

        // Main Content (Card Panel)
        JPanel contentCard = new JPanel(new GridBagLayout());
        contentCard.setBackground(Color.WHITE);
        contentCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
                new EmptyBorder(30, 40, 30, 40)
        ));
        contentCard.putClientProperty(FlatClientProperties.STYLE, "arc: 12");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.gridx = 0;

        // --- Pelanggan Combo ---
        JLabel lblPel = new JLabel("Pilih Pelanggan");
        lblPel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.gridy = 0;
        contentCard.add(lblPel, gbc);

        cmbPelanggan = new JComboBox<>();
        cmbPelanggan.setPreferredSize(new Dimension(350, 35));
        cmbPelanggan.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        cmbPelanggan.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Pelanggan) {
                    setText(((Pelanggan) value).getNamaPelanggan());
                }
                return this;
            }
        });
        gbc.gridy = 1;
        contentCard.add(cmbPelanggan, gbc);

        // --- Produk Combo ---
        JLabel lblProd = new JLabel("Pilih Produk");
        lblProd.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.gridy = 2;
        contentCard.add(lblProd, gbc);

        cmbProduk = new JComboBox<>();
        cmbProduk.setPreferredSize(new Dimension(350, 35));
        cmbProduk.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        cmbProduk.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Produk) {
                    Produk p = (Produk) value;
                    setText(p.getNamaProduk() + " (Stok: " + p.getStok() + ")");
                }
                return this;
            }
        });
        cmbProduk.addActionListener(e -> updateProductInfo());
        gbc.gridy = 3;
        contentCard.add(cmbProduk, gbc);

        // --- Detail Produk Panel (Harga & Stok) ---
        JPanel detailRow = new JPanel(new GridLayout(1, 2, 20, 0));
        detailRow.setOpaque(false);

        JPanel stokGrp = new JPanel(new BorderLayout());
        stokGrp.setOpaque(false);
        JLabel lblStokTitle = new JLabel("Stok Tersedia");
        lblStokTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblStokTitle.setForeground(Color.GRAY);
        lblStok = new JLabel("0");
        lblStok.setFont(new Font("Segoe UI", Font.BOLD, 14));
        stokGrp.add(lblStokTitle, BorderLayout.NORTH);
        stokGrp.add(lblStok, BorderLayout.CENTER);

        JPanel hargaGrp = new JPanel(new BorderLayout());
        hargaGrp.setOpaque(false);
        JLabel lblHargaTitle = new JLabel("Harga Satuan");
        lblHargaTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblHargaTitle.setForeground(Color.GRAY);
        lblHarga = new JLabel("Rp 0");
        lblHarga.setFont(new Font("Segoe UI", Font.BOLD, 14));
        hargaGrp.add(lblHargaTitle, BorderLayout.NORTH);
        hargaGrp.add(lblHarga, BorderLayout.CENTER);

        detailRow.add(stokGrp);
        detailRow.add(hargaGrp);

        gbc.gridy = 4;
        contentCard.add(detailRow, gbc);

        // --- Jumlah Beli ---
        JLabel lblQty = new JLabel("Jumlah Beli");
        lblQty.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.gridy = 5;
        contentCard.add(lblQty, gbc);

        txtJumlah = new JTextField();
        txtJumlah.setPreferredSize(new Dimension(350, 35));
        txtJumlah.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        txtJumlah.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { hitungTotal(); }
            @Override public void removeUpdate(DocumentEvent e) { hitungTotal(); }
            @Override public void changedUpdate(DocumentEvent e) { hitungTotal(); }
        });
        gbc.gridy = 6;
        contentCard.add(txtJumlah, gbc);

        // --- Total Bayar ---
        JPanel totalBox = new JPanel(new BorderLayout());
        totalBox.setBackground(new Color(245, 246, 248));
        totalBox.setBorder(new EmptyBorder(15, 15, 15, 15));
        totalBox.putClientProperty(FlatClientProperties.STYLE, "arc: 8");

        JLabel lblTotalTitle = new JLabel("TOTAL BAYAR");
        lblTotalTitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblTotalTitle.setForeground(Color.GRAY);

        lblTotal = new JLabel("Rp 0");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTotal.setForeground(new Color(231, 76, 60));

        totalBox.add(lblTotalTitle, BorderLayout.NORTH);
        totalBox.add(lblTotal, BorderLayout.CENTER);

        gbc.gridy = 7;
        gbc.insets = new Insets(15, 0, 15, 0);
        contentCard.add(totalBox, gbc);

        // --- Tombol Bayar ---
        btnBayar = new JButton("Bayar / Proses Transaksi");
        btnBayar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnBayar.setBackground(new Color(51, 102, 204));
        btnBayar.setForeground(Color.WHITE);
        btnBayar.setPreferredSize(new Dimension(350, 45));
        btnBayar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnBayar.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderWidth: 0; focusWidth: 0");
        btnBayar.addActionListener(e -> prosesTransaksi());

        gbc.gridy = 8;
        gbc.insets = new Insets(5, 0, 0, 0);
        contentCard.add(btnBayar, gbc);

        // Wrap to center
        JPanel centerWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerWrapper.setOpaque(false);
        centerWrapper.add(contentCard);

        add(centerWrapper, BorderLayout.CENTER);
    }

    private void updateProductInfo() {
        Produk p = (Produk) cmbProduk.getSelectedItem();
        if (p != null) {
            lblStok.setText(String.valueOf(p.getStok()));
            NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("in", "ID"));
            lblHarga.setText(formatRupiah.format(p.getHarga()).replace(",00", ""));
            hitungTotal();
        } else {
            lblStok.setText("0");
            lblHarga.setText("Rp 0");
            lblTotal.setText("Rp 0");
        }
    }

    private void hitungTotal() {
        Produk p = (Produk) cmbProduk.getSelectedItem();
        String qtyStr = txtJumlah.getText().trim();
        if (p == null || qtyStr.isEmpty()) {
            lblTotal.setText("Rp 0");
            return;
        }

        try {
            int qty = Integer.parseInt(qtyStr);
            if (qty <= 0) {
                lblTotal.setText("Rp 0");
                return;
            }
            double total = p.getHarga() * qty;
            NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("in", "ID"));
            lblTotal.setText(formatRupiah.format(total).replace(",00", ""));
        } catch (NumberFormatException e) {
            lblTotal.setText("Rp 0");
        }
    }

    public void resetForm() {
        txtJumlah.setText("");
        lblTotal.setText("Rp 0");

        // Load combo data di background thread
        new Thread(() -> {
            List<Pelanggan> listPelanggan = pelangganRepo.findAll();
            List<Produk> listProduk = produkRepo.findAll();

            SwingUtilities.invokeLater(() -> {
                cmbPelanggan.removeAllItems();
                for (Pelanggan pel : listPelanggan) {
                    cmbPelanggan.addItem(pel);
                }

                cmbProduk.removeAllItems();
                for (Produk prod : listProduk) {
                    cmbProduk.addItem(prod);
                }
                
                updateProductInfo();
            });
        }).start();
    }

    private void prosesTransaksi() {
        Pelanggan pel = (Pelanggan) cmbPelanggan.getSelectedItem();
        Produk prod = (Produk) cmbProduk.getSelectedItem();
        String qtyStr = txtJumlah.getText().trim();

        if (pel == null) {
            JOptionPane.showMessageDialog(this, "Silakan pilih pelanggan!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (prod == null) {
            JOptionPane.showMessageDialog(this, "Silakan pilih produk!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (qtyStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Silakan masukkan jumlah beli!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int qty = Integer.parseInt(qtyStr);
            if (qty <= 0) {
                JOptionPane.showMessageDialog(this, "Jumlah beli harus lebih besar dari 0!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (qty > prod.getStok()) {
                JOptionPane.showMessageDialog(this, "Stok kurang! Stok tersedia saat ini: " + prod.getStok(), "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            double total = prod.getHarga() * qty;

            int confirm = JOptionPane.showConfirmDialog(this, 
                    "Konfirmasi Transaksi:\nPelanggan: " + pel.getNamaPelanggan() + 
                    "\nProduk: " + prod.getNamaProduk() + " x" + qty + 
                    "\nTotal Bayar: " + lblTotal.getText() + "\n\nLanjutkan transaksi?", 
                    "Konfirmasi Pembayaran", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                // Simpan transaksi di background thread
                new Thread(() -> {
                    Transaksi t = new Transaksi(0, pel.getIdPelanggan(), adminAktif.getIdAdmin(), new Date(), total);
                    transaksiRepo.simpanTransaksi(t, prod.getIdProduk(), qty);

                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(this, "Transaksi Berhasil Disimpan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                        resetForm();
                    });
                }).start();
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Jumlah beli harus berupa angka integer valid!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
