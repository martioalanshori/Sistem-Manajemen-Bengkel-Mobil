package com.bengkel.koneksi;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/**
 * Kelas pusat untuk koneksi ke database MySQL.
 * Semua DAO memanggil Koneksi.getConnection() agar tidak menulis ulang
 * konfigurasi koneksi di banyak tempat (prinsip DRY).
 */
public class Koneksi {

    // Ganti USER/PASS jika MySQL kamu pakai user/password berbeda.
    // Default XAMPP: user = "root", password kosong "".
    private static final String URL =
            "jdbc:mysql://localhost:3306/db_bengkel?useSSL=false&serverTimezone=Asia/Jakarta";
    private static final String USER = "root";
    private static final String PASS = "";

    private static Connection connection;

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                // Driver MySQL modern (mysql-connector-j 8+)
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASS);
            }
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null,
                    "Driver MySQL tidak ditemukan.\nPastikan dependency mysql-connector-j sudah ada.\n\n" + e.getMessage(),
                    "Error Driver", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Gagal terhubung ke database.\nPastikan MySQL (XAMPP) sudah running & database 'db_bengkel' sudah dibuat.\n\n" + e.getMessage(),
                    "Error Koneksi", JOptionPane.ERROR_MESSAGE);
        }
        return connection;
    }
}
