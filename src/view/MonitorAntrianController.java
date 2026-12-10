package view;

import antrian.Antrian;
import antrian.StatusAntrian;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.util.Duration;
import model.Dokter;
import poli.Poli;
import rumahsakit.RumahSakit;

import java.net.URL;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Controller untuk Monitor Layar Antrean Poliklinik (Layar Transparansi Publik).
 * Menampilkan status antrean aktif tiap poliklinik secara live dengan jam digital.
 *
 * @author Ragil Rohmat Dinata, Irtadho Zainul Falah, Prinsa Daffa Nanda A
 * @version 1.0
 */
public class MonitorAntrianController implements Initializable {

    /** Membuat controller monitor yang akan diinisialisasi oleh JavaFX/FXML. */
    public MonitorAntrianController() { }

    @FXML private Label lblJamDigital;
    @FXML private Label lblNomorDipanggilBesar;
    @FXML private Label lblNamaPasienDipanggil;
    @FXML private Label lblPoliTujuanDipanggil;
    @FXML private GridPane gridPoliStatus;
    @FXML private Label lblRunningText;

    private RumahSakit rs;
    private String nomorTerakhirPanggil = "-";
    private String namaPasienTerakhir = "";
    private String namaPoliTerakhir = "";
    private AudioAnnouncer.AnnouncementHandler announcementHandler = AudioAnnouncer::panggil;

    private Timeline timelineRefresh;
    private Timeline timelineJam;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        rs = RumahSakit.getInstance();
        DiagnosticLog.info("Monitor", "FXML controller diinisialisasi; instance="
                + Integer.toHexString(System.identityHashCode(this)) + "; fxThread="
                + Platform.isFxApplicationThread() + ".");
        initJamDigital();
        refreshTampilanMonitor();
        initAutoRefresh();
    }

    void setAnnouncementHandler(AudioAnnouncer.AnnouncementHandler handler) {
        announcementHandler = Objects.requireNonNull(handler, "Announcement handler tidak boleh null.");
    }

    private void initJamDigital() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("HH:mm:ss");
        timelineJam = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            lblJamDigital.setText(LocalTime.now().format(dtf) + " WIB");
        }));
        timelineJam.setCycleCount(Animation.INDEFINITE);
        timelineJam.play();
    }

    private void initAutoRefresh() {
        // Auto refresh monitor setiap 3 detik
        timelineRefresh = new Timeline(new KeyFrame(Duration.seconds(3), e -> refreshTampilanMonitor()));
        timelineRefresh.setCycleCount(Animation.INDEFINITE);
        timelineRefresh.play();
    }

    /**
     * Menghentikan pembaruan jam dan antrean berkala.
     */
    public void stopTimeline() {
        if (timelineRefresh != null) timelineRefresh.stop();
        if (timelineJam != null) timelineJam.stop();
    }

    /**
     * Memperbarui visualisasi kartu poli pada layar monitor.
     */
    public void refreshTampilanMonitor() {
        jalankanDiFxThread(() -> {
            try {
                gridPoliStatus.getChildren().clear();
                List<Poli> daftarPoli = rs.getDaftarPoli();
                if (daftarPoli == null || daftarPoli.isEmpty()) return;

                int col = 0;
                int row = 0;

                for (Poli p : daftarPoli) {
                    VBox card = buatKartuPoli(p);
                    gridPoliStatus.add(card, col, row);

                    col++;
                    if (col >= 2) {
                        col = 0;
                        row++;
                    }
                }
            } catch (Exception e) {
                DiagnosticLog.error("Monitor", "Gagal refresh kartu poli.", e);
            }
        });
    }

    private void jalankanDiFxThread(Runnable tindakan) {
        if (Platform.isFxApplicationThread()) {
            tindakan.run();
        } else {
            Platform.runLater(tindakan);
        }
    }

    /**
     * Membuat kartu status visual untuk satu poliklinik.
     */
    private VBox buatKartuPoli(Poli p) {
        VBox card = new VBox(8);
        card.setStyle("-fx-background-color: #1e293b; -fx-background-radius: 10px; -fx-border-color: #334155; -fx-border-radius: 10px; -fx-padding: 14px;");

        // Header Card (Nama Poli & Dokter)
        HBox head = new HBox(8);
        head.setAlignment(Pos.CENTER_LEFT);
        Label lblPoli = new Label(p.getNamaPoli().toUpperCase());
        lblPoli.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #38bdf8;");
        HBox.setHgrow(lblPoli, Priority.ALWAYS);

        Dokter d = p.getDokter();
        String namaDokter = d != null ? d.getNamaDokter() : "Dokter Jaga";
        Label lblDokter = new Label(namaDokter);
        lblDokter.setStyle("-fx-font-size: 12px; -fx-text-fill: #94a3b8;");

        head.getChildren().addAll(lblPoli, lblDokter);

        // Body: Nomor Aktif Dipanggil vs Sisa Antrean
        HBox body = new HBox(12);
        body.setAlignment(Pos.CENTER);

        // Sisi Kiri: Nomor yang sedang aktif di poli ini
        VBox boxNomor = new VBox(2);
        boxNomor.setAlignment(Pos.CENTER);
        boxNomor.setMinWidth(150);
        boxNomor.setStyle("-fx-background-color: #0f172a; -fx-padding: 10px; -fx-background-radius: 8px; -fx-border-color: #008080; -fx-border-radius: 8px;");

        Label lblJudulNo = new Label("SEDANG DIPANGGIL");
        lblJudulNo.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #5eead4;");

        // Cari pasien yang sedang dipanggil/diperiksa di poli ini
        String nomorDisplay = "---";
        String pasienDisplay = "Belum ada panggilan";

        Queue<Antrian> antreanQueue = p.getDaftarAntrian();
        Antrian sedangDipanggil = p.getPasienSedangDiperiksa();

        if (sedangDipanggil != null && sedangDipanggil.getStatus() == StatusAntrian.SEDANG_DIPERIKSA) {
            nomorDisplay = AntrianRow.formatKodeAntrian(p.getNamaPoli(), sedangDipanggil.getNomorAntrian());
            pasienDisplay = sedangDipanggil.getPasien().getNama();
        }

        Label lblNoAktif = new Label(nomorDisplay);
        lblNoAktif.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #fef08a; -fx-font-family: 'Arial Black', sans-serif;");
        boxNomor.getChildren().addAll(lblJudulNo, lblNoAktif);

        // Sisi Kanan: Info Pasien & Sisa Antrean Menunggu
        VBox boxInfo = new VBox(4);
        boxInfo.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(boxInfo, Priority.ALWAYS);

        Label lblPasien = new Label("Pasien: " + pasienDisplay);
        lblPasien.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: white;");

        long jumlahMenunggu = 0;
        if (antreanQueue != null) {
            jumlahMenunggu = antreanQueue.stream().filter(a -> a.getStatus() == StatusAntrian.MENUNGGU).count();
        }

        Label lblSisa = new Label("Menunggu dalam antrean: " + jumlahMenunggu + " orang");
        lblSisa.setStyle("-fx-font-size: 11px; -fx-text-fill: #a7f3d0;");

        boxInfo.getChildren().addAll(lblPasien, lblSisa);
        body.getChildren().addAll(boxNomor, boxInfo);
        card.getChildren().addAll(head, body);

        return card;
    }

    /**
     * Memperbarui informasi banner utama nomor yang baru saja dipanggil.
     */
    /**
     * Memperbarui banner panggilan utama pada monitor.
     *
     * @param kodeAntrian kode tiket yang baru dipanggil
     * @param namaPoli nama poli tujuan
     * @param namaPasien nama pasien yang dipanggil
     */
    public void perbaruiPanggilanUtama(String kodeAntrian, String namaPoli, String namaPasien) {
        jalankanDiFxThread(() -> {
            this.nomorTerakhirPanggil = kodeAntrian;
            this.namaPoliTerakhir = namaPoli;
            this.namaPasienTerakhir = namaPasien;
            lblNomorDipanggilBesar.setText(kodeAntrian);
            lblNamaPasienDipanggil.setText(namaPasien);
            lblPoliTujuanDipanggil.setText("Silakan menuju ke " + namaPoli.toUpperCase() + " sekarang.");
            DiagnosticLog.info("Monitor", "Callout diperbarui; instance="
                    + Integer.toHexString(System.identityHashCode(this))
                    + "; kode=" + kodeAntrian + "; fxThread=" + Platform.isFxApplicationThread() + ".");
            refreshTampilanMonitor();
        });
    }

    /** Memutar ulang pengumuman untuk panggilan terakhir jika tersedia. */
    @FXML
    public void handleUlangiAudio() {
        if (nomorTerakhirPanggil.equals("-")) {
            DiagnosticLog.warn("Monitor", "Panggil ulang dilewati: belum ada nomor panggilan.");
            return;
        }
        DiagnosticLog.info("Monitor", "Panggil ulang diminta; kode=" + nomorTerakhirPanggil
                + "; fxThread=" + Platform.isFxApplicationThread() + ".");
        perbaruiPanggilanUtama(nomorTerakhirPanggil, namaPoliTerakhir, namaPasienTerakhir);
        announcementHandler.panggil(nomorTerakhirPanggil, namaPoliTerakhir, namaPasienTerakhir);
    }
}
