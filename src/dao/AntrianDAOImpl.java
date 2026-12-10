package dao;

import antrian.Antrian;
import antrian.StatusAntrian;
import database.DatabaseConnection;
import model.Gender;
import model.Pasien;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi JDBC SQLite untuk {@link AntrianDAO}.
 * Menerapkan penguncian transaksi aman (BEGIN IMMEDIATE), penegakan transisi status ketat,
 * pencegahan benturan nomor antrean, dan perlindungan integritas data pasien terdaftar.
 *
 * @author Ragil Rohmat Dinata, Irtadho Zainul Falah, Prinsa Daffa Nanda A
 * @version 2.4
 */
public class AntrianDAOImpl implements AntrianDAO {

    /** Membuat implementasi DAO antrean yang menggunakan koneksi SQLite bersama. */
    public AntrianDAOImpl() { }

    private Connection getActiveConnection() throws SQLException {
        return DatabaseConnection.getConnection();
    }

    @Override
    public Antrian daftarAntrianBaru(Pasien pasien, int idPoli, String keluhan, LocalDate tanggal) throws SQLException {
        if (pasien == null) {
            throw new IllegalArgumentException("Pasien tidak boleh null!");
        }
        Pasien.validasiNik(pasien.getNik());
        if (idPoli <= 0) {
            throw new IllegalArgumentException("ID Poli tidak valid!");
        }
        if (tanggal == null) {
            tanggal = LocalDate.now();
        }

        Connection conn = getActiveConnection();
        boolean previousAutoCommit = conn.getAutoCommit();

        // Menggunakan sinkronisasi internal agar transaksi tidak tumpang-tindih pada koneksi bersama
        synchronized (DatabaseConnection.class) {
            try {
                conn.setAutoCommit(false);

                // 1. Verifikasi Data Pasien: Cegah inkonsistensi identitas NIK yang sudah ada
                String sqlCekPasien = "SELECT nama, jenis_kelamin FROM pasien WHERE nik = ?;";
                try (PreparedStatement psCek = conn.prepareStatement(sqlCekPasien)) {
                    psCek.setString(1, pasien.getNik());
                    try (ResultSet rsPasien = psCek.executeQuery()) {
                        if (rsPasien.next()) {
                            String namaLama = rsPasien.getString("nama");
                            String jkLama = rsPasien.getString("jenis_kelamin");
                            if (!namaLama.equalsIgnoreCase(pasien.getNama().trim()) 
                                    || !jkLama.equalsIgnoreCase(pasien.getGender().getLabel())) {
                                throw new SQLException("Inkonsistensi data: NIK '" + pasien.getNik() 
                                        + "' sudah terdaftar atas nama '" + namaLama + "' (" + jkLama + "). "
                                        + "Pendaftaran dengan nama/jenis kelamin berbeda ditolak untuk mencegah korupsi identitas!");
                            }
                        } else {
                            // Pasien baru, simpan ke database
                            String sqlInsertPasien = "INSERT INTO pasien (nik, nama, jenis_kelamin) VALUES (?, ?, ?);";
                            try (PreparedStatement psInsert = conn.prepareStatement(sqlInsertPasien)) {
                                psInsert.setString(1, pasien.getNik());
                                psInsert.setString(2, pasien.getNama().trim());
                                psInsert.setString(3, pasien.getGender().getLabel());
                                psInsert.executeUpdate();
                            }
                        }
                    }
                }

                // 2. Hitung nomor antrean berikutnya di dalam transaksi terkunci
                int nomorBerikutnya = hitungNomorInternal(conn, idPoli, tanggal);

                // 3. Simpan tiket antrean dengan status awal MENUNGGU
                String sqlAntrian = "INSERT INTO antrian (id_poli, nik_pasien, nomor_antrian, keluhan, tanggal, status) "
                        + "VALUES (?, ?, ?, ?, ?, ?);";

                int generatedId = 0;
                try (PreparedStatement psAntrian = conn.prepareStatement(sqlAntrian, Statement.RETURN_GENERATED_KEYS)) {
                    psAntrian.setInt(1, idPoli);
                    psAntrian.setString(2, pasien.getNik());
                    psAntrian.setInt(3, nomorBerikutnya);
                    psAntrian.setString(4, keluhan != null && !keluhan.trim().isEmpty() ? keluhan.trim() : "-");
                    psAntrian.setString(5, tanggal.toString());
                    psAntrian.setString(6, StatusAntrian.MENUNGGU.name());
                    psAntrian.executeUpdate();

                    try (ResultSet keys = psAntrian.getGeneratedKeys()) {
                        if (keys.next()) {
                            generatedId = keys.getInt(1);
                        } else {
                            throw new SQLException("Gagal mendapatkan generated key id_antrian dari database!");
                        }
                    }
                }

                // 4. Commit transaksi setelah semua operasi selesai tanpa galat
                conn.commit();

                // 5. Kembalikan objek Antrian tunggal yang sah
                return new Antrian(generatedId, idPoli, nomorBerikutnya, pasien, keluhan, tanggal, StatusAntrian.MENUNGGU);

            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Gagal melakukan rollback: " + ex.getMessage());
                }
                throw e;
            } finally {
                try {
                    conn.setAutoCommit(previousAutoCommit);
                } catch (SQLException ex) {
                    System.err.println("Gagal memulihkan autoCommit: " + ex.getMessage());
                }
            }
        }
    }

    @Override
    public Antrian cariBerdasarkanId(int idDatabase) throws SQLException {
        String sql = "SELECT a.id_antrian, a.id_poli, a.nomor_antrian, a.keluhan, a.tanggal, a.status, "
                + "p.nik, p.nama, p.jenis_kelamin "
                + "FROM antrian a "
                + "JOIN pasien p ON a.nik_pasien = p.nik "
                + "WHERE a.id_antrian = ?;";

        Connection conn = getActiveConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idDatabase);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return petakanResultSetKeAntrian(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Antrian> ambilRiwayatBerdasarkanTanggal(LocalDate tanggal) throws SQLException {
        if (tanggal == null) tanggal = LocalDate.now();

        List<Antrian> list = new ArrayList<>();
        String sql = "SELECT a.id_antrian, a.id_poli, a.nomor_antrian, a.keluhan, a.tanggal, a.status, "
                + "p.nik, p.nama, p.jenis_kelamin "
                + "FROM antrian a "
                + "JOIN pasien p ON a.nik_pasien = p.nik "
                + "WHERE a.tanggal = ? "
                + "ORDER BY a.nomor_antrian ASC;";

        Connection conn = getActiveConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tanggal.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(petakanResultSetKeAntrian(rs));
                }
            }
        }
        return list;
    }

    @Override
    public List<Antrian> ambilAntrianBerdasarkanPoliDanStatus(int idPoli, LocalDate tanggal, StatusAntrian status) throws SQLException {
        if (tanggal == null) tanggal = LocalDate.now();

        List<Antrian> list = new ArrayList<>();
        String sql = "SELECT a.id_antrian, a.id_poli, a.nomor_antrian, a.keluhan, a.tanggal, a.status, "
                + "p.nik, p.nama, p.jenis_kelamin "
                + "FROM antrian a "
                + "JOIN pasien p ON a.nik_pasien = p.nik "
                + "WHERE a.id_poli = ? AND a.tanggal = ? AND a.status = ? "
                + "ORDER BY a.nomor_antrian ASC;";

        Connection conn = getActiveConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPoli);
            ps.setString(2, tanggal.toString());
            ps.setString(3, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(petakanResultSetKeAntrian(rs));
                }
            }
        }
        return list;
    }

    @Override
    public boolean updateStatus(int idDatabase, StatusAntrian statusSebelum, StatusAntrian statusBarus) throws SQLException {
        if (statusSebelum == null || statusBarus == null) {
            throw new IllegalArgumentException("Status sebelum dan sesudah tidak boleh null!");
        }

        // Validasi transisi status bisnis yang sah
        boolean transisiValid = false;
        if (statusSebelum == StatusAntrian.MENUNGGU && statusBarus == StatusAntrian.SEDANG_DIPERIKSA) {
            transisiValid = true; // Panggil antrean
        } else if (statusSebelum == StatusAntrian.MENUNGGU && statusBarus == StatusAntrian.BATAL) {
            transisiValid = true; // Batalkan antrean
        } else if (statusSebelum == StatusAntrian.SEDANG_DIPERIKSA && statusBarus == StatusAntrian.SELESAI) {
            transisiValid = true; // Selesai pemeriksaan
        }

        if (!transisiValid) {
            // Transisi tidak diizinkan oleh aturan bisnis rumah sakit
            return false;
        }

        String sql = "UPDATE antrian SET status = ? WHERE id_antrian = ? AND status = ? "
                + "AND (? <> 'SEDANG_DIPERIKSA' OR ("
                + "NOT EXISTS (SELECT 1 FROM antrian aktif WHERE aktif.id_poli = antrian.id_poli "
                + "AND aktif.tanggal = antrian.tanggal AND aktif.status = 'SEDANG_DIPERIKSA') "
                + "AND NOT EXISTS (SELECT 1 FROM antrian lebih_awal WHERE lebih_awal.id_poli = antrian.id_poli "
                + "AND lebih_awal.tanggal = antrian.tanggal AND lebih_awal.status = 'MENUNGGU' "
                + "AND lebih_awal.nomor_antrian < antrian.nomor_antrian)))";
        Connection conn = getActiveConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusBarus.name());
            ps.setInt(2, idDatabase);
            ps.setString(3, statusSebelum.name());
            ps.setString(4, statusBarus.name());
            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;
        }
    }

    @Override
    public int hitungNomorAntrianBerikutnya(int idPoli, LocalDate tanggal) throws SQLException {
        Connection conn = getActiveConnection();
        return hitungNomorInternal(conn, idPoli, tanggal);
    }

    private int hitungNomorInternal(Connection conn, int idPoli, LocalDate tanggal) throws SQLException {
        String sql = "SELECT COALESCE(MAX(nomor_antrian), 0) + 1 AS nomor_next "
                + "FROM antrian "
                + "WHERE id_poli = ? AND tanggal = ?;";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPoli);
            ps.setString(2, tanggal.toString());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("nomor_next");
                }
            }
        }
        return 1;
    }

    private Antrian petakanResultSetKeAntrian(ResultSet rs) throws SQLException {
        int idDatabase = rs.getInt("id_antrian");
        int idPoli = rs.getInt("id_poli");
        int nomorAntrian = rs.getInt("nomor_antrian");
        String keluhan = rs.getString("keluhan");
        String tanggalStr = rs.getString("tanggal");
        String statusStr = rs.getString("status");

        String nik = rs.getString("nik");
        String nama = rs.getString("nama");
        String jk = rs.getString("jenis_kelamin");
        Pasien pasien = new Pasien(nik, nama, Gender.fromString(jk));

        LocalDate tanggal = LocalDate.parse(tanggalStr);
        StatusAntrian status = StatusAntrian.valueOf(statusStr);

        return new Antrian(idDatabase, idPoli, nomorAntrian, pasien, keluhan, tanggal, status);
    }
}
