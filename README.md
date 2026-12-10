<p align="center">
  <img src="assets/banner.svg" alt="Nebula Task - banner animasi" width="100%">
</p>

<p align="center">
  <img alt="Java" src="https://img.shields.io/badge/Java-Swing-8E5CFF?style=for-the-badge&logo=openjdk&logoColor=white">
  <img alt="PBO" src="https://img.shields.io/badge/Mata%20Kuliah-PBO-00E5FF?style=for-the-badge">
  <img alt="Kelas" src="https://img.shields.io/badge/Kelas-3D-FF4D8D?style=for-the-badge">
  <img alt="GUI" src="https://img.shields.io/badge/Tugas-Eksplorasi%20GUI-4ADE80?style=for-the-badge">
</p>

**Nebula Task** adalah aplikasi desktop *planner tugas kuliah* yang dibuat dengan **Java Swing** untuk tugas
latihan/eksplorasi **Graphical User Interface** pada mata kuliah **Pemrograman Berorientasi Objek (PBO)**.
Tampilannya bertema galaksi: ada bintang berkelap-kelip, bintang jatuh, planet dengan bulan yang mengorbit,
tombol yang menyala saat di-hover, dan progress bar yang bergerak halus.

---

## 👤 Identitas Mahasiswa

| Informasi   | Keterangan                        |
|-------------|-----------------------------------|
| Nama        | **NURLAELI HIDAYATI**         |
| NIM         | **F1D02510129**                  |
| Kelas       | 3D                                |
| Mata Kuliah | Pemrograman Berorientasi Objek (PBO) |

---

## 📸 Screenshot

| Daftar Tugas | Statistik |
|:---:|:---:|
| ![Daftar Tugas](docs/screenshot-daftar.png) | ![Statistik](docs/screenshot-statistik.png) |

---

## 🧩 5 Komponen Utama GUI yang Digunakan

### 1. Top-level Container
| Class | Lokasi | Fungsi |
|---|---|---|
| `JFrame` | `Main extends JFrame` | Jendela utama aplikasi. Dipakai `setTitle`, `setSize`, `setLocationRelativeTo(null)`, dan `DO_NOTHING_ON_CLOSE` agar penutupan bisa dikonfirmasi lewat `WindowAdapter`. |
| `JOptionPane` | `Main.windowClosing` | Dialog konfirmasi saat menutup aplikasi. |

### 2. Intermediate Container
| Class | Lokasi | Fungsi |
|---|---|---|
| `JPanel` | `Main`, `roundedPanel()` | Wadah pengelompokan komponen (form, kartu statistik, navigasi, status bar). |
| `JScrollPane` | `Main.buildContent()` | Membungkus `JList` agar daftar tugas bisa di-scroll. |
| `StarfieldPanel extends JPanel` | `StarfieldPanel.java` | Custom panel header beranimasi (bintang, planet, judul melayang) memakai `paintComponent` + `javax.swing.Timer`. |

### 3. Atomic Component
| Class | Fungsi |
|---|---|
| `JLabel` | Judul, keterangan, angka statistik, jam digital, status bar. |
| `JTextField` | Input judul tugas (dibatasi 40 karakter dengan `DocumentFilter`). |
| `JComboBox<String>` | Memilih prioritas (Tinggi / Sedang / Rendah). |
| `JCheckBox` | Menandai tugas sebagai penting. |
| `JButton` (`GlowButton`) | Tombol custom dengan gradient dan efek glow animasi. |
| `JList<Task>` + `ListCellRenderer` | Menampilkan daftar tugas sebagai kartu neon (`TaskCellRenderer`). |
| `JProgressBar` | Menampilkan persentase tugas selesai dengan animasi. |

### 4. Layout Classes (6 layout)
| Layout | Dipakai di | Tujuan |
|---|---|---|
| `BorderLayout` | Frame utama, status bar, kartu statistik | Header (NORTH), isi (CENTER), status bar (SOUTH), form (WEST). |
| `GridBagLayout` | Panel form tugas baru | Susunan form vertikal yang presisi dengan `GridBagConstraints`. |
| `GridLayout` | Tombol aksi (3x1), kartu statistik (1x4), teks di renderer | Pembagian ruang sama rata. |
| `FlowLayout` | Tombol navigasi tab | Tombol berjajar horizontal rata kiri. |
| `BoxLayout` | Halaman Statistik | Susunan vertikal dengan `Box.createVerticalStrut` dan glue. |
| `CardLayout` | `cardPanel` | Berpindah antara halaman Daftar Tugas dan Statistik. |

### 5. Event Listener (Interface dan Adapter)
| Listener | Komponen | Kejadian |
|---|---|---|
| `ActionListener` | Semua tombol, `JTextField` | Klik tombol atau tekan **Enter** untuk menambah tugas. |
| `ItemListener` | `JCheckBox`, `JComboBox` | Memberi petunjuk dan status saat pilihan berubah. |
| `ListSelectionListener` | `JList` | Menampilkan tugas terpilih di status bar. |
| `DocumentListener` | `JTextField` | Penghitung karakter real-time (`0/40`). |
| `MouseAdapter` | `JList`, `GlowButton` | Klik 2x = tandai selesai; hover = efek glow. |
| `KeyAdapter` | `JList` | `Delete` = hapus, `Enter`/`Space` = tandai selesai. |
| `WindowAdapter` | `JFrame` | Konfirmasi sebelum aplikasi ditutup. |

---

## ✨ Fitur
- Tambah, hapus, dan tandai selesai tugas
- Prioritas berwarna (merah muda = tinggi, kuning = sedang, cyan = rendah)
- Halaman statistik dengan progress bar yang bergerak halus
- Header animasi dan jam digital real-time
- Validasi input kosong dengan efek kilat merah

## 🗂️ Struktur Project
```
nebula-task/
├── assets/banner.svg         # banner animasi README
├── docs/                     # screenshot aplikasi
├── src/
│   ├── Main.java             # JFrame, layout, dan semua event listener
│   ├── StarfieldPanel.java   # header beranimasi (custom JPanel)
│   ├── GlowButton.java       # tombol custom dengan glow
│   ├── TaskCellRenderer.java # tampilan kartu di JList
│   └── Task.java             # model data
├── run.sh / run.bat
└── README.md
```

## ▶️ Cara Menjalankan
Pastikan **JDK 11+** sudah terpasang.

```bash
git clone https://github.com/nurlaelihdyti/nebula-task-gui-java
cd nurlaelihdyti

# Linux / macOS
./run.sh

# Windows
run.bat
```

Atau manual:
```bash
mkdir out
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
```

## 🎮 Cara Pakai
1. Ketik judul tugas, pilih prioritas, centang *penting* bila perlu, lalu klik **Tambah Tugas** atau tekan **Enter**.
2. Klik 2x sebuah tugas (atau tekan **Space**) untuk menandainya selesai.
3. Tekan **Delete** atau klik **Hapus Terpilih** untuk menghapus.
4. Buka tab **Statistik** untuk melihat progres.

---
<p align="center">Dibuat dengan ☕ dan Java Swing untuk tugas PBO Kelas 3D</p>
