<p align="center">
  <img src="src/main/resources/booku/ui/images/logo Book-U app.png" alt="Book-U Logo" width="150">
</p>

<h1 align="center">Book-U</h1>

<p align="center">
  Aplikasi desktop manajemen perpustakaan (peminjaman & pengembalian buku) berbasis <b>JavaFX</b> dan <b>MySQL</b>.
</p>

## 📖 Tentang Project

**Book-U** adalah aplikasi desktop yang dibangun menggunakan JavaFX untuk membantu mengelola operasional perpustakaan, mulai dari katalog buku, proses peminjaman dan pengembalian, hingga manajemen pengguna. Aplikasi ini memiliki dua peran utama:

- **Admin** — mengelola data buku, pengguna, menyetujui/menolak permintaan peminjaman, serta melihat laporan.
- **Pengguna (Anggota)** — melihat katalog buku, mengajukan peminjaman, dan mengelola profil pribadi.

## ✨ Fitur Utama

- 🔐 **Autentikasi** — Login & registrasi pengguna dengan password yang di-hash menggunakan BCrypt.
- 📚 **Manajemen Buku** — Tambah, ubah, hapus, dan lihat detail buku beserta sampulnya.
- 🔄 **Peminjaman Buku** — Pengguna dapat mengajukan peminjaman; admin dapat menyetujui atau menolak permintaan.
- 👥 **Manajemen Pengguna** — Admin dapat mengelola data seluruh pengguna terdaftar.
- 💰 **Dompet (Dompet/Denda)** — Pengelolaan saldo/denda pengguna terkait peminjaman.
- 📊 **Laporan** — Rekapitulasi data peminjaman dan aktivitas perpustakaan.
- 🙍 **Profil Pengguna** — Edit profil dan ubah kata sandi.

## 🛠️ Tech Stack

| Kategori | Teknologi |
|---|---|
| Bahasa | Java |
| UI Framework | JavaFX (Controls & FXML) |
| Database | MySQL |
| Build Tool | Maven |
| Keamanan Password | jBCrypt |

## 📂 Struktur Project

```
Book-U/
├── pom.xml
└── src/main/
    ├── java/booku/
    │   ├── HelloApplication.java      # Entry point aplikasi
    │   ├── dao/                       # Data Access Object (query ke database)
    │   ├── model/                     # Model/entitas data (Buku, Pengguna, Pinjaman, dll.)
    │   ├── service/                   # Logika bisnis
    │   ├── ui/controller/             # Controller untuk setiap tampilan (FXML)
    │   └── util/                      # Helper (koneksi database, navigasi, alert)
    └── resources/booku/ui/
        ├── views/                     # File FXML (tampilan UI)
        ├── images/                    # Aset gambar & sampul buku
        ├── fonts/                     # Font kustom (Poppins)
        └── styles.css                 # Styling tampilan
```

## ⚙️ Instalasi & Menjalankan Project

### Prasyarat

- JDK 17 atau lebih baru
- Maven
- MySQL Server

### Langkah-langkah

1. **Clone repository**
   ```bash
   git clone https://github.com/alfdmsr/Book-U.git
   cd Book-U
   ```

2. **Siapkan database**

   Buat database MySQL bernama `booku_db`, lalu sesuaikan kredensial koneksi pada file:
   ```
   src/main/java/booku/util/DatabaseConnection.java
   ```
   Secara default, aplikasi menggunakan konfigurasi berikut:
   ```java
   URL  = "jdbc:mysql://localhost:3306/booku_db"
   USER = "root"
   PASS = ""
   ```

3. **Jalankan aplikasi**
   ```bash
   ./mvnw javafx:run
   ```
   Atau pada Windows:
   ```bash
   mvnw.cmd javafx:run
   ```

## 📌 Catatan

- Sesuaikan kembali kredensial database sebelum menjalankan aplikasi di lingkungan lain.
- Pastikan JDK dan Maven telah terpasang serta terdaftar pada environment variable `PATH`.

## 📄 Lisensi

Project ini belum memiliki lisensi resmi. Silakan hubungi pemilik repository untuk informasi penggunaan lebih lanjut.
