/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.materiku;

/**
 *
 * @author ASUS
 */
import com.mycompany.materiku.model.MateriModel;
import com.mycompany.materiku.view.KonsolView;

public class MainKonsol {

    private MainKonsol() {
    }

    /**
     * @param args argumen baris perintah (tidak dipakai)
     */
    public static void main(String[] args) {
        new KonsolView(new MateriModel()).jalankan();
    }
}