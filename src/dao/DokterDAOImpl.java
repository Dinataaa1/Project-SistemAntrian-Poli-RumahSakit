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

    /** Membuat implementasi DAO dokter yang menggunakan koneksi SQLite bersama. */
    public DokterDAOImpl() { }

    private Connection getActiveConnection() throws SQLException {
        return DatabaseConnection.getConnection();
    }

    @Override
    public void simpan(Dokter dokter) throws SQLException {
        if (dokter == null) {
            throw new IllegalArgumentException("Objek dokter tidak boleh null!");
        }
        Dokter.validasiNip(dokter.getNip());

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
    public boolean ubah(Dokter dokter) throws SQLException {
        if (dokter == null) throw new IllegalArgumentException("Objek dokter tidak boleh null!");
        Dokter.validasiNip(dokter.getNip());
        String sql = "UPDATE dokter SET nama_dokter = ?, spesialis = ?, jenis_kelamin = ? WHERE nip = ?;";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setString(1, dokter.getNamaDokter().trim());
            ps.setString(2, dokter.getSpesialis().trim());
            ps.setString(3, dokter.getGender().getLabel());
            ps.setString(4, dokter.getNip());
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean digunakanOlehPoli(String nip) throws SQLException {
        String sql = "SELECT EXISTS(SELECT 1 FROM poli WHERE nip_dokter = ?);";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setString(1, nip);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) != 0;
            }
        }
    }

    @Override
    public boolean hapus(String nip) throws SQLException {
        String sql = "DELETE FROM dokter WHERE nip = ? "
                + "AND NOT EXISTS (SELECT 1 FROM poli WHERE nip_dokter = dokter.nip);";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setString(1, nip);
            return ps.executeUpdate() == 1;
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
