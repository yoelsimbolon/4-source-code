package id.ac.ust.pmb.controller;

import id.ac.ust.pmb.model.Admin;
import id.ac.ust.pmb.model.Dokumen;
import id.ac.ust.pmb.model.StatusPendaftaran;
import id.ac.ust.pmb.model.StatusVerifikasi;
import id.ac.ust.pmb.service.DokumenService;
import id.ac.ust.pmb.service.PendaftarView;
import id.ac.ust.pmb.service.PendaftaranService;
import id.ac.ust.pmb.service.Session;
import id.ac.ust.pmb.util.AlertUtil;
import id.ac.ust.pmb.util.UiUtil;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;

import java.awt.Desktop;
import java.io.File;
import java.util.List;
import java.util.Set;

/** Halaman 14 - Verifikasi Dokumen. */
public class VerifikasiController extends BaseController {

    private static final Set<StatusPendaftaran> ANTRIAN =
            Set.of(StatusPendaftaran.DIAJUKAN, StatusPendaftaran.PERBAIKAN);

    @FXML private TableView<PendaftarView> tblAntrian;
    @FXML private TableView<Dokumen> tblDokumen;
    @FXML private Label lblNama, lblInfo;
    @FXML private HBox statusHolder;
    @FXML private CheckBox chkSemua;

    private final PendaftaranService pendaftaranService = new PendaftaranService();
    private final DokumenService dokumenService = new DokumenService();
    private PendaftarView terpilih;

    @Override
    protected void onLoad() {
        UiUtil.kolom(tblAntrian, "No. Pendaftaran", PendaftarView::getNoPendaftaran, 140);
        UiUtil.kolom(tblAntrian, "Nama", PendaftarView::getNama, 160);
        UiUtil.kolom(tblAntrian, "Status", PendaftarView::getStatus, 150).setCellFactory(c -> UiUtil.statusCell());
        tblAntrian.getSelectionModel().selectedItemProperty().addListener((o, a, v) -> pilih(v));

        UiUtil.kolom(tblDokumen, "Jenis Dokumen", d -> d.getJenis().getLabel(), 170);
        UiUtil.kolom(tblDokumen, "File", Dokumen::getNamaFile, 150);
        UiUtil.kolom(tblDokumen, "Status", d -> d.getStatusVerifikasi().getLabel(), 110).setCellFactory(c -> UiUtil.statusCell());
        UiUtil.kolom(tblDokumen, "Catatan", d -> d.getCatatan() == null ? "-" : d.getCatatan(), 170);

        chkSemua.selectedProperty().addListener((o, a, b) -> muatAntrian());
        muatAntrian();
    }

    private void muatAntrian() {
        List<PendaftarView> semua = pendaftaranService.semuaPendaftar().stream()
                .filter(v -> v.getPendaftaran().getStatus() != StatusPendaftaran.DRAFT)
                .filter(v -> chkSemua.isSelected() || ANTRIAN.contains(v.getPendaftaran().getStatus()))
                .toList();
        tblAntrian.getItems().setAll(semua);
        var id = Session.get().getSelectedPendaftaranId();
        semua.stream().filter(v -> v.getPendaftaran().getId().equals(id)).findFirst()
                .ifPresentOrElse(v -> tblAntrian.getSelectionModel().select(v),
                        () -> { if (!semua.isEmpty()) tblAntrian.getSelectionModel().selectFirst(); else pilih(null); });
    }

    private void pilih(PendaftarView v) {
        terpilih = v;
        if (v == null) {
            lblNama.setText("Tidak ada pendaftar dalam antrian");
            lblInfo.setText("");
            statusHolder.getChildren().clear();
            tblDokumen.getItems().clear();
            return;
        }
        Session.get().setSelectedPendaftaranId(v.getPendaftaran().getId());
        lblNama.setText(v.getNama());
        lblInfo.setText(v.getNoPendaftaran() + " • " + v.getProdi1() + " • " + v.getJalur());
        statusHolder.getChildren().setAll(UiUtil.badge(v.getPendaftaran().getStatus()));
        tblDokumen.getItems().setAll(v.getDokumen());
    }

    private Dokumen dokumenTerpilih() {
        Dokumen d = tblDokumen.getSelectionModel().getSelectedItem();
        if (d == null) AlertUtil.info("Pilih Dokumen", "Pilih dokumen pada tabel terlebih dahulu.");
        return d;
    }

    @FXML
    private void valid() {
        Dokumen d = dokumenTerpilih();
        if (d == null) return;
        jalankan(() -> {
            dokumenService.verifikasi(admin(), terpilih.getPendaftaran(), d, true, null);
            segarkan();
        });
    }

    @FXML
    private void tolak() {
        Dokumen d = dokumenTerpilih();
        if (d == null) return;
        AlertUtil.input("Tolak Dokumen", "Alasan penolakan:").ifPresent(alasan -> jalankan(() -> {
            dokumenService.verifikasi(admin(), terpilih.getPendaftaran(), d, false, alasan);
            segarkan();
        }));
    }

    @FXML
    private void validSemua() {
        if (terpilih == null) return;
        jalankan(() -> {
            if (!AlertUtil.confirm("Validasi Semua", "Tandai semua dokumen " + terpilih.getNama() + " sebagai VALID?")) return;
            for (Dokumen d : terpilih.getDokumen()) {
                if (d.getStatusVerifikasi() != StatusVerifikasi.VALID) {
                    dokumenService.verifikasi(admin(), terpilih.getPendaftaran(), d, true, null);
                }
            }
            segarkan();
        });
    }

    @FXML
    private void bukaFile() {
        Dokumen d = dokumenTerpilih();
        if (d == null) return;
        File f = new File(d.getPathFile());
        if (!f.exists()) {
            AlertUtil.error("File Tidak Ditemukan", "File " + d.getPathFile() + " tidak ada (data simulasi).");
            return;
        }
        jalankan(() -> {
            try {
                Desktop.getDesktop().open(f);
            } catch (Exception e) {
                throw new IllegalStateException("Tidak dapat membuka file: " + e.getMessage());
            }
        });
    }

    private void segarkan() {
        Session.get().setSelectedPendaftaranId(terpilih.getPendaftaran().getId());
        muatAntrian();
    }

    private Admin admin() { return Session.get().getAdmin(); }
}
