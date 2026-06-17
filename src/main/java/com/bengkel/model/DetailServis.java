package com.bengkel.model;

public class DetailServis {
    private int idSparepart;
    private String namaSparepart;
    private double harga;
    private int qty;
    private double subtotal;

    public DetailServis() {}

    public DetailServis(int idSparepart, String namaSparepart, double harga, int qty) {
        this.idSparepart = idSparepart;
        this.namaSparepart = namaSparepart;
        this.harga = harga;
        this.qty = qty;
        this.subtotal = harga * qty;
    }

    public int getIdSparepart() { return idSparepart; }
    public void setIdSparepart(int idSparepart) { this.idSparepart = idSparepart; }

    public String getNamaSparepart() { return namaSparepart; }
    public void setNamaSparepart(String namaSparepart) { this.namaSparepart = namaSparepart; }

    public double getHarga() { return harga; }
    public void setHarga(double harga) { this.harga = harga; }

    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; this.subtotal = harga * qty; }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
}
