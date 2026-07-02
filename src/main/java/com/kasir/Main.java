package com.kasir;

import com.formdev.flatlaf.FlatLightLaf;
import com.kasir.gui.LoginForm;
import com.kasir.model.*;
import com.kasir.repository.*;
import com.kasir.services.LaporanService;
import java.util.Scanner;
import java.util.List;
import javax.swing.SwingUtilities;

public class Main {
    
    public static void main(String[] args) {
        // Setup Look and Feel FlatLaf Light yang Modern
        FlatLightLaf.setup();

        // Jalankan Form Login GUI
        SwingUtilities.invokeLater(() -> {
            new LoginForm().setVisible(true);
        });
    }

    // --- Helper Methods ---

    public static void tampilkanProduk() {
        List<Produk> list = new ProdukRepository().findAll();
        System.out.println("\n============================================================");
        System.out.printf("| %-3s | %-20s | %-15s | %-8s |\n", "NO", "NAMA PRODUK", "HARGA", "STOK");
        System.out.println("------------------------------------------------------------");
        int no = 1;
        for (Produk p : list) {
            System.out.printf("| %-3d | %-20s | Rp %-12.0f | %-8d |\n", no++, p.getNamaProduk(), p.getHarga(), p.getStok());
        }
        System.out.println("============================================================\n");
    }

    public static void buatTransaksi(int idAdmin, Scanner scanner) {
        System.out.println("\n--- TRANSAKSI BARU ---");
        System.out.print("Nama Pelanggan: ");
        Pelanggan pel = new PelangganRepository().findByNama(scanner.nextLine());
        if (pel == null) { System.out.println("Pelanggan tidak ditemukan!"); return; }

        System.out.print("Nama Produk   : ");
        Produk prod = new ProdukRepository().findByNama(scanner.nextLine());
        if (prod == null) { System.out.println("Produk tidak ditemukan!"); return; }

        System.out.print("Jumlah Beli   : ");
        int qty = scanner.nextInt(); scanner.nextLine();

        if (qty > prod.getStok()) { System.out.println("Stok kurang!"); return; }

        double total = prod.getHarga() * qty;
        System.out.println("Total Bayar   : Rp " + total);

        Transaksi t = new Transaksi(0, pel.getIdPelanggan(), idAdmin, new java.util.Date(), total);
        new TransaksiRepository().simpanTransaksi(t, prod.getIdProduk(), qty);
    }

    public static void tampilkanLaporanTerminal() {
        new LaporanService().getLaporanLengkap().tampilkanTabelLaporan();
    }

    public static void kelolaProduk(Scanner scanner) {
        System.out.println("\n--- KELOLA PRODUK (1.Tambah 2.Edit 3.Hapus) ---");
        System.out.print("Pilih: ");
        int pil = scanner.nextInt(); scanner.nextLine();
        ProdukRepository repo = new ProdukRepository();

        if (pil == 1) {
            System.out.print("Nama: "); String n = scanner.nextLine();
            System.out.print("Harga: "); double h = scanner.nextDouble();
            System.out.print("Stok: "); int s = scanner.nextInt();
            repo.save(new Produk(0, n, h, s));
        } else if (pil == 2) {
            System.out.print("Nama Produk diubah: ");
            Produk p = repo.findByNama(scanner.nextLine());
            if (p != null) {
                System.out.print("Nama Baru: "); p.setNamaProduk(scanner.nextLine());
                System.out.print("Harga Baru: "); p.setHarga(scanner.nextDouble());
                repo.update(p);
            }
        } else if (pil == 3) {
            System.out.print("Nama Produk dihapus: ");
            Produk p = repo.findByNama(scanner.nextLine());
            if (p != null) repo.delete(p.getIdProduk());
        }
    }

    public static void kelolaPelanggan(Scanner scanner) {
        System.out.println("\n--- KELOLA PELANGGAN (1.Tambah 2.Edit 3.Hapus) ---");
        System.out.print("Pilih: ");
        int pil = scanner.nextInt(); scanner.nextLine();
        PelangganRepository repo = new PelangganRepository();

        if (pil == 1) {
            System.out.print("Nama Baru: "); repo.save(scanner.nextLine());
        } else if (pil == 2) {
            System.out.print("Nama Pelanggan diubah: ");
            Pelanggan pel = repo.findByNama(scanner.nextLine());
            if (pel != null) {
                System.out.print("Nama Baru: "); repo.update(pel.getIdPelanggan(), scanner.nextLine());
            }
        } else if (pil == 3) {
            System.out.print("Nama Pelanggan dihapus: ");
            Pelanggan pel = repo.findByNama(scanner.nextLine());
            if (pel != null) repo.delete(pel.getIdPelanggan());
        }
    }
}