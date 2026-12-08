/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.materiku.model;

import com.mycompany.materiku.model.ArsipMateri;
import com.mycompany.materiku.model.MataKuliah;
import com.mycompany.materiku.model.MateriTautan;
import com.mycompany.materiku.model.MateriFile;
import com.mycompany.materiku.model.Materi;
import java.io.File;

/**
 *
 * @author ASUS
 */
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;


public class CsvManager {

    private static final String HEADER =
            "tipe,kode_mk,nama_mk,judul,deskripsi,nomor_pertemuan,jenis,sumber,platform,catatan";
    private static final String PEMISAH_CATATAN = " || ";

    private CsvManager() {
    }

    public static void ekspor(ArsipMateri arsip, File file) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            w.write('\uFEFF'); 
            w.write(HEADER);
            w.newLine();

            for (MataKuliah mk : arsip.getDaftarMataKuliah()) {
                tulisBaris(w, "MK", mk.getKode(), mk.getNama(), "", "", "", "", "", "", "");
            }

            for (Materi m : arsip.getDaftarMateri()) {
                boolean tautan = m instanceof MateriTautan;
                String platform = tautan ? ((MateriTautan) m).getPlatform() : "";
                tulisBaris(w, "MATERI",
                        m.getMataKuliah().getKode(),
                        m.getMataKuliah().getNama(),
                        m.getJudul(),
                        m.getDeskripsi(),
                        String.valueOf(m.getNomorPertemuan()),
                        tautan ? "TAUTAN" : "FILE",
                        m.getSumber(),
                        platform,
                        String.join(PEMISAH_CATATAN, m.getCatatan()));
            }
        }
    }

    private static void tulisBaris(BufferedWriter w, String... kolom) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < kolom.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(kutip(kolom[i]));
        }
        w.write(sb.toString());
        w.newLine();
    }

    private static String kutip(String teks) {
        String isi = (teks == null) ? "" : teks;
        return "\"" + isi.replace("\"", "\"\"") + "\"";
    }

    public static String impor(ArsipMateri arsip, File file) throws IOException {
        String teks = Files.readString(file.toPath(), StandardCharsets.UTF_8);
        if (teks.startsWith("\uFEFF")) {
            teks = teks.substring(1);
        }

        int mkBaru = 0;
        int materiBaru = 0;
        int dilewati = 0;

        for (List<String> baris : parse(teks)) {
            String tipe = ambil(baris, 0).trim();
            if (tipe.isEmpty() || tipe.equalsIgnoreCase("tipe")) {
                continue; 
            }

            if (tipe.equalsIgnoreCase("MK")) {
                String kode = ambil(baris, 1).trim();
                String nama = ambil(baris, 2).trim();
                if (kode.isEmpty() || !MataKuliah.namaValid(nama)) {
                    dilewati++;
                } else if (arsip.tambahMataKuliah(new MataKuliah(kode, nama))) {
                    mkBaru++;
                } else {
                    dilewati++; 
                }

            } else if (tipe.equalsIgnoreCase("MATERI")) {
                if (imporMateri(arsip, baris)) {
                    materiBaru++;
                } else {
                    dilewati++;
                }
            } else {
                dilewati++;
            }
        }

        return mkBaru + " mata kuliah dan " + materiBaru + " materi berhasil diimpor, "
                + dilewati + " baris dilewati (kosong, tidak valid, atau sudah ada).";
    }

    private static boolean imporMateri(ArsipMateri arsip, List<String> baris) {
        MataKuliah mk = arsip.cariMataKuliah(ambil(baris, 1).trim());
        String judul = ambil(baris, 3).trim();
        String deskripsi = ambil(baris, 4).trim();
        String sumber = ambil(baris, 7).trim();
        String platform = ambil(baris, 8).trim();

        if (mk == null || judul.isEmpty() || sumber.isEmpty()) {
            return false;
        }

        int pertemuan;
        try {
            pertemuan = Integer.parseInt(ambil(baris, 5).trim());
        } catch (NumberFormatException e) {
            return false;
        }
        if (pertemuan < 1) {
            return false;
        }

        for (Materi m : arsip.getDaftarMateri()) {
            if (m.getMataKuliah() == mk && m.getNomorPertemuan() == pertemuan
                    && m.getJudul().equalsIgnoreCase(judul)) {
                return false;
            }
        }

        Materi baru;
        if (ambil(baris, 6).trim().equalsIgnoreCase("TAUTAN")) {
            baru = new MateriTautan(arsip.buatId(), judul, deskripsi, pertemuan, mk, sumber,
                    platform.isEmpty() ? "Lainnya" : platform);
        } else {
            baru = new MateriFile(arsip.buatId(), judul, deskripsi, pertemuan, mk, sumber);
        }
        arsip.tambahMateri(baru);

        for (String catatan : ambil(baris, 9).split("\\s*\\|\\|\\s*")) {
            if (!catatan.trim().isEmpty()) {
                arsip.tambahCatatan(baru, catatan.trim());
            }
        }
        return true;
    }

    private static String ambil(List<String> baris, int indeks) {
        return indeks < baris.size() ? baris.get(indeks) : "";
    }

    static List<List<String>> parse(String teks) {
        List<List<String>> hasil = new ArrayList<>();
        List<String> baris = new ArrayList<>();
        StringBuilder sel = new StringBuilder();
        boolean dalamKutip = false;

        for (int i = 0; i < teks.length(); i++) {
            char c = teks.charAt(i);
            if (dalamKutip) {
                if (c == '"') {
                    if (i + 1 < teks.length() && teks.charAt(i + 1) == '"') {
                        sel.append('"');
                        i++;
                    } else {
                        dalamKutip = false;
                    }
                } else {
                    sel.append(c);
                }
            } else if (c == '"') {
                dalamKutip = true;
            } else if (c == ',') {
                baris.add(sel.toString());
                sel.setLength(0);
            } else if (c == '\n' || c == '\r') {
                if (c == '\r' && i + 1 < teks.length() && teks.charAt(i + 1) == '\n') {
                    i++;
                }
                baris.add(sel.toString());
                sel.setLength(0);
                hasil.add(baris);
                baris = new ArrayList<>();
            } else {
                sel.append(c);
            }
        }
        if (sel.length() > 0 || !baris.isEmpty()) {
            baris.add(sel.toString());
            hasil.add(baris);
        }
        return hasil;
    }
}
