package com.kasir.repository;

import com.kasir.config.DatabaseConfig;
import com.kasir.model.Admin;
import java.sql.*;

public class AdminRepository {

    public Admin login(String username, String password) {
        String sql = "SELECT * FROM admin WHERE username = ? AND password = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                // Jika ketemu, buat objek Admin
                return new Admin(
                    rs.getInt("id_admin"),
                    rs.getString("username"),
                    rs.getString("password"),
                    rs.getString("nama_admin")
                );
            }
        } catch (SQLException e) {
            System.out.println("Error Login: " + e.getMessage());
        }
        return null; // Jika tidak ketemu
    }
}