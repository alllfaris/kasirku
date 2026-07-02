package com.kasir.repository;

import com.kasir.config.DatabaseConfig;
import com.kasir.model.Pelanggan;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PelangganRepository {
    public List<Pelanggan> findAll() {
        List<Pelanggan> list = new ArrayList<>();
        String sql = "SELECT * FROM pelanggan";
        try (Connection conn = DatabaseConfig.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Pelanggan(rs.getInt("id_pelanggan"), rs.getString("nama_pelanggan")));
            }
        } catch (SQLException e) {
            System.out.println("Error Pelanggan: " + e.getMessage());
        }
        return list;
    }

    public void addPelanggan(String nama) {
    String sql = "INSERT INTO pelanggan (nama_pelanggan) VALUES (?)";
    try (Connection conn = DatabaseConfig.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setString(1, nama);
        pstmt.executeUpdate();
        System.out.println("Pelanggan berhasil ditambahkan!");
    } catch (SQLException e) {
        System.out.println("Gagal tambah pelanggan: " + e.getMessage());
    }
}

    public void save(String nama) {
        String sql = "INSERT INTO pelanggan (nama_pelanggan) VALUES (?)";
        try (Connection conn = DatabaseConfig.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, nama);
            pstmt.executeUpdate();
            System.out.println("Pelanggan baru berhasil didaftarkan!");
        } catch (SQLException e) {
            System.out.println("Gagal tambah pelanggan: " + e.getMessage());
        }
    }

    public void update(int id, String namaBaru) {
        String sql = "UPDATE pelanggan SET nama_pelanggan = ? WHERE id_pelanggan = ?";
        try (Connection conn = DatabaseConfig.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, namaBaru);
            pstmt.setInt(2, id);
            pstmt.executeUpdate();
            System.out.println("Data pelanggan berhasil diperbarui!");
        } catch (SQLException e) {
            System.out.println("Gagal update pelanggan: " + e.getMessage());
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM pelanggan WHERE id_pelanggan = ?";
        try (Connection conn = DatabaseConfig.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            System.out.println("Pelanggan berhasil dihapus!");
        } catch (SQLException e) {
            System.out.println("Gagal hapus pelanggan (Mungkin pelanggan ini punya riwayat transaksi): " + e.getMessage());
        }
    }

    public Pelanggan findByNama(String nama) {
        String sql = "SELECT * FROM pelanggan WHERE nama_pelanggan = ?";
        try (Connection conn = DatabaseConfig.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, nama);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new Pelanggan(rs.getInt("id_pelanggan"), rs.getString("nama_pelanggan"));
            }
        } catch (SQLException e) {
            System.out.println("Error cari pelanggan: " + e.getMessage());
        }
        return null;
    }
}

