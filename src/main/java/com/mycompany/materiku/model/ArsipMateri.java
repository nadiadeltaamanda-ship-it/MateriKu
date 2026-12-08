/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.materiku.model;

/**
 *
 * @author ASUS
 */
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ArsipMateri {

    public static final String NAMA_FILE_DATA = "materiku_data.mku";

    private final File fileData;
    private final FileManager fileManager;
    private final List<MataKuliah> daftarMataKuliah = new ArrayList<>();
    private final List<Materi> daftarMateri = new ArrayList<>();
    private int idBerikutnya = 1;
    private boolean sedangMemuat = false;

    public ArsipMateri() {
        this(new File(NAMA_FILE_DATA), new FileManager());
    }

    /**
     * @param fileData    file tempat data disimpan
     * @param fileManager pengelola salinan file materi
     * @throws IllegalStateException jika file data ada tetapi tidak dapat dibaca
     */
    public ArsipMateri(File fileData, FileManager fileManager) {
        this.fileData = fileData;
        this.fileManager = fileManager;
        if (fileData.exists()) { 
            try {
                impor(fileData);
            } catch (IOException e) {
                throw new IllegalStateException("Gagal membaca file data: " + e.getMessage(), e);
            }
        }
    }

    /**
     * @return tampilan hanya-baca dari daftar mata kuliah
     */
    public List<MataKuliah> getDaftarMataKuliah() { return Collections.unmodifiableList(daftarMataKuliah); }

    /**
     * @return tampilan hanya-baca dari daftar materi
     */
    public List<Materi> getDaftarMateri() { return Collections.unmodifiableList(daftarMateri); }

    /**
     * @return id berikutnya
     */
    public int buatId() { return idBerikutnya++; }

    /**
     * @param id id yang sudah dipakai
     */
    public void pesanId(int id) {
        if (id >= idBerikutnya) {
            idBerikutnya = id + 1;
        }
    }

    /**
     * @param file file yang dibaca
     * @return ringkasan hasil impor
     * @throws IOException jika file tidak dapat dibaca
     */
    public String muatDariFile(File file) throws IOException {
        String ringkasan = impor(file);
        simpan();
        return ringkasan;
    }

    /**
     * @param file file tujuan
     * @throws IOException jika file tidak dapat ditulis
     */
    public void simpanKeFile(File file) throws IOException {
        CsvManager.ekspor(this, file);
    }

    private String impor(File file) throws IOException {
        sedangMemuat = true; 
        try {
            return CsvManager.impor(this, file);
        } finally {
            sedangMemuat = false;
        }
    }

    private void simpan() {
        if (sedangMemuat) return;
        try {
            CsvManager.ekspor(this, fileData);
        } catch (IOException e) {
            throw new IllegalStateException("Gagal menyimpan ke file data: " + e.getMessage(), e);
        }
    }

    private void simpanAtauBatalkan(List<MataKuliah> mkAwal, List<Materi> materiAwal) {
        try {
            simpan();
        } catch (RuntimeException e) {
            daftarMataKuliah.clear();
            daftarMataKuliah.addAll(mkAwal);
            daftarMateri.clear();
            daftarMateri.addAll(materiAwal);
            throw e;
        }
    }

    /**
     * @param mk mata kuliah baru
     * @return {@code true} jika berhasil, {@code false} jika kodenya sudah dipakai
     * @throws IllegalStateException jika penyimpanan ke file gagal (penambahan dibatalkan)
     */
    public boolean tambahMataKuliah(MataKuliah mk) {
        if (cariMataKuliah(mk.getKode()) != null) {
            return false; 
        }
        if (sedangMemuat) { 
            daftarMataKuliah.add(mk);
            return true;
        }
        List<MataKuliah> mkAwal = new ArrayList<>(daftarMataKuliah);
        List<Materi> materiAwal = new ArrayList<>(daftarMateri);
        daftarMataKuliah.add(mk);
        simpanAtauBatalkan(mkAwal, materiAwal);
        return true;
    }

    /**
     * @param kode kode yang dicari
     * @return mata kuliah yang cocok, atau {@code null} jika tidak ada
     */
    public MataKuliah cariMataKuliah(String kode) {
        for (MataKuliah mk : daftarMataKuliah) {
            if (mk.getKode().equalsIgnoreCase(kode)) {
                return mk;
            }
        }
        return null;
    }

    /**
     * @param mk mata kuliah yang sudah diubah
     */
    public void perbaruiMataKuliah(MataKuliah mk) {
        simpan();
    }

    /**
     * @param kode kode mata kuliah
     * @return {@code true} jika terhapus, {@code false} jika kode tidak ditemukan
     * @throws IllegalStateException jika penyimpanan gagal (penghapusan dibatalkan)
     */
    public boolean hapusMataKuliah(String kode) {
        MataKuliah mk = cariMataKuliah(kode);
        if (mk == null) return false;

        List<MataKuliah> mkAwal = new ArrayList<>(daftarMataKuliah);
        List<Materi> materiAwal = new ArrayList<>(daftarMateri);
        List<Materi> terhapus = new ArrayList<>();
        for (Materi m : daftarMateri) {
            if (m.getMataKuliah() == mk) terhapus.add(m);
        }
        daftarMateri.removeAll(terhapus);
        daftarMataKuliah.remove(mk);
        simpanAtauBatalkan(mkAwal, materiAwal);

        for (Materi m : terhapus) {
            hapusSalinanFile(m);
        }
        return true;
    }

    /**
     * @param m materi baru
     * @throws IllegalStateException jika penyimpanan gagal (penambahan dibatalkan)
     */
    public void tambahMateri(Materi m) {
        if (sedangMemuat) {
            daftarMateri.add(m);
            return;
        }
        List<MataKuliah> mkAwal = new ArrayList<>(daftarMataKuliah);
        List<Materi> materiAwal = new ArrayList<>(daftarMateri);
        daftarMateri.add(m);
        simpanAtauBatalkan(mkAwal, materiAwal);
    }

    /**
     * @param m materi yang sudah diubah
     */
    public void perbaruiMateri(Materi m) {
        simpan();
    }

    /**
     * @param id id materi
     * @return materi yang cocok, atau {@code null} jika tidak ada
     */
    public Materi cariMateriById(int id) {
        for (Materi m : daftarMateri) {
            if (m.getId() == id) return m;
        }
        return null;
    }

    /**
     * @param id id materi
     * @return {@code true} jika terhapus, {@code false} jika id tidak ditemukan
     * @throws IllegalStateException jika penyimpanan gagal (penghapusan dibatalkan)
     */
    public boolean hapusMateri(int id) {
        Materi m = cariMateriById(id);
        if (m == null) return false;

        List<MataKuliah> mkAwal = new ArrayList<>(daftarMataKuliah);
        List<Materi> materiAwal = new ArrayList<>(daftarMateri);
        daftarMateri.remove(m);
        simpanAtauBatalkan(mkAwal, materiAwal);
        hapusSalinanFile(m);
        return true;
    }

    /**
     * @param m   materi tujuan
     * @param isi isi catatan
     */
    public void tambahCatatan(Materi m, String isi) {
        m.tambahCatatan(isi);
        simpan();
    }

    /**
     * @param kataKunci kata yang dicari
     * @return daftar materi yang cocok
     */
    public List<Materi> cariMateri(String kataKunci) {
        List<Materi> hasil = new ArrayList<>();
        for (Materi m : daftarMateri) {
            if (m.cocokDenganKataKunci(kataKunci)) hasil.add(m);
        }
        return hasil;
    }

    /**
     * @param mk             mata kuliah; {@code null} berarti semua mata kuliah
     * @param nomorPertemuan nomor pertemuan; 0 berarti semua pertemuan
     * @return daftar materi yang memenuhi kedua syarat
     */
    public List<Materi> filterMateri(MataKuliah mk, int nomorPertemuan) {
        List<Materi> hasil = new ArrayList<>();
        for (Materi m : daftarMateri) {
            boolean cocokMk = (mk == null) || (m.getMataKuliah() == mk);
            boolean cocokPert = (nomorPertemuan == 0) || (m.getNomorPertemuan() == nomorPertemuan);
            if (cocokMk && cocokPert) hasil.add(m);
        }
        return hasil;
    }

    private void hapusSalinanFile(Materi m) {
        if (m instanceof MateriFile) {
            fileManager.hapusSalinan(m.getSumber());
        }
    }
}