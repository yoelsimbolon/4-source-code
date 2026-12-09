package id.ac.ust.pmb.controller;

import id.ac.ust.pmb.model.StatusPendaftaran;
import id.ac.ust.pmb.service.LaporanService;
import id.ac.ust.pmb.service.PendaftarView;
import id.ac.ust.pmb.service.PendaftaranService;
import id.ac.ust.pmb.util.AlertUtil;
import id.ac.ust.pmb.util.Format;
import id.ac.ust.pmb.util.SceneManager;
import id.ac.ust.pmb.util.UiUtil;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.Date;
import java.util.List;
import java.util.Map;

/** Halaman 16 - Laporan PMB (rekap + ekspor CSV). */
public class LaporanController extends BaseController {

    @FXML private HBox statBox;
    @FXML private PieChart pieStatus, pieJalur;
    @FXML private BarChart<String, Number> barProdi;
    @FXML private TableView<PendaftarView> tbl;
    @FXML private Label lblWaktu;

    private final LaporanService laporan = new LaporanService();
    private List<PendaftarView> data;

    @Override
    protected void onLoad() {
        data = new PendaftaranService().semuaPendaftar();
        Map<StatusPendaftaran, Long> st = laporan.rekapStatus(data);
        long diajukan = data.size() - st.get(StatusPendaftaran.DRAFT);

        lblWaktu.setText("Data per " + Format.tanggalJam(new Date()));
        statBox.getChildren().setAll(
                UiUtil.statCard("Total Akun Pendaftar", String.valueOf(data.size())),
                UiUtil.statCard("Pendaftaran Diajukan", String.valueOf(diajukan)),
                UiUtil.statCard("Lulus", String.valueOf(st.get(StatusPendaftaran.LULUS))),
                UiUtil.statCard("Tidak Lulus", String.valueOf(st.get(StatusPendaftaran.TIDAK_LULUS))));

        pieStatus.getData().clear();
        st.forEach((s, n) -> { if (n > 0) pieStatus.getData().add(new PieChart.Data(s.getLabel() + " (" + n + ")", n)); });
        pieJalur.getData().clear();
        laporan.rekapJalur(data).forEach((j, n) -> { if (n > 0) pieJalur.getData().add(new PieChart.Data(j.name() + " (" + n + ")", n)); });
        XYChart.Series<String, Number> seri = new XYChart.Series<>();
        laporan.rekapProdi(data).forEach((p, n) -> seri.getData().add(new XYChart.Data<>(p, n)));
        barProdi.getData().setAll(List.of(seri));

        UiUtil.kolom(tbl, "No. Pendaftaran", PendaftarView::getNoPendaftaran, 140);
        UiUtil.kolom(tbl, "Nama", PendaftarView::getNama, 170);
        UiUtil.kolom(tbl, "Prodi Pilihan 1", PendaftarView::getProdi1, 180);
        UiUtil.kolom(tbl, "Jalur", PendaftarView::getJalur, 160);
        UiUtil.kolom(tbl, "Tgl Daftar", PendaftarView::getTanggal, 100);
        UiUtil.kolom(tbl, "Nilai", PendaftarView::getNilaiAkhir, 70);
        UiUtil.kolom(tbl, "Status", PendaftarView::getStatus, 150).setCellFactory(c -> UiUtil.statusCell());
        tbl.getItems().setAll(data);
    }

    @FXML
    private void exportCsv() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Simpan Laporan");
        fc.setInitialFileName("laporan-pmb.csv");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));
        File f = fc.showSaveDialog(SceneManager.getStage());
        if (f == null) return;
        jalankan(() -> {
            try {
                laporan.exportCsv(data, f);
            } catch (Exception e) {
                throw new IllegalStateException("Gagal menyimpan: " + e.getMessage());
            }
            AlertUtil.info("Berhasil", "Laporan disimpan ke " + f.getAbsolutePath());
        });
    }
}
