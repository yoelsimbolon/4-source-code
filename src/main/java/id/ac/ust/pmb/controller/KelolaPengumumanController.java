package id.ac.ust.pmb.controller;

import id.ac.ust.pmb.model.KategoriPengumuman;
import id.ac.ust.pmb.model.Pengumuman;
import id.ac.ust.pmb.service.PengumumanService;
import id.ac.ust.pmb.service.Session;
import id.ac.ust.pmb.util.AlertUtil;
import id.ac.ust.pmb.util.Format;
import id.ac.ust.pmb.util.UiUtil;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

/** Halaman tambahan - Kelola Pengumuman (CRUD lengkap). */
public class KelolaPengumumanController extends BaseController {

    @FXML private TableView<Pengumuman> tbl;
    @FXML private TextField txtJudul;
    @FXML private ComboBox<KategoriPengumuman> cbKategori;
    @FXML private TextArea txtIsi;
    @FXML private CheckBox chkAktif;
    @FXML private Label lblMode;

    private final PengumumanService service = new PengumumanService();
    private Pengumuman edit;

    @Override
    protected void onLoad() {
        cbKategori.getItems().setAll(KategoriPengumuman.values());
        UiUtil.kolom(tbl, "Tanggal", p -> Format.tanggal(p.getTanggalTerbit()), 110);
        UiUtil.kolom(tbl, "Judul", Pengumuman::getJudul, 260);
        UiUtil.kolom(tbl, "Kategori", p -> p.getKategori().getLabel(), 110);
        UiUtil.kolom(tbl, "Aktif", p -> p.isAktif() ? "Ya" : "Tidak", 70);
        tbl.getSelectionModel().selectedItemProperty().addListener((o, a, p) -> { if (p != null) tampilkan(p); });
        muat();
        baru();
    }

    private void muat() { tbl.getItems().setAll(service.semua()); }

    private void tampilkan(Pengumuman p) {
        edit = p;
        lblMode.setText("Edit Pengumuman");
        txtJudul.setText(p.getJudul());
        cbKategori.setValue(p.getKategori());
        txtIsi.setText(p.getIsi());
        chkAktif.setSelected(p.isAktif());
    }

    @FXML
    private void baru() {
        edit = null;
        tbl.getSelectionModel().clearSelection();
        lblMode.setText("Pengumuman Baru");
        txtJudul.clear();
        txtIsi.clear();
        cbKategori.setValue(KategoriPengumuman.UMUM);
        chkAktif.setSelected(true);
    }

    @FXML
    private void simpan() {
        jalankan(() -> {
            Pengumuman p = edit == null ? new Pengumuman() : edit;
            p.setJudul(teks(txtJudul));
            p.setIsi(teks(txtIsi));
            p.setKategori(cbKategori.getValue() == null ? KategoriPengumuman.UMUM : cbKategori.getValue());
            p.setAktif(chkAktif.isSelected());
            if (p.getDibuatOleh() == null) p.setDibuatOleh(Session.get().getUser().getNamaTampilan());
            service.simpan(p);
            AlertUtil.info("Tersimpan", "Pengumuman berhasil disimpan.");
            muat();
            baru();
        });
    }

    @FXML
    private void hapus() {
        if (edit == null) { AlertUtil.info("Pilih Data", "Pilih pengumuman pada tabel."); return; }
        jalankan(() -> {
            if (AlertUtil.confirm("Hapus", "Hapus pengumuman \"" + edit.getJudul() + "\"?")) {
                service.hapus(edit);
                muat();
                baru();
            }
        });
    }
}
