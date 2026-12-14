# Tugas 5 - Refaktorisasi Akses Data dengan Pola DAO

**Mata Kuliah:** IF21W0508 - Praktikum Pemrograman II  
**NIM:** 243040011  
**Proyek:** `T05_243040011` (lanjutan dari `T04_243040011` dan `T03_243040011`)

---

## 1. Versi JDK, Database, & IDE
- **JDK:** OpenJDK 25.0.5 (target kompilasi Java 17 pada `pom.xml`).
- **Database:** MySQL / MariaDB (mis. Laragon pada `localhost:3306`, database `inventaris_243040011`).
- **Driver JDBC:** `com.mysql:mysql-connector-j` versi `9.1.0`.
- **IDE:** Visual Studio Code (*Extension Pack for Java*) atau IDE Java Maven standar (NetBeans / IntelliJ IDEA).

---

## 2. Struktur Proyek
```text
T05_243040011/
├── pom.xml
├── README.md
├── CHANGELOG.md
├── sql/
│   └── schema.sql                       # Skema DB, tabel barang (PK kode), & data awal
└── src/
    ├── main/java/inventaris/
    │   ├── Main.java                    # Composition root & pemilihan implementasi BarangDao
    │   ├── db/
    │   │   └── DbConfig.java            # Koneksi JDBC via environment variable
    │   ├── model/
    │   │   └── Barang.java              # Entitas Barang & hitung nilai persediaan
    │   ├── dao/
    │   │   ├── BarangDao.java           # Interface kontrak akses data (DAO)
    │   │   ├── JdbcBarangDao.java       # Implementasi DAO berbasis MySQL JDBC
    │   │   └── InMemoryBarangDao.java   # Implementasi DAO berbasis memori (RAM)
    │   ├── service/
    │   │   └── InventarisService.java   # Layanan bisnis & terjemahan error (bergantung ke interface)
    │   └── ui/
    │       ├── BarangTableModel.java    # AbstractTableModel tersinkron hasil data DAO
    │       └── InventarisFrame.java     # Form, pencarian, JTable, & SwingWorker (Constructor Injection)
    └── test/java/inventaris/
        └── InventarisJdbcTest.java      # Pengujian CRUD, pencarian, polimorfisme DAO, & gagal koneksi