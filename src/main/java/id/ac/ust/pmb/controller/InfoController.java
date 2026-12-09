package id.ac.ust.pmb.controller;

import id.ac.ust.pmb.model.JalurMasuk;
import id.ac.ust.pmb.model.JenisDokumen;
import id.ac.ust.pmb.model.ProgramStudi;
import id.ac.ust.pmb.model.penilaian.KriteriaPenilaian;
import id.ac.ust.pmb.model.penilaian.PenilaianFactory;
import id.ac.ust.pmb.service.PendaftaranService;
import id.ac.ust.pmb.util.UiUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

/** Halaman 2 - Informasi PMB (persyaratan, jadwal, jalur, program studi). */
public class InfoController extends BaseController {

    @FXML private VBox boxPersyaratan;
    @FXML private VBox boxJalur;
    @FXML private TableView<ProgramStudi> tblProdi;

    @Override
    protected void onLoad() {
        for (JenisDokumen j : JenisDokumen.values()) {
            boxPersyaratan.getChildren().add(new Label((j.isWajib() ? "✔  " : "○  ") + j.getLabel()
                    + (j.isWajib() ? "" : " (opsional)")));
        }
        boxPersyaratan.getChildren().add(new Label("Format PDF/JPG/PNG, maksimal 2 MB per file."));
        // polymorphism: setiap jalur menampilkan deskripsi kriteria masing-masing
        for (JalurMasuk j : JalurMasuk.values()) {
            KriteriaPenilaian k = PenilaianFactory.untukJalur(j);
            Label l = new Label(j.getLabel() + "  —  " + k.getDeskripsi());
            l.setWrapText(true);
            boxJalur.getChildren().add(l);
        }
        UiUtil.kolom(tblProdi, "Kode", ProgramStudi::getKode, 80);
        UiUtil.kolom(tblProdi, "Program Studi", p -> p.getJenjang() + " " + p.getNama(), 260);
        UiUtil.kolom(tblProdi, "Fakultas", ProgramStudi::getFakultas, 320);
        UiUtil.kolom(tblProdi, "Akreditasi", ProgramStudi::getAkreditasi, 120);
        UiUtil.kolom(tblProdi, "Daya Tampung", p -> String.valueOf(p.getKuota()), 120);
        tblProdi.getItems().setAll(new PendaftaranService().semuaProdi());
    }

    @FXML private void kembali() { pindah("landing"); }
    @FXML private void keRegister() { pindah("register"); }
}
