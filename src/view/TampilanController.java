package view;

import antrian.Antrian;
import antrian.StatusAntrian;
import model.Dokter;
import model.Gender;
import model.Pasien;
import poli.Poli;
import poli.PoliAnak;
import poli.PoliGigi;
import poli.PoliPenyakitDalam;
import poli.PoliUmum;
import rumahsakit.RumahSakit;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.*;

/**
 * Controller untuk UI Sistem Antrean Poliklinik Rumah Sakit.
 * Menghubungkan tampilan FXML dengan logika bisnis asli (RumahSakit, Poli, Pasien, Antrian).
 * Menjamin keselarasan data antara model dan GUI (Single Source of Truth).
 *
 * @author Ragil Rohmat Dinata, Irtadho Zainul Falah, Prinsa Daffa Nanda A
 * @version 2.1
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

    // --- Tabel Antrean Keseluruhan ---
    @FXML private TableView<AntrianRow> tableAntrian;
    @FXML private TableColumn<AntrianRow, String> colNo;
    @FXML private TableColumn<AntrianRow, String> colNik;
    @FXML private TableColumn<AntrianRow, String> colNama;
    @FXML private TableColumn<AntrianRow, String> colJenisKelamin;
    @FXML private TableColumn<AntrianRow, String> colPoli;
    @FXML private TableColumn<AntrianRow, String> colKeluhan;
    @FXML private TableColumn<AntrianRow, String> colStatus;

    // --- Data Model & State ---
    private RumahSakit rs;
    private PoliUmum poliUmum;
    private PoliGigi poliGigi;
    private PoliAnak poliAnak;
    private PoliPenyakitDalam poliPenyakitDalam;
    private Map<String, Poli> poliMap = new LinkedHashMap<>();
    private Map<String, String> dokterInfoMap = new HashMap<>();

    private ObservableList<AntrianRow> listAntrianTabel = FXCollections.observableArrayList();
    private AntrianRow pasienSedangDipanggil = null;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        initSistemDanModel();
        initFormComponents();
        initTableColumns();
        preloadDataAwal();
    }

    /**
     * Inisialisasi model sesuai skenario alur project utama.
     */
    private void initSistemDanModel() {
        rs = RumahSakit.getInstance();

        Dokter dokterUmum = new Dokter("dr. Budi", "Dokter Umum", "198501012010011001", Gender.LAKI_LAKI);
        Dokter dokterGigi = new Dokter("drg. Sari", "Dokter Gigi", "198703152012022002", Gender.PEREMPUAN);
        Dokter dokterAnak = new Dokter("dr. Rina, Sp.A", "Spesialis Anak", "198906202014032003", Gender.PEREMPUAN);
        Dokter dokterDalam = new Dokter("dr. Hendra, Sp.PD", "Spesialis Penyakit Dalam", "198205122008011004", Gender.LAKI_LAKI);

        poliUmum = new PoliUmum("Poli Umum", dokterUmum);
        poliGigi = new PoliGigi("Poli Gigi", dokterGigi);
        poliAnak = new PoliAnak("Poli Anak", dokterAnak);
        poliPenyakitDalam = new PoliPenyakitDalam("Poli Penyakit Dalam", dokterDalam);

        rs.tambahPoli(poliUmum);
        rs.tambahPoli(poliGigi);
        rs.tambahPoli(poliAnak);
        rs.tambahPoli(poliPenyakitDalam);

        poliMap.put("Poli Umum", poliUmum);
        poliMap.put("Poli Gigi", poliGigi);
        poliMap.put("Poli Anak", poliAnak);
        poliMap.put("Poli Penyakit Dalam", poliPenyakitDalam);

        dokterInfoMap.put("Poli Umum", "dr. Budi (Dokter Umum) - NIP: 198501012010011001");
        dokterInfoMap.put("Poli Gigi", "drg. Sari (Dokter Gigi) - NIP: 198703152012022002");
        dokterInfoMap.put("Poli Anak", "dr. Rina, Sp.A (Spesialis Anak) - NIP: 198906202014032003");
        dokterInfoMap.put("Poli Penyakit Dalam", "dr. Hendra, Sp.PD (Spesialis Penyakit Dalam) - NIP: 198205122008011004");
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

        ObservableList<String> daftarPoliList = FXCollections.observableArrayList(poliMap.keySet());
        comboPoliDaftar.setItems(daftarPoliList);
        comboPoliDaftar.getSelectionModel().selectFirst();

        comboPoliAktif.setItems(daftarPoliList);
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

        // Format visual badge/warna untuk kolom status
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
                    } else {
                        setStyle("-fx-text-fill: #475569;");
                    }
                }
            }
        });

        tableAntrian.setItems(listAntrianTabel);
    }

    /**
     * Memuat data antrean awal sesuai skenario Main.java agar status selaras dengan alur proyek.
     */
    private void preloadDataAwal() {
        Pasien andi  = new Pasien("3578010101900001", "Andi", Gender.LAKI_LAKI);
        Pasien bunga = new Pasien("3578015505920002", "Bunga", Gender.PEREMPUAN);
        Pasien cahyo = new Pasien("3578010202850003", "Cahyo", Gender.LAKI_LAKI);
        Pasien dita  = new Pasien("3578014404180004", "Dita", Gender.PEREMPUAN);
        Pasien eko   = new Pasien("3578011212800005", "Eko", Gender.LAKI_LAKI);

        daftarkanPasienInternal(andi, poliUmum, "Poli Umum", "Demam");
        daftarkanPasienInternal(bunga, poliUmum, "Poli Umum", "Batuk");
        daftarkanPasienInternal(cahyo, poliGigi, "Poli Gigi", "Sakit gigi");
        daftarkanPasienInternal(andi,  poliGigi, "Poli Gigi", "Gusi bengkak");
        daftarkanPasienInternal(dita,  poliAnak, "Poli Anak", "Demam");
        daftarkanPasienInternal(eko,   poliPenyakitDalam, "Poli Penyakit Dalam", "Nyeri Lambung / Maag Akut");
    }

    /**
     * Mendaftarkan pasien ke model Poli dan menyimpan referensi tiket Antrian tunggal ke GUI.
     * Mencegah duplikasi objek Antrian (Single Source of Truth).
     */
    private Antrian daftarkanPasienInternal(Pasien pasien, Poli targetPoli, String namaPoli, String keluhan) {
        Antrian tiketAsli = rs.tambahPasienKeAntrian(pasien, targetPoli, keluhan);
        AntrianRow row = new AntrianRow(tiketAsli, namaPoli, targetPoli);
        listAntrianTabel.add(row);
        return tiketAsli;
    }

    /**
     * Handler saat pengguna mengganti pilihan poli aktif di panel kontrol.
     */
    private void handleGantiPoliAktif() {
        String poliTerpilih = comboPoliAktif.getValue();
        if (poliTerpilih != null) {
            lblDokterInfo.setText(dokterInfoMap.getOrDefault(poliTerpilih, "-"));

            // Cek apakah ada pasien yang sedang dipanggil di poli ini
            AntrianRow aktif = cariPasienStatus(poliTerpilih, StatusAntrian.SEDANG_DIPERIKSA);
            if (aktif != null) {
                lblNomorAntrian.setText(aktif.getKodeAntrian());
                lblPasienAktif.setText(aktif.getNama() + " (" + aktif.getKeluhan() + ")");
                pasienSedangDipanggil = aktif;
            } else {
                lblNomorAntrian.setText("-");
                lblPasienAktif.setText("Belum ada antrean yang dipanggil");
                pasienSedangDipanggil = null;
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

        if (nik.isEmpty()) {
            tampilkanPeringatan("Validasi Input", "NIK pasien wajib diisi!");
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

        // Cek apakah pasien yang sama sudah pernah mendaftar di poli ini hari ini
        boolean sudahPernahDaftarDiPoliIni = listAntrianTabel.stream()
                .anyMatch(row -> row.getNik().equalsIgnoreCase(nik) 
                        && row.getPoli().equalsIgnoreCase(namaPoli));

        if (sudahPernahDaftarDiPoliIni) {
            tampilkanPeringatan("Pendaftaran Gagal",
                    "Pasien dengan NIK " + nik + " sudah pernah mendaftar di " + namaPoli + " hari ini!\n"
                            + "Setiap pasien hanya diperbolehkan mendaftar 1 kali per poli dalam sehari.");
            txtNik.requestFocus();
            return;
        }
        
        Poli targetPoli = poliMap.get(namaPoli);
        if (targetPoli == null) {
            tampilkanPeringatan("Kesalahan", "Poli tujuan tidak valid.");
            return;
        }

        try {
            Gender genderDipilih = Gender.fromString(jk);
            Pasien pasienBaru = new Pasien(nik, nama, genderDipilih);
            daftarkanPasienInternal(pasienBaru, targetPoli, namaPoli, keluhan);

            // Ambil baris antrean terakhir untuk info kode
            AntrianRow barisTerakhir = listAntrianTabel.get(listAntrianTabel.size() - 1);

            // Reset form input
            txtNik.clear();
            txtNamaPasien.clear();
            txtKeluhan.clear();

            tampilkanInformasi("Pendaftaran Berhasil", 
                    "Pasien " + nama + " berhasil didaftarkan!\nNomor Antrean: " + barisTerakhir.getKodeAntrian() + " (" + namaPoli + ")");
        } catch (IllegalArgumentException e) {
            tampilkanPeringatan("Validasi Gagal", e.getMessage());
        }
    }

    /**
     * Event Handler: Panggil Antrean Berikutnya.
     * Mengambil pasien terdepan dari Queue poli dan mengubah status menjadi SEDANG_DIPERIKSA.
     */
    @FXML
    public void handlePanggilAntrian(ActionEvent event) {
        String poliTerpilih = comboPoliAktif.getValue();
        if (poliTerpilih == null) return;

        Poli targetPoli = poliMap.get(poliTerpilih);
        if (targetPoli == null) return;

        // Validasi: Cek apakah masih ada pasien yang sedang diperiksa di poli ini
        AntrianRow pasienAktif = cariPasienStatus(poliTerpilih, StatusAntrian.SEDANG_DIPERIKSA);
        if (pasienAktif != null) {
            tampilkanPeringatan("Panggilan Ditolak", 
                    "Pasien " + pasienAktif.getNama() + " (" + pasienAktif.getKodeAntrian() + ") masih dalam status Sedang Diperiksa!\n"
                    + "Selesaikan terlebih dahulu pemeriksaan pasien ini sebelum memanggil pasien berikutnya.");
            return;
        }

        // Cari pasien status "Menunggu" pertama di poli ini (FIFO)
        AntrianRow antrianBerikutnya = cariPasienStatus(poliTerpilih, StatusAntrian.MENUNGGU);

        if (antrianBerikutnya == null) {
            // Jalankan method asli poli untuk mencetak pesan console
            targetPoli.panggilAntrian();
            tampilkanPeringatan("Antrean Kosong", "Tidak ada antrean yang menunggu di " + poliTerpilih);
            return;
        }

        // Jalankan method asli poli (mencetak output polimorfik ke konsol)
        System.out.println("\n[Sistem UI memanggil antrean]:");
        targetPoli.panggilAntrian();

        // Update status di UI & model sekaligus
        antrianBerikutnya.setStatus(StatusAntrian.SEDANG_DIPERIKSA);
        pasienSedangDipanggil = antrianBerikutnya;

        lblNomorAntrian.setText(antrianBerikutnya.getKodeAntrian());
        lblPasienAktif.setText(antrianBerikutnya.getNama() + " (" + antrianBerikutnya.getKeluhan() + ")");

        tableAntrian.refresh();
    }

    /**
     * Event Handler: Proses Pemeriksaan.
     * Mengeluarkan pasien terdepan dari Queue poli dan mengubah status menjadi SELESAI.
     */
    @FXML
    public void handleProsesPemeriksaan(ActionEvent event) {
        String poliTerpilih = comboPoliAktif.getValue();
        if (poliTerpilih == null) return;

        Poli targetPoli = poliMap.get(poliTerpilih);
        if (targetPoli == null) return;

        // Pasien yang diproses wajib pasien yang sedang diperiksa/dipanggil saat ini
        AntrianRow pasienDiproses = pasienSedangDipanggil;
        if (pasienDiproses == null || !pasienDiproses.getPoli().equalsIgnoreCase(poliTerpilih)) {
            pasienDiproses = cariPasienStatus(poliTerpilih, StatusAntrian.SEDANG_DIPERIKSA);
        }

        if (pasienDiproses == null) {
            tampilkanPeringatan("Pemeriksaan Ditolak", 
                    "Belum ada pasien yang sedang dipanggil di " + poliTerpilih + "!\n"
                    + "Silakan tekan tombol 'Panggil Antrean Berikutnya' terlebih dahulu.");
            return;
        }

        // Jalankan method asli poli (mengeluarkan dari queue dan mencetak pemeriksaan polimorfik ke konsol)
        System.out.println("\n[Sistem UI memproses pemeriksaan]:");
        targetPoli.prosesPemeriksaan();

        // Update status di UI dan Model menjadi SELESAI
        pasienDiproses.setStatus(StatusAntrian.SELESAI);
        pasienSedangDipanggil = null;

        lblNomorAntrian.setText("-");
        lblPasienAktif.setText("Pemeriksaan selesai. Menunggu antrean berikutnya.");

        tableAntrian.refresh();
        tampilkanInformasi("Pemeriksaan Selesai", 
                "Pemeriksaan pasien " + pasienDiproses.getNama() + " (" + pasienDiproses.getKodeAntrian() + ") di " + poliTerpilih + " telah selesai.");
    }

    private AntrianRow cariPasienStatus(String namaPoli, StatusAntrian status) {
        for (AntrianRow row : listAntrianTabel) {
            if (row.getPoli().equalsIgnoreCase(namaPoli) && row.getStatusEnum() == status) {
                return row;
            }
        }
        return null;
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
