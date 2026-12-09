package id.ac.ust.pmb.service;

import id.ac.ust.pmb.dao.BiodataRepository;
import id.ac.ust.pmb.dao.DokumenRepository;
import id.ac.ust.pmb.dao.PendaftaranRepository;
import id.ac.ust.pmb.dao.ProgramStudiRepository;
import id.ac.ust.pmb.dao.SeleksiRepository;
import id.ac.ust.pmb.dao.UserRepository;
import id.ac.ust.pmb.model.Biodata;
import id.ac.ust.pmb.model.CalonMahasiswa;
import id.ac.ust.pmb.model.Dokumen;
import id.ac.ust.pmb.model.JalurMasuk;
import id.ac.ust.pmb.model.JenisDokumen;
import id.ac.ust.pmb.model.Pendaftaran;
import id.ac.ust.pmb.model.ProgramStudi;
import id.ac.ust.pmb.model.StatusPendaftaran;
import id.ac.ust.pmb.model.StatusVerifikasi;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Logika bisnis pendaftaran calon mahasiswa. */
public class PendaftaranService {

    private final PendaftaranRepository pendaftaranRepo = new PendaftaranRepository();
    private final BiodataRepository biodataRepo = new BiodataRepository();
    private final ProgramStudiRepository prodiRepo = new ProgramStudiRepository();
    private final DokumenRepository dokumenRepo = new DokumenRepository();
    private final SeleksiRepository seleksiRepo = new SeleksiRepository();
    private final UserRepository userRepo = new UserRepository();

    /** Mengambil pendaftaran milik calon mahasiswa; dibuat otomatis jika belum ada. */
    public Pendaftaran getOrCreate(CalonMahasiswa cm) {
        Pendaftaran p = pendaftaranRepo.findByCalonMahasiswa(cm.getId())
                .orElseGet(() -> pendaftaranRepo.save(new Pendaftaran(cm.getId())));
        return lampirkanProdi(p);
    }

    public Biodata getBiodata(CalonMahasiswa cm) {
        return biodataRepo.findByUserId(cm.getId()).orElseGet(() -> new Biodata(cm.getId(), ""));
    }

    public void simpanBiodata(CalonMahasiswa cm, Biodata b) {
        Pendaftaran p = getOrCreate(cm);
        if (!p.bisaDiubah()) throw new ValidationException("Biodata tidak dapat diubah karena pendaftaran sedang diproses.");
        List<String> err = b.validate();
        if (!err.isEmpty()) throw new ValidationException(err);
        biodataRepo.save(b);
        cm.setBiodata(b);
    }

    public List<ProgramStudi> semuaProdi() {
        return prodiRepo.findAll();
    }

    public void simpanPilihan(Pendaftaran p, ProgramStudi pilihan1, ProgramStudi pilihan2, JalurMasuk jalur) {
        if (!p.bisaDiubah()) throw new ValidationException("Pilihan prodi tidak dapat diubah saat pendaftaran diproses.");
        if (pilihan1 == null) throw new ValidationException("Pilihan 1 wajib dipilih.");
        if (pilihan2 != null && pilihan1.getId().equals(pilihan2.getId()))
            throw new ValidationException("Pilihan 1 dan Pilihan 2 tidak boleh sama.");
        if (jalur == null) throw new ValidationException("Jalur masuk wajib dipilih.");
        p.setPilihan1Id(pilihan1.getId());
        p.setPilihan2Id(pilihan2 == null ? null : pilihan2.getId());
        p.setJalur(jalur);
        pendaftaranRepo.save(p);
        lampirkanProdi(p);
    }

    /** Daftar syarat yang belum terpenuhi sebelum pendaftaran boleh diajukan. */
    public List<String> cekKelengkapan(CalonMahasiswa cm, Pendaftaran p) {
        List<String> kurang = new ArrayList<>();
        if (!getBiodata(cm).isValid()) kurang.add("Formulir biodata belum lengkap/valid.");
        if (p.getPilihan1Id() == null) kurang.add("Program studi belum dipilih.");
        Map<JenisDokumen, Dokumen> dok = dokumenRepo.findByPendaftaran(p.getId()).stream()
                .collect(Collectors.toMap(Dokumen::getJenis, Function.identity(), (a, b) -> b));
        for (JenisDokumen j : JenisDokumen.values()) {
            if (!j.isWajib()) continue;
            Dokumen d = dok.get(j);
            if (d == null) kurang.add("Dokumen " + j.getLabel() + " belum diunggah.");
            else if (d.getStatusVerifikasi() == StatusVerifikasi.DITOLAK)
                kurang.add("Dokumen " + j.getLabel() + " ditolak, unggah ulang.");
        }
        return kurang;
    }

    public void ajukan(CalonMahasiswa cm, Pendaftaran p) {
        List<String> kurang = cekKelengkapan(cm, p);
        if (!kurang.isEmpty()) throw new ValidationException(kurang);
        p.ajukan();
        pendaftaranRepo.save(p);
    }

    public Pendaftaran lampirkanProdi(Pendaftaran p) {
        prodiRepo.findById(p.getPilihan1Id()).ifPresent(p::setPilihan1);
        prodiRepo.findById(p.getPilihan2Id()).ifPresent(p::setPilihan2);
        return p;
    }

    // ===================== untuk ADMIN =====================

    public List<PendaftarView> semuaPendaftar() {
        List<PendaftarView> hasil = new ArrayList<>();
        Map<ObjectId, ProgramStudi> prodi = prodiRepo.findAll().stream()
                .collect(Collectors.toMap(ProgramStudi::getId, Function.identity()));
        for (Pendaftaran p : pendaftaranRepo.findAll()) {
            p.setPilihan1(prodi.get(p.getPilihan1Id()));
            p.setPilihan2(prodi.get(p.getPilihan2Id()));
            hasil.add(buatView(p));
        }
        return hasil;
    }

    public PendaftarView detail(ObjectId pendaftaranId) {
        Pendaftaran p = pendaftaranRepo.findById(pendaftaranId)
                .orElseThrow(() -> new ValidationException("Data pendaftaran tidak ditemukan."));
        return buatView(lampirkanProdi(p));
    }

    private PendaftarView buatView(Pendaftaran p) {
        return new PendaftarView(p,
                userRepo.findById(p.getCalonMahasiswaId()).orElse(null),
                biodataRepo.findByUserId(p.getCalonMahasiswaId()).orElse(null),
                dokumenRepo.findByPendaftaran(p.getId()),
                seleksiRepo.findByPendaftaran(p.getId()).orElse(null));
    }

    public void ubahStatus(Pendaftaran p, StatusPendaftaran status, String catatan) {
        p.setStatus(status);
        p.setCatatan(catatan);
        pendaftaranRepo.save(p);
    }

    /** DELETE berantai: dokumen + seleksi + pendaftaran. */
    public void hapusPendaftaran(Pendaftaran p) {
        dokumenRepo.deleteByPendaftaran(p.getId());
        seleksiRepo.deleteByPendaftaran(p.getId());
        pendaftaranRepo.delete(p.getId());
    }
}
