package id.ac.ust.pmb.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextInputDialog;

import java.util.List;
import java.util.Optional;

/** Kumpulan dialog yang sering dipakai. */
public final class AlertUtil {

    private AlertUtil() { }

    public static void info(String judul, String pesan) {
        show(Alert.AlertType.INFORMATION, judul, pesan);
    }

    public static void error(String judul, String pesan) {
        show(Alert.AlertType.ERROR, judul, pesan);
    }

    public static void errors(String judul, List<String> pesan) {
        show(Alert.AlertType.WARNING, judul, "• " + String.join("\n• ", pesan));
    }

    public static boolean confirm(String judul, String pesan) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, pesan, ButtonType.YES, ButtonType.NO);
        a.setTitle(judul);
        a.setHeaderText(judul);
        return a.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    public static Optional<String> input(String judul, String label) {
        TextInputDialog d = new TextInputDialog();
        d.setTitle(judul);
        d.setHeaderText(judul);
        d.setContentText(label);
        return d.showAndWait().map(String::trim).filter(s -> !s.isEmpty());
    }

    private static void show(Alert.AlertType type, String judul, String pesan) {
        Alert a = new Alert(type);
        a.setTitle(judul);
        a.setHeaderText(judul);
        a.setContentText(pesan);
        a.showAndWait();
    }
}
