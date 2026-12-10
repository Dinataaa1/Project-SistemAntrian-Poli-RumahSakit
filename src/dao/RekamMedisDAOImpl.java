package dao;

import antrian.StatusAntrian;
import database.DatabaseConnection;
import model.RekamMedis;
import model.RiwayatKunjungan;
import model.RiwayatPemeriksaan;
import model.ResepItem;
import model.TiketFarmasi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi SQLite/JDBC untuk penyimpanan rekam medis, riwayat pemeriksaan,
 * resep, dan antrean farmasi.
 */
public class RekamMedisDAOImpl implements RekamMedisDAO {
    /** Membuat implementasi DAO rekam medis yang menggunakan koneksi SQLite bersama. */
    public RekamMedisDAOImpl() { }

    @Override
    public RekamMedis simpanDanSelesaikan(RekamMedis rm, int idPoli, List<ResepItem> itemResep) throws SQLException {
        Connection conn = DatabaseConnection.getConnection();
        synchronized (DatabaseConnection.class) {
            boolean autoCommitSebelumnya = conn.getAutoCommit();
            try {
                conn.setAutoCommit(false);
                try (PreparedStatement check = conn.prepareStatement(
                        "SELECT status FROM antrian WHERE id_antrian=? AND id_poli=?")) {
                    check.setInt(1, rm.getIdAntrian()); check.setInt(2, idPoli);
                    try (ResultSet result = check.executeQuery()) {
                        if (!result.next()) throw new SQLException("Tiket tidak ditemukan pada poli yang dipilih.");
                        if (!StatusAntrian.SEDANG_DIPERIKSA.name().equals(result.getString("status")))
                            throw new SQLException("Hanya tiket yang sedang diperiksa yang dapat disimpan.");
                    }
                }
                int id;
                String sql = "INSERT INTO rekam_medis(id_antrian,nip_dokter,waktu_pemeriksaan,keluhan_utama,"
                        + "tekanan_sistolik,tekanan_diastolik,diagnosis,catatan) VALUES(?,?,?,?,?,?,?,?)";
                try (PreparedStatement insert = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    insert.setInt(1, rm.getIdAntrian()); insert.setString(2, rm.getNipDokter());
                    insert.setString(3, rm.getWaktuPemeriksaan().toString()); insert.setString(4, rm.getKeluhanUtama());
                    if (rm.getTekananSistolik() == null) insert.setNull(5, java.sql.Types.INTEGER);
                    else insert.setInt(5, rm.getTekananSistolik());
                    if (rm.getTekananDiastolik() == null) insert.setNull(6, java.sql.Types.INTEGER);
                    else insert.setInt(6, rm.getTekananDiastolik());
                    insert.setString(7, rm.getDiagnosis()); insert.setString(8, rm.getCatatan());
                    insert.executeUpdate();
                    try (ResultSet keys = insert.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("ID rekam medis tidak berhasil dibuat.");
                        id = keys.getInt(1);
                    }
                }
                if (itemResep != null && !itemResep.isEmpty()) {
                    int idResep;
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO resep(id_rekam_medis,waktu_dibuat) VALUES(?,?)", Statement.RETURN_GENERATED_KEYS)) {
                        ps.setInt(1, id); ps.setString(2, rm.getWaktuPemeriksaan().toString()); ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) { if (!keys.next()) throw new SQLException("ID resep tidak tersedia."); idResep = keys.getInt(1); }
                    }
                    try (PreparedStatement item = conn.prepareStatement("INSERT INTO resep_item(id_resep,nama_obat,dosis,frekuensi,jumlah,instruksi) VALUES(?,?,?,?,?,?)")) {
                        for (ResepItem obat : itemResep) {
                            if (obat == null) throw new SQLException("Item resep tidak valid.");
                            item.setInt(1,idResep); item.setString(2,obat.getNamaObat()); item.setString(3,obat.getDosis());
                            item.setString(4,obat.getFrekuensi()); item.setInt(5,obat.getJumlah()); item.setString(6,obat.getInstruksi()); item.addBatch();
                        }
                        int[] results = item.executeBatch();
                        if (results.length != itemResep.size()) throw new SQLException("Tidak semua item resep berhasil disimpan.");
                    }
                    String tanggalFarmasi=rm.getWaktuPemeriksaan().toLocalDate().toString();
                    try(PreparedStatement init=conn.prepareStatement("INSERT OR IGNORE INTO urutan_farmasi(tanggal,nomor_terakhir) VALUES(?,0)")) { init.setString(1,tanggalFarmasi);init.executeUpdate(); }
                    try(PreparedStatement increment=conn.prepareStatement("UPDATE urutan_farmasi SET nomor_terakhir=nomor_terakhir+1 WHERE tanggal=?")) { increment.setString(1,tanggalFarmasi);increment.executeUpdate(); }
                    int nomorFarmasi;
                    try(PreparedStatement read=conn.prepareStatement("SELECT nomor_terakhir FROM urutan_farmasi WHERE tanggal=?")) { read.setString(1,tanggalFarmasi);try(ResultSet rs=read.executeQuery()){rs.next();nomorFarmasi=rs.getInt(1);} }
                    int idTiket;
                    try (PreparedStatement ticket = conn.prepareStatement("INSERT INTO antrian_farmasi(id_resep,tanggal,nomor,status) VALUES(?,?,?,'MENUNGGU')", Statement.RETURN_GENERATED_KEYS)) {
                        ticket.setInt(1,idResep); ticket.setString(2,tanggalFarmasi); ticket.setInt(3,nomorFarmasi); ticket.executeUpdate();
                        try (ResultSet keys = ticket.getGeneratedKeys()) { if (!keys.next()) throw new SQLException("ID tiket farmasi tidak tersedia."); idTiket=keys.getInt(1); }
                    }
                    try (PreparedStatement log = conn.prepareStatement("INSERT INTO riwayat_status_farmasi(id_tiket_farmasi,status,waktu_perubahan) VALUES(?,'MENUNGGU',?)")) {
                        log.setInt(1,idTiket); log.setString(2,rm.getWaktuPemeriksaan().toString()); log.executeUpdate();
                    }
                }
                try (PreparedStatement update = conn.prepareStatement(
                        "UPDATE antrian SET status='SELESAI' WHERE id_antrian=? AND id_poli=? AND status='SEDANG_DIPERIKSA'")) {
                    update.setInt(1, rm.getIdAntrian()); update.setInt(2, idPoli);
                    if (update.executeUpdate() != 1) throw new SQLException("Status tiket berubah; pemeriksaan tidak disimpan.");
                }
                conn.commit();
                return new RekamMedis(id, rm.getIdAntrian(), rm.getNipDokter(), rm.getWaktuPemeriksaan(),
                        rm.getKeluhanUtama(), rm.getTekananSistolik(), rm.getTekananDiastolik(), rm.getDiagnosis(), rm.getCatatan());
            } catch (SQLException | RuntimeException e) {
                try { conn.rollback(); } catch (SQLException rollback) { e.addSuppressed(rollback); }
                throw e;
            } finally {
                conn.setAutoCommit(autoCommitSebelumnya);
            }
        }
    }

    @Override public List<TiketFarmasi> ambilAntreanFarmasi(LocalDate tanggal) throws SQLException {
        List<TiketFarmasi> rows = new ArrayList<>();
        String sql = "SELECT f.id_tiket_farmasi,f.id_resep,f.nomor,f.tanggal,f.status,p.nama,p.nik FROM antrian_farmasi f "
                + "JOIN resep r ON r.id_resep=f.id_resep JOIN rekam_medis m ON m.id_rekam_medis=r.id_rekam_medis "
                + "JOIN antrian a ON a.id_antrian=m.id_antrian JOIN pasien p ON p.nik=a.nik_pasien WHERE f.tanggal=? ORDER BY f.nomor";
        try (PreparedStatement ps=DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1,tanggal.toString()); try(ResultSet rs=ps.executeQuery()) { while(rs.next()) rows.add(new TiketFarmasi(rs.getInt(1),rs.getInt(2),rs.getInt(3),LocalDate.parse(rs.getString(4)),rs.getString(5),rs.getString(6),rs.getString(7))); }
        }
        return rows;
    }

    @Override public List<ResepItem> ambilItemResep(int idTiket) throws SQLException {
        List<ResepItem> rows=new ArrayList<>();
        String sql="SELECT i.nama_obat,i.dosis,i.frekuensi,i.jumlah,i.instruksi FROM resep_item i JOIN antrian_farmasi f ON f.id_resep=i.id_resep WHERE f.id_tiket_farmasi=? ORDER BY i.id_item";
        try(PreparedStatement ps=DatabaseConnection.getConnection().prepareStatement(sql)) { ps.setInt(1,idTiket); try(ResultSet rs=ps.executeQuery()) { while(rs.next()) rows.add(new ResepItem(rs.getString(1),rs.getString(2),rs.getString(3),rs.getInt(4),rs.getString(5))); } }
        return rows;
    }

    @Override public String lanjutkanStatusFarmasi(int idTiket) throws SQLException {
        Connection conn=DatabaseConnection.getConnection(); synchronized(DatabaseConnection.class) {
            boolean before=conn.getAutoCommit(); try { conn.setAutoCommit(false);
                String tanggal,status;
                try(PreparedStatement ps=conn.prepareStatement("SELECT tanggal,status FROM antrian_farmasi WHERE id_tiket_farmasi=?")) { ps.setInt(1,idTiket); try(ResultSet rs=ps.executeQuery()) { if(!rs.next()) throw new SQLException("Tiket farmasi tidak ditemukan."); tanggal=rs.getString(1); status=rs.getString(2); } }
                String next=switch(status) { case "MENUNGGU" -> "SEDANG_DIPERSIAPKAN"; case "SEDANG_DIPERSIAPKAN" -> "SIAP_DIAMBIL"; case "SIAP_DIAMBIL" -> "SUDAH_DIAMBIL"; default -> throw new SQLException("Tidak ada transisi status berikutnya."); };
                // FIFO membatasi awal persiapan. Begitu tiket terdahulu siap diambil,
                // persiapannya dianggap selesai meskipun pasien belum datang mengambilnya.
                if ("MENUNGGU".equals(status)) {
                    String earlier="SELECT nomor,status FROM antrian_farmasi WHERE tanggal=? AND nomor<? ORDER BY nomor";
                    try(PreparedStatement ps=conn.prepareStatement(earlier)) {
                        ps.setString(1,tanggal);
                        try(PreparedStatement number=conn.prepareStatement("SELECT nomor FROM antrian_farmasi WHERE id_tiket_farmasi=?")) {
                            number.setInt(1,idTiket); try(ResultSet rs=number.executeQuery()) { if(!rs.next()) throw new SQLException("Tiket farmasi tidak ditemukan."); ps.setInt(2,rs.getInt(1)); }
                        }
                        try(ResultSet rs=ps.executeQuery()) {
                            while(rs.next()) {
                                String earlierStatus=rs.getString("status");
                                if("MENUNGGU".equals(earlierStatus)||"SEDANG_DIPERSIAPKAN".equals(earlierStatus))
                                    throw new SQLException("Layani tiket sesuai FIFO. Tiket sebelumnya harus mencapai SIAP_DIAMBIL terlebih dahulu.");
                            }
                        }
                    }
                }
                try(PreparedStatement ps=conn.prepareStatement("UPDATE antrian_farmasi SET status=? WHERE id_tiket_farmasi=? AND status=?")) { ps.setString(1,next); ps.setInt(2,idTiket); ps.setString(3,status); if(ps.executeUpdate()!=1) throw new SQLException("Status tiket berubah. Muat ulang daftar."); }
                try(PreparedStatement ps=conn.prepareStatement("INSERT INTO riwayat_status_farmasi(id_tiket_farmasi,status,waktu_perubahan) VALUES(?,?,?)")) { ps.setInt(1,idTiket); ps.setString(2,next); ps.setString(3,LocalDateTime.now().toString()); ps.executeUpdate(); }
                conn.commit(); return next;
            } catch(SQLException|RuntimeException e) { try{conn.rollback();}catch(SQLException x){e.addSuppressed(x);} throw e; }
            finally { conn.setAutoCommit(before); }
        }
    }

    @Override
    public List<RiwayatKunjungan> ambilRiwayatPasien(String nik) throws SQLException {
        String sql = "SELECT a.id_antrian,a.nomor_antrian,a.tanggal,a.status,a.keluhan,p.nama_poli,"
                + "r.waktu_pemeriksaan,r.keluhan_utama,r.tekanan_sistolik,r.tekanan_diastolik,r.diagnosis,r.catatan,"
                + "d.nama_dokter FROM antrian a JOIN poli p ON p.id_poli=a.id_poli "
                + "LEFT JOIN rekam_medis r ON r.id_antrian=a.id_antrian "
                + "LEFT JOIN dokter d ON d.nip=r.nip_dokter WHERE a.nik_pasien=? "
                + "ORDER BY a.tanggal DESC,COALESCE(r.waktu_pemeriksaan,a.tanggal || 'T00:00:00') DESC,"
                + "a.nomor_antrian DESC";
        List<RiwayatKunjungan> history = new ArrayList<>();
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, nik);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String date = rs.getString("waktu_pemeriksaan");
                    String status = rs.getString("status");
                    int sys = rs.getInt("tekanan_sistolik"); Integer systolic = rs.wasNull() ? null : sys;
                    int dia = rs.getInt("tekanan_diastolik"); Integer diastolic = rs.wasNull() ? null : dia;
                    history.add(new RiwayatKunjungan(rs.getInt("id_antrian"), rs.getInt("nomor_antrian"),
                            LocalDate.parse(rs.getString("tanggal")), StatusAntrian.valueOf(status),
                            rs.getString("nama_poli"), rs.getString("keluhan"), rs.getString("nama_dokter"),
                            date == null ? null : LocalDateTime.parse(date), rs.getString("keluhan_utama"),
                            systolic, diastolic, rs.getString("diagnosis"), rs.getString("catatan")));
                }
            }
        }
        return history;
    }

    @Override
    public List<RiwayatPemeriksaan> ambilRiwayatPemeriksaan(Integer idPoli, LocalDate tanggal) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT r.id_rekam_medis, a.id_antrian, a.id_poli, p.nama_poli, a.nomor_antrian, "
                        + "a.tanggal, r.waktu_pemeriksaan, ps.nik, ps.nama AS nama_pasien, ps.jenis_kelamin, "
                        + "r.nip_dokter, d.nama_dokter, a.keluhan AS keluhan_daftar, r.keluhan_utama, "
                        + "r.tekanan_sistolik, r.tekanan_diastolik, r.diagnosis, r.catatan, "
                        + "(SELECT COUNT(*) FROM resep_item ri WHERE ri.id_resep = rs.id_resep) AS jumlah_item, "
                        + "af.nomor AS nomor_farmasi, af.status AS status_farmasi "
                        + "FROM rekam_medis r "
                        + "JOIN antrian a ON a.id_antrian = r.id_antrian "
                        + "JOIN poli p ON p.id_poli = a.id_poli "
                        + "JOIN pasien ps ON ps.nik = a.nik_pasien "
                        + "JOIN dokter d ON d.nip = r.nip_dokter "
                        + "LEFT JOIN resep rs ON rs.id_rekam_medis = r.id_rekam_medis "
                        + "LEFT JOIN antrian_farmasi af ON af.id_resep = rs.id_resep "
                        + "WHERE 1=1 ");
        if (idPoli != null && idPoli > 0) {
            sql.append("AND a.id_poli = ? ");
        }
        if (tanggal != null) {
            sql.append("AND a.tanggal = ? ");
        }
        sql.append("ORDER BY r.waktu_pemeriksaan DESC, a.id_antrian DESC");

        List<RiwayatPemeriksaan> hasil = new ArrayList<>();
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql.toString())) {
            int idx = 1;
            if (idPoli != null && idPoli > 0) {
                ps.setInt(idx++, idPoli);
            }
            if (tanggal != null) {
                ps.setString(idx, tanggal.toString());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int sys = rs.getInt("tekanan_sistolik");
                    Integer systolic = rs.wasNull() ? null : sys;
                    int dia = rs.getInt("tekanan_diastolik");
                    Integer diastolic = rs.wasNull() ? null : dia;
                    int noFarmasi = rs.getInt("nomor_farmasi");
                    Integer nomorFarmasi = rs.wasNull() ? null : noFarmasi;
                    String waktu = rs.getString("waktu_pemeriksaan");
                    hasil.add(new RiwayatPemeriksaan(
                            rs.getInt("id_rekam_medis"),
                            rs.getInt("id_antrian"),
                            rs.getInt("id_poli"),
                            rs.getString("nama_poli"),
                            rs.getInt("nomor_antrian"),
                            LocalDate.parse(rs.getString("tanggal")),
                            waktu == null ? null : LocalDateTime.parse(waktu),
                            rs.getString("nik"),
                            rs.getString("nama_pasien"),
                            rs.getString("jenis_kelamin"),
                            rs.getString("nip_dokter"),
                            rs.getString("nama_dokter"),
                            rs.getString("keluhan_daftar"),
                            rs.getString("keluhan_utama"),
                            systolic,
                            diastolic,
                            rs.getString("diagnosis"),
                            rs.getString("catatan"),
                            rs.getInt("jumlah_item"),
                            nomorFarmasi,
                            rs.getString("status_farmasi")));
                }
            }
        }
        return hasil;
    }

    @Override
    public List<ResepItem> ambilItemResepBerdasarkanRekamMedis(int idRekamMedis) throws SQLException {
        List<ResepItem> rows = new ArrayList<>();
        String sql = "SELECT i.nama_obat, i.dosis, i.frekuensi, i.jumlah, i.instruksi "
                + "FROM resep_item i JOIN resep r ON r.id_resep = i.id_resep "
                + "WHERE r.id_rekam_medis = ? ORDER BY i.id_item";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idRekamMedis);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new ResepItem(rs.getString(1), rs.getString(2), rs.getString(3),
                            rs.getInt(4), rs.getString(5)));
                }
            }
        }
        return rows;
    }
}
