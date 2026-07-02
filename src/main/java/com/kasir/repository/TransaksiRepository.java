package com.kasir.repository;

import com.kasir.config.DatabaseConfig;
import com.kasir.model.Transaksi; // Import modelnya
import java.sql.*;

public class TransaksiRepository {
    
    // Ubah parameternya agar menerima Objek Transaksi (t)
    public void simpanTransaksi(Transaksi t, int idProduk, int jumlah) {
        Connection conn = DatabaseConfig.getConnection();
        
        try {
            conn.setAutoCommit(false);

            // 1. Simpan ke tabel Transaksi (ambil data dari objek t)
            String sqlTrans = "INSERT INTO transaksi (id_pelanggan, id_admin, tanggal, total_harga) VALUES (?, ?, CURDATE(), ?)";
            PreparedStatement psTrans = conn.prepareStatement(sqlTrans, Statement.RETURN_GENERATED_KEYS);
            psTrans.setInt(1, t.getIdPelanggan()); // Ambil dari objek
            psTrans.setInt(2, t.getIdAdmin());     // Ambil dari objek
            psTrans.setDouble(3, t.getTotalHarga()); // Ambil dari objek
            psTrans.executeUpdate();

            ResultSet rs = psTrans.getGeneratedKeys();
            int idTransaksiBaru = 0;
            if (rs.next()) idTransaksiBaru = rs.getInt(1);

            // 2. Simpan ke tabel Detail Transaksi
            String sqlDetail = "INSERT INTO detail_transaksi (id_transaksi, id_produk, jumlah, subtotal) VALUES (?, ?, ?, ?)";
            PreparedStatement psDetail = conn.prepareStatement(sqlDetail);
            psDetail.setInt(1, idTransaksiBaru);
            psDetail.setInt(2, idProduk);
            psDetail.setInt(3, jumlah);
            psDetail.setDouble(4, t.getTotalHarga());
            psDetail.executeUpdate();

            // 3. Update Stok Produk
            String sqlUpdateStok = "UPDATE produk SET stok = stok - ? WHERE id_produk = ?";
            PreparedStatement psStok = conn.prepareStatement(sqlUpdateStok);
            psStok.setInt(1, jumlah);
            psStok.setInt(2, idProduk);
            psStok.executeUpdate();

            conn.commit();
            System.out.println("Transaksi Berhasil dan Stok Diperbarui!");

        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            System.out.println("Transaksi Gagal: " + e.getMessage());
        }
    }
}