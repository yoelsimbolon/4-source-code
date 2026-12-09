package id.ac.ust.pmb.model;

import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.Date;
import java.util.Locale;
import java.util.Set;

/** Dokumen persyaratan (collection "dokumen"). */
public class Dokumen extends BaseEntity {

    public static final long MAKS_UKURAN = 2L * 1024 * 1024; // 2 MB
    private static final Set<String> EKSTENSI = Set.of("pdf", "jpg", "jpeg", "png");

    private ObjectId pendaftaranId;      // -> pendaftaran._id
    private JenisDokumen jenis;
    private String namaFile;
    private String pathFile;
    private long ukuran;
    private StatusVerifikasi statusVerifikasi = StatusVerifikasi.MENUNGGU;
    private String catatan;
    private String diverifikasiOleh;
    private Date tanggalVerifikasi;

    public Dokumen() { super(); }

    public Dokumen(ObjectId pendaftaranId, JenisDokumen jenis, String namaFile, String pathFile, long ukuran) {
        this();
        this.pendaftaranId = pendaftaranId;
        this.jenis = jenis;
        this.namaFile = namaFile;
        this.pathFile = pathFile;
        this.ukuran = ukuran;
    }

    /** Validasi file sebelum diunggah. */
    public static String cekFile(String namaFile, long ukuran) {
        int i = namaFile.lastIndexOf('.');
        String ext = i < 0 ? "" : namaFile.substring(i + 1).toLowerCase(Locale.ROOT);
        if (!EKSTENSI.contains(ext)) return "Format file harus PDF, JPG, atau PNG.";
        if (ukuran > MAKS_UKURAN) return "Ukuran file maksimal 2 MB.";
        return null;
    }

    public void setujui(String oleh) {
        statusVerifikasi = StatusVerifikasi.VALID;
        catatan = null;
        diverifikasiOleh = oleh;
        tanggalVerifikasi = new Date();
    }

    public void tolak(String alasan, String oleh) {
        statusVerifikasi = StatusVerifikasi.DITOLAK;
        catatan = alasan;
        diverifikasiOleh = oleh;
        tanggalVerifikasi = new Date();
    }

    public String getUkuranTeks() {
        return ukuran >= 1024 * 1024
                ? String.format("%.1f MB", ukuran / 1048576.0)
                : String.format("%d KB", Math.max(1, ukuran / 1024));
    }

    @Override
    public Document toDocument() {
        return baseDocument()
                .append("pendaftaranId", pendaftaranId)
                .append("jenis", jenis.name())
                .append("namaFile", namaFile)
                .append("pathFile", pathFile)
                .append("ukuran", ukuran)
                .append("statusVerifikasi", statusVerifikasi.name())
                .append("catatan", catatan)
                .append("diverifikasiOleh", diverifikasiOleh)
                .append("tanggalVerifikasi", tanggalVerifikasi);
    }

    public static Dokumen fromDocument(Document d) {
        Dokumen k = new Dokumen();
        k.fillBase(d);
        k.pendaftaranId = d.getObjectId("pendaftaranId");
        k.jenis = JenisDokumen.valueOf(d.getString("jenis"));
        k.namaFile = d.getString("namaFile");
        k.pathFile = d.getString("pathFile");
        Number n = d.get("ukuran", Number.class);
        k.ukuran = n == null ? 0 : n.longValue();
        k.statusVerifikasi = StatusVerifikasi.valueOf(d.getString("statusVerifikasi"));
        k.catatan = d.getString("catatan");
        k.diverifikasiOleh = d.getString("diverifikasiOleh");
        k.tanggalVerifikasi = d.getDate("tanggalVerifikasi");
        return k;
    }

    public ObjectId getPendaftaranId() { return pendaftaranId; }
    public JenisDokumen getJenis() { return jenis; }
    public String getNamaFile() { return namaFile; }
    public String getPathFile() { return pathFile; }
    public long getUkuran() { return ukuran; }
    public StatusVerifikasi getStatusVerifikasi() { return statusVerifikasi; }
    public String getCatatan() { return catatan; }
    public String getDiverifikasiOleh() { return diverifikasiOleh; }
    public Date getTanggalVerifikasi() { return tanggalVerifikasi; }
}
