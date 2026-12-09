package id.ac.ust.pmb.model;

import org.bson.Document;
import org.bson.types.ObjectId;

import java.time.Year;
import java.util.Date;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Transaksi pendaftaran (collection "pendaftaran").
 * ASSOCIATION/AGGREGATION: merujuk ProgramStudi (pilihan 1 & 2) dan CalonMahasiswa
 * melalui ObjectId; objek ProgramStudi bisa dilampirkan untuk keperluan tampilan.
 */
public class Pendaftaran extends BaseEntity {

    private String noPendaftaran;
    private ObjectId calonMahasiswaId;   // -> users._id
    private ObjectId pilihan1Id;         // -> programStudi._id
    private ObjectId pilihan2Id;         // -> programStudi._id (opsional)
    private JalurMasuk jalur = JalurMasuk.REGULER;
    private StatusPendaftaran status = StatusPendaftaran.DRAFT;
    private String catatan;
    private String gelombang = "Gelombang 1";
    private String tahunAkademik;
    private Date tanggalSubmit;

    // aggregation (tidak disimpan, hanya untuk tampilan)
    private transient ProgramStudi pilihan1;
    private transient ProgramStudi pilihan2;

    public Pendaftaran() { super(); }

    public Pendaftaran(ObjectId calonMahasiswaId) {
        this();
        this.calonMahasiswaId = calonMahasiswaId;
        int y = Year.now().getValue();
        this.tahunAkademik = y + "/" + (y + 1);
        this.noPendaftaran = generateNomor();
    }

    /** Format: PMB-2026-123456 */
    public static String generateNomor() {
        int acak = ThreadLocalRandom.current().nextInt(100000, 999999);
        return "PMB-" + Year.now().getValue() + "-" + acak;
    }

    // ---------- aturan transisi status (business logic dalam objek) ----------

    public boolean bisaDiubah() {
        return status == StatusPendaftaran.DRAFT || status == StatusPendaftaran.PERBAIKAN;
    }

    public void ajukan() {
        if (!bisaDiubah()) {
            throw new IllegalStateException("Pendaftaran sudah diajukan dan sedang diproses.");
        }
        if (pilihan1Id == null) {
            throw new IllegalStateException("Program studi pilihan 1 belum dipilih.");
        }
        this.status = StatusPendaftaran.DIAJUKAN;
        this.tanggalSubmit = new Date();
        this.catatan = null;
    }

    public void mintaPerbaikan(String catatan) {
        this.status = StatusPendaftaran.PERBAIKAN;
        this.catatan = catatan;
    }

    public void tandaiTerverifikasi() {
        this.status = StatusPendaftaran.TERVERIFIKASI;
        this.catatan = "Seluruh dokumen valid. Menunggu hasil seleksi.";
    }

    public void tetapkanHasil(HasilSeleksi hasil) {
        if (hasil == HasilSeleksi.LULUS) status = StatusPendaftaran.LULUS;
        else if (hasil == HasilSeleksi.TIDAK_LULUS) status = StatusPendaftaran.TIDAK_LULUS;
    }

    /** Urutan langkah (0-4) untuk progress di halaman status. */
    public int getTahap() {
        return switch (status) {
            case DRAFT -> 0;
            case DIAJUKAN, PERBAIKAN -> 1;
            case TERVERIFIKASI -> 2;
            case LULUS, TIDAK_LULUS -> 4;
        };
    }

    @Override
    public Document toDocument() {
        return baseDocument()
                .append("noPendaftaran", noPendaftaran)
                .append("calonMahasiswaId", calonMahasiswaId)
                .append("pilihan1Id", pilihan1Id)
                .append("pilihan2Id", pilihan2Id)
                .append("jalur", jalur.name())
                .append("status", status.name())
                .append("catatan", catatan)
                .append("gelombang", gelombang)
                .append("tahunAkademik", tahunAkademik)
                .append("tanggalSubmit", tanggalSubmit);
    }

    public static Pendaftaran fromDocument(Document d) {
        Pendaftaran p = new Pendaftaran();
        p.fillBase(d);
        p.noPendaftaran = d.getString("noPendaftaran");
        p.calonMahasiswaId = d.getObjectId("calonMahasiswaId");
        p.pilihan1Id = d.getObjectId("pilihan1Id");
        p.pilihan2Id = d.getObjectId("pilihan2Id");
        p.jalur = JalurMasuk.valueOf(d.getString("jalur"));
        p.status = StatusPendaftaran.valueOf(d.getString("status"));
        p.catatan = d.getString("catatan");
        p.gelombang = d.getString("gelombang");
        p.tahunAkademik = d.getString("tahunAkademik");
        p.tanggalSubmit = d.getDate("tanggalSubmit");
        return p;
    }

    // ---------- getter & setter ----------
    public String getNoPendaftaran() { return noPendaftaran; }
    public void setNoPendaftaran(String v) { this.noPendaftaran = v; }
    public ObjectId getCalonMahasiswaId() { return calonMahasiswaId; }
    public void setCalonMahasiswaId(ObjectId v) { this.calonMahasiswaId = v; }
    public ObjectId getPilihan1Id() { return pilihan1Id; }
    public void setPilihan1Id(ObjectId v) { this.pilihan1Id = v; }
    public ObjectId getPilihan2Id() { return pilihan2Id; }
    public void setPilihan2Id(ObjectId v) { this.pilihan2Id = v; }
    public JalurMasuk getJalur() { return jalur; }
    public void setJalur(JalurMasuk v) { this.jalur = v; }
    public StatusPendaftaran getStatus() { return status; }
    public void setStatus(StatusPendaftaran v) { this.status = v; }
    public String getCatatan() { return catatan; }
    public void setCatatan(String v) { this.catatan = v; }
    public String getGelombang() { return gelombang; }
    public void setGelombang(String v) { this.gelombang = v; }
    public String getTahunAkademik() { return tahunAkademik; }
    public void setTahunAkademik(String v) { this.tahunAkademik = v; }
    public Date getTanggalSubmit() { return tanggalSubmit; }
    public void setTanggalSubmit(Date v) { this.tanggalSubmit = v; }
    public ProgramStudi getPilihan1() { return pilihan1; }
    public void setPilihan1(ProgramStudi v) { this.pilihan1 = v; }
    public ProgramStudi getPilihan2() { return pilihan2; }
    public void setPilihan2(ProgramStudi v) { this.pilihan2 = v; }
}
