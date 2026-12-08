# MateriKu - Arsip dan Pencarian Materi Kuliah

## Deskripsi aplikasi

MateriKu adalah aplikasi desktop untuk mahasiswa yang menyimpan, mencari, dan mengelola materi kuliah
per mata kuliah dan per pertemuan, supaya semua bahan belajar ada di satu tempat.

- Materi bisa berupa **file** (PDF, Word, PowerPoint, dll). Aplikasi menyimpan *salinan* file di folder
  `arsip_file/`, jadi materi tetap bisa dibuka walau file aslinya dipindah atau dihapus.
- Materi juga bisa berupa **tautan** (Google Drive, Vclass, dll).
- Setiap materi bisa diberi **catatan pribadi**.
- Data tersimpan otomatis ke satu file (`materiku_data.mku`), tanpa database.
- Tersedia dalam dua tampilan: **GUI JavaFX** dan **terminal** (Scanner). Keduanya memakai model yang sama.

## Fitur

- Kelola mata kuliah (tambah, ubah nama, hapus beserta materinya).
- Simpan materi berupa file (disalin ke folder `arsip_file/`) atau tautan; buka langsung dari aplikasi.
- Cari berdasarkan judul/deskripsi, saring berdasarkan mata kuliah dan pertemuan.
- Catatan pribadi untuk setiap materi.
- Penyimpanan otomatis ke `materiku_data.mku` (tanpa database) dan pemuatan kembali saat dibuka.
- Simpan/muat salinan data ke file lain.

## Persyaratan

| Kebutuhan | Versi |
|-----------|-------|
| JDK       | 17 atau lebih baru |
| Maven     | 3.8+ (atau NetBeans yang sudah membawa Maven) |
| JavaFX    | 21.0.5, diunduh otomatis oleh Maven |

## Menjalankan

**NetBeans:** buka proyek lalu tekan *Run* (F6). Titik masuknya `com.mycompany.materiku.Launcher`.

**Maven (GUI):**

```
mvn javafx:run
```

**Terminal (tanpa JavaFX):** jalankan kelas `com.mycompany.materiku.MainKonsol`.

> `materiku_data.mku` dan `arsip_file/` dibuat di **folder kerja** saat aplikasi dijalankan. Menjalankan
> dari folder lain berarti memakai data yang lain.

## Struktur proyek

```
MateriKu/
|-- pom.xml                                  konfigurasi Maven (JavaFX, JUnit, Surefire, Javadoc)
|-- README.md, CODE_REVIEW.md                dokumentasi
`-- src/
    |-- main/java/com/mycompany/materiku/
    |   |-- Main.java, Launcher.java, MainKonsol.java     titik masuk
    |   |-- model/        MateriModel, ArsipMateri, CsvManager, FileManager,
    |   |                 Materi, MateriFile, MateriTautan, MataKuliah, ValidasiException
    |   |-- view/         MateriView (GUI), KonsolView (terminal)
    |   `-- controller/   MateriController
    `-- test/java/com/mycompany/materiku/     unit test (cermin dari struktur paket di atas)
        |-- model/        MataKuliahTest, MateriTest, ValidasiExceptionTest, FileManagerTest,
        |                 CsvManagerTest, ArsipMateriTest, MateriModelTest
        `-- view/         KonsolViewTest
```

## Arsitektur (MVC)

```
        aksi pengguna                 panggil                   data / aturan
 View  ---------------->  Controller  -------->  Model  <-----------------------+
 (tampil)  <------------  (penghubung) <--------  (logika bisnis, simpan data)   |
        tampilkan hasil              hasil / ValidasiException                    |
                                                                       ArsipMateri, CsvManager, FileManager
```

| Paket | Kelas | Tanggung jawab |
|-------|-------|----------------|
| `com.mycompany.materiku` | `Main`, `Launcher`, `MainKonsol` | Titik masuk aplikasi (GUI, pembungkus GUI, terminal). |
| `...model` | `MateriModel` | **Pintu masuk model.** Semua aturan dan validasi input. Melempar `ValidasiException`. |
| | `ArsipMateri` | Daftar mata kuliah dan materi; menyimpan otomatis dan membatalkan perubahan bila penyimpanan gagal. |
| | `CsvManager` | Membaca dan menulis file data (format CSV). |
| | `FileManager` | Menyalin dan menghapus salinan file materi di `arsip_file/`. |
| | `Materi`, `MateriFile`, `MateriTautan`, `MataKuliah` | Data. `MateriFile` dan `MateriTautan` adalah subclass `Materi` (polymorphism). |
| | `ValidasiException` | Pelanggaran aturan input (judul, pesan, dan tingkat keseriusan). |
| `...view` | `MateriView` | Komponen JavaFX saja; tanpa logika aplikasi. |
| | `KonsolView` | Menu terminal (Scanner); validasi tetap di model. |
| `...controller` | `MateriController` | Memasang event handling, memanggil model, menampilkan hasil lewat view. |

Aturan yang dijaga: **model tidak bergantung pada JavaFX dan tidak mencetak ke layar**, sehingga seluruh
logika bisa diuji tanpa GUI. View tidak pernah mengubah data langsung.

### Alur contoh: menambah materi tautan

1. Pengguna menekan **Simpan** -> `MateriController.simpanMateri()` membaca isian dari `MateriView`.
2. Controller memanggil `MateriModel.tambahMateriTautan(...)`.
3. Model memvalidasi (mata kuliah, judul, nomor pertemuan, URL, platform), membuat `MateriTautan`, lalu `ArsipMateri.tambahMateri`.
4. `ArsipMateri` menulis `materiku_data.mku` lewat `CsvManager`. Jika gagal, penambahan dibatalkan.
5. Jika ada pelanggaran, model melempar `ValidasiException` dan view menampilkannya sebagai dialog.

## Penyimpanan data

- **`materiku_data.mku`** - satu file CSV (UTF-8 + BOM) berisi baris `MK` (mata kuliah) dan `MATERI`.

  | Kolom | Isi |
  |-------|-----|
  | `tipe` | `MK` atau `MATERI` |
  | `kode_mk`, `nama_mk` | kode dan nama mata kuliah |
  | `judul`, `deskripsi`, `nomor_pertemuan` | data materi |
  | `jenis` | `FILE` atau `TAUTAN` |
  | `sumber` | lokasi salinan file, atau URL |
  | `platform` | platform tautan |
  | `catatan` | catatan pribadi, dipisah ` \|\| ` |
  | `id` | id materi (agar tidak berubah antar-sesi; file lama tanpa kolom ini tetap terbaca) |

- **`arsip_file/`** - salinan file materi, dinamai `<kode-acak>_<nama asli>`. File asli tidak pernah diubah atau dihapus;
  hanya isi `arsip_file/` yang boleh dihapus aplikasi.
- Memindahkan data ke komputer lain: salin `materiku_data.mku` **dan** folder `arsip_file/` bersamaan.
  Tombol *Simpan* di dashboard hanya menyimpan data, bukan isi file.

## Unit test

Memakai **JUnit 4.13.2**. Test ada di `src/test/java` dan tidak menyentuh data asli: setiap test bekerja di
folder sementara (`TemporaryFolder`).

Cara menjalankan:

| Cara | Perintah / langkah |
|------|--------------------|
| Semua test (Maven) | `mvn test` |
| Satu kelas test | `mvn test -Dtest=MateriModelTest` |
| Satu method test | `mvn test -Dtest=MateriModelTest#tambahCatatanMenolakKosongDanTandaPemisah` |
| NetBeans | klik kanan proyek -> **Test** (Alt+F6), atau klik kanan satu kelas test -> **Test File** (Ctrl+F6) |

Hasil yang diharapkan di akhir: `Tests run: 91, Failures: 0, Errors: 0`. Laporan lengkap ada di `target/surefire-reports/`.

| Kelas test | Jumlah | Yang diuji |
|------------|-------:|-----------|
| `MataKuliahTest` | 4 | getter/setter, `toString`, aturan nama valid |
| `MateriTest` | 16 | polymorphism, guard null/pertemuan, daftar catatan hanya-baca, pencarian, teks ringkasan/detail |
| `ValidasiExceptionTest` | 2 | judul, pesan, tingkat keseriusan |
| `FileManagerTest` | 8 | salin, nama bentrok, hapus hanya di folder arsip, tolak `..` dan file di luar folder |
| `CsvManagerTest` | 11 | ekspor-impor bolak-balik, tanda kutip/koma/baris baru, file lama tanpa id, baris tidak valid, id bentrok, BOM |
| `ArsipMateriTest` | 14 | simpan otomatis, id stabil, cascade hapus, rollback saat gagal simpan, impor sekali simpan |
| `MateriModelTest` | 27 | semua aturan validasi, alur tambah/ubah/hapus, catatan, membuka materi, pencarian, simpan/muat |
| `KonsolViewTest` | 9 | menu terminal dengan input/output palsu, termasuk input habis (Ctrl+D) |
| **Total** | **91** | |

Catatan: `MateriView` dan `MateriController` (JavaFX) tidak diuji otomatis karena butuh toolkit GUI
(misalnya TestFX). Logikanya sengaja ditaruh di model supaya bagian yang penting tetap teruji.

### Cara membuat `src/test` dari awal

Maven otomatis mengenali folder `src/test/java` sebagai folder test. Langkahnya:

**1. Tambahkan JUnit dan Surefire di `pom.xml`** (sudah ada di proyek ini):

```xml
<dependencies>
    <dependency>
        <groupId>junit</groupId>
        <artifactId>junit</artifactId>
        <version>4.13.2</version>
        <scope>test</scope>      <!-- hanya dipakai saat test, tidak ikut aplikasi -->
    </dependency>
</dependencies>

<build>
    <plugins>
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-surefire-plugin</artifactId>   <!-- menjalankan test saat mvn test -->
            <version>3.2.5</version>
        </plugin>
    </plugins>
</build>
```

**2. Buat folder test yang strukturnya sama dengan `src/main/java`.**

- *NetBeans:* klik kanan **Test Packages** -> **New** -> **Java Class**, lalu isi package `com.mycompany.materiku.model`.
  Atau klik kanan kelas yang ingin diuji -> **Tools** -> **Create/Update Tests**.
  Jika **Test Packages** belum ada, buat folder `src/test/java` dulu lalu muat ulang proyek.
- *Manual:*

  ```
  mkdir -p src/test/java/com/mycompany/materiku/model
  mkdir -p src/test/java/com/mycompany/materiku/view
  ```

**3. Buat satu kelas test per kelas yang diuji**, namanya berakhiran `Test` (wajib agar dikenali Surefire),
di paket yang sama dengan kelas aslinya. Contoh `src/test/java/com/mycompany/materiku/model/MataKuliahTest.java`:

```java
package com.mycompany.materiku.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class MataKuliahTest {

    @Test                                        // setiap method @Test adalah satu pengujian
    public void namaValidMenerimaNamaYangMemuatHuruf() {
        assertTrue(MataKuliah.namaValid("Basis Data 2"));
    }

    @Test
    public void namaValidMenolakAngkaSaja() {
        assertFalse(MataKuliah.namaValid("12345"));
    }

    @Test
    public void toStringBerformatKodeStripNama() {
        assertEquals("PBO - Pemrograman", new MataKuliah("PBO", "Pemrograman").toString());
    }
}
```

**4. Untuk kelas yang menulis file, jangan memakai folder aplikasi.** Pakai `TemporaryFolder` agar data asli tidak tersentuh;
folder sementara otomatis dihapus setelah setiap test:

```java
public class ContohTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    @Test
    public void contoh() throws Exception {
        MateriModel model = new MateriModel(
                new File(tmp.getRoot(), "data.mku"),
                new FileManager(new File(tmp.getRoot(), "arsip").toPath()));
        // ... uji model di sini
    }
}
```

**5. Untuk memeriksa bahwa input yang salah ditolak**, tangkap `ValidasiException` atau pakai `expected`:

```java
@Test(expected = NullPointerException.class)
public void judulNullDitolak() {
    new Materi(1, null, "d", 1, new MataKuliah("A", "Aa"));
}
```

**6. Jalankan** dengan `mvn test` (lihat bagian berikutnya). Kebiasaan yang dipakai di proyek ini:
satu test menguji satu hal; nama test berupa kalimat yang menjelaskan perilakunya; setiap bug yang diperbaiki
diberi test yang akan gagal bila bug itu kembali.

## Dokumentasi API (Javadoc)

Semua kelas, konstruktor, konstanta, dan method publik memiliki Javadoc berbahasa Indonesia, lengkap dengan
`@param`, `@return`, dan `@throws`.

```
mvn javadoc:javadoc
```

Hasilnya dibuka dari `target/site/apidocs/index.html`.

## Konvensi kode

- Nama kelas, method, dan variabel memakai bahasa Indonesia; kelas `PascalCase`, method/variabel `camelCase`.
- Input pengguna divalidasi **hanya di model**; kegagalan dilaporkan dengan `ValidasiException`
  (`isGalat()` true = ERROR, false = peringatan). Kegagalan baca/tulis file memakai `IOException` atau
  `IllegalStateException`.
- Tidak ada `System.out` di model. Teks untuk terminal dibuat oleh model (`ringkasanBaris`, `detailTeks`)
  tetapi dicetak oleh `KonsolView`.
- Setiap method publik wajib ber-Javadoc.
- Setiap perbaikan bug disertai test yang akan gagal bila bug-nya kembali.
