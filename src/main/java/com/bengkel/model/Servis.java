package com.bengkel.model;

import java.util.ArrayList;
import java.util.List;

public class Servis {
    private int id;
    private int idKendaraan;
    private String noPolisi;       // untuk tampilan (hasil JOIN)
    private String namaPelanggan;  // untuk tampilan (hasil JOIN)
    private String tanggal;        // format yyyy-MM-dd
    private String keluhan;
    private double biayaJasa;
    private double totalSparepart;
    private double total;
    private String status;
    private List<DetailServis> detail = new ArrayList<>();

    public Servis() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdKendaraan() { return idKendaraan; }
    public void setIdKendaraan(int idKendaraan) { this.idKendaraan = idKendaraan; }

    public String getNoPolisi() { return noPolisi; }
    public void setNoPolisi(String noPolisi) { this.noPolisi = noPolisi; }

    public String getNamaPelanggan() { return namaPelanggan; }
    public void setNamaPelanggan(String namaPelanggan) { this.namaPelanggan = namaPelanggan; }

    public String getTanggal() { return tanggal; }
    public void setTanggal(String tanggal) { this.tanggal = tanggal; }

    public String getKeluhan() { return keluhan; }
    public void setKeluhan(String keluhan) { this.keluhan = keluhan; }

    public double getBiayaJasa() { return biayaJasa; }
    public void setBiayaJasa(double biayaJasa) { this.biayaJasa = biayaJasa; }

    public double getTotalSparepart() { return totalSparepart; }
    public void setTotalSparepart(double totalSparepart) { this.totalSparepart = totalSparepart; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<DetailServis> getDetail() { return detail; }
    public void setDetail(List<DetailServis> detail) { this.detail = detail; }
}
