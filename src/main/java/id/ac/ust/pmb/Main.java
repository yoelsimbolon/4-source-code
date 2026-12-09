package id.ac.ust.pmb;

import id.ac.ust.pmb.config.DatabaseConnection;
import id.ac.ust.pmb.service.DataSeeder;
import id.ac.ust.pmb.util.AlertUtil;
import id.ac.ust.pmb.util.SceneManager;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

/** Titik awal aplikasi JavaFX. */
public class Main extends Application {

    @Override
    public void start(Stage stage) {
        stage.setTitle("PMB Universitas Katolik Santo Thomas");
        stage.setMinWidth(1100);
        stage.setMinHeight(700);
        SceneManager.init(stage);
        try {
            DatabaseConnection.getInstance();          // koneksi + index
            new DataSeeder().seedJikaKosong();         // data awal & simulasi
        } catch (Exception e) {
            AlertUtil.error("Koneksi Database Gagal",
                    "MongoDB tidak dapat dihubungi di mongodb://localhost:27017.\n"
                            + "Pastikan service MongoDB Community sudah berjalan.\n\nDetail: " + e.getMessage());
            Platform.exit();
            return;
        }
        SceneManager.goTo("landing");
        stage.show();
    }

    @Override
    public void stop() {
        DatabaseConnection.close();
    }
}
