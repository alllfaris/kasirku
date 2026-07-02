package com.kasir.model;

public class Pelanggan {
    private int idPelanggan;
    private String namaPelanggan;

    public Pelanggan(int idPelanggan, String namaPelanggan) {
        this.idPelanggan = idPelanggan;
        this.namaPelanggan = namaPelanggan;
    }

    public int getIdPelanggan() { return idPelanggan; }
    public String getNamaPelanggan() { return namaPelanggan; }
}