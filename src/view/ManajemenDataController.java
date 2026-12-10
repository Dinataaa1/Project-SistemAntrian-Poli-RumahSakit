package view;

import model.Dokter;
import model.Gender;
import model.Pasien;
import poli.Poli;
import rumahsakit.RumahSakit;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.Node;
import javafx.stage.Stage;
import javafx.beans.property.ReadOnlyStringWrapper;

import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

/** JavaFX UI data master; seluruh perubahan melewati facade RumahSakit. */
public class ManajemenDataController implements Initializable {
    /** Membuat controller data master yang akan diinisialisasi oleh JavaFX/FXML. */
    public ManajemenDataController() { }

    @FXML private TableView<Pasien> tablePasien;
    @FXML private TableColumn<Pasien, String> colPasienNik, colPasienNama, colPasienGender;
    @FXML private TextField txtPasienNik, txtPasienNama;
    @FXML private ComboBox<String> comboPasienGender;

    @FXML private TableView<Dokter> tableDokter;
    @FXML private TableColumn<Dokter, String> colDokterNip, colDokterNama, colDokterSpesialis, colDokterGender;
    @FXML private TextField txtDokterNip, txtDokterNama, txtDokterSpesialis;
    @FXML private ComboBox<String> comboDokterGender;

    @FXML private TableView<Poli> tablePoli;
    @FXML private TableColumn<Poli, String> colPoliKode, colPoliNama, colPoliDokter;
    @FXML private ComboBox<String> comboPoliKode;
    @FXML private TextField txtPoliNama;
    @FXML private ComboBox<DoctorOption> comboPoliDokter;

    private final RumahSakit rumahSakit = RumahSakit.getInstance();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        comboPasienGender.setItems(FXCollections.observableArrayList("Laki-laki", "Perempuan"));
        comboDokterGender.setItems(FXCollections.observableArrayList("Laki-laki", "Perempuan"));
        comboPoliKode.setItems(FXCollections.observableArrayList("UMUM", "GIGI", "ANAK", "PENYAKIT_DALAM"));

        colPasienNik.setCellValueFactory(new PropertyValueFactory<>("nik"));
        colPasienNama.setCellValueFactory(new PropertyValueFactory<>("nama"));
        colPasienGender.setCellValueFactory(new PropertyValueFactory<>("jenisKelamin"));
        colDokterNip.setCellValueFactory(new PropertyValueFactory<>("nip"));
        colDokterNama.setCellValueFactory(new PropertyValueFactory<>("namaDokter"));
        colDokterSpesialis.setCellValueFactory(new PropertyValueFactory<>("spesialis"));
        colDokterGender.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getGender().getLabel()));
        colPoliKode.setCellValueFactory(new PropertyValueFactory<>("kodePoli"));
        colPoliNama.setCellValueFactory(new PropertyValueFactory<>("namaPoli"));
        colPoliDokter.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                cell.getValue().getDokter().getNamaDokter() + " — NIP: " + cell.getValue().getDokter().getNip()));

        tablePasien.getSelectionModel().selectedItemProperty().addListener((o, oldValue, p) -> isiFormPasien(p));
        tableDokter.getSelectionModel().selectedItemProperty().addListener((o, oldValue, d) -> isiFormDokter(d));
        tablePoli.getSelectionModel().selectedItemProperty().addListener((o, oldValue, p) -> isiFormPoli(p));
        muatData();
    }

    private void muatData() {
        try {
            tablePasien.setItems(FXCollections.observableArrayList(rumahSakit.ambilSemuaPasien()));
            List<Dokter> dokter = rumahSakit.ambilSemuaDokter();
            tableDokter.setItems(FXCollections.observableArrayList(dokter));
            tablePoli.setItems(FXCollections.observableArrayList(rumahSakit.ambilSemuaPoli()));
            comboPoliDokter.setItems(FXCollections.observableArrayList(
                    dokter.stream().map(DoctorOption::new).toList()));
        } catch (SQLException e) {
            tampilkanGagal(e);
        }
    }

    @FXML private void handleTambahPasien() {
        jalankan(() -> rumahSakit.tambahPasien(txtPasienNik.getText(), txtPasienNama.getText(),
                Gender.fromString(comboPasienGender.getValue())), "Data pasien berhasil ditambahkan.", this::bersihkanPasien);
    }

    @FXML private void handleUbahPasien() {
        Pasien selected = tablePasien.getSelectionModel().getSelectedItem();
        if (selected == null) { tampilkanInfo("Pilih pasien yang akan diubah."); return; }
        jalankan(() -> rumahSakit.ubahPasien(selected.getNik(), txtPasienNama.getText(),
                Gender.fromString(comboPasienGender.getValue())), "Data pasien berhasil diperbarui.", this::bersihkanPasien);
    }

    @FXML private void handleHapusPasien() {
        Pasien selected = tablePasien.getSelectionModel().getSelectedItem();
        if (selected == null) { tampilkanInfo("Pilih pasien yang akan dihapus."); return; }
        if (!konfirmasi("Hapus pasien " + selected.getNama() + "? Pasien dengan riwayat antrean tidak dapat dihapus.")) return;
        jalankan(() -> rumahSakit.hapusPasien(selected.getNik()), "Data pasien berhasil dihapus.", this::bersihkanPasien);
    }

    @FXML private void handleBersihkanPasien() { bersihkanPasien(); }

    private void isiFormPasien(Pasien p) {
        if (p == null) return;
        txtPasienNik.setText(p.getNik());
        txtPasienNik.setDisable(true);
        txtPasienNama.setText(p.getNama());
        comboPasienGender.setValue(p.getJenisKelamin());
    }

    private void bersihkanPasien() {
        tablePasien.getSelectionModel().clearSelection();
        txtPasienNik.clear(); txtPasienNik.setDisable(false);
        txtPasienNama.clear(); comboPasienGender.getSelectionModel().clearSelection();
    }

    @FXML private void handleTambahDokter() {
        jalankan(() -> rumahSakit.tambahDokter(txtDokterNama.getText(), txtDokterSpesialis.getText(),
                txtDokterNip.getText(), Gender.fromString(comboDokterGender.getValue())),
                "Data dokter berhasil ditambahkan.", this::bersihkanDokter);
    }

    @FXML private void handleUbahDokter() {
        Dokter selected = tableDokter.getSelectionModel().getSelectedItem();
        if (selected == null) { tampilkanInfo("Pilih dokter yang akan diubah."); return; }
        jalankan(() -> rumahSakit.ubahDokter(selected.getNip(), txtDokterNama.getText(), txtDokterSpesialis.getText(),
                Gender.fromString(comboDokterGender.getValue())), "Data dokter berhasil diperbarui.", this::bersihkanDokter);
    }

    @FXML private void handleHapusDokter() {
        Dokter selected = tableDokter.getSelectionModel().getSelectedItem();
        if (selected == null) { tampilkanInfo("Pilih dokter yang akan dihapus."); return; }
        if (!konfirmasi("Hapus dokter " + selected.getNamaDokter() + "? Dokter yang ditugaskan ke poli tidak dapat dihapus.")) return;
        jalankan(() -> rumahSakit.hapusDokter(selected.getNip()), "Data dokter berhasil dihapus.", this::bersihkanDokter);
    }

    @FXML private void handleBersihkanDokter() { bersihkanDokter(); }

    private void isiFormDokter(Dokter d) {
        if (d == null) return;
        txtDokterNip.setText(d.getNip()); txtDokterNip.setDisable(true);
        txtDokterNama.setText(d.getNamaDokter()); txtDokterSpesialis.setText(d.getSpesialis());
        comboDokterGender.setValue(d.getGender().getLabel());
    }

    private void bersihkanDokter() {
        tableDokter.getSelectionModel().clearSelection();
        txtDokterNip.clear(); txtDokterNip.setDisable(false);
        txtDokterNama.clear(); txtDokterSpesialis.clear(); comboDokterGender.getSelectionModel().clearSelection();
    }

    @FXML private void handleTambahPoli() {
        DoctorOption doctor = comboPoliDokter.getValue();
        jalankan(() -> rumahSakit.tambahPoli(comboPoliKode.getValue(), txtPoliNama.getText(),
                doctor == null ? null : doctor.nip), "Data poli berhasil ditambahkan.", this::bersihkanPoli);
    }

    @FXML private void handleUbahPoli() {
        Poli selected = tablePoli.getSelectionModel().getSelectedItem();
        if (selected == null) { tampilkanInfo("Pilih poli yang akan diubah."); return; }
        DoctorOption doctor = comboPoliDokter.getValue();
        jalankan(() -> rumahSakit.ubahPoli(selected.getIdPoli(), txtPoliNama.getText(),
                doctor == null ? null : doctor.nip), "Data poli berhasil diperbarui.", this::bersihkanPoli);
    }

    @FXML private void handleHapusPoli() {
        Poli selected = tablePoli.getSelectionModel().getSelectedItem();
        if (selected == null) { tampilkanInfo("Pilih poli yang akan dihapus."); return; }
        if (!konfirmasi("Hapus " + selected.getNamaPoli() + "? Poli dengan riwayat atau antrean aktif tidak dapat dihapus.")) return;
        jalankan(() -> rumahSakit.hapusPoli(selected.getIdPoli()), "Data poli berhasil dihapus.", this::bersihkanPoli);
    }

    @FXML private void handleBersihkanPoli() { bersihkanPoli(); }

    private void isiFormPoli(Poli p) {
        if (p == null) return;
        comboPoliKode.setValue(p.getKodePoli()); comboPoliKode.setDisable(true);
        txtPoliNama.setText(p.getNamaPoli());
        comboPoliDokter.getSelectionModel().select(new DoctorOption(p.getDokter()));
    }

    private void bersihkanPoli() {
        tablePoli.getSelectionModel().clearSelection();
        comboPoliKode.getSelectionModel().clearSelection(); comboPoliKode.setDisable(false);
        txtPoliNama.clear(); comboPoliDokter.getSelectionModel().clearSelection();
    }

    private void jalankan(SqlAction action, String sukses, Runnable clearForm) {
        try {
            action.run();
            muatData();
            clearForm.run();
            tampilkanInfo(sukses);
        } catch (IllegalArgumentException | IllegalStateException e) {
            tampilkanInfo(e.getMessage());
        } catch (SQLException e) {
            tampilkanGagal(e);
        }
    }

    private void tampilkanGagal(SQLException e) {
        String message = e.getMessage();
        if (message == null || message.toLowerCase().contains("constraint")) {
            message = "Data tidak dapat disimpan karena konflik identitas atau relasi.";
        }
        tampilkanInfo(message);
    }

    private boolean konfirmasi(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.CANCEL, ButtonType.OK);
        alert.setHeaderText("Konfirmasi penghapusan");
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    private void tampilkanInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        alert.setHeaderText("Manajemen Data");
        alert.showAndWait();
    }

    @FXML private void handleKembali(javafx.event.ActionEvent event) {
        ((Stage) ((Node) event.getSource()).getScene().getWindow()).close();
    }

    private static final class DoctorOption {
        private final String nip;
        private final String label;
        private DoctorOption(Dokter dokter) {
            this.nip = dokter.getNip();
            this.label = dokter.getNamaDokter() + " — NIP: " + dokter.getNip();
        }
        @Override public String toString() { return label; }
        @Override public boolean equals(Object value) {
            return value instanceof DoctorOption && nip.equals(((DoctorOption) value).nip);
        }
        @Override public int hashCode() { return nip.hashCode(); }
    }

    @FunctionalInterface private interface SqlAction { void run() throws SQLException; }
}
