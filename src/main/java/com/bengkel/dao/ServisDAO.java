package com.bengkel.dao;

import com.bengkel.koneksi.Koneksi;
import com.bengkel.model.DetailServis;
import com.bengkel.model.Servis;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ServisDAO {

    public List<Servis> getAll() {
        List<Servis> list = new ArrayList<>();
        String sql = "SELECT s.*, k.no_polisi, p.nama AS nama_pelanggan "
                   + "FROM servis s "
                   + "JOIN kendaraan k ON s.id_kendaraan = k.id "
                   + "JOIN pelanggan p ON k.id_pelanggan = p.id "
                   + "ORDER BY s.id DESC";
        try {
            Connection conn = Koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Servis s = new Servis();
                s.setId(rs.getInt("id"));
                s.setIdKendaraan(rs.getInt("id_kendaraan"));
                s.setNoPolisi(rs.getString("no_polisi"));
                s.setNamaPelanggan(rs.getString("nama_pelanggan"));
                s.setTanggal(rs.getString("tanggal"));
                s.setKeluhan(rs.getString("keluhan"));
                s.setBiayaJasa(rs.getDouble("biaya_jasa"));
                s.setTotalSparepart(rs.getDouble("total_sparepart"));
                s.setTotal(rs.getDouble("total"));
                s.setStatus(rs.getString("status"));
                list.add(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** Ambil detail sparepart dari sebuah servis (untuk cetak struk). */
    public List<DetailServis> getDetail(int idServis) {
        List<DetailServis> list = new ArrayList<>();
        String sql = "SELECT d.*, sp.nama AS nama_sparepart "
                   + "FROM detail_servis d JOIN sparepart sp ON d.id_sparepart = sp.id "
                   + "WHERE d.id_servis = ?";
        try {
            Connection conn = Koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, idServis);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                DetailServis d = new DetailServis();
                d.setIdSparepart(rs.getInt("id_sparepart"));
                d.setNamaSparepart(rs.getString("nama_sparepart"));
                d.setHarga(rs.getDouble("harga"));
                d.setQty(rs.getInt("qty"));
                d.setSubtotal(rs.getDouble("subtotal"));
                list.add(d);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Menyimpan satu transaksi servis secara ATOMIK:
     * 1) insert header servis, 2) insert tiap detail sparepart,
     * 3) kurangi stok sparepart. Jika salah satu gagal -> rollback semua.
     */
    public boolean simpanServis(Servis s) {
        Connection conn = Koneksi.getConnection();
        try {
            conn.setAutoCommit(false); // mulai transaksi

            // 1) Insert header servis
            String sqlServis = "INSERT INTO servis (id_kendaraan, tanggal, keluhan, biaya_jasa, total_sparepart, total, status) "
                             + "VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement psServis = conn.prepareStatement(sqlServis, Statement.RETURN_GENERATED_KEYS);
            psServis.setInt(1, s.getIdKendaraan());
            psServis.setString(2, s.getTanggal());
            psServis.setString(3, s.getKeluhan());
            psServis.setDouble(4, s.getBiayaJasa());
            psServis.setDouble(5, s.getTotalSparepart());
            psServis.setDouble(6, s.getTotal());
            psServis.setString(7, s.getStatus());
            psServis.executeUpdate();

            // Ambil id servis yang baru dibuat
            int idServis;
            try (ResultSet rsKey = psServis.getGeneratedKeys()) {
                if (rsKey.next()) {
                    idServis = rsKey.getInt(1);
                } else {
                    throw new SQLException("Gagal mendapatkan ID servis.");
                }
            }

            // 2) & 3) Insert detail + kurangi stok
            String sqlDetail = "INSERT INTO detail_servis (id_servis, id_sparepart, qty, harga, subtotal) VALUES (?, ?, ?, ?, ?)";
            String sqlStok   = "UPDATE sparepart SET stok = stok - ? WHERE id = ?";
            PreparedStatement psDetail = conn.prepareStatement(sqlDetail);
            PreparedStatement psStok   = conn.prepareStatement(sqlStok);

            for (DetailServis d : s.getDetail()) {
                psDetail.setInt(1, idServis);
                psDetail.setInt(2, d.getIdSparepart());
                psDetail.setInt(3, d.getQty());
                psDetail.setDouble(4, d.getHarga());
                psDetail.setDouble(5, d.getSubtotal());
                psDetail.executeUpdate();

                psStok.setInt(1, d.getQty());
                psStok.setInt(2, d.getIdSparepart());
                psStok.executeUpdate();
            }

            conn.commit(); // semua sukses -> simpan permanen
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            try {
                conn.rollback(); // ada yang gagal -> batalkan semua
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            return false;
        } finally {
            try {
                conn.setAutoCommit(true); // kembalikan ke mode normal
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }

    public boolean delete(int id) {
        // detail_servis ikut terhapus karena ON DELETE CASCADE
        String sql = "DELETE FROM servis WHERE id=?";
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
