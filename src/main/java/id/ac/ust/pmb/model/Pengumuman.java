package id.ac.ust.pmb.model;

import org.bson.Document;

import java.util.Date;

/** Informasi/pengumuman PMB (collection "pengumuman"). */
public class Pengumuman extends BaseEntity {

    private String judul;
    private String isi;
    private KategoriPengumuman kategori = KategoriPengumuman.UMUM;
    private boolean aktif = true;
    private String dibuatOleh;
    private Date tanggalTerbit = new Date();

    public Pengumuman() { super(); }

    public Pengumuman(String judul, String isi, KategoriPengumuman kategori, String dibuatOleh) {
        this();
        this.judul = judul;
        this.isi = isi;
        this.kategori = kategori;
        this.dibuatOleh = dibuatOleh;
    }

    @Override
    public Document toDocument() {
        return baseDocument()
                .append("judul", judul)
                .append("isi", isi)
                .append("kategori", kategori.name())
                .append("aktif", aktif)
                .append("dibuatOleh", dibuatOleh)
                .append("tanggalTerbit", tanggalTerbit);
    }

    public static Pengumuman fromDocument(Document d) {
        Pengumuman p = new Pengumuman();
        p.fillBase(d);
        p.judul = d.getString("judul");
        p.isi = d.getString("isi");
        p.kategori = KategoriPengumuman.valueOf(d.getString("kategori"));
        p.aktif = d.getBoolean("aktif", true);
        p.dibuatOleh = d.getString("dibuatOleh");
        p.tanggalTerbit = d.getDate("tanggalTerbit");
        return p;
    }

    public String getJudul() { return judul; }
    public void setJudul(String v) { this.judul = v; }
    public String getIsi() { return isi; }
    public void setIsi(String v) { this.isi = v; }
    public KategoriPengumuman getKategori() { return kategori; }
    public void setKategori(KategoriPengumuman v) { this.kategori = v; }
    public boolean isAktif() { return aktif; }
    public void setAktif(boolean v) { this.aktif = v; }
    public String getDibuatOleh() { return dibuatOleh; }
    public void setDibuatOleh(String v) { this.dibuatOleh = v; }
    public Date getTanggalTerbit() { return tanggalTerbit; }
    public void setTanggalTerbit(Date v) { this.tanggalTerbit = v; }
}
