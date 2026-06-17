package com.bengkel.util;

import com.bengkel.model.DetailServis;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class ServisHelperTest {

    private List<DetailServis> contohKeranjang() {
        List<DetailServis> items = new ArrayList<>();
        items.add(new DetailServis(1, "Oli Mesin", 55000, 2)); // subtotal 110.000
        items.add(new DetailServis(2, "Filter Oli", 35000, 1)); // subtotal 35.000
        return items;
    }

    @Test
    void totalSparepart_dijumlahkanDenganBenar() {
        assertEquals(145000, ServisHelper.hitungTotalSparepart(contohKeranjang()));
    }

    @Test
    void totalSparepart_keranjangKosongHasilnyaNol() {
        assertEquals(0, ServisHelper.hitungTotalSparepart(new ArrayList<>()));
    }

    @Test
    void totalAkhir_termasukBiayaJasa() {
        // 145.000 sparepart + 50.000 jasa = 195.000
        assertEquals(195000, ServisHelper.hitungTotal(contohKeranjang(), 50000));
    }

    @Test
    void qtyTerpakai_menjumlahkanItemSparepartYangSama() {
        List<DetailServis> items = new ArrayList<>();
        items.add(new DetailServis(1, "Oli Mesin", 55000, 2));
        items.add(new DetailServis(1, "Oli Mesin", 55000, 3)); // sparepart sama
        assertEquals(5, ServisHelper.qtyTerpakai(items, 1));
        assertEquals(0, ServisHelper.qtyTerpakai(items, 99)); // tidak ada
    }

    @Test
    void stokCukup_logikaBatasBenar() {
        assertTrue(ServisHelper.stokCukup(3, 0, 5));   // 3 <= 5
        assertTrue(ServisHelper.stokCukup(2, 3, 5));   // 5 <= 5 (pas)
        assertFalse(ServisHelper.stokCukup(3, 3, 5));  // 6 > 5
    }
}
