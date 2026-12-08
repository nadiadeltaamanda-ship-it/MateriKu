/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.materiku.view;

/**
 *
 * @author ASUS
 */
import com.mycompany.materiku.model.MateriModel;
import com.mycompany.materiku.model.ValidasiException;
import com.mycompany.materiku.model.MataKuliah;
import com.mycompany.materiku.model.Materi;
import com.mycompany.materiku.model.MateriFile;
import com.mycompany.materiku.model.MateriTautan;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class KonsolView {

    private static final String NAMA_FILE_DEFAULT = "materiku_data.mku";

    private final Scanner input;
    private final MateriModel model;

    /**
     * @param model model yang dipakai untuk semua data dan aturan
     */
    public KonsolView(MateriModel model) {
        this(model, System.in);
    }

    /**
     * @param model model yang dipakai untuk semua data dan aturan
     * @param masuk sumber input pengganti keyboard
     */
    public KonsolView(MateriModel model, InputStream masuk) {
        this.model = model;
        this.input = new Scanner(masuk);
    }

    public void jalankan() {
        System.out.println("=====================================");
        System.out.println("   MateriKu - Arsip Materi Kuliah    ");
        System.out.println("=====================================");

        try {
            boolean jalan = true;
            while (jalan) {
                tampilkanMenu();
                int pilihan = bacaAngka("Pilih menu: ");
                try {
                    jalan = prosesMenu(pilihan);
                } catch (IllegalStateException e) {
                    System.out.println("Kesalahan: " + e.getMessage());
                }
            }
            System.out.println("Terima kasih telah menggunakan MateriKu!");
        } catch (NoSuchElementException e) {
            System.out.println("\nInput berakhir, program ditutup.");
        } finally {
            input.close();
        }
    }

    private boolean prosesMenu(int pilihan) {
        switch (pilihan) {
            case 1:
                tampilkanDashboard();
                break;
            case 2:
                menuMataKuliah();
                break;
            case 3:
                tambahMateri();
                break;
            case 4:
                cariMateri();
                break;
            case 5:
                filterMateri();
                break;
            case 6:
                lihatDetailMateri();
                break;
            case 7:
                ubahMateri();
                break;
            case 8:
                hapusMateri();
                break;
            case 9:
                tambahCatatan();
                break;
            case 10:
                simpanSalinan();
                break;
            case 11:
                muatSalinan();
                break;
            case 0:
                return false;
            default:
                System.out.println("Menu tidak tersedia, coba lagi.");
        }
        return true;
    }

    private void tampilkanMenu() {
        System.out.println("\n========== MENU UTAMA ==========");
        System.out.println("1. Dashboard");
        System.out.println("2. Kelola Mata Kuliah");
        System.out.println("3. Tambah Materi");
        System.out.println("4. Cari Materi");
        System.out.println("5. Filter Materi");
        System.out.println("6. Lihat Detail Materi");
        System.out.println("7. Ubah Materi");
        System.out.println("8. Hapus Materi");
        System.out.println("9. Tambah Catatan Pribadi");
        System.out.println("10. Simpan salinan data");
        System.out.println("11. Muat salinan data");
        System.out.println("0. Keluar");
        System.out.println("================================");
    }

    private String bacaTeks(String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim();
    }

    private String bacaTeksWajib(String prompt) {
        String teks;
        do {
            teks = bacaTeks(prompt);
            if (teks.isEmpty()) {
                System.out.println("Input tidak boleh kosong.");
            }
        } while (teks.isEmpty());
        return teks;
    }

    private String bacaAtauLama(String label, String lama) {
        String teks = bacaTeks(label + " [" + lama + "]: ");
        return teks.isEmpty() ? lama : teks;
    }

    private int bacaAngka(String prompt) {
        while (true) {
            String teks = bacaTeks(prompt);
            try {
                return Integer.parseInt(teks);
            } catch (NumberFormatException e) {
                System.out.println("Input harus berupa angka.");
            }
        }
    }

    private void tampilkanDashboard() {
        System.out.println("\n----------- DASHBOARD -----------");
        System.out.println("Jumlah mata kuliah   : " + model.jumlahMataKuliah());
        System.out.println("Jumlah materi        : " + model.jumlahMateri());
        System.out.println("Materi terakhir ditambahkan:");

        List<Materi> terbaru = model.materiTerbaru(MateriModel.JUMLAH_TERBARU);
        if (terbaru.isEmpty()) {
            System.out.println("   (belum ada materi)");
        } else {
            for (Materi m : terbaru) {
                System.out.println("   " + m.ringkasanBaris());
            }
        }
    }

    // ---------------- 2. Kelola Mata Kuliah ----------------
    private void menuMataKuliah() {
        boolean kembali = false;
        while (!kembali) {
            System.out.println("\n--- Kelola Mata Kuliah ---");
            System.out.println("1. Tambah mata kuliah");
            System.out.println("2. Lihat daftar mata kuliah");
            System.out.println("3. Ubah mata kuliah");
            System.out.println("4. Hapus mata kuliah");
            System.out.println("0. Kembali");
            int pilih = bacaAngka("Pilih: ");

            switch (pilih) {
                case 1:
                    tambahMataKuliah();
                    break;
                case 2:
                    tampilkanDaftarMataKuliah();
                    break;
                case 3:
                    ubahMataKuliah();
                    break;
                case 4:
                    hapusMataKuliah();
                    break;
                case 0:
                    kembali = true;
                    break;
                default:
                    System.out.println("Pilihan tidak valid.");
            }
        }
    }

    private void tambahMataKuliah() {
        String kode = bacaTeksWajib("Kode mata kuliah : ");
        String nama = bacaTeksWajib("Nama mata kuliah : ");
        try {
            model.tambahMataKuliah(kode, nama);
            System.out.println("Mata kuliah berhasil ditambahkan.");
        } catch (ValidasiException e) {
            System.out.println(e.getMessage());
        }
    }

    private void ubahMataKuliah() {
        String kode = bacaTeksWajib("Kode mata kuliah yang diubah: ");
        MataKuliah mk = model.cariMataKuliah(kode);
        if (mk == null) {
            System.out.println("Mata kuliah tidak ditemukan.");
            return;
        }
        String namaBaru = bacaTeks("Nama baru (kosongkan jika tidak diubah): ");
        if (namaBaru.isEmpty()) {
            return;
        }
        try {
            model.ubahNamaMataKuliah(mk, namaBaru);
            System.out.println("Mata kuliah berhasil diubah.");
        } catch (ValidasiException e) {
            System.out.println(e.getMessage());
        }
    }

    private void hapusMataKuliah() {
        String kode = bacaTeksWajib("Kode mata kuliah yang dihapus: ");
        MataKuliah mk = model.cariMataKuliah(kode);
        if (mk == null) {
            System.out.println("Mata kuliah tidak ditemukan.");
            return;
        }
        String yakin = bacaTeks("Semua materi pada mata kuliah ini ikut terhapus. Lanjut? (y/n): ");
        if (yakin.equalsIgnoreCase("y")) {
            try {
                model.hapusMataKuliah(mk);
                System.out.println("Mata kuliah berhasil dihapus.");
            } catch (ValidasiException e) {
                System.out.println(e.getMessage());
            }
        } else {
            System.out.println("Penghapusan dibatalkan.");
        }
    }

    private boolean tampilkanDaftarMataKuliah() {
        List<MataKuliah> daftar = model.getDaftarMataKuliah();
        if (daftar.isEmpty()) {
            System.out.println("Belum ada mata kuliah.");
            return false;
        }
        System.out.println("Daftar Mata Kuliah:");
        for (int i = 0; i < daftar.size(); i++) {
            System.out.println((i + 1) + ". " + daftar.get(i));
        }
        return true;
    }

    // ---------------- 3. Tambah Materi ----------------
    private void tambahMateri() {
        if (!tampilkanDaftarMataKuliah()) {
            System.out.println("Tambahkan mata kuliah terlebih dahulu (menu 2).");
            return;
        }

        MataKuliah mk = model.cariMataKuliah(bacaTeksWajib("Masukkan kode mata kuliah: "));
        if (mk == null) {
            System.out.println("Mata kuliah tidak ditemukan.");
            return;
        }

        String judul = bacaTeksWajib("Judul materi      : ");
        int pertemuan;
        do {
            pertemuan = bacaAngka("Nomor pertemuan   : ");
            if (pertemuan < 1) System.out.println("Nomor pertemuan minimal 1.");
        } while (pertemuan < 1);
        String deskripsi = bacaTeks("Deskripsi         : ");

        System.out.println("Jenis sumber materi:");
        System.out.println("1. File di komputer (PDF, Word, dll)");
        System.out.println("2. Tautan (Google Drive / Vclass / lainnya)");
        int jenis = bacaAngka("Pilih jenis (1/2): ");

        try {
            Materi baru;
            if (jenis == 1) {
                String path = bacaTeksWajib("Lokasi file di komputer (mis. C:\\Kuliah\\PBO.pdf): ");
                baru = model.tambahMateriFile(mk, judul, String.valueOf(pertemuan),
                        deskripsi, new File(path));
            } else if (jenis == 2) {
                String platform = bacaTeksWajib("Platform (Google Drive/Vclass/dll): ");
                String url = bacaTeksWajib("URL tautan: ");
                baru = model.tambahMateriTautan(mk, judul, String.valueOf(pertemuan),
                        deskripsi, url, platform);
            } else {
                System.out.println("Jenis tidak valid. Penyimpanan dibatalkan.");
                return;
            }
            System.out.println("Materi berhasil disimpan dengan ID " + baru.getId() + ".");
        } catch (ValidasiException e) {
            System.out.println(e.getMessage() + " Penyimpanan dibatalkan.");
        } catch (IOException e) {
            System.out.println("Gagal menyimpan file: " + e.getMessage());
        }
    }

    // ---------------- 4. Cari Materi ----------------
    private void cariMateri() {
        String kata = bacaTeksWajib("Masukkan judul/kata kunci: ");
        tampilkanHasil(model.cariMateri(kata, null));
    }

    // ---------------- 5. Filter Materi ----------------
    private void filterMateri() {
        MataKuliah mk = null;
        String kode = bacaTeks("Kode mata kuliah (kosongkan untuk semua): ");
        if (!kode.isEmpty()) {
            mk = model.cariMataKuliah(kode);
            if (mk == null) {
                System.out.println("Mata kuliah tidak ditemukan.");
                return;
            }
        }
        int pert = bacaAngka("Nomor pertemuan (0 untuk semua): ");
        tampilkanHasil(model.filterMateri(mk, pert));
    }

    private void tampilkanHasil(List<Materi> hasil) {
        if (hasil.isEmpty()) {
            System.out.println("Materi tidak ditemukan.");
            return;
        }
        System.out.println("Ditemukan " + hasil.size() + " materi:");
        for (Materi m : hasil) {
            System.out.println(m.ringkasanBaris());
        }
    }

    // ---------------- 6. Detail Materi ----------------
    private void lihatDetailMateri() {
        int id = bacaAngka("Masukkan ID materi: ");
        Materi m = model.cariMateriById(id);
        if (m == null) {
            System.out.println("Materi tidak ditemukan.");
        } else {
            System.out.println("\n------- DETAIL MATERI -------");
            System.out.println(m.detailTeks());
        }
    }

    // ---------------- 7. Ubah Materi ----------------
    private void ubahMateri() {
        int id = bacaAngka("Masukkan ID materi yang diubah: ");
        Materi m = model.cariMateriById(id);
        if (m == null) {
            System.out.println("Materi tidak ditemukan.");
            return;
        }

        System.out.println("Kosongkan input jika tidak ingin mengubah.");
        String judul = bacaAtauLama("Judul baru", m.getJudul());
        String deskripsi = bacaAtauLama("Deskripsi baru", m.getDeskripsi());
        String pertemuan = bacaAtauLama("Pertemuan baru", String.valueOf(m.getNomorPertemuan()));

        // perilaku berbeda sesuai subclass
        String sumber = m.getSumber();
        String platform = "";
        File fileBaru = null;
        if (m instanceof MateriFile) {
            String lokasi = bacaTeks("File baru dari komputer (kosongkan jika tidak diganti): ");
            if (!lokasi.isEmpty()) {
                fileBaru = new File(lokasi);
            }
        } else if (m instanceof MateriTautan) {
            MateriTautan mt = (MateriTautan) m;
            sumber = bacaAtauLama("URL baru", mt.getUrl());
            platform = mt.getPlatform();
        }

        try {
            model.ubahMateri(m, m.getMataKuliah(), judul, pertemuan, deskripsi,
                    sumber, platform, fileBaru);
            System.out.println("Materi berhasil diperbarui.");
        } catch (ValidasiException e) {
            System.out.println(e.getMessage());
        } catch (IOException e) {
            System.out.println("Gagal menyimpan file: " + e.getMessage());
        }
    }

    // ---------------- 8. Hapus Materi ----------------
    private void hapusMateri() {
        int id = bacaAngka("Masukkan ID materi yang dihapus: ");
        Materi m = model.cariMateriById(id);
        if (m == null) {
            System.out.println("Materi tidak ditemukan.");
            return;
        }
        String yakin = bacaTeks("Hapus \"" + m.getJudul() + "\"? (y/n): ");
        if (yakin.equalsIgnoreCase("y")) {
            try {
                model.hapusMateri(m);
                System.out.println("Materi berhasil dihapus.");
            } catch (ValidasiException e) {
                System.out.println(e.getMessage());
            }
        } else {
            System.out.println("Penghapusan dibatalkan.");
        }
    }

    // ---------------- 9. Catatan Pribadi ----------------
    private void tambahCatatan() {
        int id = bacaAngka("Masukkan ID materi: ");
        Materi m = model.cariMateriById(id);
        if (m == null) {
            System.out.println("Materi tidak ditemukan.");
            return;
        }
        String catatan = bacaTeksWajib("Tulis catatan/ringkasan: ");
        try {
            model.tambahCatatan(m, catatan);
            System.out.println("Catatan berhasil ditambahkan.");
        } catch (ValidasiException e) {
            System.out.println(e.getMessage());
        }
    }

    // ---------------- 10 & 11. Simpan / muat salinan data ----------------
    private void simpanSalinan() {
        String path = bacaTeks("Nama file (kosongkan = " + NAMA_FILE_DEFAULT + "): ");
        if (path.isEmpty()) path = NAMA_FILE_DEFAULT;
        try {
            model.simpanSalinan(new File(path));
            System.out.println("Data berhasil disimpan ke " + path);
        } catch (IOException e) {
            System.out.println("Gagal menyimpan data: " + e.getMessage());
        }
    }

    private void muatSalinan() {
        String path = bacaTeks("Nama file (kosongkan = " + NAMA_FILE_DEFAULT + "): ");
        if (path.isEmpty()) path = NAMA_FILE_DEFAULT;
        File file = new File(path);
        if (!file.exists()) {
            System.out.println("File tidak ditemukan.");
            return;
        }
        try {
            System.out.println(model.muatSalinan(file));
        } catch (IOException e) {
            System.out.println("Gagal membaca data: " + e.getMessage());
        }
    }
}