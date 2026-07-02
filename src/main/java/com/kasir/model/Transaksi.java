package com.kasir.model;

import java.util.Date;

public class Transaksi {
    private int idTransaksi;
    private int idPelanggan;
    private int idAdmin;
    private Date tanggal;
    private double totalHarga;

    // Constructor
    public Transaksi(int idTransaksi, int idPelanggan, int idAdmin, Date tanggal, double totalHarga) {
        this.idTransaksi = idTransaksi;
        this.idPelanggan = idPelanggan;
        this.idAdmin = idAdmin;
        this.tanggal = tanggal;
        this.totalHarga = totalHarga;
    }

    // Getter dan Setter
    public int getIdTransaksi() { return idTransaksi; }
    public int getIdPelanggan() { return idPelanggan; }
    public int getIdAdmin() { return idAdmin; }
    public Date getTanggal() { return tanggal; }
    public double getTotalHarga() { return totalHarga; }
}