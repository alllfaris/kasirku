package com.kasir.repository;

import com.kasir.config.DatabaseConfig;
import com.kasir.model.Produk;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProdukRepository {

    public List<Produk> findAll() {
        List<Produk> listProduk = new ArrayList<>();
        String sql = "SELECT * FROM produk";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Produk p = new Produk();
                p.setIdProduk(rs.getInt("id_produk"));
                p.setNamaProduk(rs.getString("nama_produk"));
                p.setHarga(rs.getDouble("harga"));
                p.setStok(rs.getInt("stok"));
                listProduk.add(p);
            }
        } catch (SQLException e) {
            System.out.println("Error ambil data produk: " + e.getMessage());
        }
        return listProduk;
    }

    public void update(Produk p) {
        String sql = "UPDATE produk SET nama_produk = ?, harga = ?, stok = ? WHERE id_produk = ?";
        try (Connection conn = DatabaseConfig.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, p.getNamaProduk());
            pstmt.setDouble(2, p.getHarga());
            pstmt.setInt(3, p.getStok());
            pstmt.setInt(4, p.getIdProduk());
            pstmt.executeUpdate();
            System.out.println("Produk berhasil diperbarui!");
        } catch (SQLException e) {
            System.out.println("Gagal update produk: " + e.getMessage());
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM produk WHERE id_produk = ?";
        try (Connection conn = DatabaseConfig.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            System.out.println("Produk berhasil dihapus!");
        } catch (SQLException e) {
            System.out.println("Gagal hapus produk: " + e.getMessage());
        }
    }

    public void save(Produk p) {
        String sql = "INSERT INTO produk (nama_produk, harga, stok) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, p.getNamaProduk());
            pstmt.setDouble(2, p.getHarga());
            pstmt.setInt(3, p.getStok());
            
            pstmt.executeUpdate();
            System.out.println("Produk berhasil ditambahkan ke database!");
        } catch (SQLException e) {
            System.out.println("Gagal tambah produk: " + e.getMessage());
        }
    }

    public Produk findByNama(String nama) {
        String sql = "SELECT * FROM produk WHERE nama_produk = ?";
        try (Connection conn = DatabaseConfig.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, nama);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new Produk(
                    rs.getInt("id_produk"),
                    rs.getString("nama_produk"),
                    rs.getDouble("harga"),
                    rs.getInt("stok")
                );
            }
        } catch (SQLException e) {
            System.out.println("Error cari produk: " + e.getMessage());
        }
        return null;
    }


}