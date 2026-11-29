import antrian.Antrian;
import database.DatabaseConnection;
import model.Dokter;
import model.Gender;
import model.Pasien;
import poli.Poli;
import rumahsakit.RumahSakit;

import java.sql.SQLException;
import java.time.LocalDate;

/** CRUD business-rule checks run only against the isolated database configured by the test script. */
public class MasterCrudTests {
    private static int passed;

    public static void main(String[] args) throws Exception {
        RumahSakit rs = RumahSakit.getInstance();
        rs.inisialisasiSistem();
        pasien(rs);
        dokter(rs);
        poli(rs);
        DatabaseConnection.closeConnection();
        System.out.println("PASSED: " + passed + " master CRUD checks");
    }

    private static void pasien(RumahSakit rs) throws Exception {
        String nik = "9100000000000001";
        rs.tambahPasien(new Pasien(nik, "Pasien CRUD", Gender.LAKI_LAKI));
        check(rs.ambilSemuaPasien().stream().anyMatch(p -> p.getNik().equals(nik)), "valid patient added and listed");
        expectIllegal(() -> rs.tambahPasien("", "Invalid", Gender.LAKI_LAKI), "empty NIK rejected");
        expectIllegal(() -> rs.tambahPasien("123abc", "Invalid", Gender.LAKI_LAKI), "malformed NIK rejected");
        expectIllegal(() -> rs.tambahPasien(new Pasien(nik, "Duplicate", Gender.PEREMPUAN)), "duplicate NIK rejected");

        rs.ubahPasien(nik, "Pasien Diperbarui", Gender.PEREMPUAN);
        Pasien updated = rs.getPasienDAO().cariBerdasarkanNik(nik);
        check(updated.getNama().equals("Pasien Diperbarui") && updated.getGender() == Gender.PEREMPUAN,
                "patient name and gender updated");
        expectIllegalState(() -> updated.setId("9100000000000002"), "patient primary key cannot change");
        rs.hapusPasien(nik);
        check(rs.getPasienDAO().cariBerdasarkanNik(nik) == null, "patient without history deleted");

        String withHistory = "9100000000000002";
        rs.tambahPasien(new Pasien(withHistory, "Pasien Berriwayat", Gender.LAKI_LAKI));
        int poliUmum = rs.getPoliBerdasarkanNama("Poli Umum").getIdPoli();
        rs.daftarkanPasien(new Pasien(withHistory, "Pasien Berriwayat", Gender.LAKI_LAKI),
                poliUmum, "uji", LocalDate.now());
        expectIllegalState(() -> rs.hapusPasien(withHistory), "patient with queue history protected");
    }

    private static void dokter(RumahSakit rs) throws Exception {
        String nip = "910000000000000001";
        expectIllegal(() -> rs.tambahDokter("Tidak Valid", "Umum", "", Gender.LAKI_LAKI),
                "empty NIP rejected");
        expectIllegal(() -> rs.tambahDokter("Tidak Valid", "Umum", "123", Gender.LAKI_LAKI),
                "malformed NIP rejected");
        rs.tambahDokter(new Dokter("dr. Uji", "Dokter Umum", nip, Gender.PEREMPUAN));
        expectIllegal(() -> rs.tambahDokter(new Dokter("Duplikat", "Umum", nip, Gender.LAKI_LAKI)),
                "duplicate NIP rejected");
        rs.ubahDokter(nip, "dr. Uji Baru", "Spesialis Uji", Gender.LAKI_LAKI);
        Dokter updated = rs.getDokterDAO().cariBerdasarkanNip(nip);
        check(updated.getNamaDokter().equals("dr. Uji Baru") && updated.getSpesialis().equals("Spesialis Uji"),
                "doctor details updated");
        expectIllegalState(() -> updated.setId("910000000000000002"), "doctor primary key cannot change");

        String assignedNip = "198501012010011001";
        expectIllegalState(() -> rs.hapusDokter(assignedNip), "doctor used by a clinic protected");
        rs.hapusDokter(nip);
        check(rs.getDokterDAO().cariBerdasarkanNip(nip) == null, "unused doctor deleted");
    }

    private static void poli(RumahSakit rs) throws Exception {
        int seedId = rs.getPoliBerdasarkanNama("Poli Anak").getIdPoli();
        String seedNip = "198906202014032003";
        rs.hapusPoli(seedId);
        rs.hapusDokter(seedNip);
        check(rs.getPoliBerdasarkanId(seedId) == null, "unused clinic deleted from database and cache");

        String nip = "920000000000000001";
        rs.tambahDokter(new Dokter("dr. Poli Uji", "Spesialis Anak", nip, Gender.PEREMPUAN));
        expectIllegal(() -> rs.tambahPoli("TIDAK_DIKENAL", "Poli Tidak Valid", nip), "unknown clinic code rejected");
        expectIllegal(() -> rs.tambahPoli("ANAK", "Poli Umum", nip), "duplicate clinic name rejected");
        expectIllegal(() -> rs.tambahPoli("ANAK", "Poli Dokter Tidak Ada", "929999999999999999"),
                "clinic with missing doctor rejected");

        rs.tambahPoli("ANAK", "Poli Uji Master", nip);
        Poli cached = rs.getPoliBerdasarkanNama("Poli Uji Master");
        check(cached != null && cached.getDokter().getNip().equals(nip), "supported clinic and valid doctor added");
        expectIllegal(() -> rs.tambahPoli("ANAK", "Poli Anak Duplikat", nip), "duplicate clinic code rejected");

        rs.ubahDokter(nip, "dr. Poli Uji Baru", "Dokter Anak", Gender.PEREMPUAN);
        check(cached.getDokter().getNamaDokter().equals("dr. Poli Uji Baru"), "doctor change updates cached clinic reference");

        rs.ubahPoli(cached.getIdPoli(), "Poli Uji Diperbarui", "198501012010011001");
        check(rs.getPoliBerdasarkanId(cached.getIdPoli()) == cached
                        && cached.getNamaPoli().equals("Poli Uji Diperbarui")
                        && cached.getDokter().getNip().equals("198501012010011001"),
                "clinic edit preserves cached object and queue state");
        expectIllegalState(() -> cached.setKodePoli("GIGI"), "persisted clinic code cannot change");

        cached.tambahPasienKeAntrian(new Pasien("9300000000000001", "Dummy Aktif", Gender.LAKI_LAKI), "uji");
        expectIllegalState(() -> rs.hapusPoli(cached.getIdPoli()), "clinic with in-memory active queue protected");
        cached.bersihkanAntrian();

        String patientNik = "9400000000000001";
        rs.tambahPasien(new Pasien(patientNik, "Pasien Riwayat Poli", Gender.PEREMPUAN));
        Antrian ticket = rs.daftarkanPasien(new Pasien(patientNik, "Pasien Riwayat Poli", Gender.PEREMPUAN),
                cached.getIdPoli(), "uji riwayat", LocalDate.now());
        check(ticket.getNomorAntrian() == 1, "new clinic queue begins with first number");
        expectIllegalState(() -> rs.ubahPoli(cached.getIdPoli(), "Nama Terlarang", nip),
                "clinic name change blocked after history");
        check(!rs.getPoliDAO().ubah(cached.getIdPoli(), "Nama Terlarang", nip),
                "DAO also blocks direct clinic rename after history");
        expectIllegalState(() -> rs.hapusPoli(cached.getIdPoli()), "clinic with history protected");
        expectIllegalState(() -> rs.hapusPasien(patientNik), "patient referenced by queue protected");

        rs.ubahPoli(cached.getIdPoli(), "Poli Uji Diperbarui", nip);
        // Historical clinic is intentionally retained, so its assigned doctor remains protected too.
        expectIllegalState(() -> rs.hapusDokter(nip), "doctor assigned to historical clinic protected");

        try (var statement = DatabaseConnection.getConnection().createStatement()) {
            statement.executeUpdate("INSERT INTO dokter(nip,nama_dokter,spesialis,jenis_kelamin) VALUES('bad','Bad','Bad','Laki-laki')");
            throw new AssertionError("database trigger accepted malformed NIP");
        } catch (SQLException expected) {
            pass("database rejects malformed NIP writes");
        }
    }

    private static void expectIllegal(ThrowingAction action, String name) throws Exception {
        try { action.run(); } catch (IllegalArgumentException expected) { pass(name); return; }
        throw new AssertionError(name + " was accepted");
    }

    private static void expectIllegalState(ThrowingAction action, String name) throws Exception {
        try { action.run(); } catch (IllegalStateException expected) { pass(name); return; }
        throw new AssertionError(name + " was accepted");
    }

    private static void check(boolean condition, String name) {
        if (!condition) throw new AssertionError(name);
        pass(name);
    }

    private static void pass(String name) {
        passed++;
        System.out.println("PASS: " + name);
    }

    @FunctionalInterface private interface ThrowingAction { void run() throws Exception; }
}
