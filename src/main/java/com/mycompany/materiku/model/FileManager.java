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
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

public class FileManager {

    public static final String NAMA_FOLDER = "arsip_file";

    private final Path folder;

    public FileManager() {
        this(Paths.get(NAMA_FOLDER));
    }

    /**
     * @param folder folder tempat salinan disimpan (dibuat otomatis jika belum ada)
     */
    public FileManager(Path folder) {
        this.folder = folder;
    }

    /**
     * @param sumber file asli yang akan disalin
     * @return lokasi salinan (memakai pemisah '/'), siap disimpan sebagai data materi
     * @throws IOException jika file tidak ada atau penyalinan gagal
     */
    public String salin(File sumber) throws IOException {
        if (sumber == null || !sumber.isFile()) {
            throw new IOException("File tidak ditemukan: " + (sumber == null ? "-" : sumber.getPath()));
        }
        Files.createDirectories(folder);
        String nama = UUID.randomUUID().toString().substring(0, 8) + "_" + sumber.getName();
        Path tujuan = folder.resolve(nama);
        Files.copy(sumber.toPath(), tujuan, StandardCopyOption.REPLACE_EXISTING);
        return tujuan.toString().replace('\\', '/');
    }

    /**
     * @param lokasi lokasi salinan; boleh null
     * @return {@code true} jika file benar-benar terhapus
     */
    public boolean hapusSalinan(String lokasi) {
        if (lokasi == null || lokasi.isEmpty()) return false;
        try {
            Path root = folder.toAbsolutePath().normalize();
            Path target = Paths.get(lokasi.replace('\\', '/')).toAbsolutePath().normalize();
            if (target.equals(root) || !target.startsWith(root)) return false;
            return Files.deleteIfExists(target);
        } catch (IOException | RuntimeException e) {
            return false; 
        }
    }
}