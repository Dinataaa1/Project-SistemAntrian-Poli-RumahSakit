# AI CONTEXT — SISTEM INFORMASI & ANTREAN POLIKLINIK RS SEHAT SENTOSA

## 1. Identitas Proyek

Nama: Sistem Informasi & Antrean Poliklinik RS Sehat Sentosa.

Teknologi:
- Java 21
- JavaFX 21
- SQLite
- JDBC
- FXML
- Arsitektur MVC dan DAO

Project root:
`D:\Project-SistemAntrian-Poli-RumahSakit`

Proyek ini merupakan proyek akademik PBO. Kode harus mudah dipahami dan dipelihara oleh mahasiswa semester 3, tanpa overengineering.

## 2. Kondisi Proyek

Tahap yang sudah diselesaikan:
- Tahap 1: Fondasi OOP.
- Tahap 1.1: Penyempurnaan OOP.
- Tahap 2: SQLite dan DAO.
- Tahap 3: CRUD dan pengelolaan data.
- Tahap 4: Fitur operasional antrean.
- Tahap 5.1: Fondasi medis dan pemeriksaan dokter.
- Tahap 5.2: Resep obat dan antrean farmasi.
- Tahap 5.3: Integrasi, pengujian, dan finalisasi.

Fitur yang sudah tersedia:
- Pengelolaan data master.
- Pendaftaran pasien.
- Antrean poliklinik.
- Pemanggilan antrean.
- Pencetakan tiket.
- Pemeriksaan dokter.
- Rekam medis.
- Resep obat.
- Antrean farmasi.
- Text-to-Speech (TTS).
- Dual Monitor/Public TV Display.

Tahap 5 sudah dinyatakan selesai dan pengujian integrasi GUI telah dikonfirmasi pengguna.

## 3. Arsitektur dan Aturan Pengembangan

- Pertahankan pola MVC dan DAO yang sudah ada.
- Jangan memindahkan tanggung jawab antar-layer tanpa alasan kuat.
- Periksa implementasi aktual sebelum mengubah kode.
- Ikuti pola penamaan dan struktur proyek yang sudah ada.
- Hindari duplikasi kode.
- Hindari overengineering dan abstraksi yang tidak diperlukan.
- Jangan mengubah fitur yang sudah berjalan jika tidak diperlukan oleh tugas.
- Jangan menganggap build berhasil berarti seluruh fitur sudah benar.

## 4. Aturan Operasional Rumah Sakit

Rancang aturan berdasarkan praktik rumah sakit yang masuk akal, bukan hanya kemudahan implementasi.

Dokter pemeriksa:
- Dokter penanggung jawab poli menjadi pilihan default.
- Petugas dapat memilih dokter pemeriksa aktual, termasuk dokter pengganti.
- NIP dokter pemeriksa aktual disimpan dalam rekam medis.
- Mengubah dokter pemeriksa tidak mengubah dokter penanggung jawab poli.

Antrean farmasi:
- Mengikuti FIFO.
- Tiket sebelumnya yang masih MENUNGGU atau SEDANG_DIPERSIAPKAN menghalangi tiket berikutnya untuk mulai diproses.
- Tiket berikutnya dapat mulai diproses setelah tiket sebelumnya mencapai SIAP_DIAMBIL.
- Status SUDAH_DIAMBIL tetap tersimpan.

Pendaftaran:
- Kebijakan duplikasi pendaftaran mengikuti aturan yang sudah diterapkan dalam kode.
- Jangan mengubah aturan duplikasi tanpa audit dan persetujuan pengguna.

## 5. TTS dan Dual Monitor

Kedua fitur ini sekarang termasuk dalam cakupan proyek.

TTS:
- Implementasi sebelumnya menggunakan Windows SAPI melalui `AudioAnnouncer.java`.
- Jangan mengganti engine TTS atau menambahkan model suara baru tanpa persetujuan pengguna.
- Rencana Piper TTS dibatalkan.
- Pertahankan implementasi suara Windows SAPI yang lama jika tidak ada instruksi baru.

Format pengumuman terbaru yang diinginkan:

"Nomor antrean A 012. Budi Santoso."

Ketentuan:
- Sebut nomor antrean terlebih dahulu.
- Langsung sebut nama pasien.
- Tidak perlu menyebut nama poli.
- Tidak perlu kalimat "silakan menuju", "dipersilakan masuk", atau "atas nama".
- Kode awal nomor antrean sudah membedakan poli.

Dual Monitor:
- Pertahankan fitur monitor antrean publik.
- Pastikan integrasi tidak merusak alur pemeriksaan medis dan antrean.

## 6. Aturan Database

- Database utama bernama `rumahsakit.db`.
- Schema database saat ini versi 2.
- Jangan menjalankan migrasi pada database utama tanpa persetujuan eksplisit.
- Jangan mereset, mengganti, atau menimpa database utama.
- Gunakan database terisolasi untuk pengujian.
- Pertahankan seluruh backup database dan direktori regression test.

## 7. Aturan Git dan Keamanan Perubahan

- Jangan menjalankan `git reset`, `git restore`, `git checkout`, atau `git clean` yang berpotensi menghilangkan perubahan pengguna.
- Jangan menghapus file atau folder tanpa persetujuan.
- Jangan commit atau push tanpa instruksi eksplisit.
- Jangan membuat merge commit tanpa persetujuan.
- Pertahankan perubahan lokal dan file untracked.
- Audit kondisi Git sebelum melakukan perubahan.

## 8. Prosedur Setiap Pekerjaan

Sebelum mengubah kode:
1. Audit kode terkait.
2. Identifikasi masalah dan penyebabnya.
3. Jelaskan rencana perubahan.
4. Pastikan perubahan tidak merusak fitur lain.

Sesudah mengubah kode:
1. Build seluruh source Java.
2. Jalankan pengujian otomatis yang relevan.
3. Jalankan `git diff --check`.
4. Periksa perubahan file.
5. Laporkan hasil secara transparan.

Laporan wajib memuat:
- Ringkasan pekerjaan.
- File yang diubah.
- Alasan perubahan.
- Hasil build.
- Hasil pengujian.
- Masalah yang masih tersisa.

Jangan mengklaim pengujian GUI berhasil tanpa konfirmasi pengguna.

## 9. Cara Bekerja dengan Pengguna

Pengguna adalah mahasiswa semester 3 D4 Teknik Informatika.

Karena itu:
- Gunakan penjelasan bahasa Indonesia yang jelas.
- Hindari istilah akademis berlebihan.
- Jelaskan alasan teknis perubahan.
- Jangan langsung mengerjakan tahap berikutnya tanpa persetujuan.
- Jika ada keputusan desain yang belum jelas, tanyakan dahulu.
- Jangan membuat asumsi bahwa pekerjaan sudah disetujui hanya karena pernah dibahas.

## 10. Instruksi Utama

Dokumen ini merupakan konteks dasar proyek, bukan izin untuk mengubah seluruh proyek.

Selalu ikuti instruksi terbaru pengguna. Jika ada konflik antara dokumen ini dan instruksi terbaru pengguna, prioritaskan instruksi terbaru tersebut.

Selalu audit kondisi aktual repository sebelum mengambil tindakan.