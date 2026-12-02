package view;

import antrian.Antrian;
import antrian.StatusAntrian;
import model.Gender;
import model.Pasien;
import poli.Poli;
import rumahsakit.RumahSakit;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

/**
 * Controller untuk UI Sistem Antrean Poliklinik Rumah Sakit.
 * Menghubungkan antarmuka JavaFX dengan Service Facade {@link RumahSakit}.
 * Tidak memiliki kueri SQL langsung (terisolasi di DAO melalui Service).
 *
 * @author Ragil Rohmat Dinata, Irtadho Zainul Falah, Prinsa Daffa Nanda A
 * @version 2.5
 */
public class TampilanController implements Initializable {

    // --- Form Pendaftaran Pasien ---
    @FXML private TextField txtNik;
    @FXML private TextField txtNamaPasien;
    @FXML private ComboBox<String> comboJenisKelamin;
    @FXML private Label lblStatusPencarianPasien;
    @FXML private ComboBox<String> comboPoliDaftar;
    @FXML private TextField txtKeluhan;
    @FXML private Button btnTambahAntrian;

    // --- Kontrol & Display Antrean ---
    @FXML private ComboBox<String> comboPoliAktif;
    @FXML private Label lblDokterInfo;
    @FXML private Label lblNomorAntrian;
    @FXML private Label lblPasienAktif;
    @FXML private Button btnPanggil;
    @FXML private Button btnProses;
    @FXML private Button btnBatal;

    // --- Tabel Antrean Keseluruhan ---
    @FXML private TableView<AntrianRow> tableAntrian;
    @FXML private TableColumn<AntrianRow, String> colNo;
    @FXML private TableColumn<AntrianRow, String> colNik;
    @FXML private TableColumn<AntrianRow, String> colNama;
    @FXML private TableColumn<AntrianRow, String> colJenisKelamin;
    @FXML private TableColumn<AntrianRow, String> colPoli;
    @FXML private TableColumn<AntrianRow, String> colKeluhan;
    @FXML private TableColumn<AntrianRow, String> colStatus;
    @FXML private Button btnLihatTiket;

    // --- Service Layer ---
    private RumahSakit rs;
    private Pasien pasienHasilPencarian;
    private String nikTerakhirDicari;
    private boolean pencarianSelesai;
    private ObservableList<AntrianRow> listAntrianTabel = FXCollections.observableArrayList();
    private MonitorAntrianController monitorController;
    private Stage stageMonitor;
    private String kodeAntrianTerakhir;
    private String namaPoliTerakhir;
    private String namaPasienTerakhir;
    private AudioAnnouncer.AnnouncementHandler announcementHandler = AudioAnnouncer::panggil;

    @FXML
    public void handleBukaMonitorAntrian(ActionEvent event) {
        try {
            if (stageMonitor != null && stageMonitor.isShowing()) {
                stageMonitor.toFront();
                perbaruiMonitorDenganPanggilanTerakhir();
                return;
            }
            URL fxmlLocation = getClass().getResource("MonitorAntrian.fxml");
            if (fxmlLocation == null) {
                fxmlLocation = getClass().getResource("/view/MonitorAntrian.fxml");
            }
            if (fxmlLocation == null) {
                throw new IllegalStateException("File FXML 'MonitorAntrian.fxml' tidak ditemukan di package view.");
            }
            FXMLLoader loader = new FXMLLoader(fxmlLocation);
            Parent root = loader.load();
            MonitorAntrianController controller = loader.getController();

            stageMonitor = new Stage();
            stageMonitor.setTitle("Layar Monitor Display Antrean Publik - RS Sehat Sentosa");
            stageMonitor.setScene(new Scene(root, 1100, 720));
            stageMonitor.setMinWidth(960);
            stageMonitor.setMinHeight(640);
            stageMonitor.setOnCloseRequest(we -> {
                if (controller != null) {
                    controller.stopTimeline();
                }
            });
            stageMonitor.show();
            setMonitorController(controller);
        } catch (Exception e) {
            DiagnosticLog.error("Monitor", "Layar monitor gagal dibuka.", e);
            tampilkanPeringatan("Monitor Antrean", "Layar monitor display tidak dapat dibuka: " + e.getMessage());
        }
    }

    void setMonitorController(MonitorAntrianController controller) {
        monitorController = controller;
        DiagnosticLog.info("Monitor", "Controller terhubung; instance="
                + (controller == null ? "null" : Integer.toHexString(System.identityHashCode(controller))) + ".");
        perbaruiMonitorDenganPanggilanTerakhir();
    }

    void setAnnouncementHandler(AudioAnnouncer.AnnouncementHandler handler) {
        announcementHandler = Objects.requireNonNull(handler, "Announcement handler tidak boleh null.");
    }

    private void perbaruiMonitorDenganPanggilanTerakhir() {
        if (monitorController != null && kodeAntrianTerakhir != null) {
            DiagnosticLog.info("Monitor", "Mengirim panggilan terakhir ke instance="
                    + Integer.toHexString(System.identityHashCode(monitorController))
                    + "; kode=" + kodeAntrianTerakhir + ".");
            monitorController.perbaruiPanggilanUtama(
                    kodeAntrianTerakhir, namaPoliTerakhir, namaPasienTerakhir);
        }
    }

    @FXML
    public void handleBukaManajemenData(ActionEvent event) {
        try {
            int idPoliDaftar = idPoliTerpilih(comboPoliDaftar);
            int idPoliAktif = idPoliTerpilih(comboPoliAktif);
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ManajemenData.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Manajemen Data Master - RS Sehat Sentosa");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(((javafx.scene.Node) event.getSource()).getScene().getWindow());
            stage.setScene(new Scene(root, 1040, 700));
            stage.setMinWidth(900);
            stage.setMinHeight(620);
            stage.showAndWait();
            perbaruiPilihanPoli(idPoliDaftar, idPoliAktif);
            pulihkanDataHariIni();
        } catch (Exception e) {
            tampilkanPeringatan("Manajemen Data", "Layar manajemen data tidak dapat dibuka.");
        }
    }

    @FXML public void handleBukaFarmasi(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Farmasi.fxml"));
            Parent root = loader.load(); Stage stage = new Stage();
            stage.setTitle("Antrean Farmasi - RS Sehat Sentosa"); stage.initModality(Modality.APPLICATION_MODAL);
            if(event!=null && event.getSource() instanceof javafx.scene.Node node) stage.initOwner(node.getScene().getWindow());
            stage.setScene(new Scene(root, 1000, 620)); stage.showAndWait();
        } catch(Exception e) { tampilkanPeringatan("Antrean Farmasi","Layar antrean farmasi tidak dapat dibuka."); }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        rs = RumahSakit.getInstance();

        try {
            // 1. Inisialisasi Database dan Master Poli/Dokter via Service
            rs.inisialisasiSistem();

            // 2. Siapkan Komponen Form & Tabel
            initFormComponents();
            initTableColumns();

            // 3. Pulihkan Data Antrean Hari Ini dari SQLite (Recovery)
            pulihkanDataHariIni();

        } catch (SQLException e) {
            tampilkanPeringatan("Kesalahan Database", "Gagal menginisialisasi sistem: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Inisialisasi pilihan dropdown ComboBox.
     */
    private void initFormComponents() {
        comboJenisKelamin.setItems(FXCollections.observableArrayList(
                Gender.LAKI_LAKI.getLabel(), 
                Gender.PEREMPUAN.getLabel()
        ));
        comboJenisKelamin.getSelectionModel().selectFirst();

        txtNik.textProperty().addListener((observable, lama, baru) -> resetHasilPencarianPasien());

        comboPoliAktif.setOnAction(e -> handleGantiPoliAktif());
        perbaruiPilihanPoli(-1, -1);
    }

    private void resetHasilPencarianPasien() {
        pasienHasilPencarian = null;
        nikTerakhirDicari = null;
        pencarianSelesai = false;
        txtNamaPasien.clear();
        comboJenisKelamin.getSelectionModel().clearSelection();
        txtNamaPasien.setDisable(false);
        comboJenisKelamin.setDisable(false);
        lblStatusPencarianPasien.setText("");
        lblStatusPencarianPasien.setStyle("");
    }

    @FXML
    public void handleCariPasien(ActionEvent event) {
        String nik = txtNik.getText() == null ? "" : txtNik.getText().trim();
        resetHasilPencarianPasien();
        try {
            Pasien.validasiNik(nik);
        } catch (IllegalArgumentException e) {
            tampilkanPeringatan("Validasi NIK", e.getMessage());
            txtNik.requestFocus();
            return;
        }

        try {
            Pasien pasien = rs.cariPasienBerdasarkanNik(nik);
            pencarianSelesai = true;
            nikTerakhirDicari = nik;
            if (pasien != null) {
                pasienHasilPencarian = pasien;
                txtNamaPasien.setText(pasien.getNama());
                comboJenisKelamin.setValue(pasien.getGender().getLabel());
                txtNamaPasien.setDisable(true);
                comboJenisKelamin.setDisable(true);
                lblStatusPencarianPasien.setText("Pasien ditemukan. Identitas diambil dari data tersimpan.");
                lblStatusPencarianPasien.setStyle("-fx-text-fill: #15803d;");
            } else {
                lblStatusPencarianPasien.setText("Pasien belum terdaftar. Lengkapi identitas pasien baru.");
                lblStatusPencarianPasien.setStyle("-fx-text-fill: #b45309;");
                txtNamaPasien.requestFocus();
            }
        } catch (SQLException e) {
            resetHasilPencarianPasien();
            lblStatusPencarianPasien.setText("Pencarian gagal karena masalah database. Silakan coba lagi.");
            lblStatusPencarianPasien.setStyle("-fx-text-fill: #b91c1c;");
            tampilkanPeringatan("Pencarian Gagal", "Data pasien tidak dapat diperiksa saat ini. Silakan coba lagi.");
        }
    }

    private int idPoliTerpilih(ComboBox<String> combo) {
        Poli terpilih = combo != null ? rs.getPoliBerdasarkanNama(combo.getValue()) : null;
        return terpilih != null ? terpilih.getIdPoli() : -1;
    }

    private void perbaruiPilihanPoli(int idDaftar, int idAktif) {
        ObservableList<String> daftarNamaPoli = FXCollections.observableArrayList();
        for (Poli p : rs.getDaftarPoli()) {
            daftarNamaPoli.add(p.getNamaPoli());
        }
        comboPoliDaftar.setItems(daftarNamaPoli);
        comboPoliAktif.setItems(daftarNamaPoli);
        pilihPoli(comboPoliDaftar, idDaftar);
        pilihPoli(comboPoliAktif, idAktif);
        handleGantiPoliAktif();
    }

    private void pilihPoli(ComboBox<String> combo, int idPoli) {
        Poli pilihanLama = idPoli > 0 ? rs.getPoliBerdasarkanId(idPoli) : null;
        if (pilihanLama != null) combo.setValue(pilihanLama.getNamaPoli());
        else combo.getSelectionModel().selectFirst();
    }

    /**
     * Konfigurasi cell value factory untuk TableView.
     */
    private void initTableColumns() {
        colNo.setCellValueFactory(new PropertyValueFactory<>("kodeAntrian"));
        colNik.setCellValueFactory(new PropertyValueFactory<>("nik"));
        colNama.setCellValueFactory(new PropertyValueFactory<>("nama"));
        colJenisKelamin.setCellValueFactory(new PropertyValueFactory<>("jenisKelamin"));
        colPoli.setCellValueFactory(new PropertyValueFactory<>("poli"));
        colKeluhan.setCellValueFactory(new PropertyValueFactory<>("keluhan"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        colStatus.setCellFactory(column -> new TableCell<AntrianRow, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if (item.equalsIgnoreCase(StatusAntrian.MENUNGGU.getLabel())) {
                        setStyle("-fx-text-fill: #b45309; -fx-font-weight: bold;");
                    } else if (item.equalsIgnoreCase(StatusAntrian.SEDANG_DIPERIKSA.getLabel())) {
                        setStyle("-fx-text-fill: #1d4ed8; -fx-font-weight: bold;");
                    } else if (item.equalsIgnoreCase(StatusAntrian.SELESAI.getLabel())) {
                        setStyle("-fx-text-fill: #059669; -fx-font-weight: bold;");
                    } else if (item.equalsIgnoreCase(StatusAntrian.BATAL.getLabel())) {
                        setStyle("-fx-text-fill: #94a3b8; -fx-font-style: italic;");
                    } else {
                        setStyle("-fx-text-fill: #475569;");
                    }
                }
            }
        });

        tableAntrian.setItems(listAntrianTabel);
        btnLihatTiket.setDisable(true);
        tableAntrian.getSelectionModel().selectedItemProperty().addListener(
                (observable, sebelumnya, terpilih) -> btnLihatTiket.setDisable(terpilih == null));
    }

    /**
     * Memulihkan antrean aktif dan riwayat hari ini dari SQLite via Service.
     */
    private void pulihkanDataHariIni() {
        try {
            listAntrianTabel.clear();
            List<Antrian> riwayatDb = rs.pulihkanAntrianHariIni(LocalDate.now());

            for (Antrian tiket : riwayatDb) {
                Poli poliRef = rs.getPoliBerdasarkanId(tiket.getIdPoli());
                String namaPoli = poliRef != null ? poliRef.getNamaPoli() : "Poli";

                AntrianRow row = new AntrianRow(tiket, namaPoli, poliRef);
                listAntrianTabel.add(row);
            }

            // Perbarui tampilan monitor poli aktif
            handleGantiPoliAktif();

        } catch (SQLException e) {
            tampilkanPeringatan("Kesalahan Recovery", "Gagal memulihkan antrean hari ini: " + e.getMessage());
        }
    }

    /**
     * Handler saat pengguna mengganti pilihan poli aktif di panel kontrol.
     */
    private void handleGantiPoliAktif() {
        String poliTerpilih = comboPoliAktif.getValue();
        if (poliTerpilih != null) {
            Poli poli = rs.getPoliBerdasarkanNama(poliTerpilih);
            if (poli != null) {
                lblDokterInfo.setText(poli.getDokter().getNamaDokter() 
                        + " (" + poli.getDokter().getSpesialis() + ") - NIP: " + poli.getDokter().getNip());

                // Cek apakah ada pasien yang sedang berstatus SEDANG_DIPERIKSA di poli ini
                Antrian aktif = poli.getPasienSedangDiperiksa();
                if (aktif != null) {
                    lblNomorAntrian.setText(AntrianRow.formatKodeAntrian(poliTerpilih, aktif.getNomorAntrian()));
                    lblPasienAktif.setText(aktif.getPasien().getNama() + " (" + aktif.getKeluhan() + ")");
                } else {
                    lblNomorAntrian.setText("-");
                    lblPasienAktif.setText("Belum ada antrean yang dipanggil");
                }
            }
        }
    }

    /**
     * Event Handler: Tambah Pasien ke Antrean.
     */
    @FXML
    public void handleTambahAntrian(ActionEvent event) {
        String nik = txtNik.getText() != null ? txtNik.getText().trim() : "";
        String nama = txtNamaPasien.getText() != null ? txtNamaPasien.getText().trim() : "";
        String jk = comboJenisKelamin.getValue();
        String namaPoli = comboPoliDaftar.getValue();
        String keluhan = txtKeluhan.getText() != null ? txtKeluhan.getText().trim() : "";

        try {
            Pasien.validasiNik(nik);
        } catch (IllegalArgumentException e) {
            tampilkanPeringatan("Validasi Input", e.getMessage());
            txtNik.requestFocus();
            return;
        }

        if (nama.isEmpty()) {
            tampilkanPeringatan("Validasi Input", "Nama pasien wajib diisi!");
            txtNamaPasien.requestFocus();
            return;
        }

        if (!pencarianSelesai || !nik.equals(nikTerakhirDicari)) {
            tampilkanPeringatan("Cari Pasien", "Cari NIK terlebih dahulu sebelum mendaftarkan antrean.");
            txtNik.requestFocus();
            return;
        }

        if (keluhan.isEmpty()) {
            tampilkanPeringatan("Validasi Input", "Keluhan singkat wajib diisi!");
            txtKeluhan.requestFocus();
            return;
        }

        Poli targetPoli = rs.getPoliBerdasarkanNama(namaPoli);
        if (targetPoli == null) {
            tampilkanPeringatan("Kesalahan", "Poli tujuan tidak valid.");
            return;
        }

        try {
            Pasien pasien;
            if (pasienHasilPencarian != null) {
                if (!nik.equals(pasienHasilPencarian.getNik())) {
                    throw new IllegalStateException("Hasil pencarian tidak sesuai dengan NIK saat ini. Cari kembali.");
                }
                pasien = pasienHasilPencarian;
            } else {
                if (jk == null) {
                    tampilkanPeringatan("Validasi Input", "Jenis kelamin pasien wajib dipilih!");
                    comboJenisKelamin.requestFocus();
                    return;
                }
                Gender genderDipilih = Gender.fromString(jk);
                pasien = new Pasien(nik, nama, genderDipilih);
            }

            // Mendaftarkan via Service Facade (Database-First Commitment)
            Antrian tiketBaru = rs.daftarkanPasien(pasien, targetPoli.getIdPoli(), keluhan, LocalDate.now());

            // Tambahkan ke tabel GUI
            AntrianRow rowBaru = new AntrianRow(tiketBaru, namaPoli, targetPoli);
            listAntrianTabel.add(rowBaru);

            // Reset form input
            txtNik.clear();
            resetHasilPencarianPasien();
            txtKeluhan.clear();

            tampilkanPratinjauTiket(((javafx.scene.Node) event.getSource()).getScene().getWindow(), tiketBaru, targetPoli);

        } catch (SQLException e) {
            tampilkanPeringatan("Pendaftaran Ditolak", e.getMessage());
        } catch (IllegalArgumentException e) {
            tampilkanPeringatan("Validasi Gagal", e.getMessage());
        }
    }

    @FXML
    public void handleLihatTiket(ActionEvent event) {
        AntrianRow terpilih = tableAntrian.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            tampilkanPeringatan("Pilih Tiket", "Pilih satu baris antrean untuk melihat tiket.");
            return;
        }
        if (terpilih.getPoliRef() == null) {
            tampilkanPeringatan("Tiket Tidak Tersedia", "Data poli untuk tiket ini tidak tersedia.");
            return;
        }

        Window pemilik = ((javafx.scene.Node) event.getSource()).getScene().getWindow();
        tampilkanPratinjauTiket(pemilik, terpilih.getAntrianRef(), terpilih.getPoliRef());
    }

    private void tampilkanPratinjauTiket(Window pemilik, Antrian antrian, Poli poli) {
        TampilanTiket tampilanTiket = new TampilanTiket(antrian, poli);
        Parent kontenTiket = tampilanTiket.buatKonten();
        Label statusCetak = new Label();
        statusCetak.setWrapText(true);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Tiket Antrean");
        dialog.setHeaderText(null);
        dialog.initOwner(pemilik);
        dialog.getDialogPane().setContent(new VBox(8, kontenTiket, statusCetak));
        ButtonType tombolCetak = new ButtonType("Cetak", ButtonBar.ButtonData.OTHER);
        dialog.getDialogPane().getButtonTypes().setAll(tombolCetak, ButtonType.CLOSE);
        dialog.getDialogPane().lookupButton(tombolCetak).addEventFilter(ActionEvent.ACTION, klik -> {
            TampilanTiket.HasilCetak hasil = tampilanTiket.cetak(pemilik, kontenTiket);
            statusCetak.setText(pesanHasilCetak(hasil));
            statusCetak.setStyle(hasil == TampilanTiket.HasilCetak.BERHASIL
                    ? "-fx-text-fill: #15803d;" : "-fx-text-fill: #b45309;");
            klik.consume();
        });
        dialog.showAndWait();
    }

    private String pesanHasilCetak(TampilanTiket.HasilCetak hasil) {
        switch (hasil) {
            case BERHASIL:
                return "Tiket berhasil dikirim ke printer.";
            case DIBATALKAN:
                return "Pencetakan dibatalkan. Tiket dan antrean tetap tersimpan.";
            case PRINTER_TIDAK_TERSEDIA:
                return "Printer tidak tersedia. Tiket dan antrean tetap tersimpan.";
            default:
                return "Pencetakan gagal. Tiket dan antrean tetap tersimpan.";
        }
    }

    /**
     * Event Handler: Panggil Antrean Berikutnya.
     */
    @FXML
    public void handlePanggilAntrian(ActionEvent event) {
        String poliTerpilih = comboPoliAktif.getValue();
        DiagnosticLog.info("QueueCall", "Tombol panggil diterima; fxThread="
                + Platform.isFxApplicationThread() + "; poli=" + poliTerpilih + ".");
        if (poliTerpilih == null) {
            DiagnosticLog.warn("QueueCall", "Panggilan dilewati: tidak ada poli aktif terpilih.");
            return;
        }

        Poli targetPoli = rs.getPoliBerdasarkanNama(poliTerpilih);
        if (targetPoli == null) {
            DiagnosticLog.warn("QueueCall", "Panggilan dilewati: poli tidak ditemukan; poli=" + poliTerpilih + ".");
            return;
        }

        try {
            // Panggil via Service Facade (Database-First)
            Antrian dipanggil = rs.panggilPasienBerikutnya(targetPoli.getIdPoli());

            if (dipanggil == null) {
                DiagnosticLog.warn("QueueCall", "Service mengembalikan antrean kosong; poli=" + poliTerpilih + ".");
                tampilkanPeringatan("Antrean Kosong", "Tidak ada antrean yang menunggu di " + poliTerpilih);
                return;
            }

            String kodeAntrian = AntrianRow.formatKodeAntrian(poliTerpilih, dipanggil.getNomorAntrian());
            String namaPasien = dipanggil.getPasien().getNama();
            kodeAntrianTerakhir = kodeAntrian;
            namaPoliTerakhir = poliTerpilih;
            namaPasienTerakhir = namaPasien;
            DiagnosticLog.info("QueueCall", "Service memanggil tiket; kode=" + kodeAntrian
                    + "; status=" + dipanggil.getStatus() + "; fxThread="
                    + Platform.isFxApplicationThread() + ".");

            lblNomorAntrian.setText(kodeAntrian);
            lblPasienAktif.setText(namaPasien + " (" + dipanggil.getKeluhan() + ")");

            tableAntrian.refresh();

            announcementHandler.panggil(kodeAntrian, poliTerpilih, namaPasien);
            DiagnosticLog.info("QueueCall", "Permintaan AudioAnnouncer dikirim; kode=" + kodeAntrian + ".");

            if (monitorController != null) {
                DiagnosticLog.info("QueueCall", "Memperbarui monitor; instance="
                        + Integer.toHexString(System.identityHashCode(monitorController))
                        + "; stageShowing=" + (stageMonitor != null && stageMonitor.isShowing()) + ".");
                monitorController.perbaruiPanggilanUtama(kodeAntrian, poliTerpilih, namaPasien);
            } else {
                DiagnosticLog.info("QueueCall", "Belum ada controller monitor; panggilan terakhir disimpan.");
            }

        } catch (IllegalStateException e) {
            DiagnosticLog.warn("QueueCall", "Service menolak panggilan; poli=" + poliTerpilih
                    + "; alasan=" + e.getMessage() + ".");
            tampilkanPeringatan("Panggilan Ditolak", e.getMessage());
        } catch (SQLException e) {
            DiagnosticLog.error("QueueCall", "Database gagal memproses panggilan; poli=" + poliTerpilih + ".", e);
            tampilkanPeringatan("Kesalahan Database", "Gagal memanggil antrean: " + e.getMessage());
        }
    }

    /** Membuka formulir untuk mencatat hasil medis pasien yang sedang aktif. */
    @FXML
    public void handleProsesPemeriksaan(ActionEvent event) {
        String poliTerpilih = comboPoliAktif.getValue();
        if (poliTerpilih == null) return;

        Poli targetPoli = rs.getPoliBerdasarkanNama(poliTerpilih);
        if (targetPoli == null) return;

        Antrian aktif = targetPoli.getPasienSedangDiperiksa();
        if (aktif == null) {
            tampilkanPeringatan("Pemeriksaan", "Belum ada pasien yang sedang diperiksa pada " + poliTerpilih + ".");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Pemeriksaan.fxml"));
            Parent root = loader.load();
            PemeriksaanController controller = loader.getController();
            controller.setContext(aktif, targetPoli);
            Stage stage = new Stage();
            stage.setTitle("Pemeriksaan Dokter - " + poliTerpilih);
            stage.initModality(Modality.APPLICATION_MODAL);
            if (event != null && event.getSource() instanceof javafx.scene.Node node) {
                stage.initOwner(node.getScene().getWindow());
            }
            stage.setScene(new Scene(root));
            stage.setMinWidth(760);
            stage.setMinHeight(620);
            stage.showAndWait();
            if (controller.isTersimpan()) {
                tableAntrian.refresh();
                handleGantiPoliAktif();
                if (monitorController != null && stageMonitor != null && stageMonitor.isShowing()) {
                    monitorController.refreshTampilanMonitor();
                }
                tampilkanInformasi("Pemeriksaan Tersimpan", "Hasil pemeriksaan tersimpan dan tiket telah selesai.");
            }
        } catch (IllegalStateException e) {
            tampilkanPeringatan("Pemeriksaan Ditolak", e.getMessage());
        } catch (SQLException e) {
            tampilkanPeringatan("Kesalahan Database", "Data pemeriksaan tidak dapat dimuat: " + e.getMessage());
        } catch (Exception e) {
            tampilkanPeringatan("Form Pemeriksaan", "Layar pemeriksaan tidak dapat dibuka.");
        }
    }

    /**
     * Event Handler: Batalkan Antrean Pasien.
     */
    @FXML
    public void handleBatalkanAntrian(ActionEvent event) {
        AntrianRow barisTerpilih = tableAntrian.getSelectionModel().getSelectedItem();
        if (barisTerpilih == null) {
            tampilkanPeringatan("Pilih Baris", "Silakan pilih salah satu baris antrean pada tabel yang ingin dibatalkan!");
            return;
        }

        Antrian tiket = barisTerpilih.getAntrianRef();
        if (tiket.getStatus() != StatusAntrian.MENUNGGU) {
            tampilkanPeringatan("Pembatalan Ditolak", 
                    "Hanya antrean dengan status 'Menunggu' yang dapat dibatalkan!\n"
                    + "Status saat ini: " + tiket.getStatus().getLabel());
            return;
        }

        Poli poli = barisTerpilih.getPoliRef();
        int idPoli = poli != null ? poli.getIdPoli() : 1;

        try {
            // Batalkan via Service Facade (Database-First)
            boolean sukses = rs.batalkanAntrian(tiket.getIdDatabase(), idPoli, tiket);
            if (sukses) {
                tableAntrian.refresh();
                if (monitorController != null && stageMonitor != null && stageMonitor.isShowing()) {
                    monitorController.refreshTampilanMonitor();
                }
                tampilkanInformasi("Pembatalan Berhasil", 
                        "Tiket antrean " + barisTerpilih.getKodeAntrian() + " (" + barisTerpilih.getNama() + ") berhasil dibatalkan.");
            } else {
                tampilkanPeringatan("Gagal Membatalkan", "Antrean tidak dapat dibatalkan di database.");
            }
        } catch (Exception e) {
            tampilkanPeringatan("Kesalahan", "Gagal membatalkan antrean: " + e.getMessage());
        }
    }

    private void tampilkanPeringatan(String judul, String pesan) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    private void tampilkanInformasi(String judul, String pesan) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }
}
