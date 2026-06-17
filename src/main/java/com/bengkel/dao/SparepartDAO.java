package com.bengkel.dao;

import com.bengkel.koneksi.Koneksi;
import com.bengkel.model.Sparepart;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SparepartDAO {

    public List<Sparepart> getAll() {
        List<Sparepart> list = new ArrayList<>();
        String sql = "SELECT * FROM sparepart ORDER BY id";
        try {
            Connection conn = Koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Sparepart(
                        rs.getInt("id"),
                        rs.getString("nama"),
                        rs.getDouble("harga"),
                        rs.getInt("stok")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean insert(Sparepart s) {
        String sql = "INSERT INTO sparepart (nama, harga, stok) VALUES (?, ?, ?)";
        try {
            Connection conn = Koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, s.getNama());
            ps.setDouble(2, s.getHarga());
            ps.setInt(3, s.getStok());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean update(Sparepart s) {
        String sql = "UPDATE sparepart SET nama=?, harga=?, stok=? WHERE id=?";
        try {
            Connection conn = Koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, s.getNama());
            ps.setDouble(2, s.getHarga());
            ps.setInt(3, s.getStok());
            ps.setInt(4, s.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM sparepart WHERE id=?";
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
