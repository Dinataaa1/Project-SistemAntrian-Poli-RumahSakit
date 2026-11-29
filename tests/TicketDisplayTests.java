import antrian.Antrian;
import antrian.StatusAntrian;
import model.Dokter;
import model.Gender;
import model.Pasien;
import poli.PoliUmum;
import view.AntrianRow;
import view.TampilanTiket;

import java.time.LocalDate;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.print.Printer;

/** Mapping checks for the ticket preview; this test does not open or modify a database. */
public class TicketDisplayTests {
    private static int passed;

    public static void main(String[] args) throws Exception {
        Pasien pasien = new Pasien("9000000000000201", "Dewi Anggraini", Gender.PEREMPUAN);
        Dokter dokter = new Dokter("dr. Budi Santoso", "Dokter Umum", "198501012010011001", Gender.LAKI_LAKI);
        PoliUmum poli = new PoliUmum(7, "UMUM", "Poli Umum", dokter);
        LocalDate tanggal = LocalDate.of(2026, 11, 30);
        Antrian antrian = new Antrian(41, 7, 12, pasien, "Demam dan batuk", tanggal, StatusAntrian.MENUNGGU);

        TampilanTiket tiket = new TampilanTiket(antrian, poli);
        check(tiket.getKodeAntrian().equals("AA-012"), "ticket code uses existing queue formatter and number");
        check(tiket.getKodeAntrian().equals(AntrianRow.formatKodeAntrian(poli.getNamaPoli(), antrian.getNomorAntrian())),
                "ticket code matches queue table code");
        check(tiket.getNamaPasien().equals("Dewi Anggraini"), "patient name mapped from ticket patient");
        check(tiket.getNik().equals("9000000000000201"), "NIK mapped from ticket patient");
        check(tiket.getNamaPoli().equals("Poli Umum"), "clinic name mapped from clinic object");
        check(tiket.getNamaDokter().equals("dr. Budi Santoso"), "doctor name mapped from clinic doctor");
        check(tiket.getKeluhan().equals("Demam dan batuk"), "complaint mapped from ticket");
        check(tiket.getTanggal().equals("30 November 2026"), "registration date formatted in Indonesian");
        check(antrian.getIdDatabase() == 41 && antrian.getNomorAntrian() == 12,
                "building ticket view does not change saved ticket identity or number");
        check(antrian.getStatus() == StatusAntrian.MENUNGGU, "building ticket view does not change queue status");
        check(poli.getDaftarAntrian().isEmpty(), "building ticket view does not create or enqueue a ticket");

        AntrianRow selectedRow = new AntrianRow(antrian, poli.getNamaPoli(), poli);
        TampilanTiket reopenedTicket = new TampilanTiket(selectedRow.getAntrianRef(), selectedRow.getPoliRef());
        check(reopenedTicket.getKodeAntrian().equals("AA-012")
                        && reopenedTicket.getNamaPasien().equals("Dewi Anggraini"),
                "reopened ticket uses the selected existing row");
        check(antrian.getNomorAntrian() == 12 && poli.getDaftarAntrian().isEmpty(),
                "reopening a ticket does not allocate a number or enqueue a patient");

        Pasien pasienLama = new Pasien("9000000000000202", "Rudi Santoso", Gender.LAKI_LAKI);
        Antrian antrianLama = new Antrian(42, 7, 13, pasienLama, "Sakit gigi", tanggal, StatusAntrian.BATAL);
        AntrianRow rowLama = new AntrianRow(antrianLama, poli.getNamaPoli(), poli);
        TampilanTiket tiketLama = new TampilanTiket(rowLama.getAntrianRef(), rowLama.getPoliRef());
        check(tiketLama.getKodeAntrian().equals("AA-013") && tiketLama.getNamaPasien().equals("Rudi Santoso"),
                "historical cancelled ticket can be reopened from its row");
        check(antrianLama.getStatus() == StatusAntrian.BATAL && antrianLama.getNomorAntrian() == 13,
                "reopening historical ticket preserves cancelled status and original number");

        CountDownLatch selesaiMembuatNode = new CountDownLatch(1);
        AtomicReference<Throwable> kesalahanFx = new AtomicReference<>();
        Platform.startup(() -> Platform.runLater(() -> {
            try {
                Parent konten = tiket.buatKonten();
                check(konten != null && !konten.getStyle().isEmpty(), "JavaFX ticket preview component is created");
                if (Printer.getAllPrinters().isEmpty()) {
                    check(tiket.cetak(null, konten) == TampilanTiket.HasilCetak.PRINTER_TIDAK_TERSEDIA,
                            "printing safely reports unavailable printer without opening a dialog");
                    check(antrian.getNomorAntrian() == 12 && antrian.getStatus() == StatusAntrian.MENUNGGU
                                    && poli.getDaftarAntrian().isEmpty(),
                            "unavailable printer leaves saved ticket number, status, and queue unchanged");
                } else {
                    System.out.println("SKIP: automated print dialog check (printer is installed)");
                }
            } catch (Throwable e) {
                kesalahanFx.set(e);
            } finally {
                selesaiMembuatNode.countDown();
            }
        }));
        if (!selesaiMembuatNode.await(10, TimeUnit.SECONDS)) {
            Platform.exit();
            throw new AssertionError("JavaFX ticket preview creation timed out");
        }
        if (kesalahanFx.get() != null) {
            Platform.exit();
            throw new AssertionError("JavaFX ticket preview creation failed", kesalahanFx.get());
        }
        Platform.exit();

        expectInvalid(() -> new TampilanTiket(null, poli), "null ticket is rejected");
        expectInvalid(() -> new TampilanTiket(antrian, null), "null clinic is rejected");
        expectInvalid(() -> new TampilanTiket(antrian, new PoliUmum(8, "UMUM", "Poli Umum", dokter)),
                "ticket cannot be displayed with a different clinic identity");
        System.out.println("PASSED: " + passed + " ticket display checks");
    }

    private static void expectInvalid(Runnable action, String message) {
        try { action.run(); } catch (IllegalArgumentException expected) { check(true, message); return; }
        throw new AssertionError(message);
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        passed++;
        System.out.println("PASS: " + message);
    }
}
