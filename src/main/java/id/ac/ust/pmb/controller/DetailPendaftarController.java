package id.ac.ust.pmb.controller;

import id.ac.ust.pmb.model.Biodata;
import id.ac.ust.pmb.model.Dokumen;
import id.ac.ust.pmb.model.Pendaftaran;
import id.ac.ust.pmb.model.Seleksi;
import id.ac.ust.pmb.model.StatusPendaftaran;
import id.ac.ust.pmb.service.PendaftarView;
import id.ac.ust.pmb.service.PendaftaranService;
import id.ac.ust.pmb.service.Session;
import id.ac.ust.pmb.util.AlertUtil;
import id.ac.ust.pmb.util.Format;
import id.ac.ust.pmb.util.UiUtil;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Halaman 13 - Detail Pendaftar. */
public class DetailPendaftarController extends BaseController {

    @FXML private Label lblNama, lblNo;
    @FXML private HBox statusHolder;
    @FXML private GridPane gridBiodata, gridPendaftaran;
    @FXML private TableView<Dokumen> tblDokumen;
    @FXML private VBox boxSeleksi;
    @FXML private ComboBox<StatusPendaftaran> cbStatus;

    private final PendaftaranService service = new PendaftaranService();
    private PendaftarView view;

    @Override
    protected void onLoad() {
        if (Session.get().getSelectedPendaftaranId() == null) {
            throw new id.ac.ust.pmb.service.ValidationException("Pilih pendaftar dari menu Data Pendaftar terlebih dahulu.");
        }
        view = service.detail(Session.get().getSelectedPendaftaranId());
        Pendaftaran p = view.getPendaftaran();
        Biodata b = view.getBiodata() == null ? new Biodata() : view.getBiodata();

        lblNama.setText(view.getNama());
        lblNo.setText(p.getNoPendaftaran() + "  •  " + view.getEmail());
        statusHolder.getChildren().setAll(UiUtil.badge(p.getStatus()));

        String[][] bio = {
                {"NIK", b.getNik()}, {"Tempat, Tgl Lahir", b.getTempatLahir() + ", " + Format.tanggal(b.getTanggalLahir())},
                {"Jenis Kelamin", b.getJenisKelamin()}, {"Agama", b.getAgama()},
                {"Alamat", b.getAlamat() + ", " + b.getKota()}, {"No. HP", b.getNoHp()},
                {"Asal Sekolah", b.getAsalSekolah() + " (" + b.getJurusanSekolah() + ")"},
                {"Tahun Lulus", b.getTahunLulus() == null ? "-" : b.getTahunLulus().toString()},
                {"Orang Tua/Wali", b.getNamaOrangTua()}};
        isiGrid(gridBiodata, bio);

        String[][] daftar = {
                {"Pilihan 1", view.getProdi1()}, {"Pilihan 2", view.getProdi2()}, {"Jalur", view.getJalur()},
                {"Gelombang", p.getGelombang() + " • TA " + p.getTahunAkademik()},
                {"Tanggal Diajukan", Format.tanggalJam(p.getTanggalSubmit())},
                {"Catatan", p.getCatatan() == null ? "-" : p.getCatatan()}};
        isiGrid(gridPendaftaran, daftar);

        UiUtil.kolom(tblDokumen, "Jenis", d -> d.getJenis().getLabel(), 200);
        UiUtil.kolom(tblDokumen, "File", Dokumen::getNamaFile, 200);
        UiUtil.kolom(tblDokumen, "Ukuran", Dokumen::getUkuranTeks, 90);
        UiUtil.kolom(tblDokumen, "Status", d -> d.getStatusVerifikasi().getLabel(), 120).setCellFactory(c -> UiUtil.statusCell());
        UiUtil.kolom(tblDokumen, "Catatan", d -> d.getCatatan() == null ? "-" : d.getCatatan(), 220);
        tblDokumen.getItems().setAll(view.getDokumen());

        Seleksi s = view.getSeleksi();
        boxSeleksi.getChildren().setAll(new Label(s == null ? "Belum ada nilai seleksi."
                : "Tes " + Format.nilai(s.getNilaiTes()) + " • Rapor " + Format.nilai(s.getNilaiRapor())
                + " • Wawancara " + Format.nilai(s.getNilaiWawancara()) + "  →  Nilai Akhir " + Format.nilai(s.getNilaiAkhir())
                + "  (" + view.getHasil() + ")"));

        cbStatus.getItems().setAll(StatusPendaftaran.values());
        cbStatus.setValue(p.getStatus());
    }

    private static void isiGrid(GridPane g, String[][] data) {
        g.getChildren().clear();
        for (int i = 0; i < data.length; i++) {
            Label k = new Label(data[i][0]);
            k.getStyleClass().add("muted");
            Label v = new Label(data[i][1] == null ? "-" : data[i][1]);
            v.getStyleClass().add("bold");
            v.setWrapText(true);
            g.addRow(i, k, v);
        }
    }

    @FXML
    private void ubahStatus() {
        jalankan(() -> {
            StatusPendaftaran baru = cbStatus.getValue();
            if (baru == null || baru == view.getPendaftaran().getStatus()) return;
            String catatan = AlertUtil.input("Ubah Status", "Catatan untuk pendaftar (opsional):").orElse(null);
            service.ubahStatus(view.getPendaftaran(), baru, catatan);
            AlertUtil.info("Tersimpan", "Status diubah menjadi " + baru.getLabel());
            pindah("adm_detail");
        });
    }

    @FXML private void kembali() { pindah("adm_pendaftar"); }
    @FXML private void keVerifikasi() { pindah("adm_verifikasi"); }
    @FXML private void keSeleksi() { pindah("adm_seleksi"); }
}
