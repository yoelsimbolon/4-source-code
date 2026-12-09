# Sistem Informasi PMB — Universitas Katolik Santo Thomas Medan

Proyek individu mata kuliah **Pemrograman Berorientasi Objek**.
Java 17+ · JavaFX 21 (FXML + CSS) · Maven · MongoDB Community · MongoDB Java Sync Driver.

## Cara menjalankan

1. Install **JDK 17+**, **Maven**, **MongoDB Community Server**, dan **MongoDB Compass**.
2. Pastikan service MongoDB berjalan di `mongodb://localhost:27017`.
3. (Opsional) Jalankan `database/init_db_pmb_unika.js` di MONGOSH Compass untuk membuat collection & index.
   Tanpa langkah ini pun aplikasi membuat semuanya otomatis.
4. Buka folder proyek di **Visual Studio Code** (Extension Pack for Java).
5. Jalankan:
   ```bash
   mvn clean javafx:run
   ```
   atau klik **Run** pada `Launcher.java`.

Saat pertama kali jalan, aplikasi mengisi **data simulasi** (fiktif):

| Peran | Username | Password |
|---|---|---|
| Admin / Panitia | `admin` | `admin123` |
| Calon mahasiswa (status diajukan) | `maria` | `password123` |
| Calon mahasiswa (lulus) | `grace` | `password123` |
| Calon mahasiswa (perlu perbaikan) | `kevin` | `password123` |
| Calon mahasiswa (masih draft) | `fransiskus` | `password123` |

Untuk mengulang data dari awal: hapus database `db_pmb_unika` di Compass, lalu jalankan ulang aplikasi.

Koneksi lain: `mvn javafx:run -Dpmb.mongo.uri=mongodb://host:port` atau variabel lingkungan `PMB_MONGO_URI`.

## Struktur

```
src/main/java/id/ac/ust/pmb/
├── Main.java, Launcher.java         # titik awal JavaFX
├── config/DatabaseConnection.java   # Singleton koneksi MongoDB
├── model/                           # kelas domain (OOP)
│   ├── BaseEntity (abstract) ─┬─ User (abstract) ─┬─ CalonMahasiswa
│   │                          │                   └─ Admin
│   │                          ├─ Biodata, ProgramStudi, Pendaftaran
│   │                          └─ Dokumen, Seleksi, Pengumuman
│   ├── Validatable (interface)
│   ├── enum: Role, StatusPendaftaran, StatusVerifikasi, JenisDokumen, JalurMasuk, HasilSeleksi, KategoriPengumuman
│   └── penilaian/  KriteriaPenilaian (interface) ← PenilaianReguler | PenilaianPrestasi | PenilaianBeasiswa
├── dao/                             # Repository<T> (interface) ← AbstractRepository<T> ← 7 repository
├── service/                         # logika bisnis (Auth, Pendaftaran, Dokumen, Seleksi, Pengumuman, Laporan)
├── controller/                      # BaseController (abstract) ← 17 controller halaman + Sidebar
└── util/                            # SceneManager, AlertUtil, PasswordUtil, Format, UiUtil
src/main/resources/id/ac/ust/pmb/
├── view/*.fxml                      # 16 halaman wajib + Kelola Pengumuman + 2 sidebar
└── css/style.css
```

## Peta penerapan OOP (untuk presentasi)

| Konsep | Lokasi |
|---|---|
| Class & Object | semua kelas `model/`, objek dibuat di service & controller |
| Encapsulation | atribut `private` + getter/setter; `Seleksi.setNilaiTes()` menolak nilai di luar 0–100; constructor private `DatabaseConnection` |
| Inheritance | `User → CalonMahasiswa/Admin`, `BaseEntity → semua entitas`, `AbstractRepository → *Repository`, `BaseController → *Controller`, `ValidationException → RuntimeException` |
| Polymorphism | `User.getDashboardView()` (login mengarah ke dashboard berbeda); `KriteriaPenilaian.hitung()` beda per jalur; `UserRepository.toEntity()` mengembalikan Admin/CalonMahasiswa; overriding `toDocument()`, `findAll()`, `tentukanHasil()` |
| Abstraction | abstract class `BaseEntity`, `User`, `AbstractRepository`, `BaseController`; interface `Repository<T>`, `Validatable`, `KriteriaPenilaian` |
| Constructor & Method | constructor bertingkat `super(...)`, method bisnis `Pendaftaran.ajukan()`, `Dokumen.tolak()` |
| Relasi objek | Composition `CalonMahasiswa ◆ Biodata`; Aggregation `Pendaftaran ◇ ProgramStudi`, `PendaftarView`; Association `Pendaftaran — Dokumen/Seleksi` (ObjectId) |
