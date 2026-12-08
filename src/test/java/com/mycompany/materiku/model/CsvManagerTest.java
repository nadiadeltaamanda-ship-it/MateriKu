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
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/** Unit test untuk {@link CsvManager}: ekspor, impor, dan pemecahan teks CSV. */
public class CsvManagerTest {

    private static final String HEADER_LAMA =
            "tipe,kode_mk,nama_mk,judul,deskripsi,nomor_pertemuan,jenis,sumber,platform,catatan\n";

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private FileManager fm;

    @Before
    public void siapkan() {
        fm = new FileManager(new File(tmp.getRoot(), "arsip").toPath());
    }

    private ArsipMateri arsipBaru(String namaFileData) {
        return new ArsipMateri(new File(tmp.getRoot(), namaFileData), fm);
    }

    private File tulis(String nama, String isi) throws IOException {
        File f = new File(tmp.getRoot(), nama);
        Files.writeString(f.toPath(), isi, StandardCharsets.UTF_8);
        return f;
    }

    // ---------------- ekspor lalu impor ----------------

    @Test
    public void eksporLaluImporMengembalikanDataYangSama() throws IOException {
        ArsipMateri asal = arsipBaru("asal.mku");
        MataKuliah mk = new MataKuliah("PBO", "Pemrograman, \"Berorientasi\" Objek");
        asal.tambahMataKuliah(mk);
        Materi file = new MateriFile(asal.buatId(), "Judul, dengan koma", "baris 1\nbaris 2", 2, mk, "arsip/a.pdf");
        file.tambahCatatan("catatan \"berkutip\"");
        file.tambahCatatan("catatan kedua");
        asal.tambahMateri(file);
        asal.tambahMateri(new MateriTautan(asal.buatId(), "Tautan", "", 3, mk, "https://x.id/a?b=1,2", "Google Drive"));

        File salinan = new File(tmp.getRoot(), "salinan.mku");
        CsvManager.ekspor(asal, salinan);
        ArsipMateri tujuan = arsipBaru("tujuan.mku");
        String ringkasan = CsvManager.impor(tujuan, salinan);

        assertTrue(ringkasan, ringkasan.startsWith("1 mata kuliah dan 2 materi berhasil diimpor"));
        MataKuliah mk2 = tujuan.cariMataKuliah("PBO");
        assertNotNull(mk2);
        assertEquals("Pemrograman, \"Berorientasi\" Objek", mk2.getNama());

        Materi f = tujuan.getDaftarMateri().get(0);
        assertTrue(f instanceof MateriFile);
        assertEquals(file.getId(), f.getId());
        assertEquals("Judul, dengan koma", f.getJudul());
        assertEquals("baris 1\nbaris 2", f.getDeskripsi());
        assertEquals(2, f.getNomorPertemuan());
        assertEquals("arsip/a.pdf", f.getSumber());
        assertEquals(Arrays.asList("catatan \"berkutip\"", "catatan kedua"), f.getCatatan());

        Materi t = tujuan.getDaftarMateri().get(1);
        assertTrue(t instanceof MateriTautan);
        assertEquals("https://x.id/a?b=1,2", ((MateriTautan) t).getUrl());
        assertEquals("Google Drive", ((MateriTautan) t).getPlatform());
    }

    @Test
    public void fileEksporDimulaiDenganBomDanHeader() throws IOException {
        File f = new File(tmp.getRoot(), "e.mku");
        CsvManager.ekspor(arsipBaru("a.mku"), f);
        String isi = Files.readString(f.toPath(), StandardCharsets.UTF_8);
        assertTrue(isi.startsWith("﻿tipe,kode_mk,"));
        assertTrue(isi.contains(",catatan,id"));
    }

    // ---------------- impor ----------------

    @Test
    public void imporFileLamaTanpaKolomIdTetapBisaDibaca() throws IOException {
        File f = tulis("lama.csv", HEADER_LAMA
                + "\"MK\",\"BD\",\"Basis Data\",\"\",\"\",\"\",\"\",\"\",\"\",\"\"\n"
                + "\"MATERI\",\"BD\",\"Basis Data\",\"ERD\",\"d\",\"1\",\"TAUTAN\",\"https://a.id\",\"Vclass\",\"n1 || n2\"\n"
                + "\"MATERI\",\"BD\",\"Basis Data\",\"SQL\",\"d\",\"2\",\"FILE\",\"arsip/x.pdf\",\"\",\"\"\n");
        ArsipMateri arsip = arsipBaru("a.mku");

        CsvManager.impor(arsip, f);

        assertEquals(2, arsip.getDaftarMateri().size());
        assertEquals(1, arsip.getDaftarMateri().get(0).getId());
        assertEquals(2, arsip.getDaftarMateri().get(1).getId());
        assertEquals(Arrays.asList("n1", "n2"), arsip.getDaftarMateri().get(0).getCatatan());
    }

    @Test
    public void imporMembacaFileBerBom() throws IOException {
        File f = tulis("bom.csv", "﻿" + HEADER_LAMA
                + "\"MK\",\"BD\",\"Basis Data\",\"\",\"\",\"\",\"\",\"\",\"\",\"\"\n");
        ArsipMateri arsip = arsipBaru("a.mku");
        CsvManager.impor(arsip, f);
        assertNotNull(arsip.cariMataKuliah("BD"));
    }

    @Test
    public void imporMelewatiBarisTidakValidDanMelaporkanJumlahnya() throws IOException {
        File f = tulis("campur.csv", HEADER_LAMA
                + "\"MK\",\"OK\",\"Nama Valid\",\"\",\"\",\"\",\"\",\"\",\"\",\"\"\n"
                + "\"MK\",\"\",\"Tanpa Kode\",\"\",\"\",\"\",\"\",\"\",\"\",\"\"\n"      // kode kosong
                + "\"MK\",\"ANG\",\"12345\",\"\",\"\",\"\",\"\",\"\",\"\",\"\"\n"       // nama angka saja
                + "\"MK\",\"ok\",\"Kode Ganda\",\"\",\"\",\"\",\"\",\"\",\"\",\"\"\n"   // kode sudah ada
                + "\"ASING\",\"x\"\n"                                                    // tipe tidak dikenal
                + "\"MATERI\",\"TIDAKADA\",\"-\",\"J\",\"d\",\"1\",\"FILE\",\"s\",\"\",\"\"\n"  // MK tidak ada
                + "\"MATERI\",\"OK\",\"-\",\"\",\"d\",\"1\",\"FILE\",\"s\",\"\",\"\"\n"        // judul kosong
                + "\"MATERI\",\"OK\",\"-\",\"J\",\"d\",\"abc\",\"FILE\",\"s\",\"\",\"\"\n"     // pertemuan bukan angka
                + "\"MATERI\",\"OK\",\"-\",\"J\",\"d\",\"0\",\"FILE\",\"s\",\"\",\"\"\n"       // pertemuan < 1
                + "\"MATERI\",\"OK\",\"-\",\"J\",\"d\",\"1\",\"FILE\",\"\",\"\",\"\"\n"        // sumber kosong
                + "\"MATERI\",\"OK\",\"-\",\"Valid\",\"d\",\"1\",\"FILE\",\"s\",\"\",\"\"\n"    // valid
                + "\"MATERI\",\"OK\",\"-\",\"valid\",\"d\",\"1\",\"FILE\",\"s\",\"\",\"\"\n"    // duplikat (judul sama)
                + "\n");
        ArsipMateri arsip = arsipBaru("a.mku");

        String ringkasan = CsvManager.impor(arsip, f);

        assertEquals(1, arsip.getDaftarMataKuliah().size());
        assertEquals(1, arsip.getDaftarMateri().size());
        assertEquals("1 mata kuliah dan 1 materi berhasil diimpor, 10 baris dilewati"
                + " (kosong, tidak valid, atau sudah ada).", ringkasan);
    }

    @Test
    public void imporPlatformKosongPadaTautanMenjadiLainnya() throws IOException {
        File f = tulis("p.csv", HEADER_LAMA
                + "\"MK\",\"A\",\"Aa\",\"\",\"\",\"\",\"\",\"\",\"\",\"\"\n"
                + "\"MATERI\",\"A\",\"Aa\",\"J\",\"d\",\"1\",\"TAUTAN\",\"https://z\",\"\",\"\"\n");
        ArsipMateri arsip = arsipBaru("a.mku");
        CsvManager.impor(arsip, f);
        assertEquals("Tautan (Lainnya)", arsip.getDaftarMateri().get(0).getJenis());
    }

    @Test
    public void idYangBentrokDiberiIdBaruDanIdBerikutnyaAman() throws IOException {
        File f = tulis("id.csv", HEADER_LAMA.trim() + ",id\n"
                + "\"MK\",\"A\",\"Aa\",\"\",\"\",\"\",\"\",\"\",\"\",\"\",\"\"\n"
                + "\"MATERI\",\"A\",\"Aa\",\"Satu\",\"d\",\"1\",\"FILE\",\"s1\",\"\",\"\",\"5\"\n"
                + "\"MATERI\",\"A\",\"Aa\",\"Dua\",\"d\",\"2\",\"FILE\",\"s2\",\"\",\"\",\"5\"\n");
        ArsipMateri arsip = arsipBaru("a.mku");

        CsvManager.impor(arsip, f);

        assertEquals(5, arsip.getDaftarMateri().get(0).getId());
        int idKedua = arsip.getDaftarMateri().get(1).getId();
        assertTrue("id bentrok harus diganti", idKedua != 5);
        assertTrue("id baru harus lebih besar dari id yang sudah dipakai", arsip.buatId() > Math.max(5, idKedua));
    }

    @Test(expected = IOException.class)
    public void imporFileYangTidakAdaMelemparIOException() throws IOException {
        CsvManager.impor(arsipBaru("a.mku"), new File(tmp.getRoot(), "hilang.csv"));
    }

    // ---------------- parse ----------------

    @Test
    public void parseMemecahSelBerkutipDenganKomaDanKutipGanda() {
        List<List<String>> hasil = CsvManager.parse("\"a,b\",\"c\"\"d\",e\n");
        assertEquals(1, hasil.size());
        assertEquals(Arrays.asList("a,b", "c\"d", "e"), hasil.get(0));
    }

    @Test
    public void parseMenjagaBarisBaruDiDalamKutip() {
        List<List<String>> hasil = CsvManager.parse("\"baris1\nbaris2\",x\r\n\"y\",\"z\"");
        assertEquals(2, hasil.size());
        assertEquals("baris1\nbaris2", hasil.get(0).get(0));
        assertEquals(Arrays.asList("y", "z"), hasil.get(1));
    }

    @Test
    public void parseTeksKosongMenghasilkanDaftarKosong() {
        assertTrue(CsvManager.parse("").isEmpty());
        assertEquals(1, CsvManager.parse("a").get(0).size());
    }
}
