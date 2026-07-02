package com.kasir.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {
    private static final String URL = "jdbc:mysql://localhost:3306/kasirku";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // Kosongkan jika pakai XAMPP standar

    public static Connection getConnection() {
        Connection connection = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            // System.out.println("Koneksi Database Berhasil!"); <--- HAPUS ATAU KOMENTAR BARIS INI
        } catch (ClassNotFoundException | SQLException e) {
            System.err.println("Koneksi Gagal: " + e.getMessage());
        }
        return connection;
    }
}