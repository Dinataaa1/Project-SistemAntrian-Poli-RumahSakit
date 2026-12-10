package dao;

import database.DatabaseConnection;
import model.Gender;
import model.Pasien;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi JDBC SQLite untuk {@link PasienDAO}.
 * Menegakkan konsistensi data NIK dan mencegah penimpaan identitas yang sudah terdaftar.
 *
 * @author Ragil Rohmat Dinata, Irtadho Zainul Falah, Prinsa Daffa Nanda A
 * @version 2.4
 */
public class PasienDAOImpl implements PasienDAO {

    /** Membuat implementasi DAO pasien yang menggunakan koneksi SQLite bersama. */
    public PasienDAOImpl() { }

    private Connection getActiveConnection() throws SQLException {
        return DatabaseConnection.getConnection();
    }

    @Override
    public void simpan(Pasien pasien) throws SQLException {
        if (pasien == null) {
            throw new IllegalArgumentException("Objek pasien tidak boleh null!");
        }
        Pasien.validasiNik(pasien.getNik());

        Connection conn = getActiveConnection();
        // Cek apakah NIK sudah terdaftar
        String sqlCek = "SELECT nama, jenis_kelamin FROM pasien WHERE nik = ?;";
        try (PreparedStatement psCek = conn.prepareStatement(sqlCek)) {
            psCek.setString(1, pasien.getNik());
            try (ResultSet rs = psCek.executeQuery()) {
                if (rs.next()) {
                    String namaLama = rs.getString("nama");
                    String jkLama = rs.getString("jenis_kelamin");
                    if (!namaLama.equalsIgnoreCase(pasien.getNama().trim()) 
                            || !jkLama.equalsIgnoreCase(pasien.getGender().getLabel())) {
                        throw new SQLException("Inkonsistensi data: NIK '" + pasien.getNik() 
                                + "' sudah terdaftar atas nama '" + namaLama + "' (" + jkLama + "). "
                                + "Penyimpanan data baru dengan identitas berbeda ditolak!");
                    }
                    // Jika data sama persis, abaikan insert agar tidak duplikasi
                    return;
                }
            }
        }

        // Simpan data pasien baru
        String sql = "INSERT INTO pasien (nik, nama, jenis_kelamin) VALUES (?, ?, ?);";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pasien.getNik());
            ps.setString(2, pasien.getNama().trim());
            ps.setString(3, pasien.getGender().getLabel());
            ps.executeUpdate();
        }
    }

    @Override
    public boolean ubah(Pasien pasien) throws SQLException {
        if (pasien == null) throw new IllegalArgumentException("Objek pasien tidak boleh null!");
        Pasien.validasiNik(pasien.getNik());
        String sql = "UPDATE pasien SET nama = ?, jenis_kelamin = ? WHERE nik = ?;";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setString(1, pasien.getNama().trim());
            ps.setString(2, pasien.getGender().getLabel());
            ps.setString(3, pasien.getNik());
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean memilikiRiwayatAntrian(String nik) throws SQLException {
        return adaReferensi("SELECT EXISTS(SELECT 1 FROM antrian WHERE nik_pasien = ?)", nik);
    }

    @Override
    public boolean hapus(String nik) throws SQLException {
        String sql = "DELETE FROM pasien WHERE nik = ? "
                + "AND NOT EXISTS (SELECT 1 FROM antrian WHERE nik_pasien = pasien.nik);";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setString(1, nik);
            return ps.executeUpdate() == 1;
        }
    }

    private boolean adaReferensi(String sql, String id) throws SQLException {
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) != 0;
            }
        }
    }

    @Override
    public Pasien cariBerdasarkanNik(String nik) throws SQLException {
        if (nik == null || nik.trim().isEmpty()) {
            return null;
        }

        String sql = "SELECT nik, nama, jenis_kelamin FROM pasien WHERE nik = ?;";
        Connection conn = getActiveConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nik.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return petakanResultSetKePasien(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Pasien> ambilSemua() throws SQLException {
        List<Pasien> daftar = new ArrayList<>();
        String sql = "SELECT nik, nama, jenis_kelamin FROM pasien ORDER BY nama ASC;";
        Connection conn = getActiveConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                daftar.add(petakanResultSetKePasien(rs));
            }
        }
        return daftar;
    }

    private Pasien petakanResultSetKePasien(ResultSet rs) throws SQLException {
        String nik = rs.getString("nik");
        String nama = rs.getString("nama");
        String jkStr = rs.getString("jenis_kelamin");
        Gender gender = Gender.fromString(jkStr);
        return new Pasien(nik, nama, gender);
    }
}
