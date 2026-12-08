/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.materiku.view;

/**
 *
 * @author ASUS
 */
import com.mycompany.materiku.model.MataKuliah;
import com.mycompany.materiku.model.Materi;
import com.mycompany.materiku.model.MateriFile;
import com.mycompany.materiku.model.MateriTautan;
import com.mycompany.materiku.model.ValidasiException;
import java.io.File;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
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
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class MateriView {

    public static final String JENIS_FILE = "File (PDF, Word, dll)";
    public static final String JENIS_TAUTAN = "Tautan";

    private final BorderPane layoutUtama = new BorderPane();
    private Stage jendela;
    private File fileTerpilih;

    private final Label lblJumlahMk = new Label("0");
    private final Label lblJumlahMateri = new Label("0");
    private final ListView<String> lvTerbaru = new ListView<>();
    private final Button btnSimpanSalinan = new Button("Simpan");
    private final Button btnMuatSalinan = new Button("Muat");

    private final TextField tfKode = new TextField();
    private final TextField tfNamaMk = new TextField();
    private final TableView<MataKuliah> tableMk = new TableView<>();
    private final Button btnTambahMk = new Button("Tambah");
    private final Button btnUbahMk = new Button("Ubah Nama");
    private final Button btnHapusMk = new Button("Hapus");

    private final ComboBox<MataKuliah> cbMk = new ComboBox<>();
    private final TextField tfJudul = new TextField();
    private final TextField tfPertemuan = new TextField();
    private final TextArea taDeskripsi = new TextArea();
    private final ComboBox<String> cbJenis = new ComboBox<>();
    private final Label lblSumber = new Label("File materi");
    private final TextField tfSumber = new TextField();
    private final Button btnPilihFile = new Button("Pilih File...");
    private final TextField tfPlatform = new TextField();
    private final Button btnSimpanMateri = new Button("Simpan");
    private final Button btnUbahMateri = new Button("Ubah");
    private final Button btnHapusMateri = new Button("Hapus");
    private final Button btnBersihkan = new Button("Bersihkan");

    private final TextField tfCari = new TextField();
    private final ComboBox<MataKuliah> cbFilterMk = new ComboBox<>();
    private final Button btnResetCari = new Button("Reset");
    private final TableView<Materi> tableMateri = new TableView<>();
    private final Button btnBuka = new Button("Buka Materi Terpilih");
    private final ListView<String> lvCatatan = new ListView<>();
    private final TextField tfCatatan = new TextField();
    private final Button btnTambahCatatan = new Button("Tambah Catatan");

    public MateriView() {
        Label judul = new Label("MateriKu - Arsip dan Pencarian Materi Kuliah");
        judul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        HBox header = new HBox(judul);
        header.setPadding(new Insets(12));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: #e8f0fe;");

        TabPane tabs = new TabPane(buatTabDashboard(), buatTabMataKuliah(), buatTabMateri());
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        layoutUtama.setTop(header);
        layoutUtama.setCenter(tabs);
    }

    private Tab buatTabDashboard() {
        lvTerbaru.setPrefHeight(160);

        VBox box = new VBox(12,
                new HBox(8, new Label("Jumlah mata kuliah :"), lblJumlahMk),
                new HBox(8, new Label("Jumlah materi      :"), lblJumlahMateri),
                new Label("Materi yang terakhir ditambahkan:"),
                lvTerbaru,
                new Label("Simpan / muat salinan data:"),
                new HBox(8, btnSimpanSalinan, btnMuatSalinan));
        box.setPadding(new Insets(15));
        return new Tab("Dashboard", box);
    }

    private Tab buatTabMataKuliah() {
        tfKode.setPromptText("contoh: PBO");
        tfNamaMk.setPromptText("contoh: Pemrograman Berorientasi Objek");
        tfNamaMk.setPrefWidth(320);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("Kode mata kuliah"), tfKode);
        form.addRow(1, new Label("Nama mata kuliah"), tfNamaMk);

        TableColumn<MataKuliah, String> cKode = new TableColumn<>("Kode");
        cKode.setPrefWidth(120);
        cKode.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getKode()));
        TableColumn<MataKuliah, String> cNama = new TableColumn<>("Nama Mata Kuliah");
        cNama.setPrefWidth(400);
        cNama.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNama()));
        tableMk.getColumns().add(cKode);
        tableMk.getColumns().add(cNama);

        VBox box = new VBox(12, form, new HBox(8, btnTambahMk, btnUbahMk, btnHapusMk), tableMk);
        box.setPadding(new Insets(15));
        VBox.setVgrow(tableMk, Priority.ALWAYS);
        return new Tab("Mata Kuliah", box);
    }

    private Tab buatTabMateri() {
        cbJenis.setItems(FXCollections.observableArrayList(JENIS_FILE, JENIS_TAUTAN));
        cbJenis.setValue(JENIS_FILE);

        cbMk.setPromptText("Pilih mata kuliah");
        cbMk.setPrefWidth(250);
        tfJudul.setPromptText("Judul materi");
        tfPertemuan.setPromptText("Angka, contoh: 1");
        taDeskripsi.setPromptText("Deskripsi singkat");
        taDeskripsi.setPrefRowCount(3);
        taDeskripsi.setWrapText(true);
        tfSumber.setPrefWidth(190);
        tfPlatform.setPromptText("Google Drive / Vclass");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("Mata kuliah"), cbMk);
        form.addRow(1, new Label("Judul"), tfJudul);
        form.addRow(2, new Label("Pertemuan ke-"), tfPertemuan);
        form.addRow(3, new Label("Deskripsi"), taDeskripsi);
        form.addRow(4, new Label("Jenis sumber"), cbJenis);
        form.addRow(5, lblSumber, new HBox(6, tfSumber, btnPilihFile));
        form.addRow(6, new Label("Platform"), tfPlatform);

        VBox kiri = new VBox(12, new Label("Form Materi"), form,
                new HBox(8, btnSimpanMateri, btnUbahMateri, btnHapusMateri, btnBersihkan));
        kiri.setPadding(new Insets(15));
        kiri.setPrefWidth(400);

        tfCari.setPromptText("Cari judul atau kata kunci...");
        tfCari.setPrefWidth(280);
        cbFilterMk.setPromptText("Semua mata kuliah");
        HBox barCari = new HBox(8, new Label("Cari:"), tfCari, cbFilterMk, btnResetCari);
        barCari.setAlignment(Pos.CENTER_LEFT);

        tableMateri.getColumns().add(kolom("ID", 40, m -> String.valueOf(m.getId())));
        tableMateri.getColumns().add(kolom("Judul", 170, Materi::getJudul));
        tableMateri.getColumns().add(kolom("Mata Kuliah", 150, m -> m.getMataKuliah().getNama()));
        tableMateri.getColumns().add(kolom("Pert.", 50, m -> String.valueOf(m.getNomorPertemuan())));
        tableMateri.getColumns().add(kolom("Jenis", 110, Materi::getJenis));
        tableMateri.getColumns().add(kolom("Sumber", 160, Materi::getSumber));
        tableMateri.setPrefHeight(300);

        tfCatatan.setPromptText("Tulis ringkasan atau poin penting...");
        HBox.setHgrow(tfCatatan, Priority.ALWAYS);
        lvCatatan.setPrefHeight(110);

        VBox kanan = new VBox(10, barCari, tableMateri, btnBuka,
                new Label("Catatan Pribadi (pilih materi pada tabel):"),
                lvCatatan, new HBox(8, tfCatatan, btnTambahCatatan));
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

    /**
     * @param daftar daftar mata kuliah terbaru
     */
    public void setDaftarMataKuliah(List<MataKuliah> daftar) {
        MataKuliah pilihForm = cbMk.getValue();
        MataKuliah pilihFilter = cbFilterMk.getValue();

        cbMk.setItems(FXCollections.observableArrayList(daftar));
        cbFilterMk.setItems(FXCollections.observableArrayList(daftar));
        tableMk.setItems(FXCollections.observableArrayList(daftar));

        if (pilihForm != null && daftar.contains(pilihForm)) {
            cbMk.setValue(pilihForm);
        }
        if (pilihFilter != null && daftar.contains(pilihFilter)) {
            cbFilterMk.setValue(pilihFilter);
        }
    }

    /**
     * @param daftar materi yang akan ditampilkan
     */
    public void setDaftarMateri(List<Materi> daftar) {
        tableMateri.setItems(FXCollections.observableArrayList(daftar));
        tableMateri.refresh();
    }

    /**
     * @param jumlahMk banyaknya mata kuliah
     * @param jumlahMateri banyaknya materi
     * @param terbaru teks materi yang terakhir ditambahkan
     */
    public void setDashboard(int jumlahMk, int jumlahMateri, List<String> terbaru) {
        lblJumlahMk.setText(String.valueOf(jumlahMk));
        lblJumlahMateri.setText(String.valueOf(jumlahMateri));
        lvTerbaru.setItems(FXCollections.observableArrayList(terbaru));
    }

    /**
     * @param catatan daftar isi catatan
     */
    public void setCatatan(List<String> catatan) {
        lvCatatan.setItems(FXCollections.observableArrayList(catatan));
    }

    /**
     * @param m materi yang dipilih
     */
    public void isiForm(Materi m) {
        fileTerpilih = null;
        cbMk.setValue(m.getMataKuliah());
        tfJudul.setText(m.getJudul());
        tfPertemuan.setText(String.valueOf(m.getNomorPertemuan()));
        taDeskripsi.setText(m.getDeskripsi());

        if (m instanceof MateriFile) {
            cbJenis.setValue(JENIS_FILE);
            aturFormJenis();
            tfSumber.setText(((MateriFile) m).getLokasiFile());
            tfPlatform.clear();
        } else if (m instanceof MateriTautan) {
            MateriTautan mt = (MateriTautan) m;
            cbJenis.setValue(JENIS_TAUTAN);
            aturFormJenis();
            tfSumber.setText(mt.getUrl());
            tfPlatform.setText(mt.getPlatform());
        }
        cbJenis.setDisable(true); 
    }

 
    public void bersihkanForm() {
        tableMateri.getSelectionModel().clearSelection();
        cbMk.setValue(null);
        tfJudul.clear();
        tfPertemuan.clear();
        taDeskripsi.clear();
        tfSumber.clear();
        tfPlatform.clear();
        tfCatatan.clear();
        fileTerpilih = null;
        cbJenis.setDisable(false);
        cbJenis.setValue(JENIS_FILE);
        aturFormJenis();
    }

    public void gantiJenis() {
        tfSumber.clear();
        fileTerpilih = null;
        aturFormJenis();
    }

    private void aturFormJenis() {
        boolean file = JENIS_FILE.equals(cbJenis.getValue());
        lblSumber.setText(file ? "File materi" : "URL tautan");
        tfSumber.setPromptText(file ? "Belum ada file dipilih" : "https://...");
        tfSumber.setEditable(!file);
        btnPilihFile.setVisible(file);
        btnPilihFile.setManaged(file);
        tfPlatform.setDisable(file);
        if (file) {
            tfPlatform.clear();
        }
    }

    /**
     * @param file file yang dipilih; null untuk mengosongkan
     */
    public void setFileTerpilih(File file) {
        fileTerpilih = file;
        tfSumber.setText(file == null ? "" : file.getName());
    }

    /**
     * @return file yang dipilih, atau null jika belum ada
     */
    public File getFileTerpilih() {
        return fileTerpilih;
    }

    /**
     * @return true jika jenis File, false jika Tautan
     */
    public boolean isJenisFile() {
        return JENIS_FILE.equals(cbJenis.getValue());
    }

    /**
     * @return file yang dipilih, atau null jika dibatalkan
     */
    public File dialogPilihFile() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Pilih file materi");
        fc.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Dokumen dan presentasi",
                        "*.pdf", "*.doc", "*.docx", "*.ppt", "*.pptx", "*.xls", "*.xlsx", "*.txt"),
                new FileChooser.ExtensionFilter("Gambar", "*.png", "*.jpg", "*.jpeg"),
                new FileChooser.ExtensionFilter("Video", "*.mp4", "*.mkv"),
                new FileChooser.ExtensionFilter("Semua file", "*.*"));
        return fc.showOpenDialog(jendela);
    }

    /**
     * @return file tujuan, atau null jika dibatalkan
     */
    public File dialogSimpanSalinan() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Simpan data");
        fc.setInitialFileName("materiku_data.mku");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Berkas MateriKu", "*.mku"));
        return fc.showSaveDialog(jendela);
    }

    /**m
     * @return file yang dipilih, atau null jika dibatalkan
     */
    public File dialogMuatSalinan() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Muat data");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Berkas MateriKu", "*.mku"));
        return fc.showOpenDialog(jendela);
    }

    /**
     * @param judul judul dialog
     * @param pesan isi pesan
     */
    public void tampilInfo(String judul, String pesan) {
        tampilAlert(Alert.AlertType.INFORMATION, judul, pesan);
    }

    /**
     * @param judul judul dialog
     * @param pesan isi pesan
     */
    public void tampilPeringatan(String judul, String pesan) {
        tampilAlert(Alert.AlertType.WARNING, judul, pesan);
    }

    /**
     * @param judul judul dialog
     * @param pesan isi pesan
     */
    public void tampilError(String judul, String pesan) {
        tampilAlert(Alert.AlertType.ERROR, judul, pesan);
    }

    /**
     * @param e pengecualian dari model
     */
    public void tampilValidasi(ValidasiException e) {
        tampilAlert(e.isGalat() ? Alert.AlertType.ERROR : Alert.AlertType.WARNING, e.getJudul(), e.getMessage());
    }

    /**
     * @param pesan pertanyaan konfirmasi
     * @return true jika pengguna menekan OK
     */
    public boolean konfirmasi(String pesan) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, pesan, ButtonType.OK, ButtonType.CANCEL);
        alert.setTitle("Konfirmasi");
        alert.setHeaderText(null);
        Optional<ButtonType> hasil = alert.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }

    private void tampilAlert(Alert.AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    /**
     * @param jendela stage utama aplikasi
     */
    public void setJendela(Stage jendela) { this.jendela = jendela; }
    /**
     * @return layout utama
     */
    public BorderPane getLayoutUtama() { return layoutUtama; }

    /**
     * @return tombol Simpan (salinan data) di dashboard
     */
    public Button getBtnSimpanSalinan() { return btnSimpanSalinan; }
    /**
     * @return tombol Muat (salinan data) di dashboard
     */
    public Button getBtnMuatSalinan() { return btnMuatSalinan; }

    /**
     * @return isian kode mata kuliah
     */
    public TextField getTfKode() { return tfKode; }
    /**
     * @return isian nama mata kuliah
     */
    public TextField getTfNamaMk() { return tfNamaMk; }
    /**
     * @return tabel mata kuliah
     */
    public TableView<MataKuliah> getTableMk() { return tableMk; }
    /**
     * @return tombol Tambah mata kuliah
     */
    public Button getBtnTambahMk() { return btnTambahMk; }
    /**
     * @return tombol Ubah Nama mata kuliah
     */
    public Button getBtnUbahMk() { return btnUbahMk; }
    /**
     * @return tombol Hapus mata kuliah
     */
    public Button getBtnHapusMk() { return btnHapusMk; }

    /**
     * @return pilihan mata kuliah pada form materi
     */
    public ComboBox<MataKuliah> getCbMk() { return cbMk; }
    /**
     * @return isian judul materi
     */
    public TextField getTfJudul() { return tfJudul; }
    /**
     * @return isian nomor pertemuan
     */
    public TextField getTfPertemuan() { return tfPertemuan; }
    /**
     * @return isian deskripsi materi
     */
    public TextArea getTaDeskripsi() { return taDeskripsi; }
    /**
     * @return pilihan jenis sumber (file atau tautan)
     */
    public ComboBox<String> getCbJenis() { return cbJenis; }
    /**
     * @return isian sumber (nama file atau URL)
     */
    public TextField getTfSumber() { return tfSumber; }
    /**
     * @return isian platform tautan
     */
    public TextField getTfPlatform() { return tfPlatform; }
    /**
     * @return tombol Pilih File
     */
    public Button getBtnPilihFile() { return btnPilihFile; }
    /**
     * @return tombol Simpan materi
     */
    public Button getBtnSimpanMateri() { return btnSimpanMateri; }
    /**
     * @return tombol Ubah materi
     */
    public Button getBtnUbahMateri() { return btnUbahMateri; }
    /**
     * @return tombol Hapus materi
     */
    public Button getBtnHapusMateri() { return btnHapusMateri; }
    /**
     * @return tombol Bersihkan form
     */
    public Button getBtnBersihkan() { return btnBersihkan; }

    /**
     * @return isian kata kunci pencarian
     */
    public TextField getTfCari() { return tfCari; }
    /**
     * @return pilihan filter mata kuliah
     */
    public ComboBox<MataKuliah> getCbFilterMk() { return cbFilterMk; }
    /**
     * @return tombol Reset pencarian
     */
    public Button getBtnResetCari() { return btnResetCari; }
    /**
     * @return tabel materi
     */
    public TableView<Materi> getTableMateri() { return tableMateri; }
    /**
     * @return tombol Buka Materi Terpilih
     */
    public Button getBtnBuka() { return btnBuka; }
    /**
     * @return isian catatan pribadi
     */
    public TextField getTfCatatan() { return tfCatatan; }
    /**
     * @return tombol Tambah Catatan
     */
    public Button getBtnTambahCatatan() { return btnTambahCatatan; }
}