package dao;

import antrian.Antrian;
import antrian.StatusAntrian;
import model.Pasien;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Interface kontrak operasi akses data untuk transaksi {@link Antrian}.
 *
 * @author Ragil Rohmat Dinata, Irtadho Zainul Falah, Prinsa Daffa Nanda A
 * @version 2.3
 */
public interface AntrianDAO {

    /**
     * Mendaftarkan pasien dan menyimpan tiket antrean secara atomik dalam satu transaksi.
     * Mengambil nomor antrean berikutnya secara aman (MAX + 1) dan mengisi generated key idDatabase.
     *
     * @param pasien   objek pasien (disimpan jika baru)
     * @param idPoli   ID poli tujuan
     * @param keluhan  keluhan pasien
     * @param tanggal  tanggal kunjungan
     * @return objek {@link Antrian} yang sudah memiliki idDatabase dan nomorAntrian resmi
     * @throws SQLException jika transaksi gagal atau melanggar constraint partial index
     */
    Antrian daftarAntrianBaru(Pasien pasien, int idPoli, String keluhan, LocalDate tanggal) throws SQLException;

    /**
     * Mencari tiket antrean berdasarkan ID database (Primary Key).
     *
     * @param idDatabase ID antrean
     * @return objek {@link Antrian} jika ditemukan, atau null jika tidak ada
     * @throws SQLException jika terjadi kesalahan database
     */
    Antrian cariBerdasarkanId(int idDatabase) throws SQLException;

    /**
     * Mengambil seluruh riwayat antrean berdasarkan tanggal kunjungan tertentu.
     *
     * @param tanggal tanggal kunjungan
     * @return list tiket antrean
     * @throws SQLException jika terjadi kesalahan database
     */
    List<Antrian> ambilRiwayatBerdasarkanTanggal(LocalDate tanggal) throws SQLException;

    /**
     * Mengambil antrean berdasarkan ID poli, tanggal, dan status tertentu.
     *
     * @param idPoli  ID poli
     * @param tanggal tanggal kunjungan
     * @param status  status antrean yang dicari
     * @return list antrean terurut berdasarkan nomor_antrian ASC
     * @throws SQLException jika terjadi kesalahan database
     */
    List<Antrian> ambilAntrianBerdasarkanPoliDanStatus(int idPoli, LocalDate tanggal, StatusAntrian status) throws SQLException;

    /**
     * Mengubah status tiket antrean dengan validasi transisi status yang ketat:
     * - MENUNGGU -> SEDANG_DIPERIKSA
     * - MENUNGGU -> BATAL
     * - SEDANG_DIPERIKSA -> SELESAI
     *
     * @param idDatabase    ID antrean di SQLite
     * @param statusSebelum status yang diharapkan sebelum perubahan
     * @param statusBarus   status baru
     * @return true jika 1 baris berhasil diupdate, false jika status sebelum tidak cocok
     * @throws SQLException jika terjadi kesalahan database
     */
    boolean updateStatus(int idDatabase, StatusAntrian statusSebelum, StatusAntrian statusBarus) throws SQLException;

    /**
     * Menghitung nomor antrean berikutnya untuk poli dan tanggal tertentu:
     * SELECT COALESCE(MAX(nomor_antrian), 0) + 1 FROM antrian WHERE id_poli = ? AND tanggal = ?
     * Mempertimbangkan seluruh riwayat nomor yang pernah dikeluarkan (termasuk BATAL).
     *
     * @param idPoli  ID poli
     * @param tanggal tanggal kunjungan
     * @return nomor antrean berikutnya (minimal 1)
     * @throws SQLException jika terjadi kesalahan database
     */
    int hitungNomorAntrianBerikutnya(int idPoli, LocalDate tanggal) throws SQLException;
}
