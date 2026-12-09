package id.ac.ust.pmb.service;

import id.ac.ust.pmb.dao.PendaftaranRepository;
import id.ac.ust.pmb.dao.SeleksiRepository;
import id.ac.ust.pmb.model.HasilSeleksi;
import id.ac.ust.pmb.model.Pendaftaran;
import id.ac.ust.pmb.model.Seleksi;
import id.ac.ust.pmb.model.StatusPendaftaran;

import java.util.Optional;

/** Input nilai, perhitungan, dan publikasi hasil seleksi. */
public class SeleksiService {

    private final SeleksiRepository seleksiRepo = new SeleksiRepository();
    private final PendaftaranRepository pendaftaranRepo = new PendaftaranRepository();

    public Seleksi getOrCreate(Pendaftaran p) {
        return seleksiRepo.findByPendaftaran(p.getId()).orElseGet(() -> new Seleksi(p.getId()));
    }

    public Seleksi simpanNilai(Pendaftaran p, double tes, double rapor, double wawancara) {
        if (p.getStatus() == StatusPendaftaran.DRAFT || p.getStatus() == StatusPendaftaran.DIAJUKAN
                || p.getStatus() == StatusPendaftaran.PERBAIKAN) {
            throw new ValidationException("Nilai hanya dapat diinput untuk pendaftar yang sudah terverifikasi.");
        }
        Seleksi s = getOrCreate(p);
        try {
            s.setNilaiTes(tes);
            s.setNilaiRapor(rapor);
            s.setNilaiWawancara(wawancara);
        } catch (IllegalArgumentException e) {
            throw new ValidationException(e.getMessage());
        }
        s.hitungNilaiAkhir(p.getJalur());     // polymorphism berdasarkan jalur
        if (s.getHasil() == HasilSeleksi.LULUS) s.setProdiDiterimaId(p.getPilihan1Id());
        return seleksiRepo.save(s);
    }

    public void publikasikan(Pendaftaran p) {
        Seleksi s = seleksiRepo.findByPendaftaran(p.getId())
                .orElseThrow(() -> new ValidationException("Nilai seleksi belum diinput."));
        if (s.getHasil() == HasilSeleksi.BELUM) throw new ValidationException("Hasil seleksi belum ditentukan.");
        s.publikasikan();
        seleksiRepo.save(s);
        p.tetapkanHasil(s.getHasil());
        pendaftaranRepo.save(p);
    }

    /** Hasil hanya terlihat oleh calon mahasiswa jika sudah dipublikasikan. */
    public Optional<Seleksi> hasilTerbit(Pendaftaran p) {
        return seleksiRepo.findByPendaftaran(p.getId()).filter(Seleksi::isDipublikasikan);
    }
}
