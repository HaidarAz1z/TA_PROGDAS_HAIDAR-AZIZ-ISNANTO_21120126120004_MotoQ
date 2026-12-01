# MotoQ - Antrean Loket BengkeL Motor Harian

**MotoQ** adalah aplikasi desktop manajemen antrean berbasis Graphical User Interface (GUI) yang dirancang khusus untuk mengatur alur pelayanan harian di bengkel sepeda motor. Aplikasi ini mengelola pemisahan jalur antrean berdasarkan kategori layanan.

Proyek ini disusun untuk memenuhi **Tugas Akhir Praktikum Pemrograman Dasar 2026**

---

## Identitas Penyusun

* **Nama:** Haidar Aziz Isnanto
* **NIM:** 21120126120004
* **Program Studi:** Teknik Komputer - Universitas Diponegoro
* **Mata Kuliah:** Praktikum Pemrograman Dasar (2026)

---

## Fitur Utama
1. **Registrasi & Validasi Pelanggan Otomatis**
* Formulir pendaftaran cepat dengan validasi untuk mencegah pendaftaran nomor pelat kendaraan ganda yang masih aktif di dalam antrean
2. Pemisahan Jalur Layanan
* Mengelompokkan antrean ke dalam dua jalur pelayanan terpisah
3. Pratinjau Tiket & Kalkulasi Estimasi Tunggu
* Menampilkan kartu nomor tiket terbaru secara instan beserta perhitungan waktu tunggu pelanggan
4. Tabel Pemantauan & Riwayat Real Time
* Memisahkan daftar antrean menunggu dan riwayat selesai & dilewati dalam tab yang diperbarui ketika terjadi perubahan status
5. Dasbor Waktu & Statistik Harian
* Menampilkan penunjuk tanggal dan jam digital real-time serta ringkasan jumlah kendaraan

## Implementasi Modul Praktikum

| No |	Modul Praktikum |	Implementasi |
| :- | :--- | :--- |
| 1 |	Variabel, Tipe Data, dan Array | Penggunaan tipe data int dan String serta Array 2 dua dimensi |
| 2 |	Pengkondisian |	Memvalidasi input wajib isi (nama.isEmpty() dan plat.isEmpty()), mengecek duplikasi nomor pelat aktif, memeriksa status loket kosong atau sedang melayani, menampilkan teks estimasi dengan operator ternary, serta menangani galat menggunakan try-catch (IllegalStateException dan IOException) |
| 3 |	Perulangan |	Menggunakan perulangan for (String[] k : kolomConfig) untuk membentuk kolom secara dinamis , iterasi pemeriksaan pelat ganda dan kalkulasi antrean |
| 4 |	Function & Method |	Memecah program ke dalam method modular sesuai tugasnya: pembangunan tata letak, helper komponen, pemroses aksi, dan pembaru tampilan |
| 5 |	OOP I |	Membagi arsitektur aplikasi ke dalam beberapa kelas sesuai dengan perannya serta inner class untuk membungkus komponen kartu tiap loket | 
| 6 |	OOP II |	Menerapkan enkapsulasi dengan membatasi akses atribut meenggunakan modifier private dan menyediakan akses terkontrol melalui getter serta pewarisan |
| 7 |	Struktur Data |	Menerapkan struktur data queue berprinsip FIFO (First-In, First-Out) untuk memisahkan jalur antrean |
| 8 |	GUI Programming |	Membangun antarmuka desktop berbasis JavaFX menggunakan panel tata letak, komponen input, komponen tampilan data, dan dialog interaktif |
