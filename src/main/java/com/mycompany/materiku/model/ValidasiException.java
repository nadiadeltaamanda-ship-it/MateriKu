/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.materiku.model;

/**
 *
 * @author ASUS
 */
public class ValidasiException extends Exception {

    private static final long serialVersionUID = 1L;

    private final String judul;

    private final boolean galat;

    /**
     * @param judul judul singkat untuk dialog
     * @param pesan penjelasan untuk pengguna
     */
    public ValidasiException(String judul, String pesan) {
        this(judul, pesan, false);
    }

    /**
     * @param judul judul singkat untuk dialog
     * @param pesan penjelasan untuk pengguna
     * @param galat {@code true} jika kesalahan serius (ditampilkan sebagai ERROR),
     *              {@code false} jika hanya peringatan
     */
    public ValidasiException(String judul, String pesan, boolean galat) {
        super(pesan);
        this.judul = judul;
        this.galat = galat;
    }

    /**
     * @return judul singkat
     */
    public String getJudul() { return judul; }

    /**
     * @return {@code true} jika kesalahan serius, {@code false} jika peringatan
     */
    public boolean isGalat() { return galat; }
}
