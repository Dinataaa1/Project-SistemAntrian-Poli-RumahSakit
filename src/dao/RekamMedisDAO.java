package dao;

import model.RekamMedis;
import model.RiwayatKunjungan;
import model.RiwayatPemeriksaan;
import model.ResepItem;
import model.TiketFarmasi;
import java.time.LocalDate;
import java.sql.SQLException;
import java.util.List;

public interface RekamMedisDAO {
    RekamMedis simpanDanSelesaikan(RekamMedis rekamMedis, int idPoli, List<ResepItem> itemResep) throws SQLException;
    List<RiwayatKunjungan> ambilRiwayatPasien(String nik) throws SQLException;
    List<RiwayatPemeriksaan> ambilRiwayatPemeriksaan(Integer idPoli, LocalDate tanggal) throws SQLException;
    List<ResepItem> ambilItemResepBerdasarkanRekamMedis(int idRekamMedis) throws SQLException;
    List<TiketFarmasi> ambilAntreanFarmasi(LocalDate tanggal) throws SQLException;
    List<ResepItem> ambilItemResep(int idTiketFarmasi) throws SQLException;
    String lanjutkanStatusFarmasi(int idTiketFarmasi) throws SQLException;
}
