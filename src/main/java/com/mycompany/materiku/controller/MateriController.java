/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.materiku.controller;

/**
 *
 * @author ASUS
 */
import com.mycompany.materiku.model.MataKuliah;
import com.mycompany.materiku.model.Materi;
import com.mycompany.materiku.model.MateriModel;
import com.mycompany.materiku.model.ValidasiException;
import com.mycompany.materiku.view.MateriView;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javafx.application.HostServices;

/**
 * Controller: penghubung antara View dan Model.
 * Menerima aksi pengguna dari View (klik tombol, dll), meneruskannya ke Model,
 * lalu menampilkan hasilnya kembali lewat View.
 */
public class MateriController {

    private final MateriView view;
    private final MateriModel model;
    private final HostServices hostServices; // untuk membuka file / tautan

    /**
     * Membuat controller, memasang event handling pada komponen view, lalu menampilkan data awal dari model.
     *
     * @param view tampilan yang dikendalikan
     * @param model model data dan aturan aplikasi
     * @param hostServices layanan JavaFX untuk membuka file atau tautan di aplikasi bawaan komputer
     */
    public MateriController(MateriView view, MateriModel model, HostServices hostServices) {
        this.view = view;
        this.model = model;
        this.hostServices = hostServices;
        initController();
        refreshSemua();
    }

    // =========================================================
    //  MENGATUR EVENT HANDLING PADA KOMPONEN VIEW
    // =========================================================
    private void initController() {
        // ----- Dashboard -----
        view.getBtnSimpanSalinan().setOnAction(e -> simpanSalinan());
        view.getBtnMuatSalinan().setOnAction(e -> muatSalinan());

        // ----- Mata Kuliah -----
        view.getBtnTambahMk().setOnAction(e -> tambahMataKuliah());
        view.getBtnUbahMk().setOnAction(e -> ubahMataKuliah());
        view.getBtnHapusMk().setOnAction(e -> hapusMataKuliah());
        view.getTableMk().getSelectionModel().selectedItemProperty().addListener((obs, lama, baru) -> {
            if (baru != null) {
                view.getTfKode().setText(baru.getKode());
                view.getTfNamaMk().setText(baru.getNama());
            }
        });

        // ----- Materi: form -----
        view.getCbJenis().setOnAction(e -> view.gantiJenis());
        view.getBtnPilihFile().setOnAction(e -> pilihFile());
        view.getBtnSimpanMateri().setOnAction(e -> simpanMateri());
        view.getBtnUbahMateri().setOnAction(e -> ubahMateri());
        view.getBtnHapusMateri().setOnAction(e -> hapusMateri());
        view.getBtnBersihkan().setOnAction(e -> view.bersihkanForm());

        // ----- Materi: pencarian, tabel, catatan -----
        view.getTfCari().textProperty().addListener((obs, lama, baru) -> refreshTabelMateri());
        view.getCbFilterMk().setOnAction(e -> refreshTabelMateri());
        view.getBtnResetCari().setOnAction(e -> {
            view.getTfCari().clear();
            view.getCbFilterMk().setValue(null);
            refreshTabelMateri();
        });
        view.getTableMateri().getSelectionModel().selectedItemProperty()
                .addListener((obs, lama, m) -> pilihMateri(m));
        view.getBtnBuka().setOnAction(e -> bukaMateri());
        view.getBtnTambahCatatan().setOnAction(e -> tambahCatatan());
    }

    // =========================================================
    //  MEMPERBARUI TAMPILAN DARI DATA MODEL
    // =========================================================
    private void refreshSemua() {
        view.setDaftarMataKuliah(model.getDaftarMataKuliah());
        refreshTabelMateri();

        List<String> terbaru = new ArrayList<>();
        for (Materi m : model.materiTerbaru(MateriModel.JUMLAH_TERBARU)) {
            terbaru.add(m.getJudul() + "  (" + m.getMataKuliah().getNama()
                    + ", pertemuan " + m.getNomorPertemuan() + ")");
        }
        view.setDashboard(model.jumlahMataKuliah(), model.jumlahMateri(), terbaru);
    }

    private void refreshTabelMateri() {
        view.setDaftarMateri(model.cariMateri(view.getTfCari().getText(), view.getCbFilterMk().getValue()));
    }

    private Materi materiTerpilih() {
        return view.getTableMateri().getSelectionModel().getSelectedItem();
    }

    private void pilihMateri(Materi m) {
        if (m == null) {
            view.setCatatan(new ArrayList<>());
        } else {
            view.isiForm(m);
            view.setCatatan(m.getCatatan());
        }
    }

    // =========================================================
    //  MATA KULIAH
    // =========================================================
    private void tambahMataKuliah() {
        try {
            model.tambahMataKuliah(view.getTfKode().getText(), view.getTfNamaMk().getText());
            view.tampilInfo("Berhasil", "Mata kuliah berhasil ditambahkan.");
            view.getTfKode().clear();
            view.getTfNamaMk().clear();
            refreshSemua();
        } catch (ValidasiException e) {
            view.tampilValidasi(e);
        }
    }

    private void ubahMataKuliah() {
        try {
            model.ubahNamaMataKuliah(view.getTableMk().getSelectionModel().getSelectedItem(),
                    view.getTfNamaMk().getText());
            view.tampilInfo("Berhasil", "Nama mata kuliah berhasil diubah.");
            refreshSemua();
        } catch (ValidasiException e) {
            view.tampilValidasi(e);
        }
    }

    private void hapusMataKuliah() {
        MataKuliah mk = view.getTableMk().getSelectionModel().getSelectedItem();
        if (mk == null) {
            view.tampilPeringatan("Belum memilih", "Pilih mata kuliah pada tabel terlebih dahulu.");
            return;
        }
        if (view.konfirmasi("Hapus \"" + mk.getNama() + "\"? Semua materi di mata kuliah ini ikut terhapus.")) {
            try {
                model.hapusMataKuliah(mk);
            } catch (ValidasiException e) {
                view.tampilValidasi(e);
                return;
            }
            view.getTfKode().clear();
            view.getTfNamaMk().clear();
            view.bersihkanForm();
            refreshSemua();
        }
    }

    // =========================================================
    //  MATERI
    // =========================================================
    private void pilihFile() {
        File file = view.dialogPilihFile();
        if (file != null) {
            view.setFileTerpilih(file);
        }
    }

    private void simpanMateri() {
        try {
            Materi baru;
            if (view.isJenisFile()) {
                baru = model.tambahMateriFile(view.getCbMk().getValue(), view.getTfJudul().getText(),
                        view.getTfPertemuan().getText(), view.getTaDeskripsi().getText(),
                        view.getFileTerpilih());
            } else {
                baru = model.tambahMateriTautan(view.getCbMk().getValue(), view.getTfJudul().getText(),
                        view.getTfPertemuan().getText(), view.getTaDeskripsi().getText(),
                        view.getTfSumber().getText(), view.getTfPlatform().getText());
            }
            view.tampilInfo("Berhasil", "Materi disimpan dengan ID " + baru.getId() + ".");
            view.bersihkanForm();
            refreshSemua();
        } catch (ValidasiException e) {
            view.tampilValidasi(e);
        } catch (IOException e) {
            view.tampilError("Gagal menyimpan file", "File tidak dapat disimpan: " + e.getMessage());
        }
    }

    private void ubahMateri() {
        try {
            model.ubahMateri(materiTerpilih(), view.getCbMk().getValue(), view.getTfJudul().getText(),
                    view.getTfPertemuan().getText(), view.getTaDeskripsi().getText(),
                    view.getTfSumber().getText(), view.getTfPlatform().getText(),
                    view.getFileTerpilih());
            view.tampilInfo("Berhasil", "Materi berhasil diperbarui.");
            view.bersihkanForm();
            refreshSemua();
        } catch (ValidasiException e) {
            view.tampilValidasi(e);
        } catch (IOException e) {
            view.tampilError("Gagal menyimpan file", "File tidak dapat disimpan: " + e.getMessage());
        }
    }

    private void hapusMateri() {
        Materi m = materiTerpilih();
        if (m == null) {
            view.tampilPeringatan("Belum memilih", "Pilih materi pada tabel terlebih dahulu.");
            return;
        }
        if (view.konfirmasi("Hapus materi \"" + m.getJudul() + "\"?")) {
            try {
                model.hapusMateri(m);
            } catch (ValidasiException e) {
                view.tampilValidasi(e);
                return;
            }
            view.bersihkanForm();
            refreshSemua();
        }
    }

    private void tambahCatatan() {
        Materi m = materiTerpilih();
        try {
            model.tambahCatatan(m, view.getTfCatatan().getText());
            view.getTfCatatan().clear();
            view.setCatatan(m.getCatatan());
        } catch (ValidasiException e) {
            view.tampilValidasi(e);
        }
    }

    private void bukaMateri() {
        try {
            hostServices.showDocument(model.alamatUntukDibuka(materiTerpilih()));
        } catch (ValidasiException e) {
            view.tampilValidasi(e);
        }
    }

    // =========================================================
    //  SIMPAN / MUAT SALINAN DATA
    // =========================================================
    private void simpanSalinan() {
        File file = view.dialogSimpanSalinan();
        if (file == null) return; // dibatalkan
        try {
            model.simpanSalinan(file);
            view.tampilInfo("Berhasil", "Data disimpan ke:\n" + file.getAbsolutePath());
        } catch (IOException e) {
            view.tampilError("Gagal menyimpan", "File data tidak dapat ditulis: " + e.getMessage());
        }
    }

    private void muatSalinan() {
        File file = view.dialogMuatSalinan();
        if (file == null) return;
        try {
            String ringkasan = model.muatSalinan(file);
            refreshSemua();
            view.tampilInfo("Impor selesai", ringkasan);
        } catch (IOException e) {
            view.tampilError("Gagal membaca", "File data tidak dapat dibaca: " + e.getMessage());
        }
    }
}