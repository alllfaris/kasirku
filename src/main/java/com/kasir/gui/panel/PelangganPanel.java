package com.kasir.gui.panel;

import com.formdev.flatlaf.FlatClientProperties;
import com.kasir.model.Pelanggan;
import com.kasir.repository.PelangganRepository;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.List;

public class PelangganPanel extends JPanel {

    private JTable tblPelanggan;
    private DefaultTableModel tableModel;
    private JButton btnAdd;
    private JButton btnEdit;
    private JButton btnDelete;
    private PelangganRepository repo;

    public PelangganPanel() {
        repo = new PelangganRepository();
        initComponents();
        loadDataPelanggan();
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
        JLabel titleLabel = new JLabel("Kelola Data Pelanggan");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(new Color(40, 40, 40));

        JLabel subTitleLabel = new JLabel("Daftarkan, perbarui, atau hapus database pelanggan kasir");
        subTitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subTitleLabel.setForeground(Color.GRAY);
        titleGrp.add(titleLabel);
        titleGrp.add(subTitleLabel);

        headerPanel.add(titleGrp, BorderLayout.WEST);

        // Button Group di kanan header
        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnGroup.setOpaque(false);

        btnAdd = createButton("Tambah Pelanggan", new Color(51, 153, 255));
        btnAdd.addActionListener(e -> showCustomerDialog("Tambah Pelanggan Baru", null));

        btnEdit = createButton("Edit Terpilih", new Color(243, 156, 18));
        btnEdit.addActionListener(e -> {
            int selectedRow = tblPelanggan.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Pilih pelanggan yang ingin diedit di tabel!", "Informasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int modelRow = tblPelanggan.convertRowIndexToModel(selectedRow);
            int id = (int) tableModel.getValueAt(modelRow, 1);
            String nama = (String) tableModel.getValueAt(modelRow, 2);
            
            Pelanggan p = new Pelanggan(id, nama);
            showCustomerDialog("Edit Pelanggan", p);
        });

        btnDelete = createButton("Hapus Terpilih", new Color(231, 76, 60));
        btnDelete.addActionListener(e -> {
            int selectedRow = tblPelanggan.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Pilih pelanggan yang ingin dihapus di tabel!", "Informasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Apakah Anda yakin ingin menghapus pelanggan ini?\nSemua histori transaksi pelanggan ini mungkin terpengaruh.", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                int modelRow = tblPelanggan.convertRowIndexToModel(selectedRow);
                int id = (int) tableModel.getValueAt(modelRow, 1);
                repo.delete(id);
                loadDataPelanggan();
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

        String[] columns = {"No", "ID Pelanggan", "Nama Lengkap Pelanggan"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblPelanggan = new JTable(tableModel);
        tblPelanggan.setRowHeight(35);
        tblPelanggan.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblPelanggan.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tblPelanggan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPelanggan.setShowGrid(false);

        // Hapus ID Pelanggan dari tampilan visual (View), tapi tetap simpan di model (Model)
        tblPelanggan.removeColumn(tblPelanggan.getColumnModel().getColumn(1));

        // Buat renderer teks tengah
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);

        // Tengahkan kolom No (0) dan Nama Lengkap Pelanggan (1) di view
        tblPelanggan.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tblPelanggan.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);

        JScrollPane scrollPane = new JScrollPane(tblPelanggan);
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

    public void loadDataPelanggan() {
        tableModel.setRowCount(0);
        new Thread(() -> {
            List<Pelanggan> list = repo.findAll();
            SwingUtilities.invokeLater(() -> {
                int no = 1;
                for (Pelanggan p : list) {
                    tableModel.addRow(new Object[]{no++, p.getIdPelanggan(), p.getNamaPelanggan()});
                }
            });
        }).start();
    }

    private void showCustomerDialog(String title, Pelanggan pelanggan) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), title, true);
        dialog.setSize(380, 220);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        formPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel lblNama = new JLabel("Nama Lengkap Pelanggan");
        lblNama.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JTextField txtNama = new JTextField();
        txtNama.putClientProperty(FlatClientProperties.STYLE, "arc: 8");

        if (pelanggan != null) {
            txtNama.setText(pelanggan.getNamaPelanggan());
        }

        formPanel.add(lblNama);
        formPanel.add(txtNama);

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

            if (nama.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Nama pelanggan tidak boleh kosong!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (pelanggan == null) {
                // Simpan baru
                repo.save(nama);
            } else {
                // Update
                repo.update(pelanggan.getIdPelanggan(), nama);
            }

            dialog.dispose();
            loadDataPelanggan(); // Refresh tabel
        });

        btnPanel.add(btnBatal);
        btnPanel.add(btnSimpan);
        dialog.add(btnPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }
}
