package id.ac.ust.pmb.model;

import id.ac.ust.pmb.model.penilaian.KriteriaPenilaian;
import id.ac.ust.pmb.model.penilaian.PenilaianFactory;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.Date;

/** Hasil seleksi per pendaftaran (collection "seleksi"). */
public class Seleksi extends BaseEntity {

    private ObjectId pendaftaranId;      // -> pendaftaran._id
    private ObjectId prodiDiterimaId;    // -> programStudi._id
    private double nilaiTes;
    private double nilaiRapor;
    private double nilaiWawancara;
    private double nilaiAkhir;
    private HasilSeleksi hasil = HasilSeleksi.BELUM;
    private boolean dipublikasikan;
    private String keterangan;
    private Date tanggalPublikasi;

    public Seleksi() { super(); }

    public Seleksi(ObjectId pendaftaranId) {
        this();
        this.pendaftaranId = pendaftaranId;
    }

    /**
     * POLYMORPHISM: objek KriteriaPenilaian yang dipakai berbeda-beda sesuai jalur,
     * tetapi pemanggilannya sama: kriteria.hitung(this).
     */
    public void hitungNilaiAkhir(JalurMasuk jalur) {
        KriteriaPenilaian kriteria = PenilaianFactory.untukJalur(jalur);
        this.nilaiAkhir = Math.round(kriteria.hitung(this) * 100.0) / 100.0;
        this.hasil = kriteria.tentukanHasil(nilaiAkhir);
        this.keterangan = kriteria.getDeskripsi();
    }

    public void publikasikan() {
        this.dipublikasikan = true;
        this.tanggalPublikasi = new Date();
    }

    @Override
    public Document toDocument() {
        return baseDocument()
                .append("pendaftaranId", pendaftaranId)
                .append("prodiDiterimaId", prodiDiterimaId)
                .append("nilaiTes", nilaiTes)
                .append("nilaiRapor", nilaiRapor)
                .append("nilaiWawancara", nilaiWawancara)
                .append("nilaiAkhir", nilaiAkhir)
                .append("hasil", hasil.name())
                .append("dipublikasikan", dipublikasikan)
                .append("keterangan", keterangan)
                .append("tanggalPublikasi", tanggalPublikasi);
    }

    public static Seleksi fromDocument(Document d) {
        Seleksi s = new Seleksi();
        s.fillBase(d);
        s.pendaftaranId = d.getObjectId("pendaftaranId");
        s.prodiDiterimaId = d.getObjectId("prodiDiterimaId");
        s.nilaiTes = num(d, "nilaiTes");
        s.nilaiRapor = num(d, "nilaiRapor");
        s.nilaiWawancara = num(d, "nilaiWawancara");
        s.nilaiAkhir = num(d, "nilaiAkhir");
        s.hasil = HasilSeleksi.valueOf(d.getString("hasil"));
        s.dipublikasikan = d.getBoolean("dipublikasikan", false);
        s.keterangan = d.getString("keterangan");
        s.tanggalPublikasi = d.getDate("tanggalPublikasi");
        return s;
    }

    private static double num(Document d, String key) {
        Number n = d.get(key, Number.class);
        return n == null ? 0 : n.doubleValue();
    }

    public ObjectId getPendaftaranId() { return pendaftaranId; }
    public ObjectId getProdiDiterimaId() { return prodiDiterimaId; }
    public void setProdiDiterimaId(ObjectId v) { this.prodiDiterimaId = v; }
    public double getNilaiTes() { return nilaiTes; }
    public void setNilaiTes(double v) { this.nilaiTes = batas(v); }
    public double getNilaiRapor() { return nilaiRapor; }
    public void setNilaiRapor(double v) { this.nilaiRapor = batas(v); }
    public double getNilaiWawancara() { return nilaiWawancara; }
    public void setNilaiWawancara(double v) { this.nilaiWawancara = batas(v); }
    public double getNilaiAkhir() { return nilaiAkhir; }
    public HasilSeleksi getHasil() { return hasil; }
    public void setHasil(HasilSeleksi v) { this.hasil = v; }
    public boolean isDipublikasikan() { return dipublikasikan; }
    public String getKeterangan() { return keterangan; }
    public Date getTanggalPublikasi() { return tanggalPublikasi; }

    /** Encapsulation: nilai selalu dijaga di rentang 0-100. */
    private static double batas(double v) {
        if (v < 0 || v > 100) throw new IllegalArgumentException("Nilai harus di antara 0 dan 100.");
        return v;
    }
}
