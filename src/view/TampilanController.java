package view;

import antrian.Antrian;
import antrian.StatusAntrian;
import model.Gender;
import model.Pasien;
import poli.Poli;
import rumahsakit.RumahSakit;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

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

    // --- Service Layer ---
    private RumahSakit rs;
    private ObservableList<AntrianRow> listAntrianTabel = FXCollections.observableArrayList();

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

        // Mengambil daftar nama poli dari Service
        ObservableList<String> daftarNamaPoli = FXCollections.observableArrayList();
        for (Poli p : rs.getDaftarPoli()) {
            daftarNamaPoli.add(p.getNamaPoli());
        }

        comboPoliDaftar.setItems(daftarNamaPoli);
        comboPoliDaftar.getSelectionModel().selectFirst();

        comboPoliAktif.setItems(daftarNamaPoli);
        comboPoliAktif.getSelectionModel().selectFirst();

        comboPoliAktif.setOnAction(e -> handleGantiPoliAktif());
        handleGantiPoliAktif();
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
            Gender genderDipilih = Gender.fromString(jk);
            Pasien pasien = new Pasien(nik, nama, genderDipilih);

            // Mendaftarkan via Service Facade (Database-First Commitment)
            Antrian tiketBaru = rs.daftarkanPasien(pasien, targetPoli.getIdPoli(), keluhan, LocalDate.now());

            // Tambahkan ke tabel GUI
            AntrianRow rowBaru = new AntrianRow(tiketBaru, namaPoli, targetPoli);
            listAntrianTabel.add(rowBaru);

            // Reset form input
            txtNik.clear();
            txtNamaPasien.clear();
            txtKeluhan.clear();

            tampilkanInformasi("Pendaftaran Berhasil", 
                    "Pasien " + nama + " berhasil didaftarkan ke " + namaPoli + "!\n"
                    + "Nomor Antrean: " + rowBaru.getKodeAntrian());

        } catch (SQLException e) {
            tampilkanPeringatan("Pendaftaran Ditolak", e.getMessage());
        } catch (IllegalArgumentException e) {
            tampilkanPeringatan("Validasi Gagal", e.getMessage());
        }
    }

    /**
     * Event Handler: Panggil Antrean Berikutnya.
     */
    @FXML
    public void handlePanggilAntrian(ActionEvent event) {
        String poliTerpilih = comboPoliAktif.getValue();
        if (poliTerpilih == null) return;

        Poli targetPoli = rs.getPoliBerdasarkanNama(poliTerpilih);
        if (targetPoli == null) return;

        try {
            // Panggil via Service Facade (Database-First)
            Antrian dipanggil = rs.panggilPasienBerikutnya(targetPoli.getIdPoli());

            if (dipanggil == null) {
                tampilkanPeringatan("Antrean Kosong", "Tidak ada antrean yang menunggu di " + poliTerpilih);
                return;
            }

            // Perbarui label monitor & refresh tabel
            lblNomorAntrian.setText(AntrianRow.formatKodeAntrian(poliTerpilih, dipanggil.getNomorAntrian()));
            lblPasienAktif.setText(dipanggil.getPasien().getNama() + " (" + dipanggil.getKeluhan() + ")");

            tableAntrian.refresh();

        } catch (IllegalStateException e) {
            tampilkanPeringatan("Panggilan Ditolak", e.getMessage());
        } catch (SQLException e) {
            tampilkanPeringatan("Kesalahan Database", "Gagal memanggil antrean: " + e.getMessage());
        }
    }

    /**
     * Event Handler: Proses Pemeriksaan Selesai.
     */
    @FXML
    public void handleProsesPemeriksaan(ActionEvent event) {
        String poliTerpilih = comboPoliAktif.getValue();
        if (poliTerpilih == null) return;

        Poli targetPoli = rs.getPoliBerdasarkanNama(poliTerpilih);
        if (targetPoli == null) return;

        try {
            // Selesaikan via Service Facade (Database-First)
            Antrian selesai = rs.selesaikanPemeriksaan(targetPoli.getIdPoli());

            lblNomorAntrian.setText("-");
            lblPasienAktif.setText("Pemeriksaan selesai. Menunggu antrean berikutnya.");

            tableAntrian.refresh();
            tampilkanInformasi("Pemeriksaan Selesai", 
                    "Pemeriksaan pasien " + selesai.getPasien().getNama() + " di " + poliTerpilih + " telah selesai.");

        } catch (IllegalStateException e) {
            tampilkanPeringatan("Pemeriksaan Ditolak", e.getMessage());
        } catch (SQLException e) {
            tampilkanPeringatan("Kesalahan Database", "Gagal menyelesaikan pemeriksaan: " + e.getMessage());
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
