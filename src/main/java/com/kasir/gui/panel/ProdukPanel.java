package com.kasir.gui.panel;

import com.formdev.flatlaf.FlatClientProperties;
import com.kasir.model.Produk;
import com.kasir.repository.ProdukRepository;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class ProdukPanel extends JPanel {

    private JTable tblProduk;
    private DefaultTableModel tableModel;
    private JButton btnAdd;
    private JButton btnEdit;
    private JButton btnDelete;
    private ProdukRepository repo;

    public ProdukPanel() {
        repo = new ProdukRepository();
        initComponents();
        loadDataProduk();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setOpaque(false);

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(10, 10, 20, 10));

        JPanel titleGrp = new JPanel(new GridLayout(2, 1, 0, 5));
        titleGrp.setOpaque(false);
        JLabel titleLabel = new JLabel("Kelola Data Produk");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(new Color(40, 40, 40));

        JLabel subTitleLabel = new JLabel("Tambah, edit, atau hapus item stok barang toko Anda");
        subTitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subTitleLabel.setForeground(Color.GRAY);
        titleGrp.add(titleLabel);
        titleGrp.add(subTitleLabel);

        headerPanel.add(titleGrp, BorderLayout.WEST);

        // Button Group di kanan header
        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnGroup.setOpaque(false);

        btnAdd = createButton("Tambah Produk", new Color(51, 153, 255));
        btnAdd.addActionListener(e -> showProductDialog("Tambah Produk Baru", null));

        btnEdit = createButton("Edit Terpilih", new Color(243, 156, 18));
        btnEdit.addActionListener(e -> {
            int selectedRow = tblProduk.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Pilih produk yang ingin diedit di tabel!", "Informasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int modelRow = tblProduk.convertRowIndexToModel(selectedRow);
            int id = (int) tableModel.getValueAt(modelRow, 1);
            String nama = (String) tableModel.getValueAt(modelRow, 2);
            double harga = (double) tableModel.getValueAt(modelRow, 3);
            int stok = (int) tableModel.getValueAt(modelRow, 4);
            
            Produk p = new Produk(id, nama, harga, stok);
            showProductDialog("Edit Produk", p);
        });

        btnDelete = createButton("Hapus Terpilih", new Color(231, 76, 60));
        btnDelete.addActionListener(e -> {
            int selectedRow = tblProduk.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Pilih produk yang ingin dihapus di tabel!", "Informasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Apakah Anda yakin ingin menghapus produk ini?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                int modelRow = tblProduk.convertRowIndexToModel(selectedRow);
                int id = (int) tableModel.getValueAt(modelRow, 1);
                repo.delete(id);
                loadDataProduk();
            }
        });

        btnGroup.add(btnAdd);
        btnGroup.add(btnEdit);
        btnGroup.add(btnDelete);
        headerPanel.add(btnGroup, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // --- Table & Scroll Pane ---
        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setBackground(Color.WHITE);
        tableContainer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
                new EmptyBorder(10, 10, 10, 10)
        ));
        tableContainer.putClientProperty(FlatClientProperties.STYLE, "arc: 12");

        String[] columns = {"No", "ID Produk", "Nama Produk", "Harga Jual", "Sisa Stok"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Cell tidak bisa diedit langsung di tabel
            }
        };

        tblProduk = new JTable(tableModel);
        tblProduk.setRowHeight(35);
        tblProduk.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblProduk.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tblProduk.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblProduk.setShowGrid(false);

        // Hapus ID Produk dari tampilan visual (View), tapi tetap simpan di model (Model)
        tblProduk.removeColumn(tblProduk.getColumnModel().getColumn(1));

        // Buat renderer teks tengah
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);

        // Tengahkan kolom No (0), Nama Produk (1), dan Sisa Stok (3) di view
        tblProduk.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tblProduk.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        tblProduk.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);

        // Format kolom harga jadi Rupiah dan tengahkan teksnya
        tblProduk.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            {
                setHorizontalAlignment(JLabel.CENTER);
            }
            @Override
            protected void setValue(Object value) {
                if (value instanceof Double) {
                    NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("in", "ID"));
                    setText(formatRupiah.format(value).replace(",00", ""));
                } else {
                    super.setValue(value);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tblProduk);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        tableContainer.add(scrollPane, BorderLayout.CENTER);

        add(tableContainer, BorderLayout.CENTER);
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setPreferredSize(new Dimension(140, 35));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderWidth: 0; focusWidth: 0");
        return btn;
    }

    public void loadDataProduk() {
        tableModel.setRowCount(0);
        new Thread(() -> {
            List<Produk> list = repo.findAll();
            SwingUtilities.invokeLater(() -> {
                int no = 1;
                for (Produk p : list) {
                    tableModel.addRow(new Object[]{no++, p.getIdProduk(), p.getNamaProduk(), p.getHarga(), p.getStok()});
                }
            });
        }).start();
    }

    private void showProductDialog(String title, Produk produk) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), title, true);
        dialog.setSize(380, 320);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(6, 1, 5, 5));
        formPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel lblNama = new JLabel("Nama Produk");
        lblNama.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JTextField txtNama = new JTextField();
        txtNama.putClientProperty(FlatClientProperties.STYLE, "arc: 8");

        JLabel lblHarga = new JLabel("Harga");
        lblHarga.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JTextField txtHarga = new JTextField();
        txtHarga.putClientProperty(FlatClientProperties.STYLE, "arc: 8");

        JLabel lblStok = new JLabel("Stok");
        lblStok.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JTextField txtStok = new JTextField();
        txtStok.putClientProperty(FlatClientProperties.STYLE, "arc: 8");

        if (produk != null) {
            txtNama.setText(produk.getNamaProduk());
            txtHarga.setText(String.valueOf(produk.getHarga()));
            txtStok.setText(String.valueOf(produk.getStok()));
        }

        formPanel.add(lblNama);
        formPanel.add(txtNama);
        formPanel.add(lblHarga);
        formPanel.add(txtHarga);
        formPanel.add(lblStok);
        formPanel.add(txtStok);

        dialog.add(formPanel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        JButton btnBatal = new JButton("Batal");
        btnBatal.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        btnBatal.addActionListener(e -> dialog.dispose());

        JButton btnSimpan = new JButton("Simpan");
        btnSimpan.setBackground(new Color(51, 153, 255));
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.putClientProperty(FlatClientProperties.STYLE, "arc: 8");

        btnSimpan.addActionListener(e -> {
            String nama = txtNama.getText().trim();
            String hargaStr = txtHarga.getText().trim();
            String stokStr = txtStok.getText().trim();

            if (nama.isEmpty() || hargaStr.isEmpty() || stokStr.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Semua field harus diisi!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                double harga = Double.parseDouble(hargaStr);
                int stok = Integer.parseInt(stokStr);

                if (produk == null) {
                    // Simpan produk baru
                    repo.save(new Produk(0, nama, harga, stok));
                } else {
                    // Update produk yang ada
                    produk.setNamaProduk(nama);
                    produk.setHarga(harga);
                    produk.setStok(stok);
                    repo.update(produk);
                }

                dialog.dispose();
                loadDataProduk(); // Refresh tabel

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Harga dan Stok harus berupa angka valid!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnPanel.add(btnBatal);
        btnPanel.add(btnSimpan);
        dialog.add(btnPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }
}
