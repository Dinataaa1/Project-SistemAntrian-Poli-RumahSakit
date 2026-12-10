package dao;

import poli.Poli;
import java.sql.SQLException;
import java.util.List;

/**
 * Interface kontrak operasi akses data untuk entitas {@link Poli}.
 *
 * @author Ragil Rohmat Dinata, Irtadho Zainul Falah, Prinsa Daffa Nanda A
 * @version 2.3
 */
public interface PoliDAO {

    /**
     * Menyimpan data poli baru ke database.
     *
     * @param kodePoli kode permanen poli (UMUM, GIGI, ANAK, PENYAKIT_DALAM)
     * @param namaPoli nama tampilan poli
     * @param nipDokter NIP dokter penanggung jawab
     * @throws SQLException jika terjadi kesalahan database
     */
    void simpan(String kodePoli, String namaPoli, String nipDokter) throws SQLException;

    /**
     * Mengubah nama dan dokter penanggung jawab; ID serta kode poli tetap.
     *
     * @param idPoli ID poli yang diubah
     * @param namaPoli nama tampilan baru
     * @param nipDokter NIP dokter penanggung jawab baru
     * @return true jika data poli berhasil diperbarui
     * @throws SQLException jika terjadi kesalahan database
     */
    boolean ubah(int idPoli, String namaPoli, String nipDokter) throws SQLException;

    /**
     * Memeriksa apakah poli memiliki tiket antrean dengan status apa pun.
     *
     * @param idPoli ID poli
     * @return true jika terdapat setidaknya satu tiket
     * @throws SQLException jika terjadi kesalahan database
     */
    boolean memilikiRiwayatAntrian(int idPoli) throws SQLException;

    /**
     * Memeriksa apakah poli memiliki tiket berstatus MENUNGGU atau SEDANG_DIPERIKSA.
     *
     * @param idPoli ID poli
     * @return true jika terdapat antrean aktif
     * @throws SQLException jika terjadi kesalahan database
     */
    boolean memilikiAntrianAktif(int idPoli) throws SQLException;

    /**
     * Menghapus poli hanya jika belum memiliki riwayat antrean.
     *
     * @param idPoli ID poli
     * @return true jika data berhasil dihapus
     * @throws SQLException jika terjadi kesalahan database
     */
    boolean hapus(int idPoli) throws SQLException;

    /**
     * Mencari objek Poli berdasarkan ID database (Primary Key).
     *
     * @param idPoli ID poli
     * @return objek subclass {@link Poli} konkret, atau null jika tidak ditemukan
     * @throws SQLException jika terjadi kesalahan database
     */
    Poli cariBerdasarkanId(int idPoli) throws SQLException;

    /**
     * Mencari objek Poli berdasarkan kode unik poli.
     *
     * @param kodePoli kode stabil (contoh: "UMUM", "GIGI", "ANAK", "PENYAKIT_DALAM")
     * @return objek subclass {@link Poli} konkret, atau null jika tidak ditemukan
     * @throws SQLException jika terjadi kesalahan database
     */
    Poli cariBerdasarkanKode(String kodePoli) throws SQLException;

    /**
     * Mengambil seluruh poli beserta dokter penanggung jawabnya dari database,
     * memetakan setiap baris ke subclass Poli konkret yang sesuai.
     *
     * @return list seluruh objek poli konkret
     * @throws SQLException jika terjadi kesalahan database
     */
    List<Poli> ambilSemuaPoli() throws SQLException;

    /**
     * Mengambil ID database berdasarkan kode unik poli.
     *
     * @param kodePoli kode poli
     * @return id_poli atau -1 jika tidak ditemukan
     * @throws SQLException jika terjadi kesalahan database
     */
    int ambilIdPoliBerdasarkanKode(String kodePoli) throws SQLException;

    /**
     * Mengambil ID database berdasarkan nama tampilan poli.
     *
     * @param namaPoli nama tampilan poli
     * @return id_poli atau -1 jika tidak ditemukan
     * @throws SQLException jika terjadi kesalahan database
     */
    int ambilIdPoliBerdasarkanNama(String namaPoli) throws SQLException;
}
