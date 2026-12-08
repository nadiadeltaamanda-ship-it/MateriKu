/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.materiku.model;

/**
 *
 * @author ASUS
 */
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Unit test untuk {@link MataKuliah}. */
public class MataKuliahTest {

    @Test
    public void getterDanSetterBekerja() {
        MataKuliah mk = new MataKuliah("PBO", "Pemrograman Berorientasi Objek");
        assertEquals("PBO", mk.getKode());
        assertEquals("Pemrograman Berorientasi Objek", mk.getNama());

        mk.setKode("PBO2");
        mk.setNama("PBO Lanjut");
        assertEquals("PBO2", mk.getKode());
        assertEquals("PBO Lanjut", mk.getNama());
    }

    @Test
    public void toStringBerformatKodeStripNama() {
        assertEquals("PBO - Pemrograman", new MataKuliah("PBO", "Pemrograman").toString());
    }

    @Test
    public void namaValidMenerimaNamaYangMemuatHuruf() {
        assertTrue(MataKuliah.namaValid("Basis Data 2"));
        assertTrue(MataKuliah.namaValid("A1"));
        assertTrue(MataKuliah.namaValid("Kalkulus"));
    }

    @Test
    public void namaValidMenolakAngkaSajaKosongAtauNull() {
        assertFalse(MataKuliah.namaValid("12345"));
        assertFalse(MataKuliah.namaValid(""));
        assertFalse(MataKuliah.namaValid("   "));
        assertFalse(MataKuliah.namaValid("!!! 123"));
        assertFalse(MataKuliah.namaValid(null));
    }
}