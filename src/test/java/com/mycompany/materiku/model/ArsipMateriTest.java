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
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;


public class ArsipMateriTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private File fileData;
    private FileManager fm;
    private ArsipMateri arsip;
    private MataKuliah pbo;

    @Before
    public void siapkan() {
        fileData = new File(tmp.getRoot(), "data.mku");
        fm = new FileManager(new File(tmp.getRoot(), "arsip").toPath());
        arsip = new ArsipMateri(fileData, fm);
        pbo = new MataKuliah("PBO", "Pemrograman Berorientasi Objek");
    }

    private ArsipMateri muatUlang() {
        return new ArsipMateri(fileData, fm);
    }

    private Materi tautan(String judul, int pertemuan, MataKuliah mk) {
        return new MateriTautan(arsip.buatId(), judul, "deskripsi " + judul, pertemuan, mk, "https://x.id", "Drive");
    }

    @Test
    public void arsipBaruKosongDanTidakMembuatFileData() {
        assertTrue(arsip.getDaftarMataKuliah().isEmpty());
        assertTrue(arsip.getDaftarMateri().isEmpty());
        assertFalse(fileData.exists());
    }

    @Test
    public void tambahMataKuliahMenolakKodeGandaTanpaMembedakanHurufBesarKecil() {
        assertTrue(arsip.tambahMataKuliah(pbo));
        assertFalse(arsip.tambahMataKuliah(new MataKuliah("pbo", "Lain")));
        assertEquals(1, arsip.getDaftarMataKuliah().size());
        assertSame(pbo, arsip.cariMataKuliah("PbO"));
        assertNull(arsip.cariMataKuliah("XYZ"));
    }

    @Test
    public void dataTersimpanOtomatisDanDimuatKembali() {
        arsip.tambahMataKuliah(pbo);
        Materi m = tautan("Inheritance", 1, pbo);
        arsip.tambahMateri(m);
        arsip.tambahCatatan(m, "ingat extends");

        ArsipMateri baru = muatUlang();

        assertEquals(1, baru.getDaftarMataKuliah().size());
        assertEquals(1, baru.getDaftarMateri().size());
        assertEquals("Inheritance", baru.getDaftarMateri().get(0).getJudul());
        assertEquals("ingat extends", baru.getDaftarMateri().get(0).getCatatan().get(0));
    }

    @Test
    public void idMateriTidakBerubahSetelahHapusDanMuatUlang() {
        arsip.tambahMataKuliah(pbo);
        Materi satu = tautan("Satu", 1, pbo);
        Materi dua = tautan("Dua", 2, pbo);
        Materi tiga = tautan("Tiga", 3, pbo);
        arsip.tambahMateri(satu);
        arsip.tambahMateri(dua);
        arsip.tambahMateri(tiga);
        arsip.hapusMateri(dua.getId());

        ArsipMateri baru = muatUlang();

        assertEquals(satu.getId(), baru.getDaftarMateri().get(0).getId());
        assertEquals("id 'Tiga' harus tetap " + tiga.getId(), tiga.getId(), baru.getDaftarMateri().get(1).getId());
        assertTrue("id baru tidak boleh memakai ulang id lama", baru.buatId() > tiga.getId());
    }

    @Test
    public void buatIdMenaikDanPesanIdMenghindariTabrakan() {
        assertEquals(1, arsip.buatId());
        assertEquals(2, arsip.buatId());
        arsip.pesanId(10);
        assertEquals(11, arsip.buatId());
        arsip.pesanId(3); // id lebih kecil tidak menurunkan penghitung
        assertEquals(12, arsip.buatId());
    }

    @Test
    public void hapusMateriMenghapusSalinanFileSetelahDisimpan() throws IOException {
        arsip.tambahMataKuliah(pbo);
        File asli = tmp.newFile("a.pdf");
        String lokasi = fm.salin(asli);
        Materi m = new MateriFile(arsip.buatId(), "File", "d", 1, pbo, lokasi);
        arsip.tambahMateri(m);

        assertTrue(arsip.hapusMateri(m.getId()));

        assertFalse(new File(lokasi).exists());
        assertTrue("file asli tidak boleh ikut terhapus", asli.exists());
        assertFalse(arsip.hapusMateri(m.getId()));
        assertTrue(muatUlang().getDaftarMateri().isEmpty());
    }

    @Test
    public void hapusMataKuliahMenghapusSemuaMateriDanSalinanFilenya() throws IOException {
        MataKuliah bd = new MataKuliah("BD", "Basis Data");
        arsip.tambahMataKuliah(pbo);
        arsip.tambahMataKuliah(bd);
        String lokasi = fm.salin(tmp.newFile("b.pdf"));
        arsip.tambahMateri(new MateriFile(arsip.buatId(), "F", "d", 1, pbo, lokasi));
        arsip.tambahMateri(tautan("T", 2, pbo));
        arsip.tambahMateri(tautan("Milik BD", 1, bd));

        assertTrue(arsip.hapusMataKuliah("PBO"));
        assertFalse(arsip.hapusMataKuliah("PBO"));

        assertNull(arsip.cariMataKuliah("PBO"));
        assertEquals(1, arsip.getDaftarMateri().size());
        assertEquals("Milik BD", arsip.getDaftarMateri().get(0).getJudul());
        assertFalse(new File(lokasi).exists());
    }

    @Test
    public void gagalMenyimpanMembatalkanPenambahan() {
        arsip.tambahMataKuliah(pbo);
        assertTrue(fileData.delete());
        assertTrue("jadikan file data sebuah folder agar penulisan gagal", fileData.mkdir());

        try {
            arsip.tambahMataKuliah(new MataKuliah("BD", "Basis Data"));
            fail("seharusnya IllegalStateException");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().startsWith("Gagal menyimpan"));
        }
        assertEquals(1, arsip.getDaftarMataKuliah().size());

        try {
            arsip.tambahMateri(tautan("Baru", 1, pbo));
            fail("seharusnya IllegalStateException");
        } catch (IllegalStateException e) {
            // diharapkan
        }
        assertTrue(arsip.getDaftarMateri().isEmpty());
    }

    @Test
    public void gagalMenyimpanMembatalkanPenghapusanDanMenyisakanSalinanFile() throws IOException {
        arsip.tambahMataKuliah(pbo);
        String lokasi = fm.salin(tmp.newFile("c.pdf"));
        Materi m = new MateriFile(arsip.buatId(), "F", "d", 1, pbo, lokasi);
        arsip.tambahMateri(m);
        assertTrue(fileData.delete());
        assertTrue(fileData.mkdir());

        try {
            arsip.hapusMateri(m.getId());
            fail("seharusnya IllegalStateException");
        } catch (IllegalStateException e) {
            // diharapkan
        }
        assertNotNull("materi harus kembali", arsip.cariMateriById(m.getId()));
        assertTrue("salinan file tidak boleh terhapus bila data gagal disimpan", new File(lokasi).exists());
    }

    @Test(expected = IllegalStateException.class)
    public void fileDataYangTidakBisaDibacaMenghentikanPembuatanArsip() {
        assertTrue(fileData.mkdir()); // folder, bukan file
        new ArsipMateri(fileData, fm);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void daftarMateriHanyaBaca() {
        arsip.getDaftarMateri().add(tautan("x", 1, pbo));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void daftarMataKuliahHanyaBaca() {
        arsip.getDaftarMataKuliah().add(pbo);
    }

    @Test
    public void cariDanFilterMateri() {
        MataKuliah bd = new MataKuliah("BD", "Basis Data");
        arsip.tambahMataKuliah(pbo);
        arsip.tambahMataKuliah(bd);
        arsip.tambahMateri(tautan("Inheritance", 1, pbo));
        arsip.tambahMateri(tautan("Polymorphism", 2, pbo));
        arsip.tambahMateri(tautan("Inheritance SQL", 2, bd));

        assertEquals(2, arsip.cariMateri("inheritance").size());
        assertEquals(0, arsip.cariMateri("zzz").size());

        assertEquals(3, arsip.filterMateri(null, 0).size());
        assertEquals(2, arsip.filterMateri(pbo, 0).size());
        assertEquals(2, arsip.filterMateri(null, 2).size());
        List<Materi> satu = arsip.filterMateri(pbo, 2);
        assertEquals(1, satu.size());
        assertEquals("Polymorphism", satu.get(0).getJudul());
    }

    @Test
    public void muatDariFileMenggabungkanDataDanMenyimpanSekali() throws IOException {
        ArsipMateri lain = new ArsipMateri(new File(tmp.getRoot(), "lain.mku"), fm);
        lain.tambahMataKuliah(new MataKuliah("BD", "Basis Data"));
        lain.tambahMateri(new MateriTautan(lain.buatId(), "ERD", "d", 1, lain.cariMataKuliah("BD"), "u", "P"));
        File salinan = new File(tmp.getRoot(), "salinan.mku");
        lain.simpanKeFile(salinan);

        arsip.tambahMataKuliah(pbo);
        String ringkasan = arsip.muatDariFile(salinan);

        assertTrue(ringkasan.startsWith("1 mata kuliah dan 1 materi berhasil diimpor"));
        ArsipMateri baru = muatUlang();
        assertEquals(2, baru.getDaftarMataKuliah().size());
        assertEquals(1, baru.getDaftarMateri().size());
    }
}
