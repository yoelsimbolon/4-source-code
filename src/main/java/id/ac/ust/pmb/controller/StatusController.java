package id.ac.ust.pmb.controller;

import id.ac.ust.pmb.model.CalonMahasiswa;
import id.ac.ust.pmb.model.Dokumen;
import id.ac.ust.pmb.model.Pendaftaran;
import id.ac.ust.pmb.service.DokumenService;
import id.ac.ust.pmb.service.PendaftaranService;
import id.ac.ust.pmb.service.Session;
import id.ac.ust.pmb.util.Format;
import id.ac.ust.pmb.util.UiUtil;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** Halaman 9 - Status Pendaftaran. */
public class StatusController extends BaseController {

    private static final String[] TAHAP = {"Formulir", "Diajukan", "Terverifikasi", "Seleksi", "Pengumuman"};

    @FXML private HBox stepper;
    @FXML private HBox statusHolder;
    @FXML private Label lblNo, lblTanggal, lblProdi, lblJalur;
    @FXML private VBox boxCatatan;
    @FXML private TableView<Dokumen> tblDokumen;

    @Override
    protected void onLoad() {
        CalonMahasiswa cm = Session.get().getCalonMahasiswa();
        Pendaftaran p = new PendaftaranService().getOrCreate(cm);

        lblNo.setText(p.getNoPendaftaran());
        lblTanggal.setText(Format.tanggalJam(p.getTanggalSubmit()));
        lblProdi.setText((p.getPilihan1() == null ? "-" : p.getPilihan1().toString())
                + (p.getPilihan2() == null ? "" : "  /  " + p.getPilihan2()));
        lblJalur.setText(p.getJalur().getLabel());
        statusHolder.getChildren().setAll(UiUtil.badge(p.getStatus()));
        buatStepper(p.getTahap());

        boxCatatan.getChildren().clear();
        if (p.getCatatan() != null) {
            Label c = new Label("Catatan panitia: " + p.getCatatan());
            c.setWrapText(true);
            c.setMaxWidth(Double.MAX_VALUE);
            c.getStyleClass().add(p.getStatus().name().equals("PERBAIKAN") ? "alert-box" : "success-box");
            boxCatatan.getChildren().add(c);
        }

        UiUtil.kolom(tblDokumen, "Jenis Dokumen", d -> d.getJenis().getLabel(), 220);
        UiUtil.kolom(tblDokumen, "Nama File", Dokumen::getNamaFile, 220);
        UiUtil.kolom(tblDokumen, "Status", d -> d.getStatusVerifikasi().getLabel(), 140).setCellFactory(c -> UiUtil.statusCell());
        UiUtil.kolom(tblDokumen, "Catatan", d -> d.getCatatan() == null ? "-" : d.getCatatan(), 260);
        UiUtil.kolom(tblDokumen, "Diverifikasi", d -> Format.tanggal(d.getTanggalVerifikasi()), 140);
        tblDokumen.getItems().setAll(new DokumenService().daftar(p));
    }

    private void buatStepper(int aktif) {
        stepper.getChildren().clear();
        for (int i = 0; i < TAHAP.length; i++) {
            Label bulat = new Label(String.valueOf(i + 1));
            bulat.getStyleClass().add("step-circle");
            if (i <= aktif) bulat.getStyleClass().add("done");
            Label nama = new Label(TAHAP[i]);
            nama.getStyleClass().add(i <= aktif ? "bold" : "muted");
            VBox step = new VBox(6, bulat, nama);
            step.setAlignment(Pos.CENTER);
            stepper.getChildren().add(step);
            if (i < TAHAP.length - 1) {
                Region garis = new Region();
                garis.getStyleClass().add("step-line");
                if (i < aktif) garis.getStyleClass().add("done");
                HBox.setHgrow(garis, Priority.ALWAYS);
                stepper.getChildren().add(garis);
            }
        }
    }
}
