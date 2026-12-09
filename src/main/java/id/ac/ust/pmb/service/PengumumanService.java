package id.ac.ust.pmb.service;

import id.ac.ust.pmb.dao.PengumumanRepository;
import id.ac.ust.pmb.model.Pengumuman;

import java.util.List;

/** CRUD pengumuman PMB. */
public class PengumumanService {

    private final PengumumanRepository repo = new PengumumanRepository();

    public List<Pengumuman> aktif() { return repo.findAktif(); }

    public List<Pengumuman> semua() { return repo.findAll(); }

    public Pengumuman simpan(Pengumuman p) {
        if (p.getJudul() == null || p.getJudul().isBlank()) throw new ValidationException("Judul wajib diisi.");
        if (p.getIsi() == null || p.getIsi().isBlank()) throw new ValidationException("Isi pengumuman wajib diisi.");
        return repo.save(p);
    }

    public void hapus(Pengumuman p) { repo.delete(p.getId()); }
}
