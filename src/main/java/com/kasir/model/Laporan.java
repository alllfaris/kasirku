package com.kasir.model;

import java.util.List;

public class Laporan {
    private String periode;
    private List<String[]> dataTabel; // Kita gunakan List String array untuk menampung baris tabel

    public Laporan(String periode, List<String[]> dataTabel) {
        this.periode = periode;
        this.dataTabel = dataTabel;
    }

    public String getPeriode() { return periode; }
    public List<String[]> getDataTabel() { return dataTabel; }

    public void tampilkanTabelLaporan() {
    System.out.println("\n================================================================================");
    System.out.println("                      LAPORAN PENJUALAN - PERIODE: " + periode.toUpperCase());
    System.out.println("================================================================================");
    // Ganti "ID" menjadi "NO"
    System.out.printf("| %-4s | %-12s | %-18s | %-15s | %-15s |\n", 
                        "NO", "TANGGAL", "PELANGGAN", "KASIR/ADMIN", "TOTAL HARGA");
    System.out.println("--------------------------------------------------------------------------------");

    double grandTotal = 0;
    int no = 1; // 1. Tambahkan variabel counter di sini
    
    for (String[] row : dataTabel) {
        // 2. Ganti row[0] dengan variabel no
        System.out.printf("| %-4d | %-12s | %-18s | %-15s | Rp %-12s |\n", 
                            no, row[1], row[2], row[3], row[4]);
        
        grandTotal += Double.parseDouble(row[4]);
        no++; // 3. Tambahkan nomor urut setiap kali looping
    }

    System.out.println("--------------------------------------------------------------------------------");
    System.out.printf("| %-57s | Rp %-12.0f |\n", "TOTAL PENDAPATAN", grandTotal);
    System.out.println("================================================================================");
}
}