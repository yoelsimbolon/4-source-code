package id.ac.ust.pmb.controller;

import id.ac.ust.pmb.dao.ProgramStudiRepository;
import id.ac.ust.pmb.model.HasilSeleksi;
import id.ac.ust.pmb.model.Pendaftaran;
import id.ac.ust.pmb.model.Seleksi;
import id.ac.ust.pmb.service.PendaftaranService;
import id.ac.ust.pmb.service.PengumumanService;
import id.ac.ust.pmb.service.SeleksiService;
import id.ac.ust.pmb.service.Session;
import id.ac.ust.pmb.util.Format;
import id.ac.ust.pmb.util.UiUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.Optional;

/** Halaman 10 - Pengumuman Seleksi. */
public class PengumumanMhsController extends BaseController {

    @FXML private VBox boxHasil;
    @FXML private VBox boxPengumuman;

    @Override
    protected void onLoad() {
        Pendaftaran p = new PendaftaranService().getOrCreate(Session.get().getCalonMahasiswa());
        Optional<Seleksi> hasil = new SeleksiService().hasilTerbit(p);

        boxHasil.getChildren().clear();
        if (hasil.isEmpty()) {
            Label l = new Label("Hasil seleksi belum diumumkan. Silakan cek kembali sesuai jadwal pengumuman.");
            l.setWrapText(true);
            l.getStyleClass().add("alert-box");
            l.setMaxWidth(Double.MAX_VALUE);
            boxHasil.getChildren().add(l);
        } else {
            Seleksi s = hasil.get();
            boolean lulus = s.getHasil() == HasilSeleksi.LULUS;
            Label judul = new Label(lulus ? "SELAMAT! Anda dinyatakan LULUS" : "Hasil Seleksi: " + s.getHasil().getLabel());
            judul.getStyleClass().add("page-title");
            String prodi = s.getProdiDiterimaId() == null ? "-"
                    : new ProgramStudiRepository().findById(s.getProdiDiterimaId()).map(Object::toString).orElse("-");
            VBox card = new VBox(10, new HBox(UiUtil.badge(s.getHasil().getLabel(), UiUtil.warna(s.getHasil()))), judul,
                    new Label("No. Pendaftaran : " + p.getNoPendaftaran()),
                    new Label("Diterima di     : " + prodi),
                    new Label("Nilai Akhir     : " + Format.nilai(s.getNilaiAkhir()) + "   (" + s.getKeterangan() + ")"),
                    new Label("Diumumkan       : " + Format.tanggalJam(s.getTanggalPublikasi())));
            card.getStyleClass().addAll("card", lulus ? "success-box" : "danger-box");
            if (lulus) card.getChildren().add(new Label("Silakan melakukan daftar ulang sesuai jadwal pada Informasi PMB."));
            boxHasil.getChildren().add(card);
        }

        boxPengumuman.getChildren().clear();
        new PengumumanService().aktif().forEach(a -> {
            Label j = new Label(a.getJudul());
            j.getStyleClass().add("section-title");
            Label m = new Label(a.getKategori().getLabel() + " • " + Format.tanggal(a.getTanggalTerbit()));
            m.getStyleClass().add("muted");
            Label isi = new Label(a.getIsi());
            isi.setWrapText(true);
            VBox c = new VBox(4, j, m, isi);
            c.getStyleClass().add("card");
            boxPengumuman.getChildren().add(c);
        });
    }
}
