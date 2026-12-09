package com.toko.produk;

import java.io.Serializable;

public class Produk implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nama;
    private double harga;
    protected int stok;

    public Produk() {
    }

    public Produk(String nama, double harga, int stok) {
        this.nama = nama;
        this.harga = harga;
        this.stok = stok;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) {
        this.harga = harga;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    public String toCsvLine() {
        return nama + "," + harga + "," + stok;
    }

    @Override
    public String toString() {
        return String.format("Produk{nama='%s', harga=%.2f, stok=%d}", nama, harga, stok);
    }
}