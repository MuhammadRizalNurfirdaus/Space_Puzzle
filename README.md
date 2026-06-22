# Space Puzzle Explorer 🚀🌌

**Space Puzzle Explorer** adalah sebuah permainan video bertipe *puzzle* menantang berlatar belakang luar angkasa luas yang dibangun untuk platform Android. Pemain berperan sebagai astronot yang bertugas memindahkan blok-blok energi di dalam grid 5x5 untuk menghubungkan landasan peluncuran roket ke portal dimensi guna meluncurkan misi luar angkasa. 

Game ini dikembangkan menggunakan teknologi modern Android modern, yaitu **Kotlin** dan **Jetpack Compose** dengan arsitektur **MVVM (Model-View-ViewModel)**.

---

## 🎮 Cara Bermain & Mekanik Game

### 🎯 Tujuan Utama
Menghubungkan jalur energi secara terus-menerus (horizontal atau vertikal) dari **Titik Awal (🚀)** ke **Portal Dimensi (🌀)** dengan cara menggeser **Blok Energi (⚡)** ke sel kosong yang berdekatan.

### 🕹️ Kontrol Permainan
1. **Pilih Blok**: Ketuk pada **Blok Energi (⚡)** untuk memilihnya. Blok yang terpilih akan memiliki efek visual menyala (*selected glow*).
2. **Pindahkan Blok**: Setelah memilih, sel kosong di sekitarnya yang valid untuk dipindahkan akan ditandai dengan lingkaran kecil. Ketuk sel kosong tersebut untuk memindahkan blok.
3. **Hubungkan Jalur**: Jalur blok energi yang berhasil terhubung dengan Titik Awal akan bersinar hijau (*connected path glow*). Jika jalur terhubung penuh dari 🚀 ke 🌀, level dinyatakan selesai!

### 🔋 Elemen Grid & Jenis Blok
Di dalam grid 5x5 terdapat beberapa jenis blok:
*   🚀 **Titik Awal (START)**: Sumber energi utama (tidak dapat dipindahkan).
*   🌀 **Portal Dimensi (PORTAL)**: Gerbang tujuan akhir energi (tidak dapat dipindahkan).
*   ⚡ **Blok Energi (ENERGY)**: Blok konduktor energi yang dapat dipindahkan ke sel kosong yang berdekatan secara vertikal atau horizontal.
*   🪨 **Asteroid (OBSTACLE)**: Penghalang padat yang bersifat statis (tidak dapat dipindahkan atau dilalui).
*   ⬛ **Sel Kosong (EMPTY)**: Ruang hampa yang dapat digunakan untuk memindahkan Blok Energi.

---

## 🌟 Sistem Penilaian & Progress

### 🏆 Sistem Bintang (Star Rating)
Keberhasilan menyelesaikan level dinilai berdasarkan jumlah langkah (*moves*) yang digunakan dibandingkan dengan langkah optimal (*par moves*):
*   ⭐⭐⭐ **3 Bintang**: Menyelesaikan level dengan jumlah langkah $\le$ *Par Moves* + 2.
*   ⭐⭐ **2 Bintang**: Menyelesaikan level dengan jumlah langkah antara *Par Moves* + 3 hingga *Par Moves* + 5.
*   ⭐ **1 Bintang**: Menyelesaikan level di luar batas di atas, namun masih dalam batas maksimum langkah (*Max Moves*).

### ⏱️ Batasan Waktu & Langkah
Setiap level memiliki:
*   **Time Limit (Batas Waktu)**: Waktu mundur (dalam detik) untuk menyelesaikan level. Jika waktu habis sebelum jalur terhubung, pemain kalah (*LOST*).
*   **Max Moves (Langkah Maksimal)**: Jumlah langkah maksimum yang diperbolehkan. Jika langkah melebihi batas ini sebelum jalur terhubung, pemain kalah (*LOST*).

### 💾 Penyimpanan Otomatis (Local Persistence)
Progres permainan disimpan secara lokal menggunakan `SharedPreferences`:
*   Membuka level berikutnya secara otomatis setelah menyelesaikan level saat ini.
*   Menyimpan skor tertinggi (*best score*), waktu terbaik (*best time*), dan jumlah bintang tertinggi yang diperoleh di setiap level.
*   Akumulasi skor total (*total score*) dari seluruh level yang telah diselesaikan ditampilkan di menu utama.

---

## 🗺️ Desain Level (1-10)

Game ini memiliki 10 level dengan kurva kesulitan yang meningkat secara bertahap:

| Level | Nama Level | Par Moves | Waktu (Detik) | Batas Langkah | Deskripsi & Fokus Level |
| :---: | :--- | :---: | :---: | :---: | :--- |
| **1** | *First Contact* | 1 | 120 | 10 | Tutorial dasar. Memindahkan 1 blok untuk menghubungkan jalur lurus secara vertikal. |
| **2** | *Asteroid Path* | 2 | 120 | 15 | Mengisi 2 celah kosong untuk menghubungkan jalur meliuk. |
| **3** | *Nebula Trail* | 3 | 120 | 20 | Menggeser 3 blok untuk menyelesaikan jalur di sepanjang sudut luar grid. |
| **4** | *Dark Matter* | 3 | 120 | 20 | Pengenalan asteroid (obstacle) statis yang membatasi pergerakan blok. |
| **5** | *Warp Zone* | 4 | 150 | 25 | Perutean blok dengan 4 langkah pemindahan optimal di area terbuka. |
| **6** | *Gravity Well* | 4 | 150 | 25 | Menggeser beberapa blok berturut-turut untuk menyambungkan rute memutar. |
| **7** | *Solar Flare* | 4 | 150 | 30 | Tantangan dengan rintangan ganda yang memblokir jalur tengah secara horizontal. |
| **8** | *Cosmic Maze* | 3 | 150 | 25 | Labirin kosmik sempit. Memerlukan penempatan blok yang presisi agar tidak terkunci. |
| **9** | *Event Horizon* | 4 | 150 | 30 | Rute melengkung sempit di sekitar asteroid dengan ruang gerak terbatas. |
| **10**| *Singularity* | 5 | 180 | 35 | Level tersulit dengan 5 langkah optimal. Memerlukan pertukaran posisi beberapa blok secara berurutan. |

---

## 🛠️ Fitur Teknis Utama

1.  **Algoritma Pathfinding BFS (Breadth-First Search)**:
    Digunakan di kelas `GameLogic` untuk mendeteksi secara *real-time* apakah ada jalur terputus atau terhubung dari `START` ke `PORTAL` menggunakan antrean elemen (*Queue*) yang menjelajahi sel tetangga secara horizontal dan vertikal.
2.  **Sistem Petunjuk (Hint System)**:
    Menggunakan pencarian BFS mundur untuk mengidentifikasi pergerakan blok mana yang paling efektif dalam memperluas rantai energi terhubung menuju portal. Ketika tombol petunjuk diklik, sistem akan menyoroti blok asal dan sel tujuan yang disarankan.
3.  **Latar Belakang Luar Angkasa Dinamis**:
    Menggunakan Jetpack Compose `Canvas` dan `rememberInfiniteTransition` untuk merender partikel bintang yang berkelap-kelip secara acak serta efek pendaran nebula gas berwarna ungu dan merah muda.
4.  **Audio & Sound Effect Engine**:
    Mengintegrasikan `ToneGenerator` dan `SoundPool` Android untuk menghasilkan nada-nada instrumen futuristik:
    *   *Ambient background music* yang berulang secara berkala.
    *   Efek suara klik tombol, pemindahan blok, kemenangan (nada naik/victory scale), dan kekalahan (nada melambat).

---

## 🏗️ Arsitektur & Struktur Proyek

Proyek ini menerapkan arsitektur **MVVM (Model-View-ViewModel)** dengan pemisahan kode sebagai berikut:

```
com.example.space_puzzle
├── MainActivity.kt               # Aktivitas tunggal (Single Activity) & NavHost Compose
├── audio
│   └── GameAudioManager.kt       # Pengelola musik latar & efek suara (ToneGenerator)
├── data
│   └── GamePreferences.kt       # Persistensi data lokal via SharedPreferences
├── game
│   ├── GameLogic.kt              # Engine BFS untuk validasi jalan, koneksi, & petunjuk
│   └── LevelDefinitions.kt       # Konfigurasi data & tata letak grid level 1-10
├── model
│   └── Models.kt                 # Data classes & Enums (BlockType, GameState, dll)
├── ui
│   └── theme
│       ├── Color.kt              # Palette warna bertema luar angkasa (SpaceDeepDark, dll)
│       ├── Theme.kt              # Konfigurasi Tema Jetpack Compose
│       └── Type.kt               # Tipografi teks
├── view
│   ├── SplashScreen.kt           # Layar animasi pembuka game
│   ├── MainMenuScreen.kt         # Layar menu utama & konfirmasi keluar
│   ├── LevelSelectScreen.kt      # Layar pemilihan level dengan info bintang & skor terbaik
│   ├── GameScreen.kt             # Layar gameplay utama (Grid 5x5, dialog Menang/Kalah)
│   ├── HelpScreen.kt             # Panduan cara bermain & aturan permainan
│   └── AboutScreen.kt            # Informasi tim pengembang & deskripsi proyek
└── viewmodel
    └── GameViewModel.kt          # ViewModel utama pengelola state permainan & timer coroutine
```

---

## 🖥️ Spesifikasi Teknologi & Dependensi

*   **Bahasa**: Kotlin (JVM target 11)
*   **Android SDK**: Compile SDK `36` / Target SDK `36` / Min SDK `28` (Android 9.0+)
*   **UI Toolkit**: Jetpack Compose dengan Material Design 3
*   **Navigation**: Compose Navigation (`androidx.navigation:navigation-compose`)
*   **Asynchronous**: Kotlin Coroutines (untuk Timer & Delaying sound effects)
*   **Build System**: Gradle Kotlin DSL (`.gradle.kts`)

---

## 🚀 Cara Menjalankan Proyek

### Prasyarat
*   Java Development Kit (JDK) 11 atau yang lebih baru.
*   Android Studio (versi terbaru direkomendasikan).
*   Perangkat Android fisik atau Emulator Android dengan API level minimal 28.

### Langkah-langkah
1.  **Clone / Unduh Proyek**:
    Buka terminal dan clone repositori ini atau ekstrak file zip proyek ke komputer Anda.
2.  **Buka di Android Studio**:
    Pilih opsi **Open** di Android Studio dan arahkan ke direktori proyek `Space_Puzzle`.
3.  **Sinkronisasi Gradle**:
    Tunggu hingga proses sinkronisasi Gradle selesai secara otomatis.
4.  **Jalankan Aplikasi**:
    *   Hubungkan perangkat Android Anda melalui USB debugging, atau nyalakan Emulator Android.
    *   Klik tombol **Run** (ikon segitiga hijau 🎯) di pojok kanan atas Android Studio untuk melakukan kompilasi dan memasang aplikasi ke perangkat Anda.

Atau gunakan perintah baris perintah gradle untuk melakukan build:
```bash
# Untuk sistem Windows
gradlew.bat assembleDebug

# Untuk sistem macOS/Linux
./gradlew assembleDebug
```
Aplikasi yang terkompilasi akan berada di folder `app/build/outputs/apk/debug/`.

---

## 👥 Pengembang
*   **Space Puzzle Team**
    *   Proyek Akhir Semester 6 - Pembuatan Game Android.
    *   Dibangun dengan dedikasi penuh untuk menghadirkan pengalaman bermain game teka-teki yang menyenangkan dan estetik.
