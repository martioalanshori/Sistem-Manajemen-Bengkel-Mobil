package com.bengkel.model;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class DetailServisTest {

    @Test
    void subtotal_dihitungSaatDibuat() {
        DetailServis d = new DetailServis(1, "Busi", 25000, 4);
        assertEquals(100000, d.getSubtotal());
    }

    @Test
    void subtotal_diperbaruiSaatQtyBerubah() {
        DetailServis d = new DetailServis(1, "Busi", 25000, 4);
        d.setQty(2);
        assertEquals(50000, d.getSubtotal()); // 25.000 x 2
    }
}
