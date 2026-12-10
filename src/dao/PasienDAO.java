package dao;

import model.Pasien;
import java.sql.SQLException;
import java.util.List;

/**
 * Interface kontrak operasi akses data untuk entitas {@link Pasien}.
 *
 * @author Ragil Rohmat Dinata, Irtadho Zainul Falah, Prinsa Daffa Nanda A
 * @version 2.3
 */
public interface PasienDAO {

    /**
     * Menyimpan pasien baru ke database. Jika pasien dengan NIK sama sudah ada,
     * operasi dapat diabaikan atau disesuaikan tanpa error.
     *
     * @param pasien objek pasien yang akan disimpan
     * @throws SQLException jika terjadi kesalahan database
     */
    void simpan(Pasien pasien) throws SQLException;

    /**
     * Memperbarui nama dan jenis kelamin tanpa mengubah NIK.
     *
     * @param pasien data pasien terbaru
     * @return true jika data pasien ditemukan dan diperbarui
     * @throws SQLException jika terjadi kesalahan database
     */
    boolean ubah(Pasien pasien) throws SQLException;

    /**
     * Memeriksa apakah pasien memiliki riwayat tiket antrean, termasuk tiket batal.
     *
     * @param nik NIK pasien
     * @return true jika pasien memiliki setidaknya satu tiket
     * @throws SQLException jika terjadi kesalahan database
     */
    boolean memilikiRiwayatAntrian(String nik) throws SQLException;

    /**
     * Menghapus pasien jika tidak memiliki riwayat tiket antrean.
     *
     * @param nik NIK pasien
     * @return true jika data berhasil dihapus; false jika tidak ditemukan atau masih memiliki riwayat
     * @throws SQLException jika terjadi kesalahan database
     */
    boolean hapus(String nik) throws SQLException;

    /**
     * Mencari data pasien berdasarkan NIK (Primary Key).
     *
     * @param nik NIK pasien
     * @return objek {@link Pasien} jika ditemukan, atau null jika tidak ada
     * @throws SQLException jika terjadi kesalahan database
     */
    Pasien cariBerdasarkanNik(String nik) throws SQLException;

    /**
     * Mengambil seluruh daftar pasien yang terdaftar di database.
     *
     * @return list seluruh pasien
     * @throws SQLException jika terjadi kesalahan database
     */
    List<Pasien> ambilSemua() throws SQLException;
}
