package com.kasir.services;

import com.kasir.config.DatabaseConfig;
import com.kasir.model.Laporan;
import com.kasir.model.Transaksi;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.io.InputStream;

// Import untuk JasperReports
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.xml.JRXmlLoader;

public class LaporanService {

    // 1. Method untuk mengambil data Laporan dalam bentuk Objek (untuk Terminal)
    public Laporan getLaporanLengkap() {
        List<String[]> data = new ArrayList<>();
        String sql = "SELECT t.id_transaksi, t.tanggal, p.nama_pelanggan, a.nama_admin, t.total_harga " +
                        "FROM transaksi t " +
                        "JOIN pelanggan p ON t.id_pelanggan = p.id_pelanggan " +
                        "JOIN admin a ON t.id_admin = a.id_admin " +
                        "ORDER BY t.id_transaksi DESC";

        try (Connection conn = DatabaseConfig.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String[] row = new String[5];
                row[0] = String.valueOf(rs.getInt("id_transaksi"));
                row[1] = rs.getString("tanggal");
                row[2] = rs.getString("nama_pelanggan");
                row[3] = rs.getString("nama_admin");
                row[4] = String.valueOf(rs.getDouble("total_harga"));
                data.add(row);
            }
        } catch (SQLException e) {
            System.out.println("Gagal mengambil laporan: " + e.getMessage());
        }
        return new Laporan("Semua Waktu", data);
    }

    // 2. Method untuk mencetak ke file PDF menggunakan JasperReports (Default Path)
    public void cetakLaporanPDF() {
        cetakLaporanPDF("Laporan_Penjualan_KasirKu.pdf");
    }

    // Overloaded method untuk lokasi penyimpanan kustom
    public void cetakLaporanPDF(String outputPath) {
        try {
            System.out.println("Memproses Laporan PDF...");
            
            // Ambil file .jrxml dari folder resources
            InputStream reportStream = getClass().getResourceAsStream("/laporan_penjualan.jrxml");
            
            if (reportStream == null) {
                System.out.println("File laporan_penjualan.jrxml tidak ditemukan!");
                return;
            }

            // Compile laporan
            JasperDesign jd = JRXmlLoader.load(reportStream);
            JasperReport jr = JasperCompileManager.compileReport(jd);

            // Ambil koneksi database
            Connection conn = DatabaseConfig.getConnection();

            // Isi laporan dengan data (Data diambil otomatis lewat Query di JRXML)
            JasperPrint jp = JasperFillManager.fillReport(jr, new HashMap<>(), conn);

            // Export ke file PDF di folder tujuan
            JasperExportManager.exportReportToPdfFile(jp, outputPath);

            System.out.println("BERHASIL! Laporan PDF tersimpan sebagai: " + outputPath);

        } catch (Exception e) {
            System.out.println("Gagal Cetak PDF: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException(e.getMessage());
        }
    }
}