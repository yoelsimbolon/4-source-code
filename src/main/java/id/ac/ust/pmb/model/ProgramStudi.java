package id.ac.ust.pmb.model;

import org.bson.Document;

/** Data program studi (collection "programStudi"). */
public class ProgramStudi extends BaseEntity {

    private String kode;
    private String nama;
    private String fakultas;
    private String jenjang;
    private int kuota;
    private String akreditasi;

    public ProgramStudi() { super(); }

    public ProgramStudi(String kode, String nama, String fakultas, String jenjang, int kuota, String akreditasi) {
        this();
        this.kode = kode;
        this.nama = nama;
        this.fakultas = fakultas;
        this.jenjang = jenjang;
        this.kuota = kuota;
        this.akreditasi = akreditasi;
    }

    @Override
    public Document toDocument() {
        return baseDocument()
                .append("kode", kode)
                .append("nama", nama)
                .append("fakultas", fakultas)
                .append("jenjang", jenjang)
                .append("kuota", kuota)
                .append("akreditasi", akreditasi);
    }

    public static ProgramStudi fromDocument(Document d) {
        ProgramStudi p = new ProgramStudi();
        p.fillBase(d);
        p.kode = d.getString("kode");
        p.nama = d.getString("nama");
        p.fakultas = d.getString("fakultas");
        p.jenjang = d.getString("jenjang");
        p.kuota = d.getInteger("kuota", 0);
        p.akreditasi = d.getString("akreditasi");
        return p;
    }

    public String getKode() { return kode; }
    public void setKode(String kode) { this.kode = kode; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getFakultas() { return fakultas; }
    public void setFakultas(String fakultas) { this.fakultas = fakultas; }
    public String getJenjang() { return jenjang; }
    public void setJenjang(String jenjang) { this.jenjang = jenjang; }
    public int getKuota() { return kuota; }
    public void setKuota(int kuota) { this.kuota = kuota; }
    public String getAkreditasi() { return akreditasi; }
    public void setAkreditasi(String akreditasi) { this.akreditasi = akreditasi; }

    @Override
    public String toString() {
        return jenjang + " " + nama;
    }
}
