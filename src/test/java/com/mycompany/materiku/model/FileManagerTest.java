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
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/** Unit test untuk {@link FileManager}. */
public class FileManagerTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private File folderArsip;
    private FileManager fm;

    @Before
    public void siapkan() {
        folderArsip = new File(tmp.getRoot(), "arsip");
        fm = new FileManager(folderArsip.toPath());
    }

    private File buatFile(String nama, String isi) throws IOException {
        File f = new File(tmp.getRoot(), nama);
        Files.writeString(f.toPath(), isi);
        return f;
    }

    @Test
    public void salinMenyalinIsiFileDanMembiarkanAsliUtuh() throws IOException {
        File asli = buatFile("materi.pdf", "isi pdf");

        String lokasi = fm.salin(asli);

        assertTrue(new File(lokasi).isFile());
        assertEquals("isi pdf", Files.readString(new File(lokasi).toPath()));
        assertTrue(asli.isFile());
        assertTrue(lokasi.endsWith("_materi.pdf"));
        assertFalse(lokasi.contains("\\"));
        assertEquals(folderArsip.toPath().toAbsolutePath().normalize(),
                new File(lokasi).toPath().toAbsolutePath().normalize().getParent());
    }

    @Test
    public void salinFileBernamaSamaMenghasilkanLokasiBerbeda() throws IOException {
        File asli = buatFile("sama.txt", "x");
        String a = fm.salin(asli);
        String b = fm.salin(asli);
        assertNotEquals(a, b);
        assertTrue(new File(a).isFile());
        assertTrue(new File(b).isFile());
    }

    @Test(expected = IOException.class)
    public void salinFileYangTidakAdaMelemparIOException() throws IOException {
        fm.salin(new File(tmp.getRoot(), "tidak-ada.pdf"));
    }

    @Test(expected = IOException.class)
    public void salinNullMelemparIOException() throws IOException {
        fm.salin(null);
    }

    @Test
    public void hapusSalinanMenghapusFileDiFolderArsip() throws IOException {
        String lokasi = fm.salin(buatFile("a.txt", "x"));
 
        assertTrue(FileManager.hapusSalinan(lokasi));
        assertFalse(new File(lokasi).exists());
        assertFalse("kedua kali tidak ada lagi yang dihapus", FileManager.hapusSalinan(lokasi));
    }

    @Test
    public void hapusSalinanTidakMenyentuhFileDiLuarFolderArsip() throws IOException {
        File milikPengguna = buatFile("penting.docx", "jangan dihapus");

        assertFalse(FileManager.hapusSalinan(milikPengguna.getAbsolutePath()));
        assertTrue(milikPengguna.exists());
    }

    @Test
    public void hapusSalinanMenolakPathDenganTitikTitik() throws IOException {
        File milikPengguna = buatFile("penting2.docx", "x");
        Files.createDirectories(folderArsip.toPath());

        String licik = folderArsip.getPath() + "/../penting2.docx";

        assertFalse(FileManager.hapusSalinan(licik));
        assertTrue(milikPengguna.exists());
    }

    @Test
    public void hapusSalinanMengabaikanNullKosongDanFolderItuSendiri() throws IOException {
        Files.createDirectories(folderArsip.toPath());
        assertFalse(fm.hapusSalinan(null));
        assertFalse(fm.hapusSalinan(""));
        assertFalse(fm.hapusSalinan(folderArsip.getPath()));
        assertTrue(folderArsip.isDirectory());
    }
}