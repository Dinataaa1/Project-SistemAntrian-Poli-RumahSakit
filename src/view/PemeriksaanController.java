package view;

import antrian.Antrian;
import model.Dokter;
import model.RekamMedis;
import model.RiwayatKunjungan;
import model.ResepItem;
import poli.Poli;
import rumahsakit.RumahSakit;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import java.sql.SQLException;
import java.util.List;

/** Form pemeriksaan; seluruh operasi data melalui facade RumahSakit. */
public class PemeriksaanController {
    /** Membuat controller pemeriksaan yang akan diinisialisasi oleh JavaFX/FXML. */
    public PemeriksaanController() { }

    @FXML private Label lblIdentitas, lblKeluhanPendaftaran, lblRiwayatInfo;
    @FXML private ComboBox<Dokter> comboDokter;
    @FXML private TextArea txtKeluhanUtama, txtDiagnosis, txtCatatan;
    @FXML private TextField txtSistolik, txtDiastolik;
    @FXML private TextField txtNamaObat, txtDosis, txtFrekuensi, txtJumlah, txtInstruksi;
    @FXML private TableView<ResepItem> tableResep;
    @FXML private TableColumn<ResepItem,String> colNamaObat,colDosis,colFrekuensi,colInstruksi;
    @FXML private TableColumn<ResepItem,Integer> colJumlah;
    @FXML private TableView<RiwayatKunjungan> tableRiwayat;
    @FXML private TableColumn<RiwayatKunjungan, String> colTanggal;
    @FXML private TableColumn<RiwayatKunjungan, String> colPoli, colJenis, colDiagnosis;
    @FXML private TableColumn<RiwayatKunjungan, String> colDokter, colKeluhanDaftar, colKeluhanUtama, colTensi, colCatatan;
    @FXML private TableColumn<RiwayatKunjungan, Integer> colNomor;
    @FXML private TableColumn<RiwayatKunjungan, antrian.StatusAntrian> colStatus;
    private final RumahSakit rumahSakit = RumahSakit.getInstance();
    private Antrian antrian;
    private Poli poli;
    private boolean tersimpan;
    private final javafx.collections.ObservableList<ResepItem> itemResep = FXCollections.observableArrayList();
    private int indexEdit = -1;

    @FXML private void initialize() {
        colTanggal.setCellValueFactory(new PropertyValueFactory<>("waktuTampilan"));
        colPoli.setCellValueFactory(new PropertyValueFactory<>("namaPoli"));
        colNomor.setCellValueFactory(new PropertyValueFactory<>("nomorAntrian"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colJenis.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue().memilikiRekamMedis() ? "Pemeriksaan medis" : "Riwayat antrean (tanpa rekam medis)"));
        colDiagnosis.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue().getDiagnosis() == null ? "—" : cell.getValue().getDiagnosis()));
        colDokter.setCellValueFactory(new PropertyValueFactory<>("namaDokterTampilan"));
        colKeluhanDaftar.setCellValueFactory(new PropertyValueFactory<>("keluhanPendaftaranTampilan"));
        colKeluhanUtama.setCellValueFactory(new PropertyValueFactory<>("keluhanUtamaTampilan"));
        colTensi.setCellValueFactory(new PropertyValueFactory<>("tensiTampilan"));
        colCatatan.setCellValueFactory(new PropertyValueFactory<>("catatanTampilan"));
        colNamaObat.setCellValueFactory(new PropertyValueFactory<>("namaObat"));
        colDosis.setCellValueFactory(new PropertyValueFactory<>("dosis"));
        colFrekuensi.setCellValueFactory(new PropertyValueFactory<>("frekuensi"));
        colJumlah.setCellValueFactory(new PropertyValueFactory<>("jumlah"));
        colInstruksi.setCellValueFactory(new PropertyValueFactory<>("instruksi"));
        tableResep.setItems(itemResep);
        tableResep.getSelectionModel().selectedItemProperty().addListener((o,old,item)->isiFormItem(item));
        comboDokter.setCellFactory(list -> new ListCell<>() {
            @Override protected void updateItem(Dokter dokter, boolean empty) {
                super.updateItem(dokter, empty);
                setText(empty || dokter == null ? null : dokter.getNamaDokter() + " — " + dokter.getSpesialis() + " (" + dokter.getNip() + ")");
            }
        });
        comboDokter.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Dokter dokter, boolean empty) {
                super.updateItem(dokter, empty);
                setText(empty || dokter == null ? null : dokter.getNamaDokter() + " — " + dokter.getSpesialis() + " (" + dokter.getNip() + ")");
            }
        });
    }

    @FXML private void handleSimpanItem() {
        try {
            int jumlah = Integer.parseInt(txtJumlah.getText().trim());
            ResepItem item = new ResepItem(txtNamaObat.getText(),txtDosis.getText(),txtFrekuensi.getText(),jumlah,txtInstruksi.getText());
            if(indexEdit>=0) itemResep.set(indexEdit,item); else itemResep.add(item);
            indexEdit=-1; bersihkanFormItem();
        } catch(NumberFormatException e) { tampilkanPeringatan("Item Resep","Jumlah harus bilangan bulat antara 1 dan 1000."); }
        catch(IllegalArgumentException e) { tampilkanPeringatan("Item Resep",e.getMessage()); }
    }
    @FXML private void handleHapusItem() {
        int selected=tableResep.getSelectionModel().getSelectedIndex();
        if(selected<0) { tampilkanPeringatan("Item Resep","Pilih item resep yang akan dihapus."); return; }
        itemResep.remove(selected); indexEdit=-1; bersihkanFormItem();
    }
    private void isiFormItem(ResepItem item) {
        if(item==null) return; indexEdit=tableResep.getSelectionModel().getSelectedIndex();
        txtNamaObat.setText(item.getNamaObat());txtDosis.setText(item.getDosis());txtFrekuensi.setText(item.getFrekuensi());
        txtJumlah.setText(Integer.toString(item.getJumlah()));txtInstruksi.setText(item.getInstruksi());
    }
    private void bersihkanFormItem() { txtNamaObat.clear();txtDosis.clear();txtFrekuensi.clear();txtJumlah.clear();txtInstruksi.clear();tableResep.getSelectionModel().clearSelection(); }

    /**
     * Mengatur tiket/poli aktif, dokter pemeriksa, dan informasi riwayat pasien pada form.
     *
     * @param tiket tiket antrean yang akan diperiksa
     * @param targetPoli poli pemilik tiket
     * @throws SQLException jika data dokter atau riwayat pasien gagal dimuat
     * @throws IllegalArgumentException jika tiket dan poli null atau tidak cocok
     */
    public void setContext(Antrian tiket, Poli targetPoli) throws SQLException {
        if (tiket == null || targetPoli == null || tiket.getIdPoli() != targetPoli.getIdPoli())
            throw new IllegalArgumentException("Data tiket atau poli tidak valid.");
        antrian = tiket; poli = targetPoli;
        lblIdentitas.setText(AntrianRow.formatKodeAntrian(poli.getNamaPoli(), tiket.getNomorAntrian())
                + " | " + tiket.getPasien().getNama() + " | NIK " + tiket.getPasien().getNik()
                + " | " + poli.getNamaPoli());
        lblKeluhanPendaftaran.setText("Keluhan saat pendaftaran: " + tiket.getKeluhan());
        List<Dokter> dokter = rumahSakit.ambilSemuaDokter();
        comboDokter.setItems(FXCollections.observableArrayList(dokter));
        for (Dokter candidate : dokter) {
            if (candidate.getNip().equals(poli.getDokter().getNip())) { comboDokter.getSelectionModel().select(candidate); break; }
        }
        List<RiwayatKunjungan> history = rumahSakit.ambilRiwayatKunjunganPasien(tiket.getPasien().getNik());
        tableRiwayat.setItems(FXCollections.observableArrayList(history));
        long count = history.stream().filter(RiwayatKunjungan::memilikiRekamMedis).count();
        lblRiwayatInfo.setText("Jumlah rekam medis tersimpan: " + count + ". Baris 'Riwayat antrean' berasal dari tiket lama tanpa hasil pemeriksaan medis.");
    }

    @FXML private void handleSimpan() {
        try {
            Dokter dokter = comboDokter.getValue();
            if (dokter == null) throw new IllegalArgumentException("Pilih dokter pemeriksa.");
            Integer systolic = parseTension(txtSistolik.getText(), "Sistolik");
            Integer diastolic = parseTension(txtDiastolik.getText(), "Diastolik");
            if ((systolic == null) != (diastolic == null)) throw new IllegalArgumentException("Tensi sistolik dan diastolik harus diisi berpasangan.");
            RekamMedis saved = rumahSakit.simpanHasilPemeriksaan(poli.getIdPoli(), antrian.getIdDatabase(), dokter.getNip(),
                    txtKeluhanUtama.getText(), systolic, diastolic, txtDiagnosis.getText(), txtCatatan.getText(), List.copyOf(itemResep));
            tersimpan = saved != null;
            ((Stage) txtDiagnosis.getScene().getWindow()).close();
        } catch (IllegalArgumentException | IllegalStateException e) {
            tampilkanPeringatan("Periksa Data", e.getMessage());
        } catch (SQLException e) {
            tampilkanPeringatan("Gagal Menyimpan", "Hasil pemeriksaan tidak tersimpan. Antrean tetap aktif dan tidak ada perubahan parsial. Silakan coba lagi atau hubungi administrator.");
        }
    }

    private static Integer parseTension(String text, String label) {
        if (text == null || text.trim().isEmpty()) return null;
        try {
            int value = Integer.parseInt(text.trim());
            if (value <= 0) throw new NumberFormatException();
            return value;
        } catch (NumberFormatException e) { throw new IllegalArgumentException(label + " harus berupa bilangan bulat positif."); }
    }

    @FXML private void handleBatal() { ((Stage) txtDiagnosis.getScene().getWindow()).close(); }
    /**
     * Menunjukkan apakah rekam medis berhasil disimpan.
     *
     * @return true jika penyimpanan berhasil
     */
    public boolean isTersimpan() { return tersimpan; }
    private static void tampilkanPeringatan(String judul, String isi) {
        Alert alert = new Alert(Alert.AlertType.WARNING, isi, ButtonType.OK);
        alert.setTitle(judul); alert.setHeaderText(null); alert.showAndWait();
    }
}
