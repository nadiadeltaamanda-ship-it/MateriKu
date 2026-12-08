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
import java.util.List;

public class MateriModel {

    public static int JUMLAH_TERBARU;

    private final ArsipMateri arsip = new ArsipMateri();

    public List<MataKuliah> getDaftarMataKuliah() {
        return new ArrayList<>(arsip.getDaftarMataKuliah());
    }

    public List<Materi> getDaftarMateri() {
        return new ArrayList<>(arsip.getDaftarMateri());
    }

    public int jumlahMataKuliah() {
        return arsip.getDaftarMataKuliah().size();
    }

    public int jumlahMateri() {
        return arsip.getDaftarMateri().size();
    }

    public List<Materi> materiTerbaru(int jumlah) {
        List<Materi> semua = arsip.getDaftarMateri();
        List<Materi> hasil = new ArrayList<>();
        int batas = Math.max(0, semua.size() - jumlah);
        for (int i = semua.size() - 1; i >= batas; i--) {
            hasil.add(semua.get(i));
        }
        return hasil;
    }

    public MataKuliah cariMataKuliah(String kode) {
        return arsip.cariMataKuliah(kode);
    }

    public Materi cariMateriById(int id) {
        return arsip.cariMateriById(id);
    }

    public List<Materi> cariMateri(String kataKunci, MataKuliah mk) {
        String kata = bersih(kataKunci);
        List<Materi> hasil = new ArrayList<>();
        for (Materi m : arsip.getDaftarMateri()) {
            boolean cocokKata = kata.isEmpty() || m.cocokDenganKataKunci(kata);
            boolean cocokMk = (mk == null) || (m.getMataKuliah() == mk);
            if (cocokKata && cocokMk) {
                hasil.add(m);
            }
        }
        return hasil;
    }

    public List<Materi> filterMateri(MataKuliah mk, int nomorPertemuan) {
        return arsip.filterMateri(mk, nomorPertemuan);
    }

    public void tambahMataKuliah(String kode, String nama) throws ValidasiException {
        String k = bersih(kode);
        String n = bersih(nama);

        if (k.isEmpty() || n.isEmpty()) {
            throw new ValidasiException("Data belum lengkap", "Kode dan nama mata kuliah wajib diisi.");
        }
        if (!MataKuliah.namaValid(n)) {
            throw new ValidasiException("Nama tidak valid", pesanNamaTidakValid());
        }
        if (!arsip.tambahMataKuliah(new MataKuliah(k, n))) {
            throw new ValidasiException("Kode sudah dipakai",
                    "Kode mata kuliah \"" + k + "\" sudah ada.", true);
        }
    }

    public void ubahNamaMataKuliah(MataKuliah mk, String namaBaru) throws ValidasiException {
        if (mk == null) {
            throw new ValidasiException("Belum memilih", "Pilih mata kuliah pada tabel terlebih dahulu.");
        }
        String n = bersih(namaBaru);
        if (n.isEmpty()) {
            throw new ValidasiException("Data belum lengkap", "Nama mata kuliah tidak boleh kosong.");
        }
        if (!MataKuliah.namaValid(n)) {
            throw new ValidasiException("Nama tidak valid", pesanNamaTidakValid());
        }
        mk.setNama(n);
        arsip.perbaruiMataKuliah(mk);
    }

    public void hapusMataKuliah(MataKuliah mk) throws ValidasiException {
        if (mk == null) {
            throw new ValidasiException("Belum memilih", "Pilih mata kuliah pada tabel terlebih dahulu.");
        }
        arsip.hapusMataKuliah(mk.getKode());
    }

    public Materi tambahMateriFile(MataKuliah mk, String judul, String pertemuan,
                                   String deskripsi, File file)
            throws ValidasiException, IOException {
        String j = bersih(judul);
        String p = bersih(pertemuan);
        cekDataDasar(mk, j, p);

        if (file == null) {
            throw new ValidasiException("Data belum lengkap", "Pilih file materi terlebih dahulu.");
        }
        if (!file.isFile()) {
            throw new ValidasiException("File tidak ditemukan",
                    "File tidak ditemukan: " + file.getPath(), true);
        }
        int nomor = bacaPertemuan(p);

        String lokasi = FileManager.salin(file); 
        Materi baru = new MateriFile(arsip.buatId(), j, bersih(deskripsi), nomor, mk, lokasi);
        arsip.tambahMateri(baru);
        return baru;
    }

    public Materi tambahMateriTautan(MataKuliah mk, String judul, String pertemuan,
                                     String deskripsi, String url, String platform)
            throws ValidasiException {
        String j = bersih(judul);
        String p = bersih(pertemuan);
        cekDataDasar(mk, j, p);
        cekTautan(url, platform);
        int nomor = bacaPertemuan(p);

        Materi baru = new MateriTautan(arsip.buatId(), j, bersih(deskripsi), nomor, mk,
                bersih(url), bersih(platform));
        arsip.tambahMateri(baru);
        return baru;
    }

    public void ubahMateri(Materi m, MataKuliah mk, String judul, String pertemuan,
                           String deskripsi, String sumber, String platform, File fileBaru)
            throws ValidasiException, IOException {
        if (m == null) {
            throw new ValidasiException("Belum memilih", "Pilih materi pada tabel terlebih dahulu.");
        }
        String j = bersih(judul);
        String p = bersih(pertemuan);
        cekDataDasar(mk, j, p);
        if (m instanceof MateriTautan) {
            cekTautan(sumber, platform);
        }
        int nomor = bacaPertemuan(p);

        if (fileBaru != null && !fileBaru.isFile()) {
            throw new ValidasiException("File tidak ditemukan",
                    "File tidak ditemukan: " + fileBaru.getPath(), true);
        }

        String lokasiBaru = null;
        if (m instanceof MateriFile && fileBaru != null) {
            lokasiBaru = FileManager.salin(fileBaru);
        }

        m.setMataKuliah(mk);
        m.setJudul(j);
        m.setDeskripsi(bersih(deskripsi));
        m.setNomorPertemuan(nomor);

        if (m instanceof MateriFile) {
            if (lokasiBaru != null) {
                MateriFile mf = (MateriFile) m;
                String lokasiLama = mf.getLokasiFile();
                mf.setLokasiFile(lokasiBaru);
                FileManager.hapusSalinan(lokasiLama);
            }
        } else if (m instanceof MateriTautan) {
            MateriTautan mt = (MateriTautan) m;
            mt.setUrl(bersih(sumber));
            mt.setPlatform(bersih(platform));
        }
        arsip.perbaruiMateri(m);
    }

    public void hapusMateri(Materi m) throws ValidasiException {
        if (m == null) {
            throw new ValidasiException("Belum memilih", "Pilih materi pada tabel terlebih dahulu.");
        }
        arsip.hapusMateri(m.getId());
    }

    public void tambahCatatan(Materi m, String catatan) throws ValidasiException {
        if (m == null) {
            throw new ValidasiException("Belum memilih", "Pilih materi pada tabel terlebih dahulu.");
        }
        String c = bersih(catatan);
        if (c.isEmpty()) {
            throw new ValidasiException("Catatan kosong", "Tulis catatan terlebih dahulu.");
        }
        arsip.tambahCatatan(m, c);
    }

    public String alamatUntukDibuka(Materi m) throws ValidasiException {
        if (m == null) {
            throw new ValidasiException("Belum memilih", "Pilih materi pada tabel terlebih dahulu.");
        }
        if (m instanceof MateriFile) {
            File file = new File(m.getSumber());
            if (!file.exists()) {
                throw new ValidasiException("File tidak ditemukan",
                        "File materi tidak ada lagi di: " + file.getAbsolutePath(), true);
            }
            return file.toURI().toString();
        }
        String url = m.getSumber().trim();
        if (!url.matches("(?i)^[a-z][a-z0-9+.-]*://.*")) {
            url = "https://" + url;
        }
        return url;
    }

    public void simpanSalinan(File file) throws IOException {
        CsvManager.ekspor(arsip, file);
    }

    public String muatSalinan(File file) throws IOException {
        return CsvManager.impor(arsip, file);
    }

    private String bersih(String teks) {
        return teks == null ? "" : teks.trim();
    }

    private String pesanNamaTidakValid() {
        return "Nama mata kuliah tidak boleh berupa angka saja.\nContoh yang benar: Basis Data 2";
    }

    private void cekDataDasar(MataKuliah mk, String judul, String pertemuan) throws ValidasiException {
        if (mk == null) {
            throw new ValidasiException("Data belum lengkap", "Pilih mata kuliah terlebih dahulu.");
        }
        if (judul.isEmpty()) {
            throw new ValidasiException("Data belum lengkap", "Judul materi wajib diisi.");
        }
        if (pertemuan.isEmpty()) {
            throw new ValidasiException("Data belum lengkap", "Nomor pertemuan wajib diisi.");
        }
    }

    private void cekTautan(String url, String platform) throws ValidasiException {
        if (bersih(url).isEmpty()) {
            throw new ValidasiException("Data belum lengkap", "URL tautan wajib diisi.");
        }
        if (bersih(platform).isEmpty()) {
            throw new ValidasiException("Data belum lengkap", "Platform wajib diisi.");
        }
    }

    private int bacaPertemuan(String teks) throws ValidasiException {
        try {
            int n = Integer.parseInt(teks);
            if (n < 1) {
                throw new ValidasiException("Nomor tidak valid", "Nomor pertemuan minimal 1.");
            }
            return n;
        } catch (NumberFormatException e) {
            throw new ValidasiException("Format salah", "Nomor pertemuan harus berupa angka.", true);
        }
    }
}