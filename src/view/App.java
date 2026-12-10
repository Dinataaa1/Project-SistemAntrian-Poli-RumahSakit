package view;

import database.DatabaseConnection;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

/**
 * Kelas utama aplikasi JavaFX untuk memuat Tampilan.fxml dan menampilkan
 * jendela utama serta mengelola daur hidup (lifecycle) aplikasi.
 *
 * @author Ragil Rohmat Dinata, Irtadho Zainul Falah, Prinsa Daffa Nanda A
 * @version 2.2
 */
public class App extends Application {

    /**
     * Membuat aplikasi JavaFX.
     */
    public App() { }

    @Override
    public void start(Stage primaryStage) {
        try {
            URL fxmlLocation = getClass().getResource("Tampilan.fxml");
            if (fxmlLocation == null) {
                fxmlLocation = getClass().getResource("/view/Tampilan.fxml");
            }
            if (fxmlLocation == null) {
                throw new IllegalStateException("File FXML 'Tampilan.fxml' tidak ditemukan di package view.");
            }

            Parent root = FXMLLoader.load(fxmlLocation);
            Scene scene = new Scene(root, 1060, 740);

            primaryStage.setTitle("Sistem Informasi & Antrean Poliklinik - RS Sehat Sentosa");
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(960);
            primaryStage.setMinHeight(660);
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Daur hidup penutupan aplikasi JavaFX.
     * Menutup koneksi database SQLite secara aman dan bersih saat jendela ditutup.
     */
    @Override
    public void stop() throws Exception {
        super.stop();
        try {
            DatabaseConnection.closeConnection();
        } catch (Exception e) {
            System.err.println("Gagal menutup database saat aplikasi berhenti: " + e.getMessage());
        }
    }

    /**
     * Titik masuk alternatif untuk menjalankan aplikasi JavaFX.
     *
     * @param args argumen baris perintah yang diteruskan ke JavaFX
     */
    public static void main(String[] args) {
        launch(args);
    }
}
