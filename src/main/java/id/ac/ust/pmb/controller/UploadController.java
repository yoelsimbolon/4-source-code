package id.ac.ust.pmb.controller;

import id.ac.ust.pmb.model.CalonMahasiswa;
import id.ac.ust.pmb.model.Dokumen;
import id.ac.ust.pmb.model.JenisDokumen;
import id.ac.ust.pmb.model.Pendaftaran;
import id.ac.ust.pmb.service.DokumenService;
import id.ac.ust.pmb.service.PendaftaranService;
import id.ac.ust.pmb.service.Session;
import id.ac.ust.pmb.util.AlertUtil;
import id.ac.ust.pmb.util.SceneManager;
import id.ac.ust.pmb.util.UiUtil;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Halaman 8 - Upload Dokumen. CRUD dokumen: Create, Read, Update (ganti), Delete. */
public class UploadController extends BaseController {

    @FXML private VBox boxDokumen;
    @FXML private Button btnAjukan;

    private final DokumenService dokumenService = new DokumenService();
    private final PendaftaranService pendaftaranService = new PendaftaranService();
    private CalonMahasiswa cm;
    private Pendaftaran pendaftaran;

    @Override
    protected void onLoad() {
        cm = Session.get().getCalonMahasiswa();
        pendaftaran = pendaftaranService.getOrCreate(cm);
        muatUlang();
    }

    private void muatUlang() {
        Map<JenisDokumen, Dokumen> ada = dokumenService.daftar(pendaftaran).stream()
                .collect(Collectors.toMap(Dokumen::getJenis, Function.identity(), (a, b) -> b));
        boxDokumen.getChildren().clear();
        for (JenisDokumen jenis : JenisDokumen.values()) {
            boxDokumen.getChildren().add(baris(jenis, ada.get(jenis)));
        }
        btnAjukan.setDisable(!pendaftaran.bisaDiubah());
    }

    private HBox baris(JenisDokumen jenis, Dokumen d) {
        Label nama = new Label(jenis.getLabel());
        nama.getStyleClass().add("bold");
        Label ket = new Label(d == null ? (jenis.isWajib() ? "Wajib • belum diunggah" : "Opsional")
                : d.getNamaFile() + " • " + d.getUkuranTeks() + (d.getCatatan() == null ? "" : " • " + d.getCatatan()));
        ket.getStyleClass().add("muted");
        VBox info = new VBox(2, nama, ket);

        Region spasi = new Region();
        HBox.setHgrow(spasi, Priority.ALWAYS);

        HBox row = new HBox(12, info, spasi);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("card");
        if (d != null) row.getChildren().add(UiUtil.badge(d.getStatusVerifikasi()));

        Button pilih = new Button(d == null ? "Pilih File" : "Ganti");
        pilih.getStyleClass().add(d == null ? "btn-primary" : "btn-secondary");
        pilih.setOnAction(e -> unggah(jenis));
        pilih.setDisable(!pendaftaran.bisaDiubah());
        row.getChildren().add(pilih);

        if (d != null) {
            Button hapus = new Button("Hapus");
            hapus.getStyleClass().add("btn-danger");
            hapus.setDisable(!pendaftaran.bisaDiubah());
            hapus.setOnAction(e -> jalankan(() -> {
                if (AlertUtil.confirm("Hapus Dokumen", "Hapus " + jenis.getLabel() + "?")) {
                    dokumenService.hapus(pendaftaran, d);
                    muatUlang();
                }
            }));
            row.getChildren().add(hapus);
        }
        return row;
    }

    private void unggah(JenisDokumen jenis) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Pilih " + jenis.getLabel());
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Dokumen (PDF/JPG/PNG)", "*.pdf", "*.jpg", "*.jpeg", "*.png"));
        File file = fc.showOpenDialog(SceneManager.getStage());
        if (file == null) return;
        jalankan(() -> {
            dokumenService.unggah(pendaftaran, jenis, file);
            muatUlang();
        });
    }

    @FXML
    private void ajukan() {
        jalankan(() -> {
            if (!AlertUtil.confirm("Ajukan Pendaftaran", "Ajukan pendaftaran sekarang untuk diverifikasi panitia?")) return;
            pendaftaranService.ajukan(cm, pendaftaran);
            AlertUtil.info("Berhasil", "Pendaftaran berhasil diajukan.");
            pindah("mhs_status");
        });
    }
}
