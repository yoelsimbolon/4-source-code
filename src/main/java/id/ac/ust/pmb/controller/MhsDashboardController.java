package id.ac.ust.pmb.controller;

import id.ac.ust.pmb.model.Biodata;
import id.ac.ust.pmb.model.CalonMahasiswa;
import id.ac.ust.pmb.model.JenisDokumen;
import id.ac.ust.pmb.model.Pendaftaran;
import id.ac.ust.pmb.model.StatusPendaftaran;
import id.ac.ust.pmb.service.DokumenService;
import id.ac.ust.pmb.service.PendaftaranService;
import id.ac.ust.pmb.service.PengumumanService;
import id.ac.ust.pmb.service.Session;
import id.ac.ust.pmb.util.AlertUtil;
import id.ac.ust.pmb.util.Format;
import id.ac.ust.pmb.util.UiUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.Arrays;
import java.util.List;

/** Halaman 5 - Dashboard Calon Mahasiswa. */
public class MhsDashboardController extends BaseController {

    @FXML private Label lblSapaan;
    @FXML private Label lblNoDaftar;
    @FXML private HBox statusHolder;
    @FXML private HBox statBox;
    @FXML private VBox boxChecklist;
    @FXML private VBox boxCatatan;
    @FXML private VBox boxPengumuman;
    @FXML private Button btnAjukan;

    private final PendaftaranService service = new PendaftaranService();
    private CalonMahasiswa cm;
    private Pendaftaran pendaftaran;

    @Override
    protected void onLoad() {
        cm = Session.get().getCalonMahasiswa();
        pendaftaran = service.getOrCreate(cm);
        Biodata b = service.getBiodata(cm);
        int jmlDok = new DokumenService().daftar(pendaftaran).size();
        long wajib = Arrays.stream(JenisDokumen.values()).filter(JenisDokumen::isWajib).count();

        lblSapaan.setText("Halo, " + cm.getNamaTampilan() + "!");
        lblNoDaftar.setText("No. Pendaftaran: " + pendaftaran.getNoPendaftaran() + "  •  " + pendaftaran.getGelombang()
                + "  •  TA " + pendaftaran.getTahunAkademik());
        statusHolder.getChildren().setAll(UiUtil.badge(pendaftaran.getStatus()));

        statBox.getChildren().setAll(
                UiUtil.statCard("Kelengkapan Biodata", b.persenLengkap() + "%"),
                UiUtil.statCard("Program Studi Pilihan 1",
                        pendaftaran.getPilihan1() == null ? "-" : pendaftaran.getPilihan1().getKode()),
                UiUtil.statCard("Dokumen Terunggah", jmlDok + "/" + wajib),
                UiUtil.statCard("Jalur Masuk", pendaftaran.getJalur().name()));

        boxChecklist.getChildren().clear();
        if (pendaftaran.bisaDiubah()) {
            List<String> kurang = service.cekKelengkapan(cm, pendaftaran);
            if (kurang.isEmpty()) {
                boxChecklist.getChildren().add(kotak("success-box", "Semua persyaratan lengkap. Silakan ajukan pendaftaran."));
            } else {
                kurang.forEach(k -> boxChecklist.getChildren().add(new Label("○  " + k)));
            }
            btnAjukan.setDisable(!kurang.isEmpty());
        } else {
            boxChecklist.getChildren().add(kotak("success-box", "Pendaftaran diajukan pada "
                    + Format.tanggalJam(pendaftaran.getTanggalSubmit()) + ". Pantau di menu Status Pendaftaran."));
            btnAjukan.setDisable(true);
        }

        boxCatatan.getChildren().clear();
        if (pendaftaran.getStatus() == StatusPendaftaran.PERBAIKAN && pendaftaran.getCatatan() != null) {
            boxCatatan.getChildren().add(kotak("alert-box", "Catatan panitia: " + pendaftaran.getCatatan()));
        }

        boxPengumuman.getChildren().clear();
        new PengumumanService().aktif().stream().limit(3).forEach(p -> {
            Label j = new Label(p.getJudul());
            j.getStyleClass().add("bold");
            Label t = new Label(Format.tanggal(p.getTanggalTerbit()) + " • " + p.getKategori().getLabel());
            t.getStyleClass().add("muted");
            boxPengumuman.getChildren().add(new VBox(2, j, t));
        });
    }

    private static Label kotak(String style, String teks) {
        Label l = new Label(teks);
        l.setWrapText(true);
        l.setMaxWidth(Double.MAX_VALUE);
        l.getStyleClass().add(style);
        return l;
    }

    @FXML
    private void ajukan() {
        jalankan(() -> {
            if (!AlertUtil.confirm("Ajukan Pendaftaran",
                    "Setelah diajukan, data tidak dapat diubah sampai diverifikasi panitia. Lanjutkan?")) return;
            service.ajukan(cm, pendaftaran);
            AlertUtil.info("Berhasil", "Pendaftaran berhasil diajukan dan menunggu verifikasi.");
            pindah("mhs_dashboard");
        });
    }

    @FXML private void keFormulir() { pindah("mhs_formulir"); }
    @FXML private void keProdi() { pindah("mhs_prodi"); }
    @FXML private void keUpload() { pindah("mhs_upload"); }
}
