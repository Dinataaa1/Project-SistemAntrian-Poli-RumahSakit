package view;

import model.ResepItem;
import model.TiketFarmasi;
import rumahsakit.RumahSakit;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/** Pemantauan resep dan transisi tiket farmasi melalui facade. */
public class FarmasiController {
    /** Membuat controller farmasi yang akan diinisialisasi oleh JavaFX/FXML. */
    public FarmasiController() { }

    @FXML private DatePicker datePicker;
    @FXML private TableView<TiketFarmasi> tableAntrean;
    @FXML private TableColumn<TiketFarmasi,String> colKode,colPasien,colNik,colStatus;
    @FXML private Label lblResep;
    @FXML private TableView<ResepItem> tableItem;
    @FXML private TableColumn<ResepItem,String> colObat,colDosis,colFrekuensi,colInstruksi;
    @FXML private TableColumn<ResepItem,Integer> colJumlah;
    private final RumahSakit rs=RumahSakit.getInstance();
    @FXML private void initialize() {
        datePicker.setValue(LocalDate.now());
        colKode.setCellValueFactory(new PropertyValueFactory<>("kode"));colPasien.setCellValueFactory(new PropertyValueFactory<>("namaPasien"));
        colNik.setCellValueFactory(new PropertyValueFactory<>("nik"));colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colObat.setCellValueFactory(new PropertyValueFactory<>("namaObat"));colDosis.setCellValueFactory(new PropertyValueFactory<>("dosis"));
        colFrekuensi.setCellValueFactory(new PropertyValueFactory<>("frekuensi"));colJumlah.setCellValueFactory(new PropertyValueFactory<>("jumlah"));colInstruksi.setCellValueFactory(new PropertyValueFactory<>("instruksi"));
        tableAntrean.getSelectionModel().selectedItemProperty().addListener((o,old,ticket)->muatRincian(ticket));
        handleMuat();
    }
    @FXML private void handleMuat() {
        try { tableAntrean.setItems(FXCollections.observableArrayList(rs.ambilAntreanFarmasi(datePicker.getValue()))); }
        catch(SQLException e){peringatan("Antrean Farmasi","Daftar antrean tidak dapat dimuat.");}
    }
    private void muatRincian(TiketFarmasi ticket) {
        if(ticket==null){tableItem.getItems().clear();lblResep.setText("Pilih tiket farmasi untuk melihat item.");return;}
        try { List<ResepItem> items=rs.ambilItemResepFarmasi(ticket.getIdTiket());tableItem.setItems(FXCollections.observableArrayList(items));
            lblResep.setText(ticket.getKode()+" | "+ticket.getNamaPasien()+" | "+ticket.getStatus()+" | "+items.size()+" item obat"); }
        catch(SQLException e){peringatan("Resep","Rincian resep tidak dapat dimuat.");}
    }
    @FXML private void handleLanjut() {
        TiketFarmasi selected=tableAntrean.getSelectionModel().getSelectedItem();
        if(selected==null){peringatan("Pilih Tiket","Pilih tiket farmasi terlebih dahulu.");return;}
        try { String next=rs.lanjutkanStatusFarmasi(selected.getIdTiket());handleMuat();peringatan("Status Diperbarui","Status tiket "+selected.getKode()+" menjadi "+next+"."); }
        catch(SQLException e){peringatan("Antrean FIFO",e.getMessage()==null?"Status tidak dapat diperbarui.":e.getMessage());}
    }
    @FXML private void handleTutup(){((Stage)tableAntrean.getScene().getWindow()).close();}
    private static void peringatan(String title,String text){Alert a=new Alert(Alert.AlertType.INFORMATION,text,ButtonType.OK);a.setTitle(title);a.setHeaderText(null);a.showAndWait();}
}
