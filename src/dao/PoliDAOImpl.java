package dao;

import database.DatabaseConnection;
import model.Dokter;
import model.Gender;
import poli.Poli;
import poli.PoliAnak;
import poli.PoliGigi;
import poli.PoliPenyakitDalam;
import poli.PoliUmum;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi JDBC SQLite untuk {@link PoliDAO}.
 * Menggunakan kode_poli stabil ('UMUM', 'GIGI', 'ANAK', 'PENYAKIT_DALAM') untuk menentukan
 * pembuatan instance subclass {@link Poli} konkret, bukan mencocokkan nama tampilan.
 *
 * @author Ragil Rohmat Dinata, Irtadho Zainul Falah, Prinsa Daffa Nanda A
 * @version 2.3
 */
public class PoliDAOImpl implements PoliDAO {

    /** Membuat implementasi DAO poli yang menggunakan koneksi SQLite bersama. */
    public PoliDAOImpl() { }

    private Connection getActiveConnection() throws SQLException {
        return DatabaseConnection.getConnection();
    }

    @Override
    public void simpan(String kodePoli, String namaPoli, String nipDokter) throws SQLException {
        String sql = "INSERT INTO poli (kode_poli, nama_poli, nip_dokter) VALUES (?, ?, ?);";
        Connection conn = getActiveConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodePoli);
            ps.setString(2, namaPoli);
            ps.setString(3, nipDokter);
            ps.executeUpdate();
        }
    }

    @Override
    public boolean ubah(int idPoli, String namaPoli, String nipDokter) throws SQLException {
        String sql = "UPDATE poli SET nama_poli = ?, nip_dokter = ? WHERE id_poli = ? "
                + "AND (nama_poli = ? OR NOT EXISTS (SELECT 1 FROM antrian WHERE id_poli = poli.id_poli));";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setString(1, namaPoli);
            ps.setString(2, nipDokter);
            ps.setInt(3, idPoli);
            ps.setString(4, namaPoli);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean memilikiRiwayatAntrian(int idPoli) throws SQLException {
        return adaReferensi("SELECT EXISTS(SELECT 1 FROM antrian WHERE id_poli = ?);", idPoli);
    }

    @Override
    public boolean memilikiAntrianAktif(int idPoli) throws SQLException {
        return adaReferensi("SELECT EXISTS(SELECT 1 FROM antrian WHERE id_poli = ? "
                + "AND status IN ('MENUNGGU', 'SEDANG_DIPERIKSA'));", idPoli);
    }

    @Override
    public boolean hapus(int idPoli) throws SQLException {
        String sql = "DELETE FROM poli WHERE id_poli = ? "
                + "AND NOT EXISTS (SELECT 1 FROM antrian WHERE id_poli = poli.id_poli);";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setInt(1, idPoli);
            return ps.executeUpdate() == 1;
        }
    }

    private boolean adaReferensi(String sql, int idPoli) throws SQLException {
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setInt(1, idPoli);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) != 0;
            }
        }
    }

    @Override
    public Poli cariBerdasarkanId(int idPoli) throws SQLException {
        String sql = "SELECT p.id_poli, p.kode_poli, p.nama_poli, d.nip, d.nama_dokter, d.spesialis, d.jenis_kelamin "
                + "FROM poli p "
                + "JOIN dokter d ON p.nip_dokter = d.nip "
                + "WHERE p.id_poli = ?;";
        Connection conn = getActiveConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPoli);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return petakanResultSetKePoli(rs);
                }
            }
        }
        return null;
    }

    @Override
    public Poli cariBerdasarkanKode(String kodePoli) throws SQLException {
        if (kodePoli == null || kodePoli.trim().isEmpty()) {
            return null;
        }

        String sql = "SELECT p.id_poli, p.kode_poli, p.nama_poli, d.nip, d.nama_dokter, d.spesialis, d.jenis_kelamin "
                + "FROM poli p "
                + "JOIN dokter d ON p.nip_dokter = d.nip "
                + "WHERE p.kode_poli = ?;";
        Connection conn = getActiveConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodePoli.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return petakanResultSetKePoli(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Poli> ambilSemuaPoli() throws SQLException {
        List<Poli> daftarPoli = new ArrayList<>();
        String sql = "SELECT p.id_poli, p.kode_poli, p.nama_poli, d.nip, d.nama_dokter, d.spesialis, d.jenis_kelamin "
                + "FROM poli p "
                + "JOIN dokter d ON p.nip_dokter = d.nip "
                + "ORDER BY p.id_poli ASC;";

        Connection conn = getActiveConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                daftarPoli.add(petakanResultSetKePoli(rs));
            }
        }
        return daftarPoli;
    }

    @Override
    public int ambilIdPoliBerdasarkanKode(String kodePoli) throws SQLException {
        if (kodePoli == null) return -1;
        String sql = "SELECT id_poli FROM poli WHERE kode_poli = ?;";
        Connection conn = getActiveConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodePoli.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_poli");
                }
            }
        }
        return -1;
    }

    @Override
    public int ambilIdPoliBerdasarkanNama(String namaPoli) throws SQLException {
        if (namaPoli == null) return -1;
        String sql = "SELECT id_poli FROM poli WHERE nama_poli = ?;";
        Connection conn = getActiveConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaPoli.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_poli");
                }
            }
        }
        return -1;
    }

    /**
     * Memetakan baris ResultSet database ke objek konkret {@link Poli} berdasarkan kode_poli stabil.
     */
    private Poli petakanResultSetKePoli(ResultSet rs) throws SQLException {
        int idPoli = rs.getInt("id_poli");
        String kodePoli = rs.getString("kode_poli");
        String namaPoli = rs.getString("nama_poli");

        String nip = rs.getString("nip");
        String namaDokter = rs.getString("nama_dokter");
        String spesialis = rs.getString("spesialis");
        String jkDokter = rs.getString("jenis_kelamin");
        Dokter dokter = new Dokter(namaDokter, spesialis, nip, Gender.fromString(jkDokter));

        return instansiasiSubclassPoli(idPoli, kodePoli, namaPoli, dokter);
    }

    /**
     * Membuat subclass {@link Poli} berdasarkan kode stabil yang tersimpan.
     *
     * @param idPoli ID database poli
     * @param kodePoli kode stabil poli
     * @param namaPoli nama tampilan poli
     * @param dokter dokter penanggung jawab
     * @return subclass poli yang sesuai dengan kode
     * @throws IllegalArgumentException jika kode null atau tidak didukung
     */
    public static Poli instansiasiSubclassPoli(int idPoli, String kodePoli, String namaPoli, Dokter dokter) {
        if (kodePoli == null) {
            throw new IllegalArgumentException("Kode poli tidak boleh null!");
        }

        switch (kodePoli.trim().toUpperCase()) {
            case "UMUM":
                return new PoliUmum(idPoli, kodePoli, namaPoli, dokter);
            case "GIGI":
                return new PoliGigi(idPoli, kodePoli, namaPoli, dokter);
            case "ANAK":
                return new PoliAnak(idPoli, kodePoli, namaPoli, dokter);
            case "PENYAKIT_DALAM":
                return new PoliPenyakitDalam(idPoli, kodePoli, namaPoli, dokter);
            default:
                throw new IllegalArgumentException("Subclass poli tidak dikenali untuk kode_poli: '" + kodePoli + "'");
        }
    }

    /**
     * Membuat subclass {@link Poli} berdasarkan kode stabil tanpa ID database.
     *
     * @param kodePoli kode stabil poli
     * @param namaPoli nama tampilan poli
     * @param dokter dokter penanggung jawab
     * @return subclass poli yang sesuai dengan kode
     * @throws IllegalArgumentException jika kode null atau tidak didukung
     */
    public static Poli instansiasiSubclassPoli(String kodePoli, String namaPoli, Dokter dokter) {
        return instansiasiSubclassPoli(0, kodePoli, namaPoli, dokter);
    }
}
