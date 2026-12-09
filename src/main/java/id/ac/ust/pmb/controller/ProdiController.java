package id.ac.ust.pmb.controller;

import id.ac.ust.pmb.model.CalonMahasiswa;
import id.ac.ust.pmb.model.JalurMasuk;
import id.ac.ust.pmb.model.Pendaftaran;
import id.ac.ust.pmb.model.ProgramStudi;
import id.ac.ust.pmb.model.penilaian.PenilaianFactory;
import id.ac.ust.pmb.service.PendaftaranService;
import id.ac.ust.pmb.service.Session;
import id.ac.ust.pmb.util.AlertUtil;
import id.ac.ust.pmb.util.UiUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;

import java.util.List;

/** Halaman 7 - Pilihan Program Studi. */
public class ProdiController extends BaseController {

    @FXML private ComboBox<ProgramStudi> cbPilihan1, cbPilihan2;
    @FXML private ComboBox<JalurMasuk> cbJalur;
    @FXML private Label lblKriteria;
    @FXML private TableView<ProgramStudi> tblProdi;
    @FXML private Button btnSimpan;

    private final PendaftaranService service = new PendaftaranService();
    private Pendaftaran pendaftaran;

    @Override
    protected void onLoad() {
        CalonMahasiswa cm = Session.get().getCalonMahasiswa();
        pendaftaran = service.getOrCreate(cm);
        List<ProgramStudi> prodi = service.semuaProdi();

        cbPilihan1.getItems().setAll(prodi);
        cbPilihan2.getItems().setAll(prodi);
        cbJalur.getItems().setAll(JalurMasuk.values());
        // POLYMORPHISM: deskripsi bobot berubah sesuai objek kriteria jalur yang dipilih
        cbJalur.valueProperty().addListener((o, a, j) ->
                lblKriteria.setText(j == null ? "" : "Bobot penilaian: " + PenilaianFactory.untukJalur(j).getDeskripsi()));

        prodi.stream().filter(p -> p.getId().equals(pendaftaran.getPilihan1Id())).findFirst().ifPresent(cbPilihan1::setValue);
        prodi.stream().filter(p -> p.getId().equals(pendaftaran.getPilihan2Id())).findFirst().ifPresent(cbPilihan2::setValue);
        cbJalur.setValue(pendaftaran.getJalur());

        UiUtil.kolom(tblProdi, "Kode", ProgramStudi::getKode, 70);
        UiUtil.kolom(tblProdi, "Program Studi", ProgramStudi::toString, 240);
        UiUtil.kolom(tblProdi, "Fakultas", ProgramStudi::getFakultas, 300);
        UiUtil.kolom(tblProdi, "Akreditasi", ProgramStudi::getAkreditasi, 110);
        UiUtil.kolom(tblProdi, "Daya Tampung", p -> String.valueOf(p.getKuota()), 110);
        tblProdi.getItems().setAll(prodi);
        tblProdi.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2 && tblProdi.getSelectionModel().getSelectedItem() != null && pendaftaran.bisaDiubah()) {
                cbPilihan1.setValue(tblProdi.getSelectionModel().getSelectedItem());
            }
        });

        boolean bisa = pendaftaran.bisaDiubah();
        cbPilihan1.setDisable(!bisa);
        cbPilihan2.setDisable(!bisa);
        cbJalur.setDisable(!bisa);
        btnSimpan.setDisable(!bisa);
    }

    @FXML
    private void kosongkanPilihan2() {
        cbPilihan2.setValue(null);
    }

    @FXML
    private void simpan() {
        jalankan(() -> {
            service.simpanPilihan(pendaftaran, cbPilihan1.getValue(), cbPilihan2.getValue(), cbJalur.getValue());
            AlertUtil.info("Tersimpan", "Pilihan program studi berhasil disimpan.");
            pindah("mhs_upload");
        });
    }
}
