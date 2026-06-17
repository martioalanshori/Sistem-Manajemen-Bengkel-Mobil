package com.bengkel.util;

import com.bengkel.model.DetailServis;
import java.util.List;

/**
 * Logika bisnis transaksi servis yang DIPISAH dari tampilan (Swing),
 * supaya bisa diuji otomatis tanpa menjalankan UI atau database.
 */
public class ServisHelper {

    /** Jumlahkan semua subtotal sparepart dalam keranjang. */
    public static double hitungTotalSparepart(List<DetailServis> items) {
        double total = 0;
        for (DetailServis d : items) {
            total += d.getSubtotal();
        }
        return total;
    }

    /** Total akhir = total sparepart + biaya jasa. */
    public static double hitungTotal(List<DetailServis> items, double biayaJasa) {
        return hitungTotalSparepart(items) + biayaJasa;
    }

    /** Total qty sebuah sparepart yang sudah ada di keranjang. */
    public static int qtyTerpakai(List<DetailServis> items, int idSparepart) {
        int qty = 0;
        for (DetailServis d : items) {
            if (d.getIdSparepart() == idSparepart) {
                qty += d.getQty();
            }
        }
        return qty;
    }

    /** Cek apakah stok cukup untuk permintaan baru. */
    public static boolean stokCukup(int qtyDiminta, int qtySudahDiKeranjang, int stokTersedia) {
        return (qtyDiminta + qtySudahDiKeranjang) <= stokTersedia;
    }
}
