package id.ac.ust.pmb.controller;

import id.ac.ust.pmb.model.StatusPendaftaran;
import id.ac.ust.pmb.service.PendaftarView;
import id.ac.ust.pmb.service.PendaftaranService;
import id.ac.ust.pmb.service.Session;
import id.ac.ust.pmb.util.AlertUtil;
import id.ac.ust.pmb.util.UiUtil;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.Locale;

/** Halaman 12 - Data Pendaftar (Read, Search, Delete). */
public class DataPendaftarController extends BaseController {

    @FXML private TextField txtCari;
    @FXML private ComboBox<String> cbStatus;
    @FXML private TableView<PendaftarView> tbl;
    @FXML private Label lblJumlah;

    private final PendaftaranService service = new PendaftaranService();
    private FilteredList<PendaftarView> data;

    @Override
    protected void onLoad() {
        UiUtil.kolom(tbl, "No. Pendaftaran", PendaftarView::getNoPendaftaran, 150);
        UiUtil.kolom(tbl, "Nama", PendaftarView::getNama, 190);
        UiUtil.kolom(tbl, "Asal Sekolah", PendaftarView::getAsalSekolah, 200);
        UiUtil.kolom(tbl, "Prodi Pilihan 1", PendaftarView::getProdi1, 190);
        UiUtil.kolom(tbl, "Jalur", PendaftarView::getJalur, 150);
        UiUtil.kolom(tbl, "Dokumen", PendaftarView::getDokumenRingkas, 90);
        UiUtil.kolom(tbl, "Status", PendaftarView::getStatus, 160).setCellFactory(c -> UiUtil.statusCell());
        tbl.setOnMouseClicked(e -> { if (e.getClickCount() == 2) detail(); });

        cbStatus.getItems().add("Semua Status");
        for (StatusPendaftaran s : StatusPendaftaran.values()) cbStatus.getItems().add(s.getLabel());
        cbStatus.setValue("Semua Status");

        txtCari.textProperty().addListener((o, a, b) -> saring());
        cbStatus.valueProperty().addListener((o, a, b) -> saring());
        muat();
    }

    private void muat() {
        data = new FilteredList<>(FXCollections.observableArrayList(service.semuaPendaftar()));
        tbl.setItems(data);
        saring();
    }

    private void saring() {
        String q = teks(txtCari).toLowerCase(Locale.ROOT);
        String st = cbStatus.getValue();
        data.setPredicate(v -> (q.isEmpty()
                || v.getNama().toLowerCase(Locale.ROOT).contains(q)
                || v.getNoPendaftaran().toLowerCase(Locale.ROOT).contains(q)
                || v.getAsalSekolah().toLowerCase(Locale.ROOT).contains(q))
                && (st == null || st.equals("Semua Status") || v.getStatus().equals(st)));
        lblJumlah.setText(data.size() + " pendaftar ditampilkan");
    }

    @FXML
    private void detail() {
        PendaftarView v = tbl.getSelectionModel().getSelectedItem();
        if (v == null) { AlertUtil.info("Pilih Data", "Pilih salah satu pendaftar terlebih dahulu."); return; }
        Session.get().setSelectedPendaftaranId(v.getPendaftaran().getId());
        pindah("adm_detail");
    }

    @FXML
    private void hapus() {
        PendaftarView v = tbl.getSelectionModel().getSelectedItem();
        if (v == null) { AlertUtil.info("Pilih Data", "Pilih salah satu pendaftar terlebih dahulu."); return; }
        jalankan(() -> {
            if (AlertUtil.confirm("Hapus Pendaftaran", "Hapus data pendaftaran " + v.getNoPendaftaran()
                    + " beserta dokumen & hasil seleksinya?")) {
                service.hapusPendaftaran(v.getPendaftaran());
                muat();
            }
        });
    }

    @FXML private void refresh() { jalankan(this::muat); }
}
