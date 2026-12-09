package com.toko;

import com.toko.produk.Produk;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

public class TokoManager {
    private final String filePath;

    public TokoManager(String filePath) {
        this.filePath = filePath;
    }

    public void simpanKeBinary(List<Produk> daftarProduk) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(daftarProduk);
        }
    }

    @SuppressWarnings("unchecked")
    public List<Produk> muatDariBinary() throws IOException, ClassNotFoundException {
        File file = new File(filePath);
        if (!file.exists()) {
            System.out.println("[Info] File binary '" + filePath + "' belum ada. Mengembalikan daftar kosong.");
            return new ArrayList<>();
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = ois.readObject();
            if (obj instanceof List<?>) {
                return (List<Produk>) obj;
            }
            throw new IOException("Struktur data di dalam '" + filePath + "' bukan List<Produk>.");
        }
    }
}