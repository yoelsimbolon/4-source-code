package id.ac.ust.pmb.controller;

import id.ac.ust.pmb.model.Biodata;
import id.ac.ust.pmb.model.CalonMahasiswa;
import id.ac.ust.pmb.model.Pendaftaran;
import id.ac.ust.pmb.service.PendaftaranService;
import id.ac.ust.pmb.service.Session;
import id.ac.ust.pmb.service.ValidationException;
import id.ac.ust.pmb.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

/** Halaman 6 - Formulir Pendaftaran (biodata). CRUD: Read + Update. */
public class FormulirController extends BaseController {

    @FXML private GridPane form;
    @FXML private TextField txtNama, txtNik, txtTempat, txtKota, txtHp, txtSekolah, txtTahun, txtOrtu;
    @FXML private DatePicker dpTanggal;
    @FXML private ComboBox<String> cbJk, cbAgama, cbJurusan;
    @FXML private TextArea txtAlamat;
    @FXML private Label lblInfo;
    @FXML private Button btnSimpan;

    private final PendaftaranService service = new PendaftaranService();
    private CalonMahasiswa cm;
    private Biodata biodata;

    @Override
    protected void onLoad() {
        cbJk.getItems().setAll("Laki-laki", "Perempuan");
        cbAgama.getItems().setAll("Katolik", "Kristen Protestan", "Islam", "Hindu", "Buddha", "Konghucu");
        cbJurusan.getItems().setAll("IPA", "IPS", "Bahasa", "SMK Teknik", "SMK Bisnis", "Lainnya");

        cm = Session.get().getCalonMahasiswa();
        Pendaftaran p = service.getOrCreate(cm);
        biodata = service.getBiodata(cm);
        tampilkan(biodata);

        boolean bisa = p.bisaDiubah();
        form.setDisable(!bisa);
        btnSimpan.setDisable(!bisa);
        lblInfo.setVisible(!bisa);
        lblInfo.setManaged(!bisa);
    }

    private void tampilkan(Biodata b) {
        txtNama.setText(b.getNamaLengkap());
        txtNik.setText(b.getNik());
        txtTempat.setText(b.getTempatLahir());
        dpTanggal.setValue(b.getTanggalLahir());
        cbJk.setValue(b.getJenisKelamin());
        cbAgama.setValue(b.getAgama());
        txtAlamat.setText(b.getAlamat());
        txtKota.setText(b.getKota());
        txtHp.setText(b.getNoHp());
        txtSekolah.setText(b.getAsalSekolah());
        cbJurusan.setValue(b.getJurusanSekolah());
        txtTahun.setText(b.getTahunLulus() == null ? "" : String.valueOf(b.getTahunLulus()));
        txtOrtu.setText(b.getNamaOrangTua());
    }

    @FXML
    private void simpan() {
        jalankan(() -> {
            biodata.setNamaLengkap(teks(txtNama));
            biodata.setNik(teks(txtNik));
            biodata.setTempatLahir(teks(txtTempat));
            biodata.setTanggalLahir(dpTanggal.getValue());
            biodata.setJenisKelamin(cbJk.getValue());
            biodata.setAgama(cbAgama.getValue());
            biodata.setAlamat(teks(txtAlamat));
            biodata.setKota(teks(txtKota));
            biodata.setNoHp(teks(txtHp));
            biodata.setAsalSekolah(teks(txtSekolah));
            biodata.setJurusanSekolah(cbJurusan.getValue());
            biodata.setNamaOrangTua(teks(txtOrtu));
            try {
                biodata.setTahunLulus(teks(txtTahun).isEmpty() ? null : Integer.parseInt(teks(txtTahun)));
            } catch (NumberFormatException e) {
                throw new ValidationException("Tahun lulus harus berupa angka.");
            }
            service.simpanBiodata(cm, biodata);
            AlertUtil.info("Tersimpan", "Biodata berhasil disimpan ke database.");
            pindah("mhs_prodi");
        });
    }

    @FXML private void batal() { pindah("mhs_dashboard"); }
}
