import antrian.Antrian;
import antrian.StatusAntrian;
import database.DatabaseConnection;
import model.Gender;
import model.Pasien;
import rumahsakit.RumahSakit;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/** Regression checks for NIK validation and persisted FIFO queue behavior. */
public class RegressionTests {
    private static int passed;

    public static void main(String[] args) throws Exception {
        RumahSakit rs = RumahSakit.getInstance();
        rs.inisialisasiSistem();
        LocalDate today = LocalDate.now();
        int poliUmum = rs.getPoliBerdasarkanNama("Poli Umum").getIdPoli();

        for (String invalidNik : new String[] { "", "123", "3125600082", "abc", "12345678901234567" }) {
            expectIllegalArgument(() -> Pasien.validasiNik(invalidNik), "NIK format " + invalidNik);
            Pasien invalid = invalidPatient(invalidNik);
            expectIllegalArgument(() -> register(rs, invalid, poliUmum, today), "service rejects NIK " + invalidNik);
            expectIllegalArgument(() -> rs.getAntrianDAO().daftarAntrianBaru(invalid, poliUmum, "uji", today),
                    "DAO rejects NIK " + invalidNik);
        }
        Pasien.validasiNik("1234567890123456");
        pass("valid 16 digit NIK accepted by format check");

        Pasien firstPatient = new Pasien("9000000000000001", "Pasien Pertama", Gender.LAKI_LAKI);
        Pasien secondPatient = new Pasien("9000000000000002", "Pasien Kedua", Gender.PEREMPUAN);
        Pasien thirdPatient = new Pasien("9000000000000003", "Pasien Ketiga", Gender.LAKI_LAKI);
        Antrian first = register(rs, firstPatient, poliUmum, today);
        Antrian second = register(rs, secondPatient, poliUmum, today);
        check(first.getNomorAntrian() < second.getNomorAntrian(), "ticket numbers follow registration order");
        check(!rs.getAntrianDAO().updateStatus(second.getIdDatabase(), StatusAntrian.MENUNGGU,
                StatusAntrian.SEDANG_DIPERIKSA), "database refuses to skip an earlier waiting ticket");

        Antrian calledFirst = rs.panggilPasienBerikutnya(poliUmum);
        check(calledFirst.getIdDatabase() == first.getIdDatabase(), "first registered patient is called first");
        check(!rs.getAntrianDAO().updateStatus(second.getIdDatabase(), StatusAntrian.MENUNGGU,
                StatusAntrian.SEDANG_DIPERIKSA), "database refuses a second active patient");
        expectIllegalState(() -> rs.panggilPasienBerikutnya(poliUmum), "second call blocked while first is active");
        check(rs.getAntrianDAO().cariBerdasarkanId(second.getIdDatabase()).getStatus() == StatusAntrian.MENUNGGU,
                "blocked call leaves second ticket waiting");

        rs.selesaikanPemeriksaan(poliUmum);
        Antrian calledSecond = rs.panggilPasienBerikutnya(poliUmum);
        check(calledSecond.getIdDatabase() == second.getIdDatabase(), "second patient called after first finishes");
        Antrian third = register(rs, thirdPatient, poliUmum, today);

        // Rebuilding service state simulates closing and reopening against the same database.
        List<Antrian> restored = rs.pulihkanAntrianHariIni(today);
        check(rs.getPoliBerdasarkanId(poliUmum).getPasienSedangDiperiksa().getIdDatabase() == second.getIdDatabase(),
                "active examination is restored as active");
        check(find(restored, second.getIdDatabase()) == rs.getPoliBerdasarkanId(poliUmum).getPasienSedangDiperiksa(),
                "restored active ticket shares its instance with the table history");
        check(rs.getPoliBerdasarkanId(poliUmum).peekAntrian().getIdDatabase() == third.getIdDatabase(),
                "waiting queue is restored in FIFO order");
        check(find(restored, first.getIdDatabase()).getStatus() == StatusAntrian.SELESAI,
                "completed history survives recovery");
        check(find(restored, second.getIdDatabase()).getStatus() == StatusAntrian.SEDANG_DIPERIKSA,
                "active status survives recovery");

        rs.selesaikanPemeriksaan(poliUmum);
        check(find(restored, second.getIdDatabase()).getStatus() == StatusAntrian.SELESAI,
                "finishing a restored ticket updates the table history instance");
        check(rs.batalkanAntrian(third.getIdDatabase(), poliUmum, third), "waiting ticket can be cancelled");
        List<Antrian> finalHistory = rs.pulihkanAntrianHariIni(today);
        check(find(finalHistory, third.getIdDatabase()).getStatus() == StatusAntrian.BATAL,
                "cancelled history survives recovery");
        check(find(finalHistory, second.getIdDatabase()).getStatus() == StatusAntrian.SELESAI,
                "second ticket ends completed");

        // Database trigger guards direct SQL writes too, without rewriting any old rows.
        try (var statement = DatabaseConnection.getConnection().createStatement()) {
            statement.executeUpdate("INSERT INTO pasien(nik,nama,jenis_kelamin) VALUES('bad','Raw SQL','Laki-laki')");
            throw new AssertionError("database trigger accepted malformed NIK");
        } catch (SQLException expected) {
            pass("database trigger rejects malformed NIK");
        }

        DatabaseConnection.closeConnection();
        System.out.println("PASSED: " + passed + " regression checks");
    }

    private static Antrian register(RumahSakit rs, Pasien pasien, int idPoli, LocalDate date) throws SQLException {
        return rs.daftarkanPasien(pasien, idPoli, "uji", date);
    }

    private static Antrian find(List<Antrian> tickets, int id) {
        return tickets.stream().filter(ticket -> ticket.getIdDatabase() == id).findFirst()
                .orElseThrow(() -> new AssertionError("Ticket missing from recovered history: " + id));
    }

    private static Pasien invalidPatient(String nik) throws Exception {
        Pasien patient = new Pasien("9000000000000099", "Uji Invalid", Gender.LAKI_LAKI);
        var field = model.Person.class.getDeclaredField("id");
        field.setAccessible(true);
        field.set(patient, nik);
        return patient;
    }

    private static void expectIllegalArgument(ThrowingAction action, String name) throws Exception {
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

    @FunctionalInterface
    private interface ThrowingAction { void run() throws Exception; }
}
