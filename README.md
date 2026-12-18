# Sistem Manajemen Rental dan Servis Kendaraan

Aplikasi desktop berbasis **JavaFX 21** dan **Maven** dengan arsitektur **MVC (Model-View-Controller)** untuk memenuhi tugas Ujian Akhir Semester (UAS) mata kuliah **Pemrograman Berorientasi Objek (PBO)**.

## Penerapan 4 Pilar PBO

- **Encapsulation:** Atribut sensitif pada `User`, `Kendaraan`, `Pelanggan`, `CatatanServis`, `TransaksiSewa`, dan `Pengembalian` menggunakan modifier `private` dengan *getter/setter* bervalidasi (termasuk validasi Regex di `Pelanggan` dan rentang nilai di `Kendaraan`).
- **Abstraction:** `Kendaraan` dirancang sebagai `abstract class` dengan metode abstrak `getJenisKendaraan()` dan `hitungBiayaSewa(int jumlahHari)`.
- **Inheritance:** Kelas `Mobil`, `Motor`, dan `Minibus` mewarisi atribut dan perilaku dasar dari `Kendaraan`.
- **Polymorphism:** Setiap subkelas meng-*override* `getJenisKendaraan()` dan `hitungBiayaSewa()` (contohnya `Minibus` menambahkan biaya Rp50.000/hari), yang dipanggil langsung pada `DashboardController`, `KendaraanController`, dan `TransaksiSewa`.

## Teknologi & Struktur Proyek

- **Bahasa & Framework:** Java 17+, JavaFX 21 (`javafx-controls`, `javafx-fxml`), Apache Maven
- **Arsitektur:** MVC
  - `src/main/java/com/mycompany/rentalserviskendaraan/` — `Launcher.java` & `RentalServisKendaraan.java`
  - `src/main/java/model/` — `Kendaraan`, `Mobil`, `Motor`, `Minibus`, `User`, `Pelanggan`, `CatatanServis`, `TransaksiSewa`, `Pengembalian`, `DataStore`
  - `src/main/java/controller/` — Controller untuk seluruh 8 halaman FXML
  - `src/main/java/*.fxml` — Seluruh file tampilan antarmuka

## Cara Menjalankan Aplikasi

1. Clone repositori:
   ```bash
   git clone [https://github.com/AldiFiransah/Sistem-Manajemen-Rental-dan-Servis-Kendaraan.git](https://github.com/AldiFiransah/Sistem-Manajemen-Rental-dan-Servis-Kendaraan.git)
