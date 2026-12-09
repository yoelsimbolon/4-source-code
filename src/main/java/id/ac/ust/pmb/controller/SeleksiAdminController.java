package id.ac.ust.pmb.controller;

import id.ac.ust.pmb.model.Seleksi;
import id.ac.ust.pmb.model.StatusPendaftaran;
import id.ac.ust.pmb.model.penilaian.PenilaianFactory;
import id.ac.ust.pmb.service.PendaftarView;
import id.ac.ust.pmb.service.PendaftaranService;
import id.ac.ust.pmb.service.SeleksiService;
import id.ac.ust.pmb.service.Session;
import id.ac.ust.pmb.service.ValidationException;
import id.ac.ust.pmb.util.AlertUtil;
import id.ac.ust.pmb.util.Format;
import id.ac.ust.pmb.util.UiUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Set;

/** Halaman 15 - Pengelolaan Seleksi (input nilai & publikasi hasil). */
public class SeleksiAdminController extends BaseController {

    private static final Set<StatusPendaftaran> PESERTA =
            Set.of(StatusPendaftaran.TERVERIFIKASI, StatusPendaftaran.LULUS, StatusPendaftaran.TIDAK_LULUS);

    @FXML private TableView<PendaftarView> tbl;
    @FXML private VBox form;
    @FXML private Label lblNama, lblJalur, lblRumus, lblHasil;
    @FXML private TextField txtTes, txtRapor, txtWawancara;

    private final PendaftaranService pendaftaranService = new PendaftaranService();
    private final SeleksiService seleksiService = new SeleksiService();
    private PendaftarView terpilih;

    @Override
    protected void onLoad() {
        UiUtil.kolom(tbl, "No. Pendaftaran", PendaftarView::getNoPendaftaran, 140);
        UiUtil.kolom(tbl, "Nama", PendaftarView::getNama, 170);
        UiUtil.kolom(tbl, "Prodi", PendaftarView::getProdi1, 170);
        UiUtil.kolom(tbl, "Jalur", v -> v.getPendaftaran().getJalur().name(), 90);
        UiUtil.kolom(tbl, "Nilai Akhir", PendaftarView::getNilaiAkhir, 90);
        UiUtil.kolom(tbl, "Hasil", PendaftarView::getHasil, 150).setCellFactory(c -> UiUtil.statusCell());
        tbl.getSelectionModel().selectedItemProperty().addListener((o, a, v) -> pilih(v));
        muat();
    }

    private void muat() {
        List<PendaftarView> data = pendaftaranService.semuaPendaftar().stream()
                .filter(v -> PESERTA.contains(v.getPendaftaran().getStatus())).toList();
        tbl.getItems().setAll(data);
        var id = Session.get().getSelectedPendaftaranId();
        data.stream().filter(v -> v.getPendaftaran().getId().equals(id)).findFirst()
                .ifPresentOrElse(v -> tbl.getSelectionModel().select(v), () -> pilih(null));
    }

    private void pilih(PendaftarView v) {
        terpilih = v;
        form.setDisable(v == null);
        if (v == null) {
            lblNama.setText("Pilih peserta pada tabel");
            lblJalur.setText("");
            lblRumus.setText("");
            lblHasil.setText("");
            return;
        }
        lblNama.setText(v.getNama() + "  (" + v.getNoPendaftaran() + ")");
        lblJalur.setText("Jalur: " + v.getJalur());
        // POLYMORPHISM: rumus diambil dari objek kriteria sesuai jalur
        lblRumus.setText(PenilaianFactory.untukJalur(v.getPendaftaran().getJalur()).getDeskripsi());
        Seleksi s = v.getSeleksi();
        txtTes.setText(s == null ? "" : String.valueOf(s.getNilaiTes()));
        txtRapor.setText(s == null ? "" : String.valueOf(s.getNilaiRapor()));
        txtWawancara.setText(s == null ? "" : String.valueOf(s.getNilaiWawancara()));
        lblHasil.setText(s == null ? "Belum dinilai" : "Nilai akhir " + Format.nilai(s.getNilaiAkhir()) + " → " + v.getHasil());
    }

    private static double angka(TextField t, String nama) {
        String s = t.getText() == null ? "" : t.getText().trim().replace(',', '.');
        if (s.isEmpty()) return 0;
        try {
            return Double.parseDouble(s);
        } catch (NumberFormatException e) {
            throw new ValidationException("Nilai " + nama + " harus berupa angka.");
        }
    }

    @FXML
    private void simpanNilai() {
        if (terpilih == null) return;
        jalankan(() -> {
            Seleksi s = seleksiService.simpanNilai(terpilih.getPendaftaran(),
                    angka(txtTes, "tes"), angka(txtRapor, "rapor"), angka(txtWawancara, "wawancara"));
            AlertUtil.info("Nilai Tersimpan", "Nilai akhir: " + Format.nilai(s.getNilaiAkhir())
                    + "\nHasil: " + s.getHasil().getLabel() + "\n(belum dipublikasikan)");
            muat();
        });
    }

    @FXML
    private void publikasikan() {
        if (terpilih == null) return;
        jalankan(() -> {
            if (!AlertUtil.confirm("Publikasikan", "Umumkan hasil seleksi " + terpilih.getNama() + "?")) return;
            seleksiService.publikasikan(terpilih.getPendaftaran());
            muat();
        });
    }

    @FXML
    private void publikasikanSemua() {
        jalankan(() -> {
            List<PendaftarView> siap = tbl.getItems().stream()
                    .filter(v -> v.getSeleksi() != null && !v.getSeleksi().isDipublikasikan()).toList();
            if (siap.isEmpty()) { AlertUtil.info("Tidak Ada Data", "Tidak ada hasil yang menunggu publikasi."); return; }
            if (!AlertUtil.confirm("Publikasikan Semua", "Umumkan " + siap.size() + " hasil seleksi sekaligus?")) return;
            siap.forEach(v -> seleksiService.publikasikan(v.getPendaftaran()));
            muat();
        });
    }
}
