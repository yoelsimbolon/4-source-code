package id.ac.ust.pmb.model;

import org.bson.Document;
import org.bson.types.ObjectId;

import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Biodata calon mahasiswa (collection "calonMahasiswa").
 * Merujuk ke akun melalui userId (referensi antardokumen).
 */
public class Biodata extends BaseEntity implements Validatable {

    private ObjectId userId;
    private String namaLengkap;
    private String nik;
    private String tempatLahir;
    private LocalDate tanggalLahir;
    private String jenisKelamin;
    private String agama;
    private String alamat;
    private String kota;
    private String noHp;
    private String asalSekolah;
    private String jurusanSekolah;
    private Integer tahunLulus;
    private String namaOrangTua;

    public Biodata() { super(); }

    public Biodata(ObjectId userId, String namaLengkap) {
        this();
        this.userId = userId;
        this.namaLengkap = namaLengkap;
    }

    public int hitungUsia() {
        return tanggalLahir == null ? 0 : Period.between(tanggalLahir, LocalDate.now()).getYears();
    }

    /** Persentase kelengkapan biodata (untuk dashboard). */
    public int persenLengkap() {
        Object[] f = {namaLengkap, nik, tempatLahir, tanggalLahir, jenisKelamin, agama, alamat,
                kota, noHp, asalSekolah, jurusanSekolah, tahunLulus, namaOrangTua};
        int terisi = 0;
        for (Object o : f) {
            if (o != null && !o.toString().isBlank()) terisi++;
        }
        return terisi * 100 / f.length;
    }

    @Override
    public List<String> validate() {
        List<String> e = new ArrayList<>();
        if (isBlank(namaLengkap)) e.add("Nama lengkap wajib diisi.");
        if (nik == null || !nik.matches("\\d{16}")) e.add("NIK harus 16 digit angka.");
        if (isBlank(tempatLahir)) e.add("Tempat lahir wajib diisi.");
        if (tanggalLahir == null) e.add("Tanggal lahir wajib diisi.");
        else if (hitungUsia() < 15) e.add("Usia minimal 15 tahun.");
        if (isBlank(jenisKelamin)) e.add("Jenis kelamin wajib dipilih.");
        if (isBlank(alamat)) e.add("Alamat wajib diisi.");
        if (noHp == null || !noHp.matches("^(\\+62|0)8\\d{8,11}$")) e.add("Nomor HP tidak valid (contoh: 081234567890).");
        if (isBlank(asalSekolah)) e.add("Asal sekolah wajib diisi.");
        int tahunIni = LocalDate.now().getYear();
        if (tahunLulus == null || tahunLulus < tahunIni - 5 || tahunLulus > tahunIni + 1)
            e.add("Tahun lulus tidak valid.");
        return e;
    }

    private static boolean isBlank(String s) { return s == null || s.isBlank(); }

    @Override
    public Document toDocument() {
        return baseDocument()
                .append("userId", userId)
                .append("namaLengkap", namaLengkap)
                .append("nik", nik)
                .append("tempatLahir", tempatLahir)
                .append("tanggalLahir", tanggalLahir == null ? null
                        : Date.from(tanggalLahir.atStartOfDay(ZoneId.systemDefault()).toInstant()))
                .append("jenisKelamin", jenisKelamin)
                .append("agama", agama)
                .append("alamat", alamat)
                .append("kota", kota)
                .append("noHp", noHp)
                .append("asalSekolah", asalSekolah)
                .append("jurusanSekolah", jurusanSekolah)
                .append("tahunLulus", tahunLulus)
                .append("namaOrangTua", namaOrangTua);
    }

    public static Biodata fromDocument(Document d) {
        Biodata b = new Biodata();
        b.fillBase(d);
        b.userId = d.getObjectId("userId");
        b.namaLengkap = d.getString("namaLengkap");
        b.nik = d.getString("nik");
        b.tempatLahir = d.getString("tempatLahir");
        Date tgl = d.getDate("tanggalLahir");
        b.tanggalLahir = tgl == null ? null : tgl.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        b.jenisKelamin = d.getString("jenisKelamin");
        b.agama = d.getString("agama");
        b.alamat = d.getString("alamat");
        b.kota = d.getString("kota");
        b.noHp = d.getString("noHp");
        b.asalSekolah = d.getString("asalSekolah");
        b.jurusanSekolah = d.getString("jurusanSekolah");
        b.tahunLulus = d.getInteger("tahunLulus");
        b.namaOrangTua = d.getString("namaOrangTua");
        return b;
    }

    // ---------- getter & setter ----------
    public ObjectId getUserId() { return userId; }
    public void setUserId(ObjectId userId) { this.userId = userId; }
    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String v) { this.namaLengkap = v; }
    public String getNik() { return nik; }
    public void setNik(String v) { this.nik = v; }
    public String getTempatLahir() { return tempatLahir; }
    public void setTempatLahir(String v) { this.tempatLahir = v; }
    public LocalDate getTanggalLahir() { return tanggalLahir; }
    public void setTanggalLahir(LocalDate v) { this.tanggalLahir = v; }
    public String getJenisKelamin() { return jenisKelamin; }
    public void setJenisKelamin(String v) { this.jenisKelamin = v; }
    public String getAgama() { return agama; }
    public void setAgama(String v) { this.agama = v; }
    public String getAlamat() { return alamat; }
    public void setAlamat(String v) { this.alamat = v; }
    public String getKota() { return kota; }
    public void setKota(String v) { this.kota = v; }
    public String getNoHp() { return noHp; }
    public void setNoHp(String v) { this.noHp = v; }
    public String getAsalSekolah() { return asalSekolah; }
    public void setAsalSekolah(String v) { this.asalSekolah = v; }
    public String getJurusanSekolah() { return jurusanSekolah; }
    public void setJurusanSekolah(String v) { this.jurusanSekolah = v; }
    public Integer getTahunLulus() { return tahunLulus; }
    public void setTahunLulus(Integer v) { this.tahunLulus = v; }
    public String getNamaOrangTua() { return namaOrangTua; }
    public void setNamaOrangTua(String v) { this.namaOrangTua = v; }
}
