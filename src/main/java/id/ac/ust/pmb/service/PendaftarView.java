package id.ac.ust.pmb.service;

import id.ac.ust.pmb.model.Biodata;
import id.ac.ust.pmb.model.Dokumen;
import id.ac.ust.pmb.model.Pendaftaran;
import id.ac.ust.pmb.model.Seleksi;
import id.ac.ust.pmb.model.StatusVerifikasi;
import id.ac.ust.pmb.model.User;
import id.ac.ust.pmb.util.Format;

import java.util.List;

/**
 * Objek gabungan (data dari beberapa collection) untuk ditampilkan di tabel admin.
 * Contoh AGGREGATION: menampung objek-objek lain tanpa memilikinya.
 */
public class PendaftarView {

    private final Pendaftaran pendaftaran;
    private final User akun;
    private final Biodata biodata;
    private final List<Dokumen> dokumen;
    private final Seleksi seleksi;

    public PendaftarView(Pendaftaran p, User akun, Biodata b, List<Dokumen> dokumen, Seleksi s) {
        this.pendaftaran = p;
        this.akun = akun;
        this.biodata = b;
        this.dokumen = dokumen;
        this.seleksi = s;
    }

    public Pendaftaran getPendaftaran() { return pendaftaran; }
    public User getAkun() { return akun; }
    public Biodata getBiodata() { return biodata; }
    public List<Dokumen> getDokumen() { return dokumen; }
    public Seleksi getSeleksi() { return seleksi; }

    // ----- getter untuk kolom TableView -----
    public String getNoPendaftaran() { return pendaftaran.getNoPendaftaran(); }
    public String getNama() { return biodata == null || biodata.getNamaLengkap() == null ? "-" : biodata.getNamaLengkap(); }
    public String getEmail() { return akun == null ? "-" : akun.getEmail(); }
    public String getAsalSekolah() { return biodata == null || biodata.getAsalSekolah() == null ? "-" : biodata.getAsalSekolah(); }
    public String getProdi1() { return pendaftaran.getPilihan1() == null ? "-" : pendaftaran.getPilihan1().toString(); }
    public String getProdi2() { return pendaftaran.getPilihan2() == null ? "-" : pendaftaran.getPilihan2().toString(); }
    public String getJalur() { return pendaftaran.getJalur().getLabel(); }
    public String getStatus() { return pendaftaran.getStatus().getLabel(); }
    public String getTanggal() { return Format.tanggal(pendaftaran.getTanggalSubmit()); }
    public String getDokumenRingkas() {
        long valid = dokumen.stream().filter(d -> d.getStatusVerifikasi() == StatusVerifikasi.VALID).count();
        return valid + "/" + dokumen.size() + " valid";
    }
    public String getNilaiAkhir() { return seleksi == null ? "-" : Format.nilai(seleksi.getNilaiAkhir()); }
    public String getHasil() { return seleksi == null ? "Belum Dinilai" : seleksi.getHasil().getLabel() + (seleksi.isDipublikasikan() ? "" : " (draft)"); }
}
