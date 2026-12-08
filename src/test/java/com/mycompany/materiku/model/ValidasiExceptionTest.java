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

/** Unit test untuk {@link ValidasiException}. */
public class ValidasiExceptionTest {

    @Test
    public void bawaanAdalahPeringatan() {
        ValidasiException e = new ValidasiException("Judul", "Pesan");
        assertEquals("Judul", e.getJudul());
        assertEquals("Pesan", e.getMessage());
        assertFalse(e.isGalat());
    }

    @Test
    public void bisaDitandaiSebagaiGalat() {
        assertTrue(new ValidasiException("J", "P", true).isGalat());
    }
}