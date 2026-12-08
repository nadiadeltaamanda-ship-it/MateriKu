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
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

/** Unit test untuk {@link Materi}, {@link MateriFile}, dan {@link MateriTautan}. */
public class MateriTest {

    private MataKuliah mk;

    @Before
    public void siapkan() {
        mk = new MataKuliah("PBO", "Pemrograman Berorientasi Objek");
    }

    @Test
    public void polymorphismMenentukanJenisDanSumber() {
        List<Materi> daftar = Arrays.asList(
                new MateriFile(1, "Inheritance", "d", 1, mk, "arsip_file/a.pdf"),
                new MateriTautan(2, "Encapsulation", "d", 2, mk, "https://x.id", "Vclass"));

        assertEquals("File", daftar.get(0).getJenis());
        assertEquals("arsip_file/a.pdf", daftar.get(0).getSumber());
        assertEquals("Tautan (Vclass)", daftar.get(1).getJenis());
        assertEquals("https://x.id", daftar.get(1).getSumber());
    }

    @Test
    public void materiUmumPunyaNilaiBawaan() {
        Materi m = new Materi(1, "J", "D", 1, mk);
        assertEquals("Materi Umum", m.getJenis());
        assertEquals("-", m.getSumber());
    }

    @Test
    public void deskripsiNullDianggapKosong() {
        Materi m = new Materi(1, "J", null, 1, mk);
        assertEquals("", m.getDeskripsi());
        assertFalse(m.cocokDenganKataKunci("apa saja"));
        m.setDeskripsi(null);
        assertEquals("", m.getDeskripsi());
    }

    @Test(expected = NullPointerException.class)
    public void judulNullDitolak() {
        new Materi(1, null, "d", 1, mk);
    }

    @Test(expected = NullPointerException.class)
    public void mataKuliahNullDitolak() {
        new Materi(1, "J", "d", 1, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void nomorPertemuanNolDitolakDiKonstruktor() {
        new Materi(1, "J", "d", 0, mk);
    }

    @Test(expected = IllegalArgumentException.class)
    public void nomorPertemuanNegatifDitolakDiSetter() {
        new Materi(1, "J", "d", 1, mk).setNomorPertemuan(-3);
    }

    @Test
    public void setterMengubahData() {
        Materi m = new Materi(7, "J", "D", 1, mk);
        MataKuliah lain = new MataKuliah("BD", "Basis Data");
        m.setJudul("Baru");
        m.setDeskripsi("Desk");
        m.setNomorPertemuan(5);
        m.setMataKuliah(lain);

        assertEquals(7, m.getId());
        assertEquals("Baru", m.getJudul());
        assertEquals("Desk", m.getDeskripsi());
        assertEquals(5, m.getNomorPertemuan());
        assertSame(lain, m.getMataKuliah());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void daftarCatatanTidakBisaDiubahLangsung() {
        new Materi(1, "J", "D", 1, mk).getCatatan().add("nyelonong");
    }

    @Test
    public void tambahCatatanMenambahKeDaftar() {
        Materi m = new Materi(1, "J", "D", 1, mk);
        m.tambahCatatan("satu");
        m.tambahCatatan("dua");
        assertEquals(Arrays.asList("satu", "dua"), m.getCatatan());
    }

    @Test
    public void pencarianKataKunciTidakMembedakanHurufBesarKecil() {
        Materi m = new Materi(1, "Pengantar Inheritance", "Dasar Pewarisan", 1, mk);
        assertTrue(m.cocokDenganKataKunci("inherit"));
        assertTrue(m.cocokDenganKataKunci("PEWARISAN"));
        assertFalse(m.cocokDenganKataKunci("polimorfisme"));
    }

    @Test
    public void ringkasanBarisMemuatInformasiPenting() {
        Materi m = new MateriTautan(3, "Judul X", "d", 4, mk, "u", "Drive");
        String baris = m.ringkasanBaris();
        assertTrue(baris.contains("[3]"));
        assertTrue(baris.contains("Judul X"));
        assertTrue(baris.contains("Pert. 4"));
        assertTrue(baris.contains("Tautan (Drive)"));
    }

    @Test
    public void detailTeksMenampilkanCatatanAtauPesanKosong() {
        Materi m = new Materi(1, "J", "D", 1, mk);
        assertTrue(m.detailTeks().contains("(belum ada catatan)"));

        m.tambahCatatan("penting");
        String detail = m.detailTeks();
        assertTrue(detail.contains("1. penting"));
        assertFalse(detail.contains("(belum ada catatan)"));
        assertTrue(detail.contains("PBO - Pemrograman Berorientasi Objek"));
    }

    @Test(expected = NullPointerException.class)
    public void lokasiFileNullDitolak() {
        new MateriFile(1, "J", "D", 1, mk, null);
    }

    @Test(expected = NullPointerException.class)
    public void urlNullDitolak() {
        new MateriTautan(1, "J", "D", 1, mk, null, "Drive");
    }

    @Test
    public void setterSubclassMengubahSumber() {
        MateriFile f = new MateriFile(1, "J", "D", 1, mk, "a");
        f.setLokasiFile("b");
        assertEquals("b", f.getLokasiFile());

        MateriTautan t = new MateriTautan(2, "J", "D", 1, mk, "u1", "P1");
        t.setUrl("u2");
        t.setPlatform("P2");
        assertEquals("u2", t.getUrl());
        assertEquals("Tautan (P2)", t.getJenis());
    }
}