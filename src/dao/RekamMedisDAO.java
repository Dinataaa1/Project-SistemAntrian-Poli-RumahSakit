package dao;

import model.RekamMedis;
import model.RiwayatKunjungan;
import model.RiwayatPemeriksaan;
import model.ResepItem;
import model.TiketFarmasi;
import java.time.LocalDate;
import java.sql.SQLException;
import java.util.List;

/**
 * Kontrak akses data untuk rekam medis, riwayat pemeriksaan, resep, dan antrean farmasi.
 * Implementasi menyimpan perubahan pemeriksaan secara transaksional.
 */
public interface RekamMedisDAO {
    /**
     * Menyimpan rekam medis, resep jika ada, tiket farmasi untuk resep, dan menyelesaikan tiket poli.
     *
     * @param rekamMedis data pemeriksaan yang akan disimpan
     * @param idPoli ID poli pemilik tiket
     * @param itemResep item resep; daftar kosong atau null tidak membuat resep/tiket farmasi
     * @return rekam medis yang sudah memiliki ID database
     * @throws SQLException jika tiket tidak sedang diperiksa atau transaksi database gagal
     */
    RekamMedis simpanDanSelesaikan(RekamMedis rekamMedis, int idPoli, List<ResepItem> itemResep) throws SQLException;

    /**
     * Mengambil riwayat kunjungan pasien berdasarkan NIK, termasuk kunjungan lama yang belum memiliki data medis.
     *
     * @param nik NIK pasien
     * @return riwayat kunjungan dari yang terbaru
     * @throws SQLException jika terjadi kesalahan database
     */
    List<RiwayatKunjungan> ambilRiwayatPasien(String nik) throws SQLException;

    /**
     * Mengambil riwayat pemeriksaan dengan filter poli dan tanggal opsional.
     *
     * @param idPoli ID poli, atau null untuk semua poli
     * @param tanggal tanggal pemeriksaan, atau null untuk semua tanggal
     * @return daftar riwayat pemeriksaan yang sesuai filter
     * @throws SQLException jika terjadi kesalahan database
     */
    List<RiwayatPemeriksaan> ambilRiwayatPemeriksaan(Integer idPoli, LocalDate tanggal) throws SQLException;

    /**
     * Mengambil item resep berdasarkan ID rekam medis.
     *
     * @param idRekamMedis ID rekam medis
     * @return item resep dalam urutan penyimpanan
     * @throws SQLException jika terjadi kesalahan database
     */
    List<ResepItem> ambilItemResepBerdasarkanRekamMedis(int idRekamMedis) throws SQLException;

    /**
     * Mengambil antrean farmasi pada tanggal tertentu, berurutan berdasarkan nomor tiket.
     *
     * @param tanggal tanggal antrean farmasi
     * @return tiket farmasi pada tanggal tersebut
     * @throws SQLException jika terjadi kesalahan database
     */
    List<TiketFarmasi> ambilAntreanFarmasi(LocalDate tanggal) throws SQLException;

    /**
     * Mengambil item resep yang terhubung ke tiket farmasi.
     *
     * @param idTiketFarmasi ID tiket farmasi
     * @return item resep dalam urutan penyimpanan
     * @throws SQLException jika terjadi kesalahan database
     */
    List<ResepItem> ambilItemResep(int idTiketFarmasi) throws SQLException;

    /**
     * Memajukan status tiket farmasi mengikuti urutan MENUNGGU, SEDANG_DIPERSIAPKAN,
     * SIAP_DIAMBIL, lalu SUDAH_DIAMBIL. FIFO diperiksa saat tiket mulai diproses.
     *
     * @param idTiketFarmasi ID tiket farmasi
     * @return nama status setelah berhasil diperbarui
     * @throws SQLException jika tiket tidak ditemukan, transisi tidak tersedia, atau aturan FIFO dilanggar
     */
    String lanjutkanStatusFarmasi(int idTiketFarmasi) throws SQLException;
}
