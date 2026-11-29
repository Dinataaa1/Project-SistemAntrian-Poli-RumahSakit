import antrian.Antrian;
import antrian.StatusAntrian;
import database.DatabaseConnection;
import model.Gender;
import model.Pasien;
import rumahsakit.RumahSakit;

import java.sql.SQLException;
import java.time.LocalDate;

/** Isolated database checks for the patient lookup and registration flow. */
public class PatientRegistrationTests {
    private static int passed;

    public static void main(String[] args) throws Exception {
        RumahSakit rs = RumahSakit.getInstance();
        rs.inisialisasiSistem();
        LocalDate today = LocalDate.now();
        int umum = rs.getPoliBerdasarkanNama("Poli Umum").getIdPoli();
        int gigi = rs.getPoliBerdasarkanNama("Poli Gigi").getIdPoli();

        for (String nik : new String[] { "", "123", "123456789012345", "12345678901234567", "123456789012345a", "１２３４５６７８９０１２３４５６" }) {
            expectIllegalArgument(() -> rs.cariPasienBerdasarkanNik(nik), "invalid NIK rejected before lookup");
        }
        check(rs.cariPasienBerdasarkanNik("9000000000000199") == null,
                "unknown NIK returns not found without database error");

        Pasien lama = new Pasien("9000000000000101", "Pasien Lama", Gender.PEREMPUAN);
        rs.tambahPasien(lama);
        Pasien ditemukan = rs.cariPasienBerdasarkanNik(lama.getNik());
        check(ditemukan != null && ditemukan.getNama().equals("Pasien Lama"), "existing patient found by NIK with stored name");
        check(ditemukan.getGender() == Gender.PEREMPUAN, "existing patient lookup returns stored gender");

        Antrian pertama = rs.daftarkanPasien(ditemukan, umum, "keluhan", today);
        check(countPatient(lama.getNik()) == 1, "registering existing patient does not duplicate patient row");
        expectDuplicate(() -> rs.daftarkanPasien(ditemukan, umum, "duplikat", today));
        Antrian poliLain = rs.daftarkanPasien(ditemukan, gigi, "keluhan berbeda", today);
        check(poliLain.getIdPoli() == gigi && pertama.getIdPoli() == umum,
                "same patient may register at another clinic on same date");

        Pasien batalPasien = new Pasien("9000000000000102", "Pasien Batal", Gender.LAKI_LAKI);
        Antrian batal = rs.daftarkanPasien(batalPasien, umum, "uji batal", today);
        check(countPatient(batalPasien.getNik()) == 1
                        && rs.getAntrianDAO().cariBerdasarkanId(batal.getIdDatabase()) != null,
                "new patient and first ticket are both persisted");
        check(rs.batalkanAntrian(batal.getIdDatabase(), umum, batal), "waiting ticket can be cancelled");
        Antrian daftarUlang = rs.daftarkanPasien(batalPasien, umum, "daftar ulang", today);
        check(daftarUlang.getNomorAntrian() > batal.getNomorAntrian(), "cancelled ticket number is not reused");

        Pasien selesaiPasien = new Pasien("9000000000000103", "Pasien Selesai", Gender.PEREMPUAN);
        Antrian selesai = rs.daftarkanPasien(selesaiPasien, umum, "uji selesai", today);
        rs.pulihkanAntrianHariIni(today);
        while (rs.getPoliBerdasarkanId(umum).peekAntrian() != null) {
            Antrian dipanggil = rs.panggilPasienBerikutnya(umum);
            rs.selesaikanPemeriksaan(umum);
            if (dipanggil.getIdDatabase() == selesai.getIdDatabase()) break;
        }
        expectDuplicate(() -> rs.daftarkanPasien(selesaiPasien, umum, "daftar ulang selesai", today));
        check(rs.getAntrianDAO().cariBerdasarkanId(selesai.getIdDatabase()).getStatus() == StatusAntrian.SELESAI,
                "completed ticket remains in history");

        Pasien rollbackPasien = new Pasien("9000000000000104", "Pasien Rollback", Gender.LAKI_LAKI);
        try {
            rs.getAntrianDAO().daftarAntrianBaru(rollbackPasien, Integer.MAX_VALUE, "uji rollback", today);
            throw new AssertionError("invalid clinic unexpectedly accepted");
        } catch (SQLException expected) {
            check(rs.cariPasienBerdasarkanNik(rollbackPasien.getNik()) == null,
                    "failed ticket insert rolls back newly inserted patient");
        }

        DatabaseConnection.closeConnection();
        System.out.println("PASSED: " + passed + " patient registration checks");
    }

    private static int countPatient(String nik) throws SQLException {
        try (var ps = DatabaseConnection.getConnection().prepareStatement("SELECT COUNT(*) FROM pasien WHERE nik = ?")) {
            ps.setString(1, nik);
            try (var rs = ps.executeQuery()) { return rs.next() ? rs.getInt(1) : 0; }
        }
    }

    private static void expectDuplicate(ThrowingAction action) throws Exception {
        try { action.run(); }
        catch (SQLException e) {
            if (e.getMessage().contains("Pasien sudah terdaftar pada poli ini")) { pass(); return; }
            throw e;
        }
        throw new AssertionError("duplicate non-BATAL registration was accepted");
    }

    private static void expectIllegalArgument(ThrowingAction action, String ignored) throws Exception {
        try { action.run(); } catch (IllegalArgumentException expected) { pass(); return; }
        throw new AssertionError("invalid NIK was accepted");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        pass();
    }

    private static void pass() { passed++; }

    @FunctionalInterface private interface ThrowingAction { void run() throws Exception; }
}
