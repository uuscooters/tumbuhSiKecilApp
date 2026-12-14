# 🌱 Tumbuh si Kecil

**Tumbuh si Kecil** adalah aplikasi *Smart Parenting* berbasis **Spring Boot (Java 21)** dan **Flutter** untuk memantau tumbuh kembang anak usia **0–60 bulan (0–5 tahun)** berdasarkan standar kurva **WHO (LMS Box-Cox)** serta pencatatan jadwal **18 Imunisasi Dasar IDAI**.

---

## ✨ Fitur Utama

### 📱 Mobile App (Flutter)
- **Autentikasi & Multi-Profil Anak:** Login/Register berbasis JWT Token (`flutter_secure_storage`) dan manajemen profil anak.
- **Kurva Pertumbuhan WHO Dual-Phase (`fl_chart`):** Grafik interaktif Berat Badan menurut Usia (BB/U) terbagi dalam fase **0–24 Bulan** dan **2–5 Tahun**.
- **Panduan Nutrisi & MPASI Cerdas (Standar IDAI):** Rekomendasi tekstur, frekuensi makan, dan bahan pangan lokal sesuai usia & status Z-Score anak.
- **Buku Imunisasi Digital IDAI:** Pelacakan 18 vaksin rekomendasi IDAI dengan filter status (*Akan Datang*, *Terlewat*, *Selesai*) beserta riwayat faskes & nomor batch.
- **Pengingat Notifikasi Lokal:** Alarm terjadwal otomatis untuk H-2 jadwal imunisasi & pengingat rutin Posyandu bulanan (`flutter_local_notifications`).
- **Ekspor Kartu Medsos (PNG):** Berbagi kartu status tumbuh kembang anak ke WhatsApp/Instagram (`RepaintBoundary` + `share_plus`).
- **Ekspor Laporan PDF Buku KIA (Fitur VIP):** Mencetak dokumen medis A4 lengkap berisi identitas, tabel riwayat penimbangan WHO, dan rekap imunisasi (`pdf` + `printing`).
- **Sistem Freemium & Midtrans Payment:** Pembatasan 1 profil anak pada akun gratis dan upgrade VIP terintegrasi **Midtrans Snap API** (QRIS, E-Wallet, VA).

### ⚙️ Backend API (Spring Boot)
- **Clean Architecture (DDD / Ports & Adapters):** Pemisahan tegas antara `domain`, `application`, `infrastructure`, dan `presentation`.
- **Kalkulator Z-Score WHO LMS:** Perhitungan otomatis status gizi (`Weight-for-Age`) & deteksi dini stunting (`Height-for-Age`) usia 0–60 bulan.
- **Auto-Generate Jadwal Vaksin IDAI:** Otomatis membuat 18 jadwal vaksin saat profil anak didaftarkan.
- **Midtrans Snap & Webhook Verifier:** Pembuatan transaksi pembayaran dan validasi callback menggunakan **SHA-512 Signature Key**.

---

## 🛠️ Tech Stack

| Layer | Teknologi |
| :--- | :--- |
| **Backend** | Java 21, Spring Boot, Spring Security (JWT), Spring Data JPA, PostgreSQL |
| **Mobile** | Flutter, Dart, `flutter_bloc`, `get_it`, `fpdart`, `dio`, `fl_chart`, `pdf`, `printing`, `flutter_local_notifications` |
| **Payment** | Midtrans Snap API |
| **Testing** | JUnit 5, Mockito, `flutter_test` |

---

## 📂 Struktur Proyek (Monorepo)

```text
Tumbuh si Kecil/
├── Be/
│   └── tumbuih-si-kecil-backend/   # Spring Boot REST API (Clean Architecture DDD)
├── MobileApp/
│   └── tumbuh_sikecil_app/         # Flutter App (Clean Architecture + BLoC)
├── .gitignore
└── README.md
```

---

## 🚀 Cara Menjalankan Proyek

### 1. Menjalankan Backend (`Be/tumbuih-si-kecil-backend`)
1. Pastikan **PostgreSQL** berjalan dan buat database `tumbuh_si_kecil_db`.
2. Atur *Environment Variables* berikut sebelum menjalankan server:
   - `DB_USERNAME` (default: `postgres`)
   - `DB_PASSWORD` (password PostgreSQL lokal Anda)
   - `JWT_SECRET` (minimal 32 karakter)
   - `MIDTRANS_SERVER_KEY` (dari Dashboard Midtrans Sandbox)
   - `MIDTRANS_CLIENT_KEY`
3. Jalankan backend:
   ```bash
   cd Be/tumbuih-si-kecil-backend
   ./mvnw spring-boot:run
   ```
4. Jalankan Unit Test Backend:
   ```bash
   ./mvnw test
   ```

### 2. Menjalankan Mobile App (`MobileApp/tumbuh_sikecil_app`)
1. Sesuaikan `baseUrl` di `lib/core/constants/api_endpoint.dart` (`http://10.0.2.2:8080/api/v1/` untuk Emulator Android).
2. Install dependensi dan jalankan aplikasi:
   ```bash
   cd MobileApp/tumbuh_sikecil_app
   flutter pub get
   flutter run
   ```
3. Jalankan Unit Test Flutter:
   ```bash
   flutter test
   ```
