package com.kasir.model;

public class Admin extends User {
    private int idAdmin;

    public Admin(int idAdmin, String username, String password, String nama) {
        this.idAdmin = idAdmin;
        this.username = username;
        this.password = password;
        this.nama = nama; // mengisi variabel nama di class User
    }

    // Tambahkan method ini agar Main.java tidak error
    public String getNamaAdmin() {
        return this.nama;
    }

    public int getIdAdmin() {
        return idAdmin;
    }

    @Override
    public void login() {
        System.out.println("Login sebagai Admin: " + this.nama);
    }
}