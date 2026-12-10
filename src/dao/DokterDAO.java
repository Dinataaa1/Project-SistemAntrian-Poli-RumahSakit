package dao;

import model.Dokter;
import java.sql.SQLException;
import java.util.List;

/**
 * Interface kontrak operasi akses data untuk entitas {@link Dokter}.
 *
 * @author Ragil Rohmat Dinata, Irtadho Zainul Falah, Prinsa Daffa Nanda A
 * @version 2.3
 */
public interface DokterDAO {

    /**
     * Menyimpan data dokter baru ke database.
     *
     * @param dokter objek dokter
     * @throws SQLException jika terjadi kesalahan database
     */
    void simpan(Dokter dokter) throws SQLException;

    /**
     * Memperbarui nama, spesialisasi, dan jenis kelamin tanpa mengubah NIP.
     *
     * @param dokter data dokter terbaru
     * @return true jika data dokter ditemukan dan diperbarui
     * @throws SQLException jika terjadi kesalahan database
     */
    boolean ubah(Dokter dokter) throws SQLException;

    /**
     * Memeriksa apakah NIP dokter dirujuk oleh satu atau lebih poli.
     *
     * @param nip NIP dokter
     * @return true jika dokter masih ditugaskan ke poli
     * @throws SQLException jika terjadi kesalahan database
     */
    boolean digunakanOlehPoli(String nip) throws SQLException;

    /**
     * Menghapus dokter jika tidak sedang ditugaskan ke poli.
     *
     * @param nip NIP dokter
     * @return true jika data berhasil dihapus; false jika tidak ditemukan atau masih digunakan
     * @throws SQLException jika terjadi kesalahan database
     */
    boolean hapus(String nip) throws SQLException;

    /**
     * Mencari data dokter berdasarkan NIP (Primary Key).
     *
     * @param nip Nomor Induk Pegawai dokter
     * @return objek {@link Dokter} jika ditemukan, atau null jika tidak ada
     * @throws SQLException jika terjadi kesalahan database
     */
    Dokter cariBerdasarkanNip(String nip) throws SQLException;

    /**
     * Mengambil seluruh data dokter yang terdaftar di database.
     *
     * @return list seluruh dokter
     * @throws SQLException jika terjadi kesalahan database
     */
    List<Dokter> ambilSemua() throws SQLException;
}
