# Copilot Instructions

Sebelum mengerjakan tugas, baca `AI_CONTEXT.md` sebagai konteks utama proyek.

## Aturan Wajib

1. Audit source code dan kondisi Git sebelum melakukan perubahan.
2. Ikuti arsitektur MVC dan DAO yang sudah digunakan.
3. Jangan melakukan overengineering.
4. Jangan mengubah fitur di luar permintaan pengguna.
5. Jangan menghapus atau menimpa perubahan lokal pengguna.
6. Jangan menjalankan perintah Git destruktif seperti `reset`, `restore`, `checkout`, dan `clean`.
7. Jangan commit, push, atau membuat merge commit tanpa izin eksplisit.
8. Jangan mengubah database utama `rumahsakit.db` atau menjalankan migrasi terhadapnya tanpa izin.
9. Gunakan database terisolasi untuk pengujian.
10. Jangan mengganti Windows SAPI atau mengubah TTS tanpa persetujuan.
11. Jangan mengklaim pengujian GUI berhasil tanpa konfirmasi pengguna.

## Alur Kerja

Sebelum perubahan:
- Periksa implementasi aktual.
- Identifikasi penyebab masalah.
- Buat rencana perubahan yang sesuai permintaan.

Sesudah perubahan:
- Build seluruh source Java.
- Jalankan tes otomatis yang relevan.
- Jalankan `git diff --check`.
- Audit perubahan file.

## Laporan

Laporkan:
- Ringkasan perubahan.
- Daftar file yang diubah.
- Hasil build dan pengujian.
- Masalah yang belum selesai.

Berhenti setelah pekerjaan yang diminta selesai. Jangan melanjutkan ke tahap berikutnya tanpa persetujuan pengguna.

Jika ada informasi yang bertentangan, prioritaskan instruksi terbaru pengguna dan kondisi aktual repository.