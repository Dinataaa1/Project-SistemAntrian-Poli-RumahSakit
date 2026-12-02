package view;

import antrian.Antrian;
import antrian.StatusAntrian;
import database.DatabaseConnection;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import model.Gender;
import model.Pasien;
import poli.Poli;
import rumahsakit.RumahSakit;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/** JavaFX wiring and asynchronous announcement checks using an isolated test database. */
public class AudioMonitorTests {
    private static int passed;

    public static void main(String[] args) throws Exception {
        testAudioAnnouncerDispatch();

        CountDownLatch finished = new CountDownLatch(1);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Platform.startup(() -> Platform.runLater(() -> {
            try {
                testFxmlCallAndReplayFlow();
            } catch (Throwable e) {
                failure.set(e);
            } finally {
                finished.countDown();
            }
        }));

        try {
            if (!finished.await(20, TimeUnit.SECONDS)) {
                throw new AssertionError("JavaFX monitor/audio test timed out");
            }
            if (failure.get() != null) {
                throw new AssertionError("JavaFX monitor/audio test failed", failure.get());
            }
            String log = Files.readString(DiagnosticLog.getLogPath());
            check(log.contains("Tombol panggil diterima"), "button call is recorded in diagnostics");
            check(log.contains("Callout diperbarui") && log.contains("fxThread=true"),
                    "monitor callout is logged as updated on the JavaFX Application Thread");
            check(log.contains("Panggil ulang diminta"), "replay action is recorded in diagnostics");
            System.out.println("PASSED: " + passed + " audio/monitor checks");
        } finally {
            Platform.exit();
            DatabaseConnection.closeConnection();
        }
    }

    private static void testAudioAnnouncerDispatch() throws Exception {
        byte[] script = AudioAnnouncer.encodeVbScript("Nomor antrean A 012. Budi Santoso.");
        check((script[0] & 0xFF) == 0xFF && (script[1] & 0xFF) == 0xFE,
                "SAPI script uses the UTF-16LE byte-order mark required by Windows Script Host");
        String scriptText = new String(script, 2, script.length - 2, StandardCharsets.UTF_16LE);
        check(scriptText.contains("SAPI.SpVoice")
                        && scriptText.contains("Nomor antrean A 012. Budi Santoso."),
                "SAPI script contains the formatted announcement in Unicode");

        CountDownLatch finished = new CountDownLatch(1);
        AtomicReference<String> text = new AtomicReference<>();
        AtomicBoolean workerIsNonDaemon = new AtomicBoolean();
        AudioAnnouncer.panggil("AA-012", "Poli Umum", "Budi Santoso", announcement -> {
            text.set(announcement);
            workerIsNonDaemon.set(!Thread.currentThread().isDaemon()
                    && "AudioAnnouncer-Thread".equals(Thread.currentThread().getName()));
            finished.countDown();
        });

        check(finished.await(5, TimeUnit.SECONDS), "AudioAnnouncer dispatches on its background worker");
        check(workerIsNonDaemon.get(), "audio worker is non-daemon and does not exit with the UI thread");
        check("Nomor antrean A 012. Budi Santoso.".equals(text.get()),
                "AudioAnnouncer builds the requested announcement text");
    }

    private static void testFxmlCallAndReplayFlow() throws Exception {
        FXMLLoader mainLoader = new FXMLLoader(AudioMonitorTests.class.getResource("/view/Tampilan.fxml"));
        mainLoader.load();
        TampilanController mainController = mainLoader.getController();

        RumahSakit hospital = RumahSakit.getInstance();
        Poli generalClinic = hospital.getPoliBerdasarkanNama("Poli Umum");
        check(generalClinic != null, "main FXML initializes the default clinic data");
        Antrian registered = hospital.daftarkanPasien(
                new Pasien("9000000000000301", "Budi Santoso", Gender.LAKI_LAKI),
                generalClinic.getIdPoli(), "Tes integrasi monitor", LocalDate.now());

        FXMLLoader monitorLoader = new FXMLLoader(AudioMonitorTests.class.getResource("/view/MonitorAntrian.fxml"));
        Parent monitorRoot = monitorLoader.load();
        new Scene(monitorRoot);
        monitorRoot.applyCss();
        MonitorAntrianController monitorController = monitorLoader.getController();
        monitorController.stopTimeline();

        AtomicReference<String> mainAnnouncement = new AtomicReference<>();
        AtomicReference<String> replayAnnouncement = new AtomicReference<>();
        mainController.setAnnouncementHandler((code, clinic, patient) ->
                mainAnnouncement.set(code + "|" + clinic + "|" + patient));
        monitorController.setAnnouncementHandler((code, clinic, patient) ->
                replayAnnouncement.set(code + "|" + clinic + "|" + patient));
        mainController.setMonitorController(monitorController);

        ComboBox<String> activeClinic = activeClinic(mainController);
        activeClinic.setValue(generalClinic.getNamaPoli());
        Button callButton = field(mainController, "btnPanggil", Button.class);
        callButton.fire();

        String queueCode = AntrianRow.formatKodeAntrian(generalClinic.getNamaPoli(), registered.getNomorAntrian());
        check((queueCode + "|Poli Umum|Budi Santoso").equals(mainAnnouncement.get()),
                "FXML call button dispatches the called ticket to AudioAnnouncer");
        check(registered.getStatus() == StatusAntrian.SEDANG_DIPERIKSA
                        && generalClinic.getPasienSedangDiperiksa() == registered,
                "queue call stores the active ticket with the monitor's expected status");

        Label numberLabel = field(monitorController, "lblNomorDipanggilBesar", Label.class);
        Label patientLabel = field(monitorController, "lblNamaPasienDipanggil", Label.class);
        check(queueCode.equals(numberLabel.getText()), "monitor callout shows the first called queue number");
        check("Budi Santoso".equals(patientLabel.getText()), "monitor callout shows the called patient");

        GridPane clinicGrid = field(monitorController, "gridPoliStatus", GridPane.class);
        List<String> gridText = new ArrayList<>();
        for (Node node : clinicGrid.getChildren()) {
            collectText(node, gridText);
        }
        check(gridText.contains(queueCode) && gridText.contains("Pasien: Budi Santoso"),
                "monitor clinic card renders the active SEDANG_DIPERIKSA ticket");

        Button replayButton = monitorRoot.lookupAll(".button").stream()
                .filter(Button.class::isInstance)
                .map(Button.class::cast)
                .filter(button -> button.getText().contains("PANGGIL ULANG"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Replay button is missing from MonitorAntrian.fxml"));
        replayButton.fire();
        check((queueCode + "|Poli Umum|Budi Santoso").equals(replayAnnouncement.get()),
                "FXML replay button dispatches the same queue and patient to AudioAnnouncer");
        check(queueCode.equals(numberLabel.getText()), "replay keeps the current queue callout visible");

        FXMLLoader reopenedMonitorLoader =
                new FXMLLoader(AudioMonitorTests.class.getResource("/view/MonitorAntrian.fxml"));
        reopenedMonitorLoader.load();
        MonitorAntrianController reopenedMonitor = reopenedMonitorLoader.getController();
        reopenedMonitor.stopTimeline();
        mainController.setMonitorController(reopenedMonitor);
        check(queueCode.equals(field(reopenedMonitor, "lblNomorDipanggilBesar", Label.class).getText()),
                "opening a monitor after a call restores the last queue number");
        check("Budi Santoso".equals(field(reopenedMonitor, "lblNamaPasienDipanggil", Label.class).getText()),
                "opening a monitor after a call restores the last patient");

        monitorController.stopTimeline();
        reopenedMonitor.stopTimeline();
    }

    private static void collectText(Node node, List<String> text) {
        if (node instanceof Label label) {
            text.add(label.getText());
        }
        if (node instanceof Parent parent) {
            for (Node child : parent.getChildrenUnmodifiable()) {
                collectText(child, text);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static ComboBox<String> activeClinic(TampilanController controller) throws Exception {
        Field field = controller.getClass().getDeclaredField("comboPoliAktif");
        field.setAccessible(true);
        return (ComboBox<String>) field.get(controller);
    }

    private static <T> T field(Object target, String name, Class<T> fieldType) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return fieldType.cast(field.get(target));
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
        passed++;
        System.out.println("PASS: " + message);
    }
}
