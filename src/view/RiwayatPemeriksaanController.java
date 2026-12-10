package view;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.FlowPane;
import javafx.stage.Stage;
import model.ResepItem;
import model.RiwayatPemeriksaan;
import poli.Poli;
import rumahsakit.RumahSakit;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Controller untuk jendela Riwayat Pemeriksaan Poliklinik.
 * Menampilkan arsip lengkap hasil pemeriksaan dokter yang dipisahkan per poliklinik dan tanggal.
 */
public class RiwayatPemeriksaanController {
    /** Membuat controller riwayat yang akan diinisialisasi oleh JavaFX/FXML. */
    public RiwayatPemeriksaanController() { }

    private static final String STYLE_PILL_AKTIF =
            "-fx-background-color: #008080; -fx-text-fill: white; -fx-font-weight: bold; "
            + "-fx-padding: 6px 14px; -fx-background-radius: 16px; -fx-cursor: hand;";
    private static final String STYLE_PILL_NONAKTIF =
            "-fx-background-color: #eef2f6; -fx-text-fill: #334155; -fx-font-weight: bold; "
            + "-fx-padding: 6px 14px; -fx-background-radius: 16px; -fx-border-color: #cbd5e1; "
            + "-fx-border-radius: 16px; -fx-cursor: hand;";

    @FXML private FlowPane panePoliTabs;
    @FXML private CheckBox chkSemuaTanggal;
    @FXML private DatePicker datePicker;
    @FXML private TextField txtCari;
    @FXML private Label lblRingkasan;

    @FXML private TableView<RiwayatPemeriksaan> tableRiwayat;
    @FXML private TableColumn<RiwayatPemeriksaan, String> colKode;
    @FXML private TableColumn<RiwayatPemeriksaan, String> colWaktu;
    @FXML private TableColumn<RiwayatPemeriksaan, String> colPoli;
    @FXML private TableColumn<RiwayatPemeriksaan, String> colNik;
    @FXML private TableColumn<RiwayatPemeriksaan, String> colPasien;
    @FXML private TableColumn<RiwayatPemeriksaan, String> colDokter;
    @FXML private TableColumn<RiwayatPemeriksaan, String> colTensi;
    @FXML private TableColumn<RiwayatPemeriksaan, String> colDiagnosis;
    @FXML private TableColumn<RiwayatPemeriksaan, String> colResep;

    @FXML private Label lblDetailHeader;
    @FXML private Label lblDetKode;
    @FXML private Label lblDetPoli;
    @FXML private Label lblDetTanggal;
    @FXML private Label lblDetWaktu;
    @FXML private Label lblDetPasien;
    @FXML private Label lblDetDokter;
    @FXML private Label lblDetKeluhanDaftar;
    @FXML private Label lblDetKeluhanUtama;
    @FXML private Label lblDetTensi;
    @FXML private Label lblDetDiagnosis;
    @FXML private Label lblDetCatatan;
    @FXML private Label lblDetFarmasi;

    @FXML private TableView<ResepItem> tableResepDetail;
    @FXML private TableColumn<ResepItem, String> colObat;
    @FXML private TableColumn<ResepItem, String> colDosis;
    @FXML private TableColumn<ResepItem, String> colFrekuensi;
    @FXML private TableColumn<ResepItem, Integer> colJumlah;
    @FXML private TableColumn<ResepItem, String> colInstruksi;

    private final RumahSakit rs = RumahSakit.getInstance();
    private final ToggleGroup poliToggleGroup = new ToggleGroup();
    private final ObservableList<RiwayatPemeriksaan> dataTabel = FXCollections.observableArrayList();
    private final ObservableList<ResepItem> dataResep = FXCollections.observableArrayList();
    private final List<RiwayatPemeriksaan> dataTerload = new ArrayList<>();
    private Integer selectedIdPoli = null;

    @FXML
    private void initialize() {
        datePicker.setValue(LocalDate.now());
        initColumns();
        bangunTabPoli();

        chkSemuaTanggal.selectedProperty().addListener((obs, oldVal, allDates) -> {
            datePicker.setDisable(allDates);
            muatDataDariDatabase();
        });
        datePicker.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (!chkSemuaTanggal.isSelected()) {
                muatDataDariDatabase();
            }
        });
        txtCari.textProperty().addListener((obs, oldVal, newVal) -> terapkanFilterPencarian());
        tableRiwayat.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, selected) -> tampilkanDetail(selected));

        muatDataDariDatabase();
    }

    private void initColumns() {
        colKode.setCellValueFactory(cell -> new SimpleStringProperty(
                AntrianRow.formatKodeAntrian(cell.getValue().getNamaPoli(), cell.getValue().getNomorAntrian())));
        colWaktu.setCellValueFactory(new PropertyValueFactory<>("waktuTampilan"));
        colPoli.setCellValueFactory(new PropertyValueFactory<>("namaPoli"));
        colNik.setCellValueFactory(new PropertyValueFactory<>("nikPasien"));
        colPasien.setCellValueFactory(new PropertyValueFactory<>("namaPasien"));
        colDokter.setCellValueFactory(new PropertyValueFactory<>("namaDokter"));
        colTensi.setCellValueFactory(new PropertyValueFactory<>("tensiTampilan"));
        colDiagnosis.setCellValueFactory(new PropertyValueFactory<>("diagnosis"));
        colResep.setCellValueFactory(new PropertyValueFactory<>("ringkasanResep"));
        tableRiwayat.setItems(dataTabel);

        colObat.setCellValueFactory(new PropertyValueFactory<>("namaObat"));
        colDosis.setCellValueFactory(new PropertyValueFactory<>("dosis"));
        colFrekuensi.setCellValueFactory(new PropertyValueFactory<>("frekuensi"));
        colJumlah.setCellValueFactory(new PropertyValueFactory<>("jumlah"));
        colInstruksi.setCellValueFactory(new PropertyValueFactory<>("instruksi"));
        tableResepDetail.setItems(dataResep);
    }

    private void bangunTabPoli() {
        panePoliTabs.getChildren().clear();
        poliToggleGroup.getToggles().clear();

        ToggleButton btnSemua = buatTombolPoli("Semua Poli", null);
        btnSemua.setSelected(true);
        panePoliTabs.getChildren().add(btnSemua);

        for (Poli poli : rs.getDaftarPoli()) {
            ToggleButton btnPoli = buatTombolPoli(poli.getNamaPoli(), poli.getIdPoli());
            panePoliTabs.getChildren().add(btnPoli);
        }

        perbaruiGayaTombolPoli();
    }

    private ToggleButton buatTombolPoli(String label, Integer idPoli) {
        ToggleButton btn = new ToggleButton(label);
        btn.setToggleGroup(poliToggleGroup);
        btn.setUserData(idPoli);
        btn.setOnAction(e -> {
            if (!btn.isSelected()) {
                btn.setSelected(true);
            }
            selectedIdPoli = idPoli;
            perbaruiGayaTombolPoli();
            muatDataDariDatabase();
        });
        return btn;
    }

    private void perbaruiGayaTombolPoli() {
        for (javafx.scene.Node node : panePoliTabs.getChildren()) {
            if (node instanceof ToggleButton btn) {
                btn.setStyle(btn.isSelected() ? STYLE_PILL_AKTIF : STYLE_PILL_NONAKTIF);
            }
        }
    }

    /**
     * Memilih filter poli tertentu secara terprogram, misalnya saat dibuka dari poli aktif.
     *
     * @param idPoli ID poli, atau null untuk semua poli
     */
    public void pilihPoli(Integer idPoli) {
        this.selectedIdPoli = idPoli;
        for (javafx.scene.Node node : panePoliTabs.getChildren()) {
            if (node instanceof ToggleButton btn) {
                Object data = btn.getUserData();
                boolean match = (idPoli == null && data == null)
                        || (idPoli != null && idPoli.equals(data));
                btn.setSelected(match);
            }
        }
        perbaruiGayaTombolPoli();
        muatDataDariDatabase();
    }

    /** Memuat ulang riwayat berdasarkan filter yang sedang dipilih. */
    @FXML
    public void handleMuatUlang() {
        muatDataDariDatabase();
    }

    /** Menutup jendela riwayat pemeriksaan. */
    @FXML
    public void handleTutup() {
        Stage stage = (Stage) tableRiwayat.getScene().getWindow();
        stage.close();
    }

    private void muatDataDariDatabase() {
        try {
            LocalDate tanggal = chkSemuaTanggal.isSelected() ? null : datePicker.getValue();
            List<RiwayatPemeriksaan> hasil = rs.ambilRiwayatPemeriksaan(selectedIdPoli, tanggal);
            dataTerload.clear();
            dataTerload.addAll(hasil);
            terapkanFilterPencarian();
        } catch (SQLException e) {
            tampilkanPeringatan("Gagal Memuat Riwayat", "Tidak dapat memuat riwayat pemeriksaan: " + e.getMessage());
        }
    }

    private void terapkanFilterPencarian() {
        String kataKunci = txtCari.getText() == null ? "" : txtCari.getText().trim().toLowerCase(Locale.ROOT);
        List<RiwayatPemeriksaan> tersaring = new ArrayList<>();
        for (RiwayatPemeriksaan item : dataTerload) {
            if (kataKunci.isEmpty() || cocokPencarian(item, kataKunci)) {
                tersaring.add(item);
            }
        }
        dataTabel.setAll(tersaring);
        perbaruiRingkasan(tersaring);

        if (!tersaring.isEmpty()) {
            tableRiwayat.getSelectionModel().selectFirst();
        } else {
            tampilkanDetail(null);
        }
    }

    private boolean cocokPencarian(RiwayatPemeriksaan item, String kataKunci) {
        String kode = AntrianRow.formatKodeAntrian(item.getNamaPoli(), item.getNomorAntrian()).toLowerCase(Locale.ROOT);
        return kode.contains(kataKunci)
                || containsIgnoreCase(item.getNikPasien(), kataKunci)
                || containsIgnoreCase(item.getNamaPasien(), kataKunci)
                || containsIgnoreCase(item.getNamaDokter(), kataKunci)
                || containsIgnoreCase(item.getDiagnosis(), kataKunci)
                || containsIgnoreCase(item.getNamaPoli(), kataKunci)
                || containsIgnoreCase(item.getKeluhanUtama(), kataKunci);
    }

    private boolean containsIgnoreCase(String value, String kataKunci) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(kataKunci);
    }

    private void perbaruiRingkasan(List<RiwayatPemeriksaan> rows) {
        String infoPoli = "Semua Poliklinik";
        if (selectedIdPoli != null) {
            Poli poli = rs.getPoliBerdasarkanId(selectedIdPoli);
            if (poli != null) {
                infoPoli = poli.getNamaPoli() + " (PJ: " + poli.getDokter().getNamaDokter() + ")";
            }
        }
        String infoTanggal = chkSemuaTanggal.isSelected() || datePicker.getValue() == null
                ? "Semua Tanggal"
                : "Tanggal " + datePicker.getValue();
        long denganResep = rows.stream().filter(r -> r.getJumlahItemResep() > 0).count();
        lblRingkasan.setText(infoPoli + "  |  " + infoTanggal
                + "  |  Total Pemeriksaan: " + rows.size()
                + "  |  Dengan Resep: " + denganResep
                + "  |  Tanpa Resep: " + (rows.size() - denganResep));
    }

    private void tampilkanDetail(RiwayatPemeriksaan item) {
        dataResep.clear();
        if (item == null) {
            lblDetailHeader.setText("Belum ada data riwayat yang dipilih.");
            lblDetKode.setText("—");
            lblDetPoli.setText("—");
            lblDetTanggal.setText("—");
            lblDetWaktu.setText("—");
            lblDetPasien.setText("—");
            lblDetDokter.setText("—");
            lblDetKeluhanDaftar.setText("—");
            lblDetKeluhanUtama.setText("—");
            lblDetTensi.setText("—");
            lblDetDiagnosis.setText("—");
            lblDetCatatan.setText("—");
            lblDetFarmasi.setText("Resep Obat: —");
            return;
        }

        String kode = AntrianRow.formatKodeAntrian(item.getNamaPoli(), item.getNomorAntrian());
        lblDetailHeader.setText("Menampilkan rekam medis #" + item.getIdRekamMedis() + " (" + kode + ")");
        lblDetKode.setText(kode);
        lblDetPoli.setText(item.getNamaPoli());
        lblDetTanggal.setText(item.getTanggalTampilan());
        lblDetWaktu.setText(item.getWaktuTampilan());
        lblDetPasien.setText(item.getNamaPasien() + " (" + item.getJenisKelamin() + ")\nNIK: " + item.getNikPasien());
        lblDetDokter.setText(item.getNamaDokter() + "\nNIP: " + item.getNipDokter());
        lblDetKeluhanDaftar.setText(item.getKeluhanPendaftaran());
        lblDetKeluhanUtama.setText(item.getKeluhanUtama());
        lblDetTensi.setText(item.getTensiTampilan());
        lblDetDiagnosis.setText(item.getDiagnosis());
        lblDetCatatan.setText(item.getCatatanTampilan());

        if (item.getJumlahItemResep() > 0) {
            String tiketInfo = item.getNomorFarmasi() != null ? " | Tiket: " + item.getKodeFarmasiTampilan() : "";
            String statusInfo = item.getStatusFarmasi() != null
                    ? " (" + item.getStatusFarmasi().replace('_', ' ') + ")"
                    : "";
            lblDetFarmasi.setText("Resep Obat: " + item.getJumlahItemResep() + " item" + tiketInfo + statusInfo);
            try {
                dataResep.setAll(rs.ambilItemResepRekamMedis(item.getIdRekamMedis()));
            } catch (SQLException e) {
                lblDetFarmasi.setText("Gagal memuat item resep: " + e.getMessage());
            }
        } else {
            lblDetFarmasi.setText("Resep Obat: Tanpa resep obat");
        }
    }

    private void tampilkanPeringatan(String judul, String pesan) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }
}
