package id.ac.ust.pmb.controller;

import id.ac.ust.pmb.dao.ProgramStudiRepository;
import id.ac.ust.pmb.model.Pengumuman;
import id.ac.ust.pmb.service.PengumumanService;
import id.ac.ust.pmb.util.Format;
import id.ac.ust.pmb.util.UiUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Halaman 1 - Landing Page. */
public class LandingController extends BaseController {

    @FXML private HBox statBox;
    @FXML private VBox boxPengumuman;

    @Override
    protected void onLoad() {
        statBox.getChildren().setAll(
                UiUtil.statCard("Program Studi", String.valueOf(new ProgramStudiRepository().count())),
                UiUtil.statCard("Jalur Masuk", "3"),
                UiUtil.statCard("Langkah Pendaftaran", "4"),
                UiUtil.statCard("Biaya Pendaftaran", "Rp 300 rb"));
        boxPengumuman.getChildren().clear();
        new PengumumanService().aktif().stream().limit(3).forEach(this::tambahPengumuman);
    }

    private void tambahPengumuman(Pengumuman p) {
        Label judul = new Label(p.getJudul());
        judul.getStyleClass().add("section-title");
        Label meta = new Label(p.getKategori().getLabel() + " • " + Format.tanggal(p.getTanggalTerbit()));
        meta.getStyleClass().add("muted");
        Label isi = new Label(p.getIsi());
        isi.setWrapText(true);
        VBox card = new VBox(4, judul, meta, isi);
        card.getStyleClass().add("card");
        boxPengumuman.getChildren().add(card);
    }

    @FXML private void keInfo() { pindah("info"); }
    @FXML private void keLogin() { pindah("login"); }
    @FXML private void keRegister() { pindah("register"); }
}
