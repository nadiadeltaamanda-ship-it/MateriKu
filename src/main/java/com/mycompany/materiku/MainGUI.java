/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.materiku;

/**
 *
 * @author ASUS
 */
import java.util.ArrayList;
import java.util.Optional;
import java.util.function.Function;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Tampilan GUI JavaFX untuk aplikasi MateriKu.
 * Memakai ulang class dari versi terminal:
 * MataKuliah, Materi, MateriFile, MateriTautan, dan ArsipMateri.
 */
public class MainGUI extends Application {

    private static final String JENIS_FILE = "File Lokal";
    private static final String JENIS_TAUTAN = "Tautan";

    static void main(String[] args) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public static void launch(String[] args) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    // objek pengelola data (sama seperti versi terminal)
    private final ArsipMateri arsip = new ArsipMateri();

    // ---------- komponen Dashboard ----------
    private final Label lblJumlahMk = new Label("0");
    private final Label lblJumlahMateri = new Label("0");
    private final ListView<String> lvTerbaru = new ListView<>();

    // ---------- komponen Mata Kuliah ----------
    private final TextField tfKode = new TextField();
    private final TextField tfNamaMk = new TextField();
    private final TableView<MataKuliah> tableMk = new TableView<>();

    // ---------- komponen Materi (form) ----------
    private final ComboBox<MataKuliah> cbMk = new ComboBox<>();
    private final TextField tfJudul = new TextField();
    private final TextField tfPertemuan = new TextField();
    private final TextArea taDeskripsi = new TextArea();
    private final ComboBox<String> cbJenis = new ComboBox<>();
    private final Label lblSumber = new Label("Lokasi file");
    private final TextField tfSumber = new TextField();
    private final TextField tfPlatform = new TextField();

    // ---------- komponen Materi (tabel, cari, catatan) ----------
    private final TextField tfCari = new TextField();
    private final ComboBox<MataKuliah> cbFilterMk = new ComboBox<>();
    private final TableView<Materi> tableMateri = new TableView<>();
    private final TextField tfCatatan = new TextField();
    private final ListView<String> lvCatatan = new ListView<>();

    // =========================================================
    //  TAHAP 1 : DESAIN ANTARMUKA
    // =========================================================
    @Override
    public void start(Stage stage) {
        Label judul = new Label("MateriKu - Arsip dan Pencarian Materi Kuliah");
        judul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        HBox header = new HBox(judul);
        header.setPadding(new Insets(12));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: #e8f0fe;");

        TabPane tabs = new TabPane(buatTabDashboard(), buatTabMataKuliah(), buatTabMateri());
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        BorderPane root = new BorderPane();
        root.setTop(header);
        root.setCenter(tabs);

        refreshSemua();

        stage.setTitle("MateriKu");
        stage.setScene(new Scene(root, 1100, 660));
        stage.show();
    }

    // ---------------- Tab Dashboard ----------------
    private Tab buatTabDashboard() {
        lvTerbaru.setPrefHeight(160);

        VBox box = new VBox(12,
                new HBox(8, new Label("Jumlah mata kuliah :"), lblJumlahMk),
                new HBox(8, new Label("Jumlah materi      :"), lblJumlahMateri),
                new Label("Materi yang terakhir ditambahkan:"),
                lvTerbaru);
        box.setPadding(new Insets(15));
        return new Tab("Dashboard", box);
    }

    // ---------------- Tab Mata Kuliah ----------------
    private Tab buatTabMataKuliah() {
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("Kode mata kuliah"), tfKode);
        form.addRow(1, new Label("Nama mata kuliah"), tfNamaMk);
        tfKode.setPromptText("contoh: PBO");
        tfNamaMk.setPromptText("contoh: Pemrograman Berorientasi Objek");
        tfNamaMk.setPrefWidth(320);

        Button btnTambah = new Button("Tambah");
        Button btnUbah = new Button("Ubah Nama");
        Button btnHapus = new Button("Hapus");
        btnTambah.setOnAction(e -> tambahMataKuliah());
        btnUbah.setOnAction(e -> ubahMataKuliah());
        btnHapus.setOnAction(e -> hapusMataKuliah());

        TableColumn<MataKuliah, String> cKode = new TableColumn<>("Kode");
        cKode.setPrefWidth(120);
        cKode.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getKode()));
        TableColumn<MataKuliah, String> cNama = new TableColumn<>("Nama Mata Kuliah");
        cNama.setPrefWidth(400);
        cNama.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNama()));
        tableMk.getColumns().add(cKode);
        tableMk.getColumns().add(cNama);

        tableMk.getSelectionModel().selectedItemProperty().addListener((obs, lama, baru) -> {
            if (baru != null) {
                tfKode.setText(baru.getKode());
                tfNamaMk.setText(baru.getNama());
            }
        });

        VBox box = new VBox(12, form, new HBox(8, btnTambah, btnUbah, btnHapus), tableMk);
        box.setPadding(new Insets(15));
        VBox.setVgrow(tableMk, Priority.ALWAYS);
        return new Tab("Mata Kuliah", box);
    }

    // ---------------- Tab Materi ----------------
    private Tab buatTabMateri() {
        // ----- form input (kiri) -----
        cbJenis.setItems(FXCollections.observableArrayList(JENIS_FILE, JENIS_TAUTAN));
        cbJenis.setValue(JENIS_FILE);
        cbJenis.setOnAction(e -> aturFormJenis());

        cbMk.setPromptText("Pilih mata kuliah");
        cbMk.setPrefWidth(250);
        tfJudul.setPromptText("Judul materi");
        tfPertemuan.setPromptText("Angka, contoh: 1");
        taDeskripsi.setPromptText("Deskripsi singkat");
        taDeskripsi.setPrefRowCount(3);
        taDeskripsi.setWrapText(true);
        tfPlatform.setPromptText("Google Drive / Vclass");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("Mata kuliah"), cbMk);
        form.addRow(1, new Label("Judul"), tfJudul);
        form.addRow(2, new Label("Pertemuan ke-"), tfPertemuan);
        form.addRow(3, new Label("Deskripsi"), taDeskripsi);
        form.addRow(4, new Label("Jenis sumber"), cbJenis);
        form.addRow(5, lblSumber, tfSumber);
        form.addRow(6, new Label("Platform"), tfPlatform);

        Button btnSimpan = new Button("Simpan");
        Button btnUbah = new Button("Ubah");
        Button btnHapus = new Button("Hapus");
        Button btnBersih = new Button("Bersihkan");
        // ----- TAHAP 2 : event handling dengan setOnAction -----
        btnSimpan.setOnAction(e -> simpanMateri());
        btnUbah.setOnAction(e -> ubahMateri());
        btnHapus.setOnAction(e -> hapusMateri());
        btnBersih.setOnAction(e -> bersihkanForm());

        VBox kiri = new VBox(12, new Label("Form Materi"), form,
                new HBox(8, btnSimpan, btnUbah, btnHapus, btnBersih));
        kiri.setPadding(new Insets(15));
        kiri.setPrefWidth(400);

        // ----- pencarian dan filter (kanan atas) -----
        tfCari.setPromptText("Cari judul atau kata kunci...");
        tfCari.setPrefWidth(280);
        tfCari.textProperty().addListener((obs, lama, baru) -> refreshTabelMateri());
        cbFilterMk.setPromptText("Semua mata kuliah");
        cbFilterMk.setOnAction(e -> refreshTabelMateri());
        Button btnReset = new Button("Reset");
        btnReset.setOnAction(e -> {
            tfCari.clear();
            cbFilterMk.setValue(null);
            refreshTabelMateri();
        });
        HBox barCari = new HBox(8, new Label("Cari:"), tfCari, cbFilterMk, btnReset);
        barCari.setAlignment(Pos.CENTER_LEFT);

        // ----- tabel materi -----
        tableMateri.getColumns().add(kolom("ID", 40, m -> String.valueOf(m.getId())));
        tableMateri.getColumns().add(kolom("Judul", 170, Materi::getJudul));
        tableMateri.getColumns().add(kolom("Mata Kuliah", 150, m -> m.getMataKuliah().getNama()));
        tableMateri.getColumns().add(kolom("Pert.", 50, m -> String.valueOf(m.getNomorPertemuan())));
        tableMateri.getColumns().add(kolom("Jenis", 110, Materi::getJenis));
        tableMateri.getColumns().add(kolom("Sumber", 160, Materi::getSumber));
        tableMateri.setPrefHeight(300);

        tableMateri.getSelectionModel().selectedItemProperty()
                .addListener((obs, lama, m) -> isiFormDariMateri(m));

        // ----- catatan pribadi -----
        tfCatatan.setPromptText("Tulis ringkasan atau poin penting...");
        HBox.setHgrow(tfCatatan, Priority.ALWAYS);
        Button btnCatatan = new Button("Tambah Catatan");
        btnCatatan.setOnAction(e -> tambahCatatan());
        lvCatatan.setPrefHeight(110);

        VBox kanan = new VBox(10, barCari, tableMateri,
                new Label("Catatan Pribadi (pilih materi pada tabel):"),
                lvCatatan, new HBox(8, tfCatatan, btnCatatan));
        kanan.setPadding(new Insets(15));
        HBox.setHgrow(kanan, Priority.ALWAYS);
        VBox.setVgrow(tableMateri, Priority.ALWAYS);

        aturFormJenis();
        return new Tab("Materi", new HBox(kiri, kanan));
    }

    private TableColumn<Materi, String> kolom(String nama, double lebar, Function<Materi, String> isi) {
        TableColumn<Materi, String> c = new TableColumn<>(nama);
        c.setPrefWidth(lebar);
        c.setCellValueFactory(d -> new SimpleStringProperty(isi.apply(d.getValue())));
        return c;
    }

    // =========================================================
    //  EVENT HANDLER : MATA KULIAH
    // =========================================================
    private void tambahMataKuliah() {
        String kode = tfKode.getText().trim();
        String nama = tfNamaMk.getText().trim();

        // TAHAP 3 : validasi
        if (kode.isEmpty() || nama.isEmpty()) {
            tampilAlert(Alert.AlertType.WARNING, "Data belum lengkap",
                    "Kode dan nama mata kuliah wajib diisi.");
            return;
        }
        if (arsip.tambahMataKuliah(new MataKuliah(kode, nama))) {
            tampilAlert(Alert.AlertType.INFORMATION, "Berhasil", "Mata kuliah berhasil ditambahkan.");
            tfKode.clear();
            tfNamaMk.clear();
            refreshSemua();
        } else {
            tampilAlert(Alert.AlertType.ERROR, "Kode sudah dipakai",
                    "Kode mata kuliah \"" + kode + "\" sudah ada.");
        }
    }

    private void ubahMataKuliah() {
        MataKuliah mk = tableMk.getSelectionModel().getSelectedItem();
        if (mk == null) {
            tampilAlert(Alert.AlertType.WARNING, "Belum memilih", "Pilih mata kuliah pada tabel terlebih dahulu.");
            return;
        }
        String namaBaru = tfNamaMk.getText().trim();
        if (namaBaru.isEmpty()) {
            tampilAlert(Alert.AlertType.WARNING, "Data belum lengkap", "Nama mata kuliah tidak boleh kosong.");
            return;
        }
        mk.setNama(namaBaru);
        tampilAlert(Alert.AlertType.INFORMATION, "Berhasil", "Nama mata kuliah berhasil diubah.");
        refreshSemua();
    }

    private void hapusMataKuliah() {
        MataKuliah mk = tableMk.getSelectionModel().getSelectedItem();
        if (mk == null) {
            tampilAlert(Alert.AlertType.WARNING, "Belum memilih", "Pilih mata kuliah pada tabel terlebih dahulu.");
            return;
        }
        if (konfirmasi("Hapus \"" + mk.getNama() + "\"? Semua materi di mata kuliah ini ikut terhapus.")) {
            arsip.hapusMataKuliah(mk.getKode());
            tfKode.clear();
            tfNamaMk.clear();
            bersihkanForm();
            refreshSemua();
        }
    }

    // =========================================================
    //  EVENT HANDLER : MATERI
    // =========================================================
    private void simpanMateri() {
        if (!formValid()) return;
        int pertemuan = bacaPertemuan();
        if (pertemuan < 0) return;

        MataKuliah mk = cbMk.getValue();
        String judul = tfJudul.getText().trim();
        String deskripsi = taDeskripsi.getText().trim();
        String sumber = tfSumber.getText().trim();

        Materi baru;
        if (JENIS_FILE.equals(cbJenis.getValue())) {
            baru = new MateriFile(arsip.buatId(), judul, deskripsi, pertemuan, mk, sumber);
        } else {
            baru = new MateriTautan(arsip.buatId(), judul, deskripsi, pertemuan, mk,
                    sumber, tfPlatform.getText().trim());
        }
        arsip.tambahMateri(baru);

        tampilAlert(Alert.AlertType.INFORMATION, "Berhasil",
                "Materi disimpan dengan ID " + baru.getId() + ".");
        bersihkanForm();
        refreshSemua();
    }

    private void ubahMateri() {
        Materi m = tableMateri.getSelectionModel().getSelectedItem();
        if (m == null) {
            tampilAlert(Alert.AlertType.WARNING, "Belum memilih", "Pilih materi pada tabel terlebih dahulu.");
            return;
        }
        if (!formValid()) return;
        int pertemuan = bacaPertemuan();
        if (pertemuan < 0) return;

        // memakai setter (encapsulation)
        m.setMataKuliah(cbMk.getValue());
        m.setJudul(tfJudul.getText().trim());
        m.setDeskripsi(taDeskripsi.getText().trim());
        m.setNomorPertemuan(pertemuan);

        if (m instanceof MateriFile) {
            ((MateriFile) m).setLokasiFile(tfSumber.getText().trim());
        } else if (m instanceof MateriTautan) {
            MateriTautan mt = (MateriTautan) m;
            mt.setUrl(tfSumber.getText().trim());
            mt.setPlatform(tfPlatform.getText().trim());
        }

        tampilAlert(Alert.AlertType.INFORMATION, "Berhasil", "Materi berhasil diperbarui.");
        bersihkanForm();
        refreshSemua();
    }

    private void hapusMateri() {
        Materi m = tableMateri.getSelectionModel().getSelectedItem();
        if (m == null) {
            tampilAlert(Alert.AlertType.WARNING, "Belum memilih", "Pilih materi pada tabel terlebih dahulu.");
            return;
        }
        if (konfirmasi("Hapus materi \"" + m.getJudul() + "\"?")) {
            arsip.hapusMateri(m.getId());
            bersihkanForm();
            refreshSemua();
        }
    }

    private void tambahCatatan() {
        Materi m = tableMateri.getSelectionModel().getSelectedItem();
        if (m == null) {
            tampilAlert(Alert.AlertType.WARNING, "Belum memilih", "Pilih materi pada tabel terlebih dahulu.");
            return;
        }
        String catatan = tfCatatan.getText().trim();
        if (catatan.isEmpty()) {
            tampilAlert(Alert.AlertType.WARNING, "Catatan kosong", "Tulis catatan terlebih dahulu.");
            return;
        }
        m.tambahCatatan(catatan);
        tfCatatan.clear();
        lvCatatan.setItems(FXCollections.observableArrayList(m.getCatatan()));
    }

    // =========================================================
    //  VALIDASI (TAHAP 3)
    // =========================================================
    private boolean formValid() {
        boolean tautan = JENIS_TAUTAN.equals(cbJenis.getValue());

        if (cbMk.getValue() == null) {
            tampilAlert(Alert.AlertType.WARNING, "Data belum lengkap", "Pilih mata kuliah terlebih dahulu.");
            return false;
        }
        if (tfJudul.getText().trim().isEmpty()) {
            tampilAlert(Alert.AlertType.WARNING, "Data belum lengkap", "Judul materi wajib diisi.");
            return false;
        }
        if (tfPertemuan.getText().trim().isEmpty()) {
            tampilAlert(Alert.AlertType.WARNING, "Data belum lengkap", "Nomor pertemuan wajib diisi.");
            return false;
        }
        if (tfSumber.getText().trim().isEmpty()) {
            tampilAlert(Alert.AlertType.WARNING, "Data belum lengkap",
                    tautan ? "URL tautan wajib diisi." : "Lokasi file wajib diisi.");
            return false;
        }
        if (tautan && tfPlatform.getText().trim().isEmpty()) {
            tampilAlert(Alert.AlertType.WARNING, "Data belum lengkap", "Platform wajib diisi.");
            return false;
        }
        return true;
    }

    // mengembalikan -1 jika tidak valid
    private int bacaPertemuan() {
        try {
            int n = Integer.parseInt(tfPertemuan.getText().trim());
            if (n < 1) {
                tampilAlert(Alert.AlertType.WARNING, "Nomor tidak valid", "Nomor pertemuan minimal 1.");
                return -1;
            }
            return n;
        } catch (NumberFormatException e) {
            tampilAlert(Alert.AlertType.ERROR, "Format salah", "Nomor pertemuan harus berupa angka.");
            return -1;
        }
    }

    // =========================================================
    //  BANTUAN TAMPILAN
    // =========================================================
    private void aturFormJenis() {
        boolean file = JENIS_FILE.equals(cbJenis.getValue());
        lblSumber.setText(file ? "Lokasi file" : "URL tautan");
        tfSumber.setPromptText(file ? "contoh: C:\\Kuliah\\PBO\\pertemuan1.pdf" : "https://...");
        tfPlatform.setDisable(file);
        if (file) tfPlatform.clear();
    }

    private void isiFormDariMateri(Materi m) {
        if (m == null) {
            lvCatatan.setItems(FXCollections.observableArrayList());
            return;
        }
        cbMk.setValue(m.getMataKuliah());
        tfJudul.setText(m.getJudul());
        tfPertemuan.setText(String.valueOf(m.getNomorPertemuan()));
        taDeskripsi.setText(m.getDeskripsi());

        if (m instanceof MateriFile) {
            cbJenis.setValue(JENIS_FILE);
            tfSumber.setText(((MateriFile) m).getLokasiFile());
            tfPlatform.clear();
        } else if (m instanceof MateriTautan) {
            MateriTautan mt = (MateriTautan) m;
            cbJenis.setValue(JENIS_TAUTAN);
            tfSumber.setText(mt.getUrl());
            tfPlatform.setText(mt.getPlatform());
        }
        aturFormJenis();
        if (m instanceof MateriTautan) {
            tfPlatform.setText(((MateriTautan) m).getPlatform());
        }
        cbJenis.setDisable(true); // jenis materi tidak bisa diganti saat mengubah

        lvCatatan.setItems(FXCollections.observableArrayList(m.getCatatan()));
    }

    private void bersihkanForm() {
        tableMateri.getSelectionModel().clearSelection();
        cbMk.setValue(null);
        tfJudul.clear();
        tfPertemuan.clear();
        taDeskripsi.clear();
        tfSumber.clear();
        tfPlatform.clear();
        tfCatatan.clear();
        cbJenis.setDisable(false);
        cbJenis.setValue(JENIS_FILE);
        aturFormJenis();
    }

    private void refreshSemua() {
        refreshMataKuliah();
        refreshTabelMateri();
        refreshDashboard();
    }

    private void refreshMataKuliah() {
        MataKuliah pilihForm = cbMk.getValue();
        MataKuliah pilihFilter = cbFilterMk.getValue();

        cbMk.setItems(FXCollections.observableArrayList(arsip.getDaftarMataKuliah()));
        cbFilterMk.setItems(FXCollections.observableArrayList(arsip.getDaftarMataKuliah()));
        tableMk.setItems(FXCollections.observableArrayList(arsip.getDaftarMataKuliah()));

        if (pilihForm != null && arsip.getDaftarMataKuliah().contains(pilihForm)) {
            cbMk.setValue(pilihForm);
        }
        if (pilihFilter != null && arsip.getDaftarMataKuliah().contains(pilihFilter)) {
            cbFilterMk.setValue(pilihFilter);
        }
    }

    private void refreshTabelMateri() {
        String kata = tfCari.getText().trim();
        MataKuliah mk = cbFilterMk.getValue();

        ArrayList<Materi> hasil = new ArrayList<>();
        for (Materi m : arsip.getDaftarMateri()) {
            boolean cocokKata = kata.isEmpty() || m.cocokDenganKataKunci(kata);
            boolean cocokMk = (mk == null) || (m.getMataKuliah() == mk);
            if (cocokKata && cocokMk) {
                hasil.add(m);
            }
        }
        tableMateri.setItems(FXCollections.observableArrayList(hasil));
        tableMateri.refresh();
    }

    private void refreshDashboard() {
        lblJumlahMk.setText(String.valueOf(arsip.getDaftarMataKuliah().size()));
        lblJumlahMateri.setText(String.valueOf(arsip.getDaftarMateri().size()));

        ArrayList<String> terbaru = new ArrayList<>();
        ArrayList<Materi> semua = arsip.getDaftarMateri();
        int batas = Math.max(0, semua.size() - 3);
        for (int i = semua.size() - 1; i >= batas; i--) {
            Materi m = semua.get(i);
            terbaru.add(m.getJudul() + "  (" + m.getMataKuliah().getNama()
                    + ", pertemuan " + m.getNomorPertemuan() + ")");
        }
        lvTerbaru.setItems(FXCollections.observableArrayList(terbaru));
    }

    private void tampilAlert(Alert.AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    private boolean konfirmasi(String pesan) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, pesan, ButtonType.OK, ButtonType.CANCEL);
        alert.setTitle("Konfirmasi");
        alert.setHeaderText(null);
        Optional<ButtonType> hasil = alert.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }
}