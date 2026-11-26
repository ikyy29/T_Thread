# Caffe Upnormal - Java Thread & Database

Tugas **5C - Java Coding Practice: Thread and Database (2026)**, mata kuliah Pemrograman Berorientasi Objek, PSTI FT Unram.

- **Nama** : Muhammad Rizky Hisyam
- **NIM**  : F1D02410018

## Deskripsi
Aplikasi Java Swing sederhana untuk mengelola data menu di **Caffe Upnormal** (CRUD: tambah, lihat, ubah, hapus).
Data disimpan di database MySQL (Laragon) memakai JDBC dengan pola **DAO**, dan setiap akses database dijalankan di **thread terpisah** supaya GUI tidak macet.

## Ketentuan Tugas
| No | Ketentuan | Implementasi |
|---|---|---|
| 1 | SQL connector .jar di folder project | `lib/mysql-connector-j-x.x.x.jar`, di-import di *JAVA PROJECTS > Referenced Libraries* |
| 2 | DAO: Connection, PreparedStatement, Transaction, ResultSet | `DBUtil.java` (Connection), `MenuDAO.java` (PreparedStatement, ResultSet di `getAll()`, transaction `setAutoCommit(false)` / `commit()` / `rollback()` di insert, update, delete) |
| 3 | DB on a thread > invokeLater > UI/GUI | Query dijalankan di `new Thread(...)`, hasilnya ditampilkan lewat `SwingUtilities.invokeLater(...)` |
| 4 | Click handler > disable button > label "Saving..." | Saat tombol diklik, semua tombol di-disable dan label menampilkan "Saving..." sampai selesai |

## Struktur Project
```
CaffeUpnormal/
├── lib/mysql-connector-j-x.x.x.jar
├── screenshots/
├── src/
│   ├── Main.java
│   ├── model/Menu.java
│   ├── dao/DBUtil.java
│   ├── dao/MenuDAO.java
│   └── gui/MenuGUI.java
├── database.sql
└── README.md
```
- **model** : class `Menu` (id, nama, kategori, harga, stok)
- **dao**   : koneksi database dan semua query SQL
- **gui**   : tampilan Swing, tidak berisi SQL

## Database
Database `caffe_upnormal`, tabel `menu`:

| Kolom | Tipe |
|---|---|
| id | INT, PRIMARY KEY, AUTO_INCREMENT |
| nama | VARCHAR(100) |
| kategori | VARCHAR(30) |
| harga | INT |
| stok | INT |

## Cara Menjalankan
1. Jalankan Laragon > **Start All**.
2. Klik **Database** (HeidiSQL), lalu jalankan isi file `database.sql`.
3. Taruh file `mysql-connector-j-x.x.x.jar` di folder `lib/`.
4. Buka folder project di VS Code, pastikan jar ada di *Referenced Libraries*.
5. Jalankan `src/Main.java`.

## Alur Thread
```
Klik tombol (EDT)
  -> disable tombol
  -> label "Saving..."
  -> new Thread: query ke database (insert/update/delete)
  -> SwingUtilities.invokeLater: refresh tabel, ubah label, enable tombol
```
Contoh kode (tombol Tambah):
```java
setTombol(false);                       // 1. disable tombol
lblStatus.setText("Saving...");         // 2. tampilkan "Saving..."

new Thread(() -> {                      // 3. DB di thread lain
    try {
        dao.insert(m);
        SwingUtilities.invokeLater(() -> {   // 4. update GUI
            kosongkanForm();
            loadData("Menu berhasil ditambah");
        });
    } catch (Exception ex) {
        SwingUtilities.invokeLater(() -> tampilError(ex));
    }
}).start();
```

## Transaction
```java
conn.setAutoCommit(false);   // mulai transaction
try {
    ps.executeUpdate();
    conn.commit();           // berhasil -> simpan
} catch (SQLException e) {
    conn.rollback();         // gagal -> batalkan
}
```

## Screenshot
**Tampilan awal**
![Tampilan awal](screenshots/1-tampilan-awal.png)

**Saat menyimpan ("Saving...", tombol disable)**
![Saving](screenshots/2-saving.png)

**Setelah berhasil**
![Berhasil](screenshots/3-berhasil.png)

**Data di database (HeidiSQL)**
![HeidiSQL](screenshots/4-heidisql.png)