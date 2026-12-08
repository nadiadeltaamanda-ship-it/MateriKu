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

/**
 * {@link ValidasiException}.
 */
public class MateriModel {

    public static final int JUMLAH_TERBARU = 3;

    private static final String JUDUL_BELUM_MEMILIH = "Belum memilih";
    private static final String JUDUL_BELUM_LENGKAP = "Data belum lengkap";
    private static final String JUDUL_TIDAK_DITEMUKAN = "File tidak ditemukan";
    private static final String PESAN_PILIH_MK = "Pilih mata kuliah pada tabel terlebih dahulu.";
    private static final String PESAN_PILIH_MATERI = "Pilih materi pada tabel terlebih dahulu.";

    private final ArsipMateri arsip;
    private final FileManager fileManager;

    public MateriModel() {
    this(new File(ArsipMateri.NAMA_FILE_DATA), new FileManager());
}

    /**
     * @param fileData    file tempat data disimpan
     * @param fileManager pengelola salinan file materi
     * @throws IllegalStateException jika file data ada tetapi tidak dapat dibaca
     */
    public MateriModel(File fileData, FileManager fileManager) {
        this.fileManager = fileManager;
        this.arsip = new ArsipMateri(fileData, fileManager);
    }

    /**
     * @return salinan daftar mata kuliah
     */
    public List<MataKuliah> getDaftarMataKuliah() {
        return new ArrayList<>(arsip.getDaftarMataKuliah());
    }

    /**
     * @return salinan daftar materi
     */
    public List<Materi> getDaftarMateri() {
        return new ArrayList<>(arsip.getDaftarMateri());
    }

    /**
     * @return banyaknya mata kuliah
     */
    public int jumlahMataKuliah() {
        return arsip.getDaftarMataKuliah().size();
    }

    /**
     * @return banyaknya materi
     */
    public int jumlahMateri() {
        return arsip.getDaftarMateri().size();
    }

    /**
     * @param jumlah banyaknya materi yang diminta
     * @return paling banyak {@code jumlah} materi, terbaru lebih dulu
     */
    public List<Materi> materiTerbaru(int jumlah) {
        List<Materi> semua = arsip.getDaftarMateri();
        List<Materi> hasil = new ArrayList<>();
        int batas = Math.max(0, semua.size() - jumlah);
        for (int i = semua.size() - 1; i >= batas; i--) {
            hasil.add(semua.get(i));
        }
        return hasil;
    }

    /**
     * @param kode kode mata kuliah (tidak membedakan huruf besar/kecil)
     * @return mata kuliah yang cocok, atau {@code null} jika tidak ada
     */
    public MataKuliah cariMataKuliah(String kode) {
        return arsip.cariMataKuliah(kode);
    }

    /**
     * @param id id materi
     * @return materi yang cocok, atau {@code null} jika tidak ada
     */
    public Materi cariMateriById(int id) {
        return arsip.cariMateriById(id);
    }

    /**
     * @param kataKunci kata pada judul atau deskripsi; boleh kosong atau null (semua)
     * @param mk        mata kuliah; boleh null (semua mata kuliah)
     * @return materi yang memenuhi kedua syarat
     */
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

    /**
     * @param mk             mata kuliah; null berarti semua
     * @param nomorPertemuan nomor pertemuan; 0 berarti semua pertemuan
     * @return materi yang memenuhi kedua syarat
     */
    public List<Materi> filterMateri(MataKuliah mk, int nomorPertemuan) {
        return arsip.filterMateri(mk, nomorPertemuan);
    }

    /**
     * @param kode kode mata kuliah
     * @param nama nama mata kuliah (harus memuat minimal satu huruf)
     * @throws ValidasiException jika input kosong, nama tidak valid, atau kode sudah dipakai
     */
    public void tambahMataKuliah(String kode, String nama) throws ValidasiException {
        String k = bersih(kode);
        String n = bersih(nama);

        if (k.isEmpty() || n.isEmpty()) {
            throw new ValidasiException(JUDUL_BELUM_LENGKAP, "Kode dan nama mata kuliah wajib diisi.");
        }
        if (!MataKuliah.namaValid(n)) {
            throw new ValidasiException("Nama tidak valid", pesanNamaTidakValid());
        }
        if (!arsip.tambahMataKuliah(new MataKuliah(k, n))) {
            throw new ValidasiException("Kode sudah dipakai",
                    "Kode mata kuliah \"" + k + "\" sudah ada.", true);
        }
    }

    /**
     * @param mk       mata kuliah yang diubah
     * @param namaBaru nama baru
     * @throws ValidasiException jika mata kuliah null, nama kosong, atau nama tidak valid
     */
    public void ubahNamaMataKuliah(MataKuliah mk, String namaBaru) throws ValidasiException {
        if (mk == null) {
            throw new ValidasiException(JUDUL_BELUM_MEMILIH, PESAN_PILIH_MK);
        }
        String n = bersih(namaBaru);
        if (n.isEmpty()) {
            throw new ValidasiException(JUDUL_BELUM_LENGKAP, "Nama mata kuliah tidak boleh kosong.");
        }
        if (!MataKuliah.namaValid(n)) {
            throw new ValidasiException("Nama tidak valid", pesanNamaTidakValid());
        }
        mk.setNama(n);
        arsip.perbaruiMataKuliah(mk);
    }

    /**
     * @param mk mata kuliah yang dihapus
     * @throws ValidasiException jika mata kuliah null
     */
    public void hapusMataKuliah(MataKuliah mk) throws ValidasiException {
        if (mk == null) {
            throw new ValidasiException(JUDUL_BELUM_MEMILIH, PESAN_PILIH_MK);
        }
        arsip.hapusMataKuliah(mk.getKode());
    }


    /**
     * @param mk        mata kuliah pemilik materi
     * @param judul     judul materi
     * @param pertemuan nomor pertemuan (teks angka, minimal 1)
     * @param deskripsi deskripsi singkat; boleh kosong
     * @param file      file yang akan disimpan
     * @return materi yang baru dibuat
     * @throws ValidasiException jika input tidak lengkap/valid atau file tidak ada
     * @throws IOException       jika file gagal disalin
     */
    public Materi tambahMateriFile(MataKuliah mk, String judul, String pertemuan,
                                   String deskripsi, File file)
            throws ValidasiException, IOException {
        String j = bersih(judul);
        String p = bersih(pertemuan);
        cekDataDasar(mk, j, p);

        if (file == null) {
            throw new ValidasiException(JUDUL_BELUM_LENGKAP, "Pilih file materi terlebih dahulu.");
        }
        if (!file.isFile()) {
            throw new ValidasiException(JUDUL_TIDAK_DITEMUKAN,
                    "File tidak ditemukan: " + file.getPath(), true);
        }
        int nomor = bacaPertemuan(p);

        String lokasi = fileManager.salin(file); 
        Materi baru = new MateriFile(arsip.buatId(), j, bersih(deskripsi), nomor, mk, lokasi);
        try {
            arsip.tambahMateri(baru);
        } catch (RuntimeException e) {
            fileManager.hapusSalinan(lokasi); 
            throw e;
        }
        return baru;
    }

    /**
     * @param mk        mata kuliah pemilik materi
     * @param judul     judul materi
     * @param pertemuan nomor pertemuan (teks angka, minimal 1)
     * @param deskripsi deskripsi singkat; boleh kosong
     * @param url       alamat tautan
     * @param platform  nama platform, misalnya "Google Drive"
     * @return materi yang baru dibuat
     * @throws ValidasiException jika input tidak lengkap atau tidak valid
     */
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

    /**
     * @param m         materi yang diubah
     * @param mk        mata kuliah (boleh dipindah)
     * @param judul     judul baru
     * @param pertemuan nomor pertemuan baru (teks angka)
     * @param deskripsi deskripsi baru
     * @param sumber    URL baru (hanya dipakai untuk materi tautan)
     * @param platform  platform baru (hanya dipakai untuk materi tautan)
     * @param fileBaru  file pengganti (hanya dipakai untuk materi file); boleh null
     * @throws ValidasiException jika input tidak valid; data materi tidak berubah
     * @throws IOException       jika file baru gagal disalin; data materi tidak berubah
     */
    public void ubahMateri(Materi m, MataKuliah mk, String judul, String pertemuan,
                           String deskripsi, String sumber, String platform, File fileBaru)
            throws ValidasiException, IOException {
        if (m == null) {
            throw new ValidasiException(JUDUL_BELUM_MEMILIH, PESAN_PILIH_MATERI);
        }
        String j = bersih(judul);
        String p = bersih(pertemuan);
        cekDataDasar(mk, j, p);
        if (m instanceof MateriTautan) {
            cekTautan(sumber, platform);
        }
        int nomor = bacaPertemuan(p);

        if (m instanceof MateriFile && fileBaru != null && !fileBaru.isFile()) {
            throw new ValidasiException(JUDUL_TIDAK_DITEMUKAN,
                    "File tidak ditemukan: " + fileBaru.getPath(), true);
        }
        
        String lokasiBaru = null;
        if (m instanceof MateriFile && fileBaru != null) {
            lokasiBaru = fileManager.salin(fileBaru);
        }

        m.setMataKuliah(mk);
        m.setJudul(j);
        m.setDeskripsi(bersih(deskripsi));
        m.setNomorPertemuan(nomor);

        String lokasiLama = null;
        if (m instanceof MateriFile) {
            if (lokasiBaru != null) {
                MateriFile mf = (MateriFile) m;
                lokasiLama = mf.getLokasiFile();
                mf.setLokasiFile(lokasiBaru);
            }
        } else if (m instanceof MateriTautan) {
            MateriTautan mt = (MateriTautan) m;
            mt.setUrl(bersih(sumber));
            mt.setPlatform(bersih(platform));
        }
        arsip.perbaruiMateri(m);
        fileManager.hapusSalinan(lokasiLama);
    }

    /**
     * @param m materi yang dihapus
     * @throws ValidasiException jika materi null
     */
    public void hapusMateri(Materi m) throws ValidasiException {
        if (m == null) {
            throw new ValidasiException(JUDUL_BELUM_MEMILIH, PESAN_PILIH_MATERI);
        }
        arsip.hapusMateri(m.getId());
    }

    /**
     * @param m       materi tujuan
     * @param catatan isi catatan; tidak boleh kosong dan tidak boleh memuat tanda "||"
     * @throws ValidasiException jika materi null, catatan kosong, atau memuat tanda terlarang
     */
    public void tambahCatatan(Materi m, String catatan) throws ValidasiException {
        if (m == null) {
            throw new ValidasiException(JUDUL_BELUM_MEMILIH, PESAN_PILIH_MATERI);
        }
        String c = bersih(catatan);
            if (c.isEmpty()) {
                throw new ValidasiException("Catatan kosong", "Tulis catatan terlebih dahulu.");
            }

            if (c.contains("||")) {
                throw new ValidasiException("Catatan tidak valid",
                "Catatan tidak boleh memuat tanda \"||\".");
            }
            arsip.tambahCatatan(m, c);
    }

    /**
     * @param m materi yang akan dibuka
     * @return alamat untuk dibuka
     * @throws ValidasiException jika materi null atau file salinannya sudah tidak ada
     */
    public String alamatUntukDibuka(Materi m) throws ValidasiException {
        if (m == null) {
            throw new ValidasiException(JUDUL_BELUM_MEMILIH, PESAN_PILIH_MATERI);
        }
        if (m instanceof MateriFile) {
            File file = new File(m.getSumber());
            if (!file.exists()) {
                throw new ValidasiException(JUDUL_TIDAK_DITEMUKAN,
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

    /**
     * @param file file tujuan
     * @throws IOException jika file tidak dapat ditulis
     */
    public void simpanSalinan(File file) throws IOException {
        arsip.simpanKeFile(file);
    }

    /**
     * @param file file yang dibaca
     * @return ringkasan hasil impor
     * @throws IOException jika file tidak dapat dibaca
     */
    public String muatSalinan(File file) throws IOException {
        return arsip.muatDariFile(file);
    }

    private String bersih(String teks) {
        return teks == null ? "" : teks.trim();
    }

    private String pesanNamaTidakValid() {
        return "Nama mata kuliah tidak boleh berupa angka saja.\nContoh yang benar: Basis Data 2";
    }

    private void cekDataDasar(MataKuliah mk, String judul, String pertemuan) throws ValidasiException {
        if (mk == null) {
            throw new ValidasiException(JUDUL_BELUM_LENGKAP, "Pilih mata kuliah terlebih dahulu.");
        }
        if (judul.isEmpty()) {
            throw new ValidasiException(JUDUL_BELUM_LENGKAP, "Judul materi wajib diisi.");
        }
        if (pertemuan.isEmpty()) {
            throw new ValidasiException(JUDUL_BELUM_LENGKAP, "Nomor pertemuan wajib diisi.");
        }
    }

    private void cekTautan(String url, String platform) throws ValidasiException {
        if (bersih(url).isEmpty()) {
            throw new ValidasiException(JUDUL_BELUM_LENGKAP, "URL tautan wajib diisi.");
        }
        if (bersih(platform).isEmpty()) {
            throw new ValidasiException(JUDUL_BELUM_LENGKAP, "Platform wajib diisi.");
        }
    }

    private int bacaPertemuan(String teks) throws ValidasiException {
        int n;
        try {
            n = Integer.parseInt(teks);
        } catch (NumberFormatException e) {
            throw new ValidasiException("Format salah", "Nomor pertemuan harus berupa angka.", true);
        }
        if (n < 1) {
            throw new ValidasiException("Nomor tidak valid", "Nomor pertemuan minimal 1.");
        }
        return n;
    }
}
