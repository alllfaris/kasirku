package com.kasir.gui.panel;

import com.formdev.flatlaf.FlatClientProperties;
import com.kasir.model.Laporan;
import com.kasir.services.LaporanService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class LaporanPanel extends JPanel {

    private JTable tblLaporan;
    private DefaultTableModel tableModel;
    private JLabel lblGrandTotal;
    private JButton btnDownload;
    private LaporanService service;

    public LaporanPanel() {
        service = new LaporanService();
        initComponents();
        loadDataLaporan();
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
        JLabel titleLabel = new JLabel("Laporan Penjualan");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(new Color(40, 40, 40));

        JLabel subTitleLabel = new JLabel("Lihat riwayat keseluruhan transaksi dan unduh dokumen laporan PDF");
        subTitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subTitleLabel.setForeground(Color.GRAY);
        titleGrp.add(titleLabel);
        titleGrp.add(subTitleLabel);

        headerPanel.add(titleGrp, BorderLayout.WEST);

        // Download Button
        btnDownload = new JButton("Unduh Laporan (PDF)");
        btnDownload.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnDownload.setBackground(new Color(46, 204, 113)); // Hijau Estetis
        btnDownload.setForeground(Color.WHITE);
        btnDownload.setPreferredSize(new Dimension(180, 35));
        btnDownload.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnDownload.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderWidth: 0; focusWidth: 0");
        btnDownload.addActionListener(e -> downloadPDF());
        
        JPanel btnGrp = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnGrp.setOpaque(false);
        btnGrp.add(btnDownload);
        
        headerPanel.add(btnGrp, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // --- Table & Scroll Pane Container ---
        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setBackground(Color.WHITE);
        tableContainer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
                new EmptyBorder(10, 10, 10, 10)
        ));
        tableContainer.putClientProperty(FlatClientProperties.STYLE, "arc: 12");

        String[] columns = {"No", "Tanggal", "Pelanggan", "Kasir / Admin", "Total Harga"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblLaporan = new JTable(tableModel);
        tblLaporan.setRowHeight(35);
        tblLaporan.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblLaporan.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tblLaporan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblLaporan.setShowGrid(false);

        // Buat renderer teks tengah
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);

        // Tengahkan kolom No (0), Tanggal (1), Pelanggan (2), dan Kasir / Admin (3) di view
        tblLaporan.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tblLaporan.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        tblLaporan.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        tblLaporan.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);

        // Format kolom harga jadi Rupiah dan tengahkan teksnya
        tblLaporan.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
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

        JScrollPane scrollPane = new JScrollPane(tblLaporan);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        tableContainer.add(scrollPane, BorderLayout.CENTER);

        // Grand Total Panel at Bottom of Table
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(new Color(245, 246, 248));
        footerPanel.setBorder(new EmptyBorder(12, 15, 12, 15));
        footerPanel.putClientProperty(FlatClientProperties.STYLE, "arc: 8");

        JLabel lblTitleTotal = new JLabel("TOTAL PENDAPATAN");
        lblTitleTotal.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTitleTotal.setForeground(Color.GRAY);

        lblGrandTotal = new JLabel("Rp 0");
        lblGrandTotal.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblGrandTotal.setForeground(new Color(51, 102, 204));

        footerPanel.add(lblTitleTotal, BorderLayout.WEST);
        footerPanel.add(lblGrandTotal, BorderLayout.EAST);
        
        tableContainer.add(footerPanel, BorderLayout.SOUTH);

        add(tableContainer, BorderLayout.CENTER);
    }

    public void loadDataLaporan() {
        tableModel.setRowCount(0);
        new Thread(() -> {
            Laporan lap = service.getLaporanLengkap();
            List<String[]> data = lap.getDataTabel(); 
            
            double grandTotal = 0;
            if (data != null) {
                for (String[] row : data) {
                    grandTotal += Double.parseDouble(row[4]);
                }
            }
            
            final double finalGrandTotal = grandTotal;

            SwingUtilities.invokeLater(() -> {
                if (data != null) {
                    int no = 1;
                    for (String[] row : data) {
                        tableModel.addRow(new Object[]{
                                no++, 
                                row[1], 
                                row[2], 
                                row[3], 
                                Double.parseDouble(row[4])
                        });
                    }
                }
                
                NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("in", "ID"));
                lblGrandTotal.setText(formatRupiah.format(finalGrandTotal).replace(",00", ""));
            });
        }).start();
    }

    private void downloadPDF() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Simpan Laporan Penjualan PDF");
        fileChooser.setSelectedFile(new File("Laporan_Penjualan_KasirKu.pdf"));
        fileChooser.setFileFilter(new FileNameExtensionFilter("PDF Documents (*.pdf)", "pdf"));

        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            String path = fileToSave.getAbsolutePath();
            if (!path.toLowerCase().endsWith(".pdf")) {
                path += ".pdf";
            }

            final String finalPath = path;
            
            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            btnDownload.setEnabled(false);

            new Thread(() -> {
                try {
                    service.cetakLaporanPDF(finalPath);
                    SwingUtilities.invokeLater(() -> {
                        setCursor(Cursor.getDefaultCursor());
                        btnDownload.setEnabled(true);
                        JOptionPane.showMessageDialog(this, 
                                "Laporan PDF berhasil diunduh dan disimpan di:\n" + finalPath, 
                                "Unduh Sukses", 
                                JOptionPane.INFORMATION_MESSAGE);
                    });
                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> {
                        setCursor(Cursor.getDefaultCursor());
                        btnDownload.setEnabled(true);
                        JOptionPane.showMessageDialog(this, 
                                "Gagal mengunduh laporan PDF:\n" + ex.getMessage(), 
                                "Error", 
                                JOptionPane.ERROR_MESSAGE);
                    });
                }
            }).start();
        }
    }
}
