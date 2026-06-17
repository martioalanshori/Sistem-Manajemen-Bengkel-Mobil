package com.bengkel.dao;

import com.bengkel.koneksi.Koneksi;
import com.bengkel.model.Kendaraan;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class KendaraanDAO {

    public List<Kendaraan> getAll() {
        List<Kendaraan> list = new ArrayList<>();
        String sql = "SELECT k.*, p.nama AS nama_pelanggan "
                   + "FROM kendaraan k JOIN pelanggan p ON k.id_pelanggan = p.id "
                   + "ORDER BY k.id";
        try {
            Connection conn = Koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Kendaraan k = new Kendaraan();
                k.setId(rs.getInt("id"));
                k.setIdPelanggan(rs.getInt("id_pelanggan"));
                k.setNamaPelanggan(rs.getString("nama_pelanggan"));
                k.setNoPolisi(rs.getString("no_polisi"));
                k.setMerk(rs.getString("merk"));
                k.setTipe(rs.getString("tipe"));
                k.setTahun(rs.getInt("tahun"));
                k.setWarna(rs.getString("warna"));
                list.add(k);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean insert(Kendaraan k) {
        String sql = "INSERT INTO kendaraan (id_pelanggan, no_polisi, merk, tipe, tahun, warna) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try {
            Connection conn = Koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, k.getIdPelanggan());
            ps.setString(2, k.getNoPolisi());
            ps.setString(3, k.getMerk());
            ps.setString(4, k.getTipe());
            ps.setInt(5, k.getTahun());
            ps.setString(6, k.getWarna());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean update(Kendaraan k) {
        String sql = "UPDATE kendaraan SET id_pelanggan=?, no_polisi=?, merk=?, tipe=?, tahun=?, warna=? WHERE id=?";
        try {
            Connection conn = Koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, k.getIdPelanggan());
            ps.setString(2, k.getNoPolisi());
            ps.setString(3, k.getMerk());
            ps.setString(4, k.getTipe());
            ps.setInt(5, k.getTahun());
            ps.setString(6, k.getWarna());
            ps.setInt(7, k.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM kendaraan WHERE id=?";
        try {
            Connection conn = Koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
