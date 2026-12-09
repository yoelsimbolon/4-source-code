package id.ac.ust.pmb.service;

import id.ac.ust.pmb.dao.DokumenRepository;
import id.ac.ust.pmb.dao.PendaftaranRepository;
import id.ac.ust.pmb.model.Admin;
import id.ac.ust.pmb.model.Dokumen;
import id.ac.ust.pmb.model.JenisDokumen;
import id.ac.ust.pmb.model.Pendaftaran;
import id.ac.ust.pmb.model.StatusPendaftaran;
import id.ac.ust.pmb.model.StatusVerifikasi;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/** Unggah dan verifikasi dokumen persyaratan. */
public class DokumenService {

    /** File disalin ke folder lokal; MongoDB hanya menyimpan metadata & path. */
    private static final Path FOLDER_UPLOAD = Paths.get("uploads");

    private final DokumenRepository dokumenRepo = new DokumenRepository();
    private final PendaftaranRepository pendaftaranRepo = new PendaftaranRepository();

    public List<Dokumen> daftar(Pendaftaran p) {
        return dokumenRepo.findByPendaftaran(p.getId());
    }

    public Dokumen unggah(Pendaftaran p, JenisDokumen jenis, File file) {
        if (!p.bisaDiubah()) throw new ValidationException("Dokumen tidak dapat diubah saat pendaftaran diproses.");
        String cek = Dokumen.cekFile(file.getName(), file.length());
        if (cek != null) throw new ValidationException(cek);

        String ext = file.getName().substring(file.getName().lastIndexOf('.')).toLowerCase(Locale.ROOT);
        Path tujuan = FOLDER_UPLOAD.resolve(p.getNoPendaftaran()).resolve(jenis.name().toLowerCase(Locale.ROOT) + ext);
        try {
            Files.createDirectories(tujuan.getParent());
            Files.copy(file.toPath(), tujuan, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new ValidationException("Gagal menyimpan file: " + e.getMessage());
        }
        // dokumen lama dengan jenis yang sama diganti
        dokumenRepo.findByJenis(p.getId(), jenis).ifPresent(lama -> dokumenRepo.delete(lama.getId()));
        Dokumen d = new Dokumen(p.getId(), jenis, file.getName(), tujuan.toString(), file.length());
        return dokumenRepo.save(d);
    }

    public void hapus(Pendaftaran p, Dokumen d) {
        if (!p.bisaDiubah()) throw new ValidationException("Dokumen tidak dapat dihapus saat pendaftaran diproses.");
        dokumenRepo.delete(d.getId());
        try {
            Files.deleteIfExists(Paths.get(d.getPathFile()));
        } catch (IOException ignored) {
            // file fisik gagal dihapus tidak menghalangi penghapusan data
        }
    }

    /** Admin memverifikasi satu dokumen, lalu status pendaftaran dievaluasi ulang. */
    public void verifikasi(Admin admin, Pendaftaran p, Dokumen d, boolean valid, String catatan) {
        if (!valid && (catatan == null || catatan.isBlank()))
            throw new ValidationException("Alasan penolakan wajib diisi.");
        admin.verifikasi(d, valid, catatan);
        dokumenRepo.save(d);
        evaluasiStatus(p);
    }

    private void evaluasiStatus(Pendaftaran p) {
        if (p.getStatus() != StatusPendaftaran.DIAJUKAN && p.getStatus() != StatusPendaftaran.TERVERIFIKASI
                && p.getStatus() != StatusPendaftaran.PERBAIKAN) {
            return;
        }
        List<Dokumen> semua = dokumenRepo.findByPendaftaran(p.getId());
        List<Dokumen> ditolak = semua.stream()
                .filter(x -> x.getStatusVerifikasi() == StatusVerifikasi.DITOLAK).toList();
        boolean wajibValid = java.util.Arrays.stream(JenisDokumen.values())
                .filter(JenisDokumen::isWajib)
                .allMatch(j -> semua.stream().anyMatch(x -> x.getJenis() == j
                        && x.getStatusVerifikasi() == StatusVerifikasi.VALID));

        if (!ditolak.isEmpty()) {
            p.mintaPerbaikan("Perbaiki dokumen: " + ditolak.stream()
                    .map(x -> x.getJenis().getLabel() + " (" + x.getCatatan() + ")")
                    .collect(Collectors.joining("; ")));
        } else if (wajibValid) {
            p.tandaiTerverifikasi();
        } else {
            p.setStatus(StatusPendaftaran.DIAJUKAN);
        }
        pendaftaranRepo.save(p);
    }
}
