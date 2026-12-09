package id.ac.ust.pmb.util;

import id.ac.ust.pmb.model.HasilSeleksi;
import id.ac.ust.pmb.model.StatusPendaftaran;
import id.ac.ust.pmb.model.StatusVerifikasi;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** Pembuat komponen UI kecil yang dipakai berulang (badge, kartu statistik). */
public final class UiUtil {

    private UiUtil() { }

    public static Label badge(String teks, String warna) {
        Label l = new Label(teks);
        l.getStyleClass().addAll("badge", "badge-" + warna);
        return l;
    }

    public static String warna(StatusPendaftaran s) {
        return switch (s) {
            case DRAFT -> "gray";
            case DIAJUKAN -> "blue";
            case PERBAIKAN -> "yellow";
            case TERVERIFIKASI, LULUS -> "green";
            case TIDAK_LULUS -> "red";
        };
    }

    public static String warna(StatusVerifikasi s) {
        return switch (s) {
            case MENUNGGU -> "blue";
            case VALID -> "green";
            case DITOLAK -> "red";
        };
    }

    public static String warna(HasilSeleksi h) {
        return switch (h) {
            case BELUM -> "gray";
            case LULUS -> "green";
            case CADANGAN -> "yellow";
            case TIDAK_LULUS -> "red";
        };
    }

    public static Label badge(StatusPendaftaran s) { return badge(s.getLabel(), warna(s)); }

    public static Label badge(StatusVerifikasi s) { return badge(s.getLabel(), warna(s)); }

    public static VBox statCard(String label, String nilai) {
        Label v = new Label(nilai);
        v.getStyleClass().add("stat-value");
        Label l = new Label(label);
        l.getStyleClass().add("stat-label");
        VBox box = new VBox(v, l);
        box.getStyleClass().addAll("stat-card", "stat-accent");
        return box;
    }

    /** Memberi badge berwarna pada kolom status di TableView. */
    public static <S> javafx.scene.control.TableCell<S, String> statusCell() {
        return new javafx.scene.control.TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                String w = "gray";
                for (StatusPendaftaran s : StatusPendaftaran.values()) if (s.getLabel().equals(item)) w = warna(s);
                for (StatusVerifikasi s : StatusVerifikasi.values()) if (s.getLabel().equals(item)) w = warna(s);
                if (item.startsWith("Lulus")) w = "green";
                else if (item.startsWith("Tidak Lulus")) w = "red";
                else if (item.startsWith("Cadangan")) w = "yellow";
                setText(null);
                setGraphic(badge(item, w));
            }
        };
    }

    /** Menambah kolom teks ke TableView dengan fungsi pengambil nilai (lambda). */
    public static <S> javafx.scene.control.TableColumn<S, String> kolom(
            javafx.scene.control.TableView<S> tabel, String judul,
            java.util.function.Function<S, String> nilai, double lebar) {
        javafx.scene.control.TableColumn<S, String> c = new javafx.scene.control.TableColumn<>(judul);
        c.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(nilai.apply(cd.getValue())));
        c.setPrefWidth(lebar);
        tabel.getColumns().add(c);
        return c;
    }
}
