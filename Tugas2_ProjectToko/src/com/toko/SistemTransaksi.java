package com.toko;

import com.toko.produk.Produk;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class SistemTransaksi {
    private final String fileProduk;
    private final String fileLog;

    public SistemTransaksi(String fileProduk, String fileLog) {
        this.fileProduk = fileProduk;
        this.fileLog = fileLog;
    }

    public List<Produk> bacaProdukDariTxt() throws FileNotFoundException, IOException {
        List<Produk> daftarProduk = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(fileProduk))) {
            String line;
            int nomorBaris = 0;

            while ((line = reader.readLine()) != null) {
                nomorBaris++;
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] bagian = line.split(",");
                if (bagian.length != 3) {
                    throw new IllegalArgumentException(
                        "Format tidak valid pada baris ke-" + nomorBaris + ": '" + line + "' (diharapkan: nama,harga,stok)"
                    );
                }

                String nama = bagian[0].trim();
                if (nama.isEmpty()) {
                    throw new IllegalArgumentException("Nama produk kosong pada baris ke-" + nomorBaris);
                }

                try {
                    double harga = Double.parseDouble(bagian[1].trim());
                    int stok = Integer.parseInt(bagian[2].trim());

                    if (harga < 0 || stok < 0) {
                        throw new IllegalArgumentException(
                            "Harga atau stok tidak boleh negatif pada baris ke-" + nomorBaris
                        );
                    }

                    daftarProduk.add(new Produk(nama, harga, stok));
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException(
                        "Format angka tidak valid pada baris ke-" + nomorBaris + ": '" + line + "'", e
                    );
                }
            }
        }

        return daftarProduk;
    }

    public void prosesTransaksi(String namaProduk, int jumlahBeli) throws FileNotFoundException, IOException {
        if (jumlahBeli <= 0) {
            throw new IllegalArgumentException("Jumlah beli harus lebih dari 0.");
        }

        List<Produk> daftarProduk = bacaProdukDariTxt();
        Produk target = null;

        for (Produk p : daftarProduk) {
            if (p.getNama().equalsIgnoreCase(namaProduk)) {
                target = p;
                break;
            }
        }

        if (target == null) {
            throw new IllegalArgumentException("Produk '" + namaProduk + "' tidak ditemukan dalam " + fileProduk + ".");
        }

        if (target.getStok() < jumlahBeli) {
            throw new IllegalStateException(
                "Stok '" + target.getNama() + "' tidak mencukupi. Tersedia: " + target.getStok() + ", diminta: " + jumlahBeli
            );
        }

        int stokBaru = target.getStok() - jumlahBeli;
        target.setStok(stokBaru);
        double totalBayar = target.getHarga() * jumlahBeli;

        tulisUlangProdukTxt(daftarProduk);
        catatLogTransaksi(target.getNama(), jumlahBeli, target.getHarga(), totalBayar, stokBaru);
    }

    private void tulisUlangProdukTxt(List<Produk> daftarProduk) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileProduk, false))) {
            for (Produk p : daftarProduk) {
                writer.write(p.toCsvLine());
                writer.newLine();
            }
        }
    }

    private void catatLogTransaksi(String namaProduk, int jumlah, double hargaSatuan, double total, int sisaStok)
            throws IOException {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String logEntry = String.format(
            "[%s] Produk: %s | Jumlah: %d | Harga Satuan: %.2f | Total: %.2f | Sisa Stok: %d",
            timestamp, namaProduk, jumlah, hargaSatuan, total, sisaStok
        );

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileLog, true))) {
            writer.write(logEntry);
            writer.newLine();
        }
    }
}