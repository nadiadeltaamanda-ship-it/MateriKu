/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.materiku;

/**
 *
 * @author ASUS
 */
import com.mycompany.materiku.model.FileManager;
import com.mycompany.materiku.model.CsvManager;
import com.mycompany.materiku.model.ArsipMateri;
import com.mycompany.materiku.model.MataKuliah;
import com.mycompany.materiku.model.MateriTautan;
import com.mycompany.materiku.model.MateriFile;
import com.mycompany.materiku.model.Materi;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner input = new Scanner(System.in);
    private static final ArsipMateri arsip = new ArsipMateri();

    public static void main(String[] args) {
        boolean jalan = true;

        System.out.println("=====================================");
        System.out.println("   MateriKu - Arsip Materi Kuliah    ");
        System.out.println("=====================================");

        while (jalan) {
            tampilkanMenu();
            int pilihan = bacaAngka("Pilih menu: ");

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
                    eksporCsv();
                    break;
                case 11:
                    imporCsv();
                    break;
                case 0:
                    jalan = false;
                    System.out.println("Terima kasih telah menggunakan MateriKu!");
                    break;
                default:
                    System.out.println("Menu tidak tersedia, coba lagi.");
            }
        }
        input.close();
    }

    private static void tampilkanMenu() {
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

    private static String bacaTeks(String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim();
    }

    private static String bacaTeksWajib(String prompt) {
        String teks;
        do {
            teks = bacaTeks(prompt);
            if (teks.isEmpty()) {
                System.out.println("Input tidak boleh kosong.");
            }
        } while (teks.isEmpty());
        return teks;
    }

    private static int bacaAngka(String prompt) {
        while (true) {
            String teks = bacaTeks(prompt);
            try {
                return Integer.parseInt(teks);
            } catch (NumberFormatException e) {
                System.out.println("Input harus berupa angka.");
            }
        }
    }


    private static void tampilkanDashboard() {
        System.out.println("\n----------- DASHBOARD -----------");
        System.out.println("Jumlah mata kuliah   : " + arsip.getDaftarMataKuliah().size());
        System.out.println("Jumlah materi        : " + arsip.getDaftarMateri().size());
        System.out.println("Materi terakhir ditambahkan:");

        List<Materi> semua = (List<Materi>) arsip.getDaftarMateri();
        if (semua.isEmpty()) {
            System.out.println("   (belum ada materi)");
        } else {
            int mulai = Math.max(0, semua.size() - 3);
            for (int i = semua.size() - 1; i >= mulai; i--) {
                System.out.print("   ");
                semua.get(i).tampilkanBaris();
            }
        }
    }


    private static void menuMataKuliah() {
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
                case 1: {
                    String kode = bacaTeksWajib("Kode mata kuliah : ");
                    String nama;
                    do {
                        nama = bacaTeksWajib("Nama mata kuliah : ");
                        if (!MataKuliah.namaValid(nama)) {
                            System.out.println("Nama mata kuliah tidak boleh berupa angka saja.");
                        }
                    } while (!MataKuliah.namaValid(nama));
                    if (arsip.tambahMataKuliah(new MataKuliah(kode, nama))) {
                        System.out.println("Mata kuliah berhasil ditambahkan.");
                    } else {
                        System.out.println("Kode mata kuliah sudah digunakan.");
                    }
                    break;
                }
                case 2:
                    tampilkanDaftarMataKuliah();
                    break;
                case 3: {
                    String kode = bacaTeksWajib("Kode mata kuliah yang diubah: ");
                    MataKuliah mk = arsip.cariMataKuliah(kode);
                    if (mk == null) {
                        System.out.println("Mata kuliah tidak ditemukan.");
                    } else {
                        String namaBaru = bacaTeks("Nama baru (kosongkan jika tidak diubah): ");
                        if (!namaBaru.isEmpty() && !MataKuliah.namaValid(namaBaru)) {
                            System.out.println("Nama mata kuliah tidak boleh berupa angka saja.");
                        } else if (!namaBaru.isEmpty()) {
                            mk.setNama(namaBaru);
                            arsip.perbaruiMataKuliah(mk);
                            System.out.println("Mata kuliah berhasil diubah.");
                        }
                    }
                    break;
                }
                case 4: {
                    String kode = bacaTeksWajib("Kode mata kuliah yang dihapus: ");
                    String yakin = bacaTeks("Semua materi pada mata kuliah ini ikut terhapus. Lanjut? (y/n): ");
                    if (yakin.equalsIgnoreCase("y")) {
                        if (arsip.hapusMataKuliah(kode)) {
                            System.out.println("Mata kuliah berhasil dihapus.");
                        } else {
                            System.out.println("Mata kuliah tidak ditemukan.");
                        }
                    } else {
                        System.out.println("Penghapusan dibatalkan.");
                    }
                    break;
                }
                case 0:
                    kembali = true;
                    break;
                default:
                    System.out.println("Pilihan tidak valid.");
            }
        }
    }

    private static boolean tampilkanDaftarMataKuliah() {
        List<MataKuliah> daftar = arsip.getDaftarMataKuliah();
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


    private static void tambahMateri() {
        if (!tampilkanDaftarMataKuliah()) {
            System.out.println("Tambahkan mata kuliah terlebih dahulu (menu 2).");
            return;
        }

        MataKuliah mk = arsip.cariMataKuliah(bacaTeksWajib("Masukkan kode mata kuliah: "));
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
        System.out.println("1. File di komputer");
        System.out.println("2. Tautan (Google Drive / Vclass / lainnya)");
        int jenis = bacaAngka("Pilih jenis (1/2): ");

        Materi baru;
        if (jenis == 1) {
            String path = bacaTeksWajib("Lokasi file di komputer (mis. C:\\Kuliah\\PBO.pdf): ");
            java.io.File berkas = new java.io.File(path);
            if (!berkas.isFile()) {
                System.out.println("File tidak ditemukan. Penyimpanan dibatalkan.");
                return;
            }
            String lokasi;
            try {
            FileManager fileManager = new FileManager();
            lokasi = fileManager.salin(berkas);
            } catch (java.io.IOException e) {
                System.out.println("Gagal menyimpan file: " + e.getMessage());
                return;
            }
            baru = new MateriFile(arsip.buatId(), judul, deskripsi, pertemuan, mk, lokasi);
        } else if (jenis == 2) {
            String platform = bacaTeksWajib("Platform (Google Drive/Vclass/dll): ");
            String url = bacaTeksWajib("URL tautan: ");
            baru = new MateriTautan(arsip.buatId(), judul, deskripsi, pertemuan, mk, url, platform);
        } else {
            System.out.println("Jenis tidak valid. Penyimpanan dibatalkan.");
            return;
        }

        arsip.tambahMateri(baru);
        System.out.println("Materi berhasil disimpan dengan ID " + baru.getId() + ".");
    }


    private static void cariMateri() {
        String kata = bacaTeksWajib("Masukkan judul/kata kunci: ");
        List<Materi> hasil = (List<Materi>) arsip.cariMateri(kata);
        tampilkanHasil(hasil);
    }


    private static void filterMateri() {
        MataKuliah mk = null;
        String kode = bacaTeks("Kode mata kuliah (kosongkan untuk semua): ");
        if (!kode.isEmpty()) {
            mk = arsip.cariMataKuliah(kode);
            if (mk == null) {
                System.out.println("Mata kuliah tidak ditemukan.");
                return;
            }
        }
        int pert = bacaAngka("Nomor pertemuan (0 untuk semua): ");
        tampilkanHasil((List<Materi>) arsip.filterMateri(mk, pert));
    }

    private static void tampilkanHasil(List<Materi> hasil) {
        if (hasil.isEmpty()) {
            System.out.println("Materi tidak ditemukan.");
            return;
        }
        System.out.println("Ditemukan " + hasil.size() + " materi:");
        for (Materi m : hasil) {
            m.tampilkanBaris();
        }
    }


    private static void lihatDetailMateri() {
        int id = bacaAngka("Masukkan ID materi: ");
        Materi m = arsip.cariMateriById(id);
        if (m == null) {
            System.out.println("Materi tidak ditemukan.");
        } else {
            System.out.println("\n------- DETAIL MATERI -------");
            m.tampilkanDetail();
        }
    }

    
    private static void ubahMateri() {
        int id = bacaAngka("Masukkan ID materi yang diubah: ");
        Materi m = arsip.cariMateriById(id);
        if (m == null) {
            System.out.println("Materi tidak ditemukan.");
            return;
        }

        System.out.println("Kosongkan input jika tidak ingin mengubah.");

        String judul = bacaTeks("Judul baru     [" + m.getJudul() + "]: ");
        if (!judul.isEmpty()) m.setJudul(judul);

        String deskripsi = bacaTeks("Deskripsi baru [" + m.getDeskripsi() + "]: ");
        if (!deskripsi.isEmpty()) m.setDeskripsi(deskripsi);

        String pert = bacaTeks("Pertemuan baru [" + m.getNomorPertemuan() + "]: ");
        if (!pert.isEmpty()) {
            try {
                int n = Integer.parseInt(pert);
                if (n >= 1) m.setNomorPertemuan(n);
                else System.out.println("Nomor pertemuan tidak valid, tidak diubah.");
            } catch (NumberFormatException e) {
                System.out.println("Bukan angka, nomor pertemuan tidak diubah.");
            }
        }


        if (m instanceof MateriFile) {
            MateriFile mf = (MateriFile) m;
            String lokasi = bacaTeks("File baru dari komputer (kosongkan jika tidak diganti): ");
            if (!lokasi.isEmpty()) {
                java.io.File berkas = new java.io.File(lokasi);
                if (!berkas.isFile()) {
                    System.out.println("File tidak ditemukan, file tidak diganti.");
                } else {
                    try {
                        FileManager fileManager = new FileManager();

                        String lama = mf.getLokasiFile();
                        mf.setLokasiFile(fileManager.salin(berkas));
                        fileManager.hapusSalinan(lama);

                    } catch (java.io.IOException e) {
                        System.out.println("Gagal menyimpan file: " + e.getMessage());
                    }
                }
            }
        } else if (m instanceof MateriTautan) {
            MateriTautan mt = (MateriTautan) m;
            String url = bacaTeks("URL baru [" + mt.getUrl() + "]: ");
            if (!url.isEmpty()) mt.setUrl(url);
        }

        arsip.perbaruiMateri(m);
        System.out.println("Materi berhasil diperbarui.");
    }


    private static void hapusMateri() {
        int id = bacaAngka("Masukkan ID materi yang dihapus: ");
        Materi m = arsip.cariMateriById(id);
        if (m == null) {
            System.out.println("Materi tidak ditemukan.");
            return;
        }
        String yakin = bacaTeks("Hapus \"" + m.getJudul() + "\"? (y/n): ");
        if (yakin.equalsIgnoreCase("y")) {
            arsip.hapusMateri(id);
            System.out.println("Materi berhasil dihapus.");
        } else {
            System.out.println("Penghapusan dibatalkan.");
        }
    }


    private static void tambahCatatan() {
        int id = bacaAngka("Masukkan ID materi: ");
        Materi m = arsip.cariMateriById(id);
        if (m == null) {
            System.out.println("Materi tidak ditemukan.");
            return;
        }
        String catatan = bacaTeksWajib("Tulis catatan/ringkasan: ");
        arsip.tambahCatatan(m, catatan);
        System.out.println("Catatan berhasil ditambahkan.");
    }

    private static void eksporCsv() {
        String path = bacaTeks("Nama file (kosongkan = materiku_data.mku): ");
        if (path.isEmpty()) path = "materiku_data.mku";
        try {
            CsvManager.ekspor(arsip, new java.io.File(path));
            System.out.println("Data berhasil disimpan ke " + path);
        } catch (java.io.IOException e) {
            System.out.println("Gagal menyimpan data: " + e.getMessage());
        }
    }

    private static void imporCsv() {
        String path = bacaTeks("Nama file (kosongkan = materiku_data.mku): ");
        if (path.isEmpty()) path = "materiku_data.mku";
        java.io.File file = new java.io.File(path);
        if (!file.exists()) {
            System.out.println("File tidak ditemukan.");
            return;
        }
        try {
            System.out.println(CsvManager.impor(arsip, file));
        } catch (java.io.IOException e) {
            System.out.println("Gagal membaca data: " + e.getMessage());
        }
    }
}