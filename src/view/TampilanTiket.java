package view;

import antrian.Antrian;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.print.PrinterJob;
import javafx.stage.Window;
import poli.Poli;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Data dan susunan tampilan visual untuk satu tiket antrean yang sudah dibuat.
 */
public final class TampilanTiket {
    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.forLanguageTag("id-ID"));

    private final String kodeAntrian;
    private final String namaPasien;
    private final String nik;
    private final String namaPoli;
    private final String namaDokter;
    private final String keluhan;
    private final String tanggal;

    /** Hasil akhir operasi cetak tiket. */
    public enum HasilCetak {
        /** Tiket berhasil dikirim ke printer. */
        BERHASIL,
        /** Pengguna membatalkan dialog pencetakan. */
        DIBATALKAN,
        /** Printer tidak tersedia atau tidak dapat dibuat. */
        PRINTER_TIDAK_TERSEDIA,
        /** Proses pencetakan gagal setelah printer dipilih. */
        GAGAL
    }

    /**
     * Membuat representasi tampilan tiket dari data antrean dan poli.
     *
     * @param antrian tiket antrean beserta data pasien
     * @param poli poli tujuan beserta dokter penanggung jawab
     * @throws IllegalArgumentException jika data tiket, pasien, poli, atau dokter tidak tersedia
     *         atau tiket merujuk ke ID poli yang berbeda
     */
    public TampilanTiket(Antrian antrian, Poli poli) {
        if (antrian == null || antrian.getPasien() == null) {
            throw new IllegalArgumentException("Data tiket dan pasien wajib tersedia.");
        }
        if (poli == null || poli.getDokter() == null) {
            throw new IllegalArgumentException("Data poli dan dokter wajib tersedia.");
        }
        if (antrian.getIdPoli() > 0 && poli.getIdPoli() > 0 && antrian.getIdPoli() != poli.getIdPoli()) {
            throw new IllegalArgumentException("Data poli tidak sesuai dengan tiket antrean.");
        }

        kodeAntrian = AntrianRow.formatKodeAntrian(poli.getNamaPoli(), antrian.getNomorAntrian());
        namaPasien = antrian.getPasien().getNama();
        nik = antrian.getPasien().getNik();
        namaPoli = poli.getNamaPoli();
        namaDokter = poli.getDokter().getNamaDokter();
        keluhan = antrian.getKeluhan();
        tanggal = antrian.getTanggal().format(FORMAT_TANGGAL);
    }

    /**
     * Membuat konten JavaFX ringkas untuk pratinjau tiket.
     *
     * @return node JavaFX berisi tampilan tiket
     */
    public Parent buatKonten() {
        Label rumahSakit = new Label("RS SEHAT SENTOSA");
        rumahSakit.setStyle("-fx-font-size: 17px; -fx-font-weight: bold;");

        Label judul = new Label("TIKET ANTREAN POLIKLINIK");
        judul.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #52616b;");

        Label nomor = new Label(kodeAntrian);
        nomor.setStyle("-fx-font-size: 34px; -fx-font-weight: bold; -fx-text-fill: #007f7f;");

        GridPane rincian = new GridPane();
        rincian.setHgap(10);
        rincian.setVgap(7);
        rincian.addRow(0, labelKunci("Pasien"), labelNilai(namaPasien));
        rincian.addRow(1, labelKunci("NIK"), labelNilai(nik));
        rincian.addRow(2, labelKunci("Poli"), labelNilai(namaPoli));
        rincian.addRow(3, labelKunci("Dokter"), labelNilai(namaDokter));
        rincian.addRow(4, labelKunci("Keluhan"), labelNilai(keluhan));
        rincian.addRow(5, labelKunci("Tanggal"), labelNilai(tanggal));

        Label pesan = new Label("Silakan menunggu panggilan antrean.");
        pesan.setWrapText(true);
        pesan.setAlignment(Pos.CENTER);
        pesan.setStyle("-fx-font-size: 11px; -fx-font-weight: bold;");

        VBox tiket = new VBox(10, rumahSakit, judul, new Separator(), nomor, rincian, new Separator(), pesan);
        tiket.setAlignment(Pos.CENTER);
        tiket.setPadding(new Insets(18));
        tiket.setPrefWidth(330);
        tiket.setStyle("-fx-background-color: white; -fx-border-color: #9aa7ad; -fx-border-style: dashed;");
        return tiket;
    }

    /**
     * Mengirim node tiket yang sama dengan pratinjau ke printer pilihan pengguna.
     *
     * @param pemilik jendela pemilik dialog cetak
     * @param kontenTiket node tiket yang akan dicetak
     * @return hasil operasi pencetakan
     */
    public HasilCetak cetak(Window pemilik, Parent kontenTiket) {
        PrinterJob pekerjaan;
        try {
            pekerjaan = PrinterJob.createPrinterJob();
        } catch (RuntimeException e) {
            return HasilCetak.PRINTER_TIDAK_TERSEDIA;
        }
        if (pekerjaan == null) {
            return HasilCetak.PRINTER_TIDAK_TERSEDIA;
        }

        try {
            if (!pekerjaan.showPrintDialog(pemilik)) {
                pekerjaan.cancelJob();
                return HasilCetak.DIBATALKAN;
            }
            kontenTiket.applyCss();
            kontenTiket.layout();
            if (!pekerjaan.printPage(kontenTiket)) {
                pekerjaan.cancelJob();
                return HasilCetak.GAGAL;
            }
            if (!pekerjaan.endJob()) {
                pekerjaan.cancelJob();
                return HasilCetak.GAGAL;
            }
            return HasilCetak.BERHASIL;
        } catch (RuntimeException e) {
            pekerjaan.cancelJob();
            return HasilCetak.GAGAL;
        }
    }

    private static Label labelKunci(String teks) {
        Label label = new Label(teks);
        label.setStyle("-fx-font-weight: bold;");
        return label;
    }

    private static Label labelNilai(String teks) {
        Label label = new Label(teks == null || teks.isBlank() ? "-" : teks);
        label.setWrapText(true);
        return label;
    }

    /**
     * Mengambil kode antrean yang ditampilkan pada tiket.
     * @return kode antrean untuk dicetak
     */
    public String getKodeAntrian() { return kodeAntrian; }
    /**
     * Mengambil nama pasien pada tiket.
     * @return nama pasien
     */
    public String getNamaPasien() { return namaPasien; }
    /**
     * Mengambil NIK pasien pada tiket.
     * @return NIK pasien
     */
    public String getNik() { return nik; }
    /**
     * Mengambil nama poli tujuan.
     * @return nama poli
     */
    public String getNamaPoli() { return namaPoli; }
    /**
     * Mengambil nama dokter penanggung jawab poli.
     * @return nama dokter
     */
    public String getNamaDokter() { return namaDokter; }
    /**
     * Mengambil keluhan pada pendaftaran.
     * @return keluhan pasien
     */
    public String getKeluhan() { return keluhan; }
    /**
     * Mengambil tanggal kunjungan dengan format lokal Indonesia.
     * @return tanggal terformat
     */
    public String getTanggal() { return tanggal; }
}
