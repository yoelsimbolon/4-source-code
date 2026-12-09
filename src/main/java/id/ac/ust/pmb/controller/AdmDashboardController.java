package id.ac.ust.pmb.controller;

import id.ac.ust.pmb.model.StatusPendaftaran;
import id.ac.ust.pmb.service.LaporanService;
import id.ac.ust.pmb.service.PendaftarView;
import id.ac.ust.pmb.service.PendaftaranService;
import id.ac.ust.pmb.service.Session;
import id.ac.ust.pmb.util.UiUtil;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;

import java.util.List;
import java.util.Map;

/** Halaman 11 - Dashboard Admin. */
public class AdmDashboardController extends BaseController {

    @FXML private Label lblSapaan;
    @FXML private HBox statBox;
    @FXML private PieChart pieStatus;
    @FXML private BarChart<String, Number> barProdi;
    @FXML private TableView<PendaftarView> tblTerbaru;

    @Override
    protected void onLoad() {
        lblSapaan.setText("Selamat datang, " + Session.get().getUser().getNamaTampilan());
        List<PendaftarView> data = new PendaftaranService().semuaPendaftar();
        LaporanService lap = new LaporanService();
        Map<StatusPendaftaran, Long> status = lap.rekapStatus(data);

        statBox.getChildren().setAll(
                UiUtil.statCard("Total Pendaftar", String.valueOf(data.size())),
                UiUtil.statCard("Menunggu Verifikasi", String.valueOf(status.get(StatusPendaftaran.DIAJUKAN))),
                UiUtil.statCard("Terverifikasi", String.valueOf(status.get(StatusPendaftaran.TERVERIFIKASI))),
                UiUtil.statCard("Lulus Seleksi", String.valueOf(status.get(StatusPendaftaran.LULUS))));

        pieStatus.getData().clear();
        status.forEach((s, n) -> { if (n > 0) pieStatus.getData().add(new PieChart.Data(s.getLabel() + " (" + n + ")", n)); });

        XYChart.Series<String, Number> seri = new XYChart.Series<>();
        lap.rekapProdi(data).forEach((p, n) -> seri.getData().add(new XYChart.Data<>(p, n)));
        barProdi.getData().setAll(List.of(seri));

        UiUtil.kolom(tblTerbaru, "No. Pendaftaran", PendaftarView::getNoPendaftaran, 160);
        UiUtil.kolom(tblTerbaru, "Nama", PendaftarView::getNama, 200);
        UiUtil.kolom(tblTerbaru, "Prodi Pilihan 1", PendaftarView::getProdi1, 220);
        UiUtil.kolom(tblTerbaru, "Jalur", PendaftarView::getJalur, 180);
        UiUtil.kolom(tblTerbaru, "Status", PendaftarView::getStatus, 170).setCellFactory(c -> UiUtil.statusCell());
        tblTerbaru.getItems().setAll(data.stream().limit(6).toList());
        tblTerbaru.setOnMouseClicked(e -> {
            PendaftarView v = tblTerbaru.getSelectionModel().getSelectedItem();
            if (e.getClickCount() == 2 && v != null) {
                Session.get().setSelectedPendaftaranId(v.getPendaftaran().getId());
                pindah("adm_detail");
            }
        });
    }

    @FXML private void kePendaftar() { pindah("adm_pendaftar"); }
    @FXML private void keVerifikasi() { pindah("adm_verifikasi"); }
}
