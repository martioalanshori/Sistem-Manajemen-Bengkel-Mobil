package com.bengkel.model;

public class Kendaraan {
    private int id;
    private int idPelanggan;
    private String namaPelanggan; // untuk tampilan (hasil JOIN)
    private String noPolisi;
    private String merk;
    private String tipe;
    private int tahun;
    private String warna;

    public Kendaraan() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdPelanggan() { return idPelanggan; }
    public void setIdPelanggan(int idPelanggan) { this.idPelanggan = idPelanggan; }

    public String getNamaPelanggan() { return namaPelanggan; }
    public void setNamaPelanggan(String namaPelanggan) { this.namaPelanggan = namaPelanggan; }

    public String getNoPolisi() { return noPolisi; }
    public void setNoPolisi(String noPolisi) { this.noPolisi = noPolisi; }

    public String getMerk() { return merk; }
    public void setMerk(String merk) { this.merk = merk; }

    public String getTipe() { return tipe; }
    public void setTipe(String tipe) { this.tipe = tipe; }

    public int getTahun() { return tahun; }
    public void setTahun(int tahun) { this.tahun = tahun; }

    public String getWarna() { return warna; }
    public void setWarna(String warna) { this.warna = warna; }

    // Ditampilkan di JComboBox pemilihan kendaraan pada transaksi servis
    @Override
    public String toString() {
        return noPolisi + " - " + merk + " " + tipe;
    }
}
