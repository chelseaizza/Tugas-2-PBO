package com.toko;

import com.toko.produk.Produk;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Main {
    private static final String FILE_TXT = "produk.txt";
    private static final String FILE_DAT = "produk.dat";
    private static final String FILE_LOG = "log_transaksi.txt";

    public static void main(String[] args) {
        List<Produk> produkAwal = new ArrayList<>();
        produkAwal.add(new Produk("Buku Tulis", 5000.0, 20));
        produkAwal.add(new Produk("Pulpen Gel", 3500.0, 35));
        produkAwal.add(new Produk("Penghapus", 2000.0, 15));

        // --- SOAL 1: FileWriter & FileReader ---
        System.out.println("=== 1. FileWriter & FileReader ===");
        try (FileWriter writer = new FileWriter(FILE_TXT)) {
            for (Produk p : produkAwal) {
                writer.write(p.toCsvLine() + System.lineSeparator());
            }
            System.out.println("Berhasil menulis " + produkAwal.size() + " produk ke " + FILE_TXT);
        } catch (IOException e) {
            System.err.println("[Error IO] Gagal menulis ke " + FILE_TXT + ": " + e.getMessage());
        }

        System.out.println("Isi " + FILE_TXT + " (dibaca dengan FileReader):");
        try (FileReader reader = new FileReader(FILE_TXT)) {
            int karakter;
            while ((karakter = reader.read()) != -1) {
                System.out.print((char) karakter);
            }
        } catch (FileNotFoundException e) {
            System.err.println("[Error File] File '" + FILE_TXT + "' tidak ditemukan: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("[Error IO] Gagal membaca " + FILE_TXT + ": " + e.getMessage());
        }

        // --- SOAL 2: Serialisasi Objek ---
        System.out.println("\n=== 2. Serialisasi & Deserialisasi Objek ===");
        TokoManager manager = new TokoManager(FILE_DAT);
        try {
            List<Produk> sebelumAda = manager.muatDariBinary();
            System.out.println("Jumlah data sebelum simpan pertama: " + sebelumAda.size());

            manager.simpanKeBinary(produkAwal);
            System.out.println("Berhasil menyimpan daftar produk ke " + FILE_DAT);

            List<Produk> dimuat = manager.muatDariBinary();
            System.out.println("Daftar produk hasil deserialisasi dari " + FILE_DAT + ":");
            for (Produk p : dimuat) {
                System.out.println(" - " + p);
            }
        } catch (IOException e) {
            System.err.println("[Error IO] Operasi file binary gagal: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.err.println("[Error Class] Kelas Produk tidak ditemukan saat deserialisasi: " + e.getMessage());
        }

        // --- SOAL 3: BufferedReader & Exception Handling Transaksi ---
        System.out.println("\n=== 3. Sistem Transaksi (BufferedReader) ===");
        SistemTransaksi sistemTransaksi = new SistemTransaksi(FILE_TXT, FILE_LOG);
        try {
            sistemTransaksi.prosesTransaksi("Buku Tulis", 3);
            sistemTransaksi.prosesTransaksi("Pulpen Gel", 5);
            System.out.println("Transaksi berhasil diproses. Stok di '" + FILE_TXT + "' diperbarui dan log ditulis ke '" + FILE_LOG + "'.");
        } catch (FileNotFoundException e) {
            System.err.println("[Error File Tidak Ditemukan] Pastikan file '" + FILE_TXT + "' tersedia. Detail: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("[Error I/O] Terjadi kesalahan saat membaca/menulis file transaksi: " + e.getMessage());
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.err.println("[Error Data/Transaksi] Format data tidak valid atau transaksi ditolak: " + e.getMessage());
        }
    }
}