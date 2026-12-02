# PROJECT PROGRESS
## Sistem Informasi & Antrean Poliklinik RS Sehat Sentosa

**Terakhir diperbarui:** 30 November 2026  
**Status proyek:** Tahap 5 selesai. Integrasi TTS dan Dual Monitor telah dilakukan, tetapi kondisi terbaru repository perlu dipulihkan dan diverifikasi.

Dokumen ini berisi riwayat pengerjaan, fitur yang telah selesai, keputusan desain, kondisi terakhir proyek, serta pekerjaan yang perlu dilanjutkan oleh AI coding assistant.

---

# 1. IDENTITAS DAN TUJUAN PROYEK

Nama proyek:

**Sistem Informasi & Antrean Poliklinik RS Sehat Sentosa**

Teknologi:
- Java 21
- JavaFX 21
- SQLite
- JDBC
- FXML
- Arsitektur MVC dan DAO

Lokasi proyek:

`D:\Project-SistemAntrian-Poli-RumahSakit`

Proyek ini dikembangkan sebagai proyek akademik Pemrograman Berorientasi Objek.

Kode harus:
- Mengikuti prinsip OOP.
- Memiliki pemisahan tanggung jawab yang jelas.
- Mengikuti arsitektur MVC dan DAO yang sudah digunakan.
- Mudah dipahami dan dipelihara mahasiswa semester 3.
- Tidak menggunakan abstraksi atau kompleksitas yang tidak diperlukan.

Tujuan proyek adalah membuat aplikasi desktop untuk membantu pengelolaan pasien, antrean poliklinik, pemeriksaan medis, rekam medis, resep, dan pelayanan farmasi.

---

# 2. STATUS KESELURUHAN PROYEK

Tahapan utama yang telah diselesaikan:

| Tahap | Pekerjaan | Status |
|---|---|---|
| Tahap 1 | Fondasi OOP | Selesai |
| Tahap 1.1 | Penyempurnaan dan konsistensi OOP | Selesai |
| Tahap 2 | Integrasi SQLite dan DAO | Selesai |
| Tahap 3 Bagian 1 | CRUD data master | Selesai |
| Tahap 3 Bagian 2 | Pendaftaran dan pencarian pasien | Selesai |
| Tahap 4 | Fitur operasional antrean | Selesai |
| Tahap 5.1 | Fondasi medis dan pemeriksaan dokter | Selesai |
| Tahap 5.2 | Resep obat dan antrean farmasi | Selesai |
| Tahap 5.3 | Integrasi, pengujian, dan finalisasi modul medis | Selesai |
| Integrasi tambahan | Text-to-Speech dan Dual Monitor | Pernah berhasil diintegrasikan, kondisi terbaru perlu diverifikasi |

Tahap 5 telah dinyatakan selesai berdasarkan pengujian otomatis dan pengujian GUI yang dikonfirmasi pengguna.

**Penting:** Jangan mengulang pembangunan Tahap 1–5 dari awal. Lakukan pengembangan lanjutan berdasarkan implementasi aktual yang sudah tersedia.

---

# 3. RIWAYAT PENGERJAAN

## Tahap 1 — Fondasi OOP

Membangun fondasi aplikasi dengan konsep Pemrograman Berorientasi Objek.

Fokus:
- Class dan Object.
- Encapsulation.
- Inheritance jika diperlukan.
- Polymorphism jika diperlukan.
- Pemisahan tanggung jawab class.
- Struktur dasar aplikasi.

Status: Selesai.

## Tahap 1.1 — Penyempurnaan OOP

Melakukan penyempurnaan struktur dan konsistensi implementasi OOP.

Fokus:
- Konsistensi struktur class.
- Pengelolaan tanggung jawab objek.
- Kerapian relasi antarkomponen.
- Menghindari duplikasi logika.

Status: Selesai.

## Tahap 2 — SQLite dan DAO

Mengintegrasikan database SQLite dan pola DAO.

Fokus:
- Koneksi database.
- Model.
- DAO.
- Operasi database.
- Pemisahan akses data dari controller.

Status: Selesai.

## Tahap 3 — CRUD dan Data Management

### Bagian 1: CRUD Master Data

Mengimplementasikan pengelolaan data master.

Status: Selesai dan telah dikonfirmasi melalui pengujian GUI.

### Bagian 2: Pendaftaran dan Pencarian Pasien

Mengimplementasikan pendaftaran pasien dan pencarian data pasien.

Status: Selesai dan telah dikonfirmasi melalui pengujian GUI.

## Tahap 4 — Fitur Operasional

Mengimplementasikan fitur operasional antrean.

Cakupan:
- Pengelolaan antrean.
- Pemanggilan antrean.
- Pengelolaan status antrean.
- Pencetakan tiket antrean.

Status: Selesai.

## Tahap 5 — Modul Medis

### Tahap 5.1 — Fondasi Medis dan Pemeriksaan Dokter

Mengimplementasikan:
- Alur pemeriksaan pasien.
- Pemilihan dokter pemeriksa aktual.
- Pencatatan hasil pemeriksaan.
- Fondasi rekam medis.

Status: Selesai.

### Tahap 5.2 — Resep Obat dan Antrean Farmasi

Mengimplementasikan:
- Resep obat.
- Banyak item obat dalam satu resep.
- Antrean farmasi.
- Pengelolaan status pelayanan farmasi.

Status: Selesai.

### Tahap 5.3 — Integrasi, Pengujian, dan Finalisasi

Melakukan integrasi seluruh modul medis dan farmasi.

Status: Selesai.

---

# 4. FITUR YANG SUDAH TERSEDIA

## A. Data Master

- Pengelolaan data master.
- Pengelolaan data pasien.
- Pengelolaan data dokter.
- Pengelolaan data poliklinik.
- Pengelolaan data terkait operasional aplikasi.

Detail implementasi harus mengikuti source code aktual.

## B. Pendaftaran Pasien

- Pendaftaran pasien.
- Pencarian pasien.
- Pemilihan poliklinik.
- Pembuatan tiket antrean.
- Validasi data pendaftaran.

## C. Antrean Poliklinik

- Pengelolaan nomor antrean.
- Pemanggilan pasien.
- Perubahan status antrean.
- Pencetakan tiket.
- Integrasi dengan proses pemeriksaan.

## D. Pemeriksaan Dokter

- Pemeriksaan pasien.
- Pencatatan diagnosis.
- Pencatatan hasil pemeriksaan.
- Pemilihan dokter pemeriksa aktual.
- Penyimpanan rekam medis.

## E. Resep Obat

- Pembuatan resep.
- Penambahan beberapa item obat.
- Penyimpanan data resep.
- Integrasi resep dengan antrean farmasi.

## F. Antrean Farmasi

Status antrean farmasi:
- MENUNGGU.
- SEDANG_DIPERSIAPKAN.
- SIAP_DIAMBIL.
- SUDAH_DIAMBIL.

Pengelolaan antrean menggunakan aturan FIFO yang telah disepakati.

## G. Text-to-Speech

Fitur pengumuman suara menggunakan Windows Speech API (SAPI).

Implementasi sebelumnya berada di:

`src/view/AudioAnnouncer.java`

Teknologi yang digunakan:
- Windows SAPI 5.
- COM object `SAPI.SpVoice`.
- VBScript sementara.
- Proses eksternal `cscript`.

Pemanggilan TTS dilakukan dari controller aplikasi.

Implementasi sebelumnya menjalankan proses audio di background thread agar tidak membekukan UI JavaFX.

## H. Dual Monitor / Public TV Display

Fitur tampilan antrean publik pada monitor kedua.

File yang sebelumnya terkait:
- `src/view/MonitorAntrianController.java`
- `src/view/MonitorAntrian.fxml`
- `src/view/TampilanController.java`

Fitur ini pernah berhasil diintegrasikan bersama TTS.

Jangan menghilangkan atau membuat ulang fitur tersebut tanpa alasan teknis yang jelas.

---

# 5. KEPUTUSAN DESAIN DAN ATURAN OPERASIONAL

## A. Dokter Pemeriksa

Keputusan yang telah disepakati:

1. Dokter penanggung jawab poliklinik menjadi pilihan default.
2. Petugas dapat memilih dokter pemeriksa aktual.
3. Dokter pengganti diperbolehkan.
4. NIP dokter pemeriksa aktual disimpan pada rekam medis.
5. Mengubah dokter pemeriksa tidak mengubah dokter penanggung jawab poliklinik.

Tujuannya agar sistem sesuai dengan kondisi pelayanan rumah sakit yang realistis.

## B. Aturan FIFO Antrean Farmasi

Aturan yang telah disepakati:

1. Antrean farmasi mengikuti FIFO.
2. Tiket sebelumnya yang masih MENUNGGU menghalangi tiket berikutnya untuk mulai diproses.
3. Tiket sebelumnya yang masih SEDANG_DIPERSIAPKAN juga menghalangi tiket berikutnya.
4. Tiket berikutnya dapat mulai diproses setelah tiket sebelumnya mencapai SIAP_DIAMBIL.
5. Tiket sebelumnya tidak harus sudah berstatus SUDAH_DIAMBIL agar tiket berikutnya dapat diproses.

Aturan ini sudah diterapkan dan diuji.

## C. Pendaftaran untuk Tanggal Mendatang

Fitur pendaftaran atau pemesanan antrean untuk tanggal kunjungan mendatang pernah diusulkan.

Namun:
- Belum termasuk cakupan implementasi saat ini.
- Jangan langsung mengimplementasikannya.
- Simpan sebagai ide pengembangan berikutnya.

## D. Kebijakan Duplikasi Pendaftaran

Kebijakan duplikasi pendaftaran sudah pernah dibahas dan diterapkan.

Jangan mengubah aturan tersebut tanpa:
- Audit implementasi aktual.
- Penjelasan dampak perubahan.
- Persetujuan pengguna.

---

# 6. KEPUTUSAN TERBARU FITUR TTS

Bagian ini merupakan keputusan terbaru pengguna dan harus menjadi acuan.

## A. Engine TTS

Pengguna memutuskan mempertahankan implementasi Windows SAPI sebelumnya.

Percobaan menggunakan Piper TTS dibatalkan.

Jangan:
- Mengintegrasikan Piper TTS.
- Mengganti engine TTS.
- Menambahkan model suara baru.
- Menggunakan layanan TTS cloud.
- Melakukan voice cloning.
- Mengubah karakter suara lama tanpa persetujuan pengguna.

Prioritasnya adalah memulihkan implementasi Windows SAPI seperti sebelum percobaan perubahan suara.

## B. Referensi Suara YouTube

Pengguna sebelumnya memberikan referensi:

`https://youtu.be/rCcRQKwki44?si=V_-rbJGYy3mg5w0J`

Namun, referensi tersebut tidak berhasil dianalisis secara langsung.

Rencana mengubah suara berdasarkan video dibatalkan.

Jangan melanjutkan percobaan tersebut tanpa instruksi baru.

## C. Format Pengumuman Terbaru

Format yang diinginkan:

**"Nomor antrean A 012. Budi Santoso."**

Ketentuan:
1. Menyebutkan nomor antrean terlebih dahulu.
2. Setelah itu langsung menyebutkan nama pasien.
3. Tidak perlu menyebut nama poliklinik.
4. Tidak perlu menggunakan kalimat "atas nama".
5. Tidak perlu menggunakan kalimat "silakan menuju".
6. Tidak perlu menggunakan kalimat "dipersilakan masuk".

Alasan:
Kode awal nomor antrean sudah membedakan poliklinik.

Contoh lain:

"Nomor antrean B 005. Siti Aminah."

Format ini harus dipertahankan.

---

# 7. KEPUTUSAN TERBARU FITUR DUAL MONITOR

Fitur Dual Monitor/Public TV Display termasuk cakupan proyek.

Fitur tersebut sebelumnya telah berhasil diintegrasikan bersama TTS.

Ketentuan:
- Pertahankan fitur monitor publik.
- Jangan menghilangkan controller atau FXML terkait.
- Jangan merusak alur pemeriksaan medis.
- Pastikan pembaruan tampilan mengikuti perubahan antrean.
- Jangan mengubah implementasi yang sudah berjalan tanpa alasan jelas.

Kondisi terakhir perlu diperiksa dari repository aktual karena terdapat konflik dan perubahan kode setelah integrasi sebelumnya.

---

# 8. HASIL PENGUJIAN TAHAP 5

Pada Tahap 5.3, laporan pengujian mencatat:

- 155 pemeriksaan otomatis berhasil.
- Build 37 file Java.
- Penyalinan 4 resource/FXML.
- `git diff --check` berhasil.
- 5 dari 5 pengujian integrasi GUI dikonfirmasi pengguna.

Rincian lima pengujian GUI:

1. Menyimpan pemeriksaan dengan beberapa item resep dan memastikan rekam medis serta tiket farmasi terbentuk.
2. Melihat antrean farmasi, tanggal, pasien, detail resep, dan status.
3. Memproses tiket farmasi dari MENUNGGU sampai SUDAH_DIAMBIL.
4. Menyimpan pemeriksaan tanpa resep dan memastikan pemeriksaan tetap selesai tanpa membuat tiket farmasi.
5. Restart aplikasi dan memastikan rekam medis serta tiket farmasi tetap tersimpan.

Pengujian FIFO juga:
- Memiliki pengujian otomatis.
- Telah dikonfirmasi berhasil melalui pengujian GUI pengguna.

**Catatan:** hasil tersebut merupakan hasil pengujian Tahap 5.3, bukan bukti bahwa kondisi terbaru TTS dan Dual Monitor telah lulus seluruh pengujian ulang.

---

# 9. KONDISI DATABASE

Database utama:

`rumahsakit.db`

Kondisi pada akhir Tahap 5.3:
- Schema versi 2.
- 8 tiket antrean.
- 4 rekam medis.
- 3 resep.
- 3 tiket farmasi.
- 9 riwayat perubahan status.
- 0 foreign key violations.

Angka tersebut merupakan catatan historis, bukan hasil pemeriksaan database terbaru.

Aturan:
- Jangan menghapus database utama.
- Jangan mereset database.
- Jangan menimpa database utama.
- Jangan menjalankan migrasi terhadap database utama tanpa persetujuan eksplisit.
- Gunakan database terisolasi untuk pengujian.
- Pertahankan seluruh backup.
- Pertahankan direktori `.regression-run*`.

---

# 10. RIWAYAT KONFLIK GIT

Bagian ini sangat penting untuk pekerjaan selanjutnya.

## A. Konflik Sebelumnya

Pengguna pernah melakukan `git pull` dari repository teman.

Hasil audit sebelumnya melaporkan:
- Branch `main`.
- Local branch ahead 2 commits dan behind 1 commit dari `origin/main`.
- Proses merge masih berlangsung.
- Terdapat konflik pada `src/view/TampilanController.java`.
- File `src/view/MonitorAntrianController.java` memiliki perubahan dari remote.

Konflik `TampilanController.java` berkaitan dengan perbedaan antara:
- Implementasi lokal Tahap 5 yang menggunakan modal `Pemeriksaan.fxml`.
- Implementasi remote yang menggunakan alur pemeriksaan lama.

Keputusan teknis:
- Pertahankan alur pemeriksaan medis Tahap 5.
- Pertahankan pemanggilan monitor setelah pemeriksaan berhasil disimpan.
- Jangan menghilangkan fitur medis.

## B. Perubahan dari Repository Teman

Commit remote yang pernah diaudit:

`7e79c6c`

Pesan:

`fix: perbaiki pembacaan pasien aktif di monitor dan fallback path FXML`

Perubahan yang dianggap sesuai:
- Monitor menggunakan `getPasienSedangDiperiksa()` untuk memperoleh pasien aktif.

Perubahan tersebut perlu dipertahankan apabila masih sesuai dengan implementasi akhir.

## C. Percobaan Perubahan Suara TTS

Setelah integrasi TTS dan Dual Monitor sebelumnya berjalan normal, pengguna mencoba mengubah karakter suara TTS berdasarkan referensi YouTube.

Rencana perubahan:
- Mengganti karakter suara.
- Mencoba alternatif TTS.
- Mengevaluasi Piper TTS.

Namun, pengguna akhirnya membatalkan rencana tersebut dan ingin kembali ke Windows SAPI.

Pengguna kemudian melaporkan bahwa proyek kembali mengalami konflik atau masalah setelah percobaan perubahan suara.

**Kondisi konflik terbaru belum diaudit dan belum boleh dianggap selesai.**

---

# 11. PEKERJAAN YANG HARUS DILANJUTKAN

Prioritas pekerjaan berikutnya adalah memulihkan kondisi repository dan TTS.

## Prioritas 1 — Audit Kondisi Repository

Lakukan pemeriksaan read-only terhadap:

1. `git status`.
2. Branch aktif.
3. Status merge atau rebase.
4. Staged changes.
5. Unstaged changes.
6. Untracked files.
7. File yang mengalami konflik.
8. Riwayat commit terbaru.
9. Perubahan sejak integrasi TTS dan Dual Monitor.

Jangan mengasumsikan kondisi Git masih sama dengan audit sebelumnya.

## Prioritas 2 — Audit Implementasi TTS

Periksa:
- `AudioAnnouncer.java`.
- Pemanggilan TTS pada `TampilanController.java`.
- Pemanggilan ulang audio pada `MonitorAntrianController.java`.
- Semua file yang berkaitan dengan percobaan perubahan suara.

Identifikasi:
- Apakah implementasi Windows SAPI lama masih utuh.
- Apakah ada kode Piper yang masuk ke proyek.
- Apakah format pengumuman terbaru sudah diterapkan.
- Apakah perubahan tersebut menyebabkan konflik.

## Prioritas 3 — Pemulihan TTS

Setelah kondisi repository dipahami:

1. Kembalikan implementasi TTS ke Windows SAPI sebelumnya jika diperlukan.
2. Hapus atau batalkan hanya perubahan percobaan Piper yang memang aman untuk dibatalkan.
3. Pertahankan seluruh perubahan lokal lain.
4. Terapkan format pengumuman terbaru.
5. Jangan mengubah fitur lain yang tidak berkaitan.

## Prioritas 4 — Validasi Integrasi

Periksa:
- Pemanggilan antrean.
- Pengumuman suara.
- Monitor publik.
- Refresh monitor setelah pemanggilan antrean.
- Refresh monitor setelah pemeriksaan berhasil disimpan.
- Integrasi pemeriksaan medis Tahap 5.

Jangan sampai pemulihan TTS merusak Dual Monitor atau modul medis.

## Prioritas 5 — Build dan Pengujian

Setelah pemulihan:
- Build seluruh source Java.
- Jalankan regression test relevan.
- Validasi FXML.
- Jalankan `git diff --check`.
- Periksa status konflik Git.
- Pastikan database utama tidak berubah.

Pengujian GUI, suara speaker, dan monitor fisik tetap harus dilakukan pengguna secara manual.

---

# 12. ATURAN KEAMANAN GIT

Selama pemulihan:

Dilarang menjalankan perintah destruktif berikut tanpa izin eksplisit:

- `git reset`
- `git restore`
- `git checkout`
- `git clean`

Juga dilarang:
- Menghapus file yang tidak diketahui.
- Menghapus file backup.
- Menghapus direktori regression test.
- Menimpa database utama.
- Membuat commit.
- Melakukan push.
- Membuat merge commit.
- Menghilangkan perubahan lokal yang tidak berkaitan.

Jika terdapat konflik yang tidak dapat diselesaikan dengan aman, berhenti dan laporkan.

---

# 13. IDE PENGEMBANGAN BERIKUTNYA

Beberapa pengembangan yang pernah dipertimbangkan:

- Pendaftaran pasien untuk tanggal mendatang.
- Penyempurnaan UI/UX.
- Peningkatan validasi.
- Penanganan error.
- Dokumentasi pengguna.
- Persiapan distribusi aplikasi.

Semua ini belum otomatis menjadi pekerjaan aktif.

Jangan langsung mengimplementasikan pengembangan baru sebelum kondisi repository dipulihkan dan pengguna memberikan persetujuan.

---

# 14. PEDOMAN AI CODING ASSISTANT

Setiap AI coding assistant yang melanjutkan proyek wajib membaca:

1. `AI_CONTEXT.md`
2. `PROJECT_PROGRESS.md`
3. `.github/copilot-instructions.md`

Kemudian:

1. Audit repository aktual.
2. Bandingkan dengan dokumentasi.
3. Identifikasi pekerjaan yang belum selesai.
4. Jangan mengulang fitur yang sudah selesai.
5. Jangan mengubah keputusan pengguna.
6. Jangan mengasumsikan status Git atau database.
7. Kerjakan hanya tugas yang diminta.

Setiap pekerjaan harus memiliki laporan:

- Ringkasan pekerjaan.
- File yang diubah.
- Alasan perubahan.
- Hasil build.
- Hasil pengujian.
- Masalah tersisa.
- Pengujian manual yang diperlukan.

Jangan mengklaim pengujian GUI berhasil tanpa konfirmasi pengguna.

---

# 15. STATUS AKHIR DAN ARAHAN UTAMA

**Kondisi proyek yang harus dipahami:**

- Tahap 1 sampai Tahap 5 telah selesai.
- Modul medis dan farmasi telah selesai diuji.
- TTS Windows SAPI sebelumnya telah tersedia.
- Dual Monitor sebelumnya telah berhasil diintegrasikan.
- Pengguna membatalkan rencana Piper TTS.
- Pengguna ingin kembali ke suara Windows SAPI sebelumnya.
- Format pengumuman terbaru adalah nomor antrean diikuti nama pasien.
- Repository dilaporkan kembali mengalami konflik atau masalah setelah percobaan perubahan suara.
- Kondisi aktual konflik masih harus diperiksa.

**Tugas utama selanjutnya: audit, pulihkan, dan validasi kondisi proyek tanpa merusak fitur yang sudah selesai.**

Jangan memulai pengembangan fitur baru sebelum pekerjaan pemulihan selesai dan disetujui pengguna.

---

**END OF PROJECT PROGRESS**