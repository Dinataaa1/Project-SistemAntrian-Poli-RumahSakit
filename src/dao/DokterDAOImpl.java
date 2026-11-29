package dao;

import database.DatabaseConnection;
import model.Dokter;
import model.Gender;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi JDBC SQLite untuk {@link DokterDAO}.
 *
 * @author Ragil Rohmat Dinata, Irtadho Zainul Falah, Prinsa Daffa Nanda A
 * @version 2.3
 */
public class DokterDAOImpl implements DokterDAO {

    private Connection getActiveConnection() throws SQLException {
        return DatabaseConnection.getConnection();
    }

    @Override
    public void simpan(Dokter dokter) throws SQLException {
        if (dokter == null) {
            throw new IllegalArgumentException("Objek dokter tidak boleh null!");
        }

        String sql = "INSERT INTO dokter (nip, nama_dokter, spesialis, jenis_kelamin) VALUES (?, ?, ?, ?);";
        Connection conn = getActiveConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dokter.getNip());
            ps.setString(2, dokter.getNamaDokter());
            ps.setString(3, dokter.getSpesialis());
            ps.setString(4, dokter.getGender().getLabel());
            ps.executeUpdate();
        }
    }

    @Override
    public Dokter cariBerdasarkanNip(String nip) throws SQLException {
        if (nip == null || nip.trim().isEmpty()) {
            return null;
        }

        String sql = "SELECT nip, nama_dokter, spesialis, jenis_kelamin FROM dokter WHERE nip = ?;";
        Connection conn = getActiveConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nip.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return petakanResultSetKeDokter(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Dokter> ambilSemua() throws SQLException {
        List<Dokter> daftar = new ArrayList<>();
        String sql = "SELECT nip, nama_dokter, spesialis, jenis_kelamin FROM dokter ORDER BY nama_dokter ASC;";
        Connection conn = getActiveConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                daftar.add(petakanResultSetKeDokter(rs));
            }
        }
        return daftar;
    }

    private Dokter petakanResultSetKeDokter(ResultSet rs) throws SQLException {
        String nip = rs.getString("nip");
        String nama = rs.getString("nama_dokter");
        String spesialis = rs.getString("spesialis");
        String jkStr = rs.getString("jenis_kelamin");
        Gender gender = Gender.fromString(jkStr);
        return new Dokter(nama, spesialis, nip, gender);
    }
}
