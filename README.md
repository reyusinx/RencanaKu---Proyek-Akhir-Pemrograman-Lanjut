# Rencanaku

Perencana harian adaptif untuk mahasiswa. Menjawab pertanyaan
**"tugas mana yang layak saya kerjakan sekarang, dan di jam berapa?"**
berdasarkan **dependensi**, **energi**, **slot kosong**, dan **deadline**.

Terdiri dari dua modul:

- **Java** — mengelola data tugas, jadwal tetap, catatan energi; memvalidasi input;
  menghitung slot kosong; dan **mengekspor fakta ke Prolog**.
- **Prolog (SWI-Prolog)** — menalar kelayakan tugas, menelusuri rantai dependensi
  secara rekursif, mendeteksi siklus, dan mencari semua urutan kerja yang valid.

Kedua modul berjalan terpisah dan dihubungkan oleh satu file teks: `prolog/fakta.pl`
(ditulis oleh Java, dibaca oleh Prolog). ID tugas konsisten: `T001` di Java = `t001` di Prolog.

---

## Daftar Isi

1. [Prasyarat](#1-prasyarat)
2. [Struktur Folder](#2-struktur-folder)
3. [Instalasi SWI-Prolog](#3-instalasi-swi-prolog)
4. [Menjalankan Java](#4-menjalankan-java)
5. [Menjalankan Prolog](#5-menjalankan-prolog)
6. [Menjalankan Pengujian Otomatis](#6-menjalankan-pengujian-otomatis)
7. [Alur Demo Lengkap](#7-alur-demo-lengkap)
8. [Referensi Query Prolog](#8-referensi-query-prolog)
9. [Troubleshooting](#9-troubleshooting)
10. [Catatan AIAS](#10-catatan-aias)

---

## 1. Prasyarat

| Perangkat  | Versi minimum | Cara cek                             |
| ---------- | ------------- | ------------------------------------ |
| JDK        | 17            | `java -version` dan `javac -version` |
| SWI-Prolog | 8.x / 9.x     | `swipl --version`                    |

Jika `java` atau `swipl` tidak dikenali, lihat bagian [Instalasi SWI-Prolog](#3-instalasi-swi-prolog)
dan pastikan JDK sudah masuk `PATH`.

---

## 2. Struktur Folder

Pastikan struktur seperti ini. Semua perintah dijalankan **dari folder `rencanaku/`**
(folder paling atas), bukan dari `src/` atau `prolog/`.

```
rencanaku/
├── README.md
├── .gitignore
├── src/
│   ├── Validatable.java
│   ├── Activity.java
│   ├── Task.java
│   ├── FixedSchedule.java
│   ├── EnergyLog.java
│   ├── Energi.java
│   ├── DataTidakValidException.java
│   ├── BentrokJadwalException.java
│   ├── Planner.java
│   └── RencanakuApp.java
├── test/
│   └── RencanakuTests.java
├── prolog/
│   ├── aturan.pl        (ditulis manual — rule penalaran)
│   ├── fakta.pl         (dihasilkan Java — jangan diedit manual)
│   └── uji_query.pl     (uji otomatis Prolog)
└── docs/
    └── log_ai.md
```

**Penting:** `RencanakuApp` menulis ke path relatif `prolog/fakta.pl`.
Jika dijalankan dari folder lain, file akan dibuat di tempat yang salah atau error.
Selalu jalankan dari `rencanaku/`.

---

## 3. Instalasi SWI-Prolog

### Windows

1. Unduh installer dari https://www.swi-prolog.org/download/stable
2. Pilih **Windows 64-bit** → jalankan installer → centang **"Add swipl to PATH"**.
3. Buka **Command Prompt** baru, cek:
   ```
   swipl --version
   ```

### Linux (Debian/Ubuntu)

```bash
sudo apt update
sudo apt install swi-prolog
swipl --version
```

### Linux (Fedora)

```bash
sudo dnf install swi-prolog
```

### macOS

```bash
brew install swi-prolog
swipl --version
```

Jika `brew` belum ada, install dulu dari https://brew.sh.

---

## 4. Menjalankan Java

### 4.1 Compile

**Linux / macOS (bash/zsh):**

```bash
mkdir -p out
javac -d out src/*.java
```

**Windows (PowerShell):**

```powershell
mkdir out -Force
javac -d out src\*.java
```

**Windows (Command Prompt / cmd):**

```cmd
if not exist out mkdir out
javac -d out src\*.java
```

Penjelasan:

- `-d out` → hasil `.class` disimpan di `out/`.
- `src/*.java` → semua file Java sekaligus.

Jika tidak ada error, folder `out/` berisi file `.class`.

### 4.2 Jalankan aplikasi

```bash
java -cp out RencanakuApp
```

Menu yang muncul:

```
=== RENCANAKU ===
1 Tambah tugas        2 Tambah jadwal tetap   3 Catat energi
4 Tandai selesai      5 Lihat prioritas       6 Ekspor fakta ke Prolog
7 Lihat slot kosong   8 Muat data contoh      9 Lihat semua aktivitas
0 Keluar
Pilih menu:
```

### 4.3 Demo cepat (disarankan untuk uji pertama)

1. Ketik **`8`** → memuat data contoh (4 tugas, 1 jadwal, 2 catatan energi).
2. Ketik **`9`** → melihat semua aktivitas yang tersimpan.
3. Ketik **`5`** → melihat urutan prioritas.
4. Ketik **`7`** → melihat slot jam yang masih kosong.
5. Ketik **`6`** → **menulis `prolog/fakta.pl`** (wajib sebelum menjalankan Prolog).
6. Ketik **`0`** → keluar.

### 4.4 Menambah data sendiri

| Menu | Kegunaan            | Contoh input                                                                                  |
| ---- | ------------------- | --------------------------------------------------------------------------------------------- |
| `1`  | Tambah tugas        | ID `T005`, judul `Latihan Soal`, durasi `2`, deadline `3`, dependensi kosong, energi `sedang` |
| `2`  | Tambah jadwal tetap | ID `K02`, judul `Kerja Paruh Waktu`, mulai `17`, selesai `20`                                 |
| `3`  | Catat energi        | Jam `14`, level `rendah`                                                                      |
| `4`  | Tandai selesai      | ID `T001`                                                                                     |

**Aturan ID:**

- Tugas: `T` + 3 angka (`T001`, `T002`, ...).
- Jadwal: bebas, disarankan `K01`, `K02`, dst.
- Jam dalam rentang **8–20**.
- Deadline = jumlah hari dari hari ini (boleh `0` = hari ini; negatif ditolak).
- Dependensi dipisah koma, contoh: `T001,T002`. Kosongkan jika tidak ada.

**Setiap kali data berubah, jalankan menu `6` lagi** agar Prolog melihat perubahan.
Tanpa menu `6`, `fakta.pl` masih berisi data lama.

---

## 5. Menjalankan Prolog

**Prasyarat:** `prolog/fakta.pl` sudah ada (dari menu 6 di Java).

### 5.1 Mode interaktif (eksplorasi)

Dari folder `rencanaku/`:

**Linux / macOS:**

```bash
swipl -s prolog/aturan.pl
```

**Windows (PowerShell / cmd):**

```powershell
swipl -s prolog\aturan.pl
```

`aturan.pl` otomatis memuat `fakta.pl` lewat `:- ensure_loaded(fakta).`
Tidak perlu memuat dua file.

Akan muncul prompt `?-`. Coba:

```prolog
?- layak(T, jam09).
```

Tekan **`;`** untuk melihat jawaban berikutnya, **`.`** (titik) untuk berhenti.

Keluar dari SWI-Prolog:

```prolog
?- halt.
```

### 5.2 Contoh sesi

```
?- layak(t002, jam09).
true.

?- layak(T, jam09).
T = t002 ;
T = t004.

?- dependensi_total(t003, D).
D = t002 ;
D = t001 ;
false.

?- halt.
```

### 5.3 Menjalankan ulang setelah data berubah

Jika data diubah di Java:

1. Jalankan lagi `java -cp out RencanakuApp`.
2. Pilih menu `6` (tulis ulang `fakta.pl`).
3. Di SWI-Prolog, jalankan `make.` untuk memuat ulang `fakta.pl`:
   ```prolog
   ?- make.
   ```
   Atau keluar dan jalankan ulang `swipl -s prolog/aturan.pl`.

---

## 6. Menjalankan Pengujian Otomatis

### 6.1 Uji Java (13 tes)

Compile sekaligus dengan test:

**Linux / macOS:**

```bash
javac -d out src/*.java test/RencanakuTests.java
java -cp out RencanakuTests
```

**Windows (PowerShell):**

```powershell
javac -d out src\*.java test\RencanakuTests.java
java -cp out RencanakuTests
```

Output yang diharapkan:

```
PASS  T1 positif: Task valid tersimpan di Map dan List
PASS  T2 negatif: durasi 0 -> DataTidakValidException
...
PASS  T13 negatif: tandai selesai ID tidak ada

Lulus: 13, Gagal: 0
```

Jika ada `FAIL`, proses keluar dengan exit code `1` — cocok untuk CI/laporan.

### 6.2 Uji Prolog (10 query)

**Prasyarat:** `prolog/fakta.pl` sudah dibuat (menu 6 di Java).

**Linux / macOS:**

```bash
swipl -q -s prolog/aturan.pl -s prolog/uji_query.pl -g jalankan_uji -t halt
```

**Windows (PowerShell / cmd):**

```powershell
swipl -q -s prolog\aturan.pl -s prolog\uji_query.pl -g jalankan_uji -t halt
```

Output yang diharapkan:

```
PASS  Q1 layak(t003,jam09) = false
PASS  Q2 layak(t002,jam09) = true
...
PASS  Q10 ada_siklus(t003) = false

SEMUA UJI LULUS
```

Catatan: `uji_query.pl` sudah memuat `aturan.pl` lewat `:- ensure_loaded(aturan).`,
jadi sebenarnya cukup:

```bash
swipl -q -s prolog/uji_query.pl -g jalankan_uji -t halt
```

---

## 7. Alur Demo Lengkap

Urutan ini aman untuk demo di depan dosen/reviewer.

```
1. javac -d out src/*.java
2. java -cp out RencanakuApp
   → 8 (muat data contoh)
   → 9 (lihat semua aktivitas)
   → 6 (ekspor fakta.pl)
   → 0 (keluar)
3. java -cp out RencanakuTests            (jika sudah dikompilasi bersama test)
4. swipl -q -s prolog/uji_query.pl -g jalankan_uji -t halt
5. swipl -s prolog/aturan.pl
   ?- layak(T, jam09).
   ?- dependensi_total(t003, D).
   ?- rekomendasi(T, S).
   ?- urutan_valid(U).
   ?- halt.
```

Tiga hal yang ditunjukkan:

- Java mengelola data + memvalidasi input.
- Java mengekspor fakta ke `fakta.pl` (jembatan).
- Prolog menalar dengan aturan dan backtracking.

---

## 8. Referensi Query Prolog

Semua query diasumsikan dijalankan setelah data contoh dimuat (menu 8 + menu 6 di Java).

| Query                        | Jenis          | Hasil yang diharapkan                                 |
| ---------------------------- | -------------- | ----------------------------------------------------- |
| `layak(t003, jam09).`        | Gagal          | `false` — `t002` belum selesai                        |
| `layak(t002, jam09).`        | Berhasil       | `true`                                                |
| `layak(t002, jam10).`        | Gagal (energi) | `false` — jam10 sedang < kebutuhan tinggi             |
| `layak(T, jam09).`           | Multi-solusi   | `T = t002` lalu `T = t004`                            |
| `dependensi_total(t003, D).` | Rekursif       | `D = t002`, lalu `D = t001`                           |
| `rekomendasi(T, S).`         | Gabungan       | 3 pasangan (`t002-jam09`, `t004-jam09`, `t004-jam10`) |
| `urutan_valid(U).`           | Backtracking   | 3 urutan valid (t002 sebelum t003)                    |
| `ada_siklus(t003).`          | Negatif        | `false` — data normal tidak siklik                    |
| `siap(t001).`                | Negatif        | `false` — sudah selesai                               |

Arti tingkat energi: `rendah < sedang < tinggi`. Tugas layak jika **energi slot ≥ kebutuhan tugas**.

---

## 9. Troubleshooting

| Gejala                                                    | Penyebab                                               | Solusi                                                                      |
| --------------------------------------------------------- | ------------------------------------------------------ | --------------------------------------------------------------------------- |
| `FileNotFoundException: prolog/fakta.pl`                  | Dijalankan dari folder salah                           | `cd` ke `rencanaku/` dulu, baru `java -cp out RencanakuApp`                 |
| Prolog tidak melihat perubahan data                       | Lupa ekspor fakta                                      | Setelah menu 1–4, jalankan menu `6`, lalu `?- make.` di Prolog              |
| `ERROR: Unknown procedure: layak/2`                       | `fakta.pl` belum ada / kosong                          | Jalankan Java dulu, menu 6                                                  |
| `command not found: javac`                                | JDK belum terpasang / PATH                             | Install JDK 17+, cek `javac -version`                                       |
| `command not found: swipl`                                | SWI-Prolog belum terpasang                             | Lihat [Instalasi SWI-Prolog](#3-instalasi-swi-prolog)                       |
| `package RencanakuApp does not exist` saat `java -cp out` | Belum compile                                          | Jalankan `javac -d out src/*.java` dulu                                     |
| `error: class file has wrong version`                     | Versi JDK beda                                         | Compile dan jalankan dengan JDK yang sama (`javac` dan `java` dari JDK 17+) |
| `Fakta tidak ditulis` saat menu 6                         | Izin folder / path tidak bisa dibuat                   | Jalankan dari folder yang bisa ditulis; cek pesan error Java                |
| Java crash saat input huruf                               | Seharusnya sudah ditangani                             | Catat sebagai temuan, perbaiki di M14                                       |
| `Prolog warning: Singleton variable`                      | Query pakai variabel bernama tapi tidak dipakai        | Gunakan `_` atau beri nama yang dipakai                                     |
| Output Prolog hanya `false`                               | Data belum diekspor, atau data tidak memenuhi rule     | Cek `fakta.pl`, pastikan menu 6 sudah dijalankan                            |
| `make/0` error di Prolog                                  | File `fakta.pl` tidak ditemukan relatif ke `aturan.pl` | Jalankan dari folder `rencanaku/`                                           |

### Tips debugging

- Lihat isi `prolog/fakta.pl` setelah menu 6 — pastikan ID sudah huruf kecil (`t001`) dan fakta sesuai.
- Di Prolog, coba `tugas(T).` untuk melihat semua tugas yang dimuat.
- Coba `slot_kosong(S).` untuk melihat slot yang dianggap kosong oleh Java.
- Coba `energi_user(S, L).` untuk melihat catatan energi.
- Jika query multi-solusi, jangan lupa tekan `;` untuk jawaban berikutnya.

---

## 10. Catatan AIAS

Sesuai ketentuan AI Assessment Scale pada Tugas Besar:

- Penggunaan Generative AI dicatat di `docs/log_ai.md`.
- Log memuat: **tanggal, alat, prompt ringkas, ringkasan keluaran, verifikasi manual**.
- Kode yang dihasilkan AI **wajib diverifikasi** dan **dipahami** oleh anggota kelompok.
- Setiap anggota harus bisa menjelaskan bagian yang menjadi tanggung jawabnya.

---

## Lisensi & Kontak

Proyek akademik untuk mata kuliah **Pemrograman Lanjut**, S1 Teknik Informatika.
Nama anggota dan NIM: _isi di sini sebelum submit_.
