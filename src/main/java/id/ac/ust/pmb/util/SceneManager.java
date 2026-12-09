package id.ac.ust.pmb.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/** Mengatur perpindahan halaman (FXML) dalam satu Stage. */
public final class SceneManager {

    public static final double LEBAR = 1280;
    public static final double TINGGI = 800;
    private static final String VIEW = "/id/ac/ust/pmb/view/";
    private static final String CSS = "/id/ac/ust/pmb/css/style.css";

    private static Stage stage;
    private static String currentPage;

    private SceneManager() { }

    public static void init(Stage primaryStage) {
        stage = primaryStage;
    }

    public static Stage getStage() { return stage; }

    public static String getCurrentPage() { return currentPage; }

    public static void goTo(String page) {
        currentPage = page;
        URL fxml = SceneManager.class.getResource(VIEW + page + ".fxml");
        if (fxml == null) {
            throw new IllegalArgumentException("Halaman tidak ditemukan: " + page);
        }
        try {
            Parent root = FXMLLoader.load(fxml);
            if (stage.getScene() == null) {
                Scene scene = new Scene(root, LEBAR, TINGGI);
                scene.getStylesheets().add(SceneManager.class.getResource(CSS).toExternalForm());
                stage.setScene(scene);
            } else {
                stage.getScene().setRoot(root);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Gagal memuat halaman " + page, e);
        }
    }
}
