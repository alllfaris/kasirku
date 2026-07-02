package com.kasir.model;

public abstract class User {
    protected String username;
    protected String password;
    protected String nama; // Ini akan menampung nama_admin atau nama_pelanggan

    // Getter untuk nama
    public String getNama() {
        return nama;
    }

    public abstract void login();
}