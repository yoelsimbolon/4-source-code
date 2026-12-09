package id.ac.ust.pmb.service;

import id.ac.ust.pmb.dao.BiodataRepository;
import id.ac.ust.pmb.dao.DokumenRepository;
import id.ac.ust.pmb.dao.PendaftaranRepository;
import id.ac.ust.pmb.dao.PengumumanRepository;
import id.ac.ust.pmb.dao.ProgramStudiRepository;
import id.ac.ust.pmb.dao.SeleksiRepository;
import id.ac.ust.pmb.dao.UserRepository;
import id.ac.ust.pmb.model.Admin;
import id.ac.ust.pmb.model.Biodata;
import id.ac.ust.pmb.model.CalonMahasiswa;
import id.ac.ust.pmb.model.Dokumen;
import id.ac.ust.pmb.model.JalurMasuk;
import id.ac.ust.pmb.model.JenisDokumen;
import id.ac.ust.pmb.model.KategoriPengumuman;
import id.ac.ust.pmb.model.Pendaftaran;
import id.ac.ust.pmb.model.Pengumuman;
import id.ac.ust.pmb.model.ProgramStudi;
import id.ac.ust.pmb.model.Role;
import id.ac.ust.pmb.model.Seleksi;
import id.ac.ust.pmb.model.StatusPendaftaran;
import id.ac.ust.pmb.util.PasswordUtil;

import java.time.LocalDate;
import java.util.List;

/**
 * Mengisi data awal & DATA SIMULASI (bukan data pribadi asli) saat database masih kosong.
 * Akun admin: admin / admin123  |  Akun calon mahasiswa demo: maria / password123
 */
public class DataSeeder {

    private final ProgramStudiRepository prodiRepo = new ProgramStudiRepository();
    private final UserRepository userRepo = new UserRepository();
    private final BiodataRepository biodataRepo = new BiodataRepository();
    private final PendaftaranRepository pendaftaranRepo = new PendaftaranRepository();
    private final DokumenRepository dokumenRepo = new DokumenRepository();
    private final SeleksiRepository seleksiRepo = new SeleksiRepository();
    private final PengumumanRepository pengumumanRepo = new PengumumanRepository();

    public void seedJikaKosong() {
        if (prodiRepo.count() == 0) seedProdi();
        if (userRepo.countByRole(Role.ADMIN) == 0) {
            userRepo.save(new Admin("admin", "admin@pmb.ust.ac.id", PasswordUtil.hash("admin123"),
                    "Panitia PMB", "Ketua Panitia"));
        }
        if (pengumumanRepo.count() == 0) seedPengumuman();
        if (userRepo.countByRole(Role.CALON_MAHASISWA) == 0) seedPendaftarSimulasi();
    }

    private void seedProdi() {
        List.of(
                new ProgramStudi("TI", "Teknik Informatika", "Fakultas Ilmu Komputer", "S1", 120, "Baik Sekali"),
                new ProgramStudi("SI", "Sistem Informasi", "Fakultas Ilmu Komputer", "S1", 100, "Baik Sekali"),
                new ProgramStudi("TS", "Teknik Sipil", "Fakultas Teknik", "S1", 80, "Baik Sekali"),
                new ProgramStudi("AR", "Arsitektur", "Fakultas Teknik", "S1", 60, "Baik"),
                new ProgramStudi("MN", "Manajemen", "Fakultas Ekonomi dan Bisnis", "S1", 150, "Unggul"),
                new ProgramStudi("AK", "Akuntansi", "Fakultas Ekonomi dan Bisnis", "S1", 120, "Baik Sekali"),
                new ProgramStudi("HK", "Ilmu Hukum", "Fakultas Hukum", "S1", 120, "Baik Sekali"),
                new ProgramStudi("AG", "Agroteknologi", "Fakultas Pertanian", "S1", 60, "Baik"),
                new ProgramStudi("PBI", "Pendidikan Bahasa Inggris", "Fakultas Keguruan dan Ilmu Pendidikan", "S1", 80, "Baik Sekali"),
                new ProgramStudi("PMAT", "Pendidikan Matematika", "Fakultas Keguruan dan Ilmu Pendidikan", "S1", 60, "Baik")
        ).forEach(prodiRepo::save);
    }

    private void seedPengumuman() {
        pengumumanRepo.save(new Pengumuman("Pendaftaran Gelombang 1 Dibuka",
                "Pendaftaran mahasiswa baru Gelombang 1 dibuka mulai 1 Januari hingga 31 Maret. "
                        + "Lengkapi biodata, pilih program studi, dan unggah dokumen persyaratan.",
                KategoriPengumuman.JADWAL, "Panitia PMB"));
        pengumumanRepo.save(new Pengumuman("Jadwal Tes Tertulis Jalur Reguler",
                "Tes tertulis dilaksanakan secara luring di Kampus Unika Santo Thomas pada 12 April pukul 08.00 WIB. "
                        + "Peserta wajib membawa kartu peserta dan KTP/Kartu Pelajar.",
                KategoriPengumuman.JADWAL, "Panitia PMB"));
        pengumumanRepo.save(new Pengumuman("Ketentuan Dokumen Persyaratan",
                "Dokumen diunggah dalam format PDF/JPG/PNG dengan ukuran maksimal 2 MB per file.",
                KategoriPengumuman.UMUM, "Panitia PMB"));
    }

    /** Data fiktif untuk demonstrasi. */
    private void seedPendaftarSimulasi() {
        List<ProgramStudi> prodi = prodiRepo.findAll();
        Object[][] data = {
                {"maria", "Maria Sihombing", "P", "SMA Santo Thomas 1 Medan", JalurMasuk.REGULER, StatusPendaftaran.DIAJUKAN, 0},
                {"yohanes", "Yohanes Sitorus", "L", "SMA Negeri 1 Medan", JalurMasuk.REGULER, StatusPendaftaran.TERVERIFIKASI, 1},
                {"grace", "Grace Simanjuntak", "P", "SMA Methodist 2 Medan", JalurMasuk.PRESTASI, StatusPendaftaran.LULUS, 4},
                {"kevin", "Kevin Tarigan", "L", "SMK Negeri 2 Medan", JalurMasuk.REGULER, StatusPendaftaran.PERBAIKAN, 2},
                {"agnes", "Agnes Manurung", "P", "SMA Cahaya Medan", JalurMasuk.BEASISWA, StatusPendaftaran.TERVERIFIKASI, 5},
                {"daniel", "Daniel Purba", "L", "SMA Negeri 4 Pematangsiantar", JalurMasuk.REGULER, StatusPendaftaran.TIDAK_LULUS, 6},
                {"theresia", "Theresia Ginting", "P", "SMA Santa Maria Kabanjahe", JalurMasuk.PRESTASI, StatusPendaftaran.DIAJUKAN, 3},
                {"fransiskus", "Fransiskus Nainggolan", "L", "SMA Budi Murni 2 Medan", JalurMasuk.REGULER, StatusPendaftaran.DRAFT, 0},
        };
        int i = 0;
        for (Object[] r : data) {
            i++;
            CalonMahasiswa cm = new CalonMahasiswa((String) r[0], r[0] + "@contoh.id", PasswordUtil.hash("password123"));
            userRepo.save(cm);

            Biodata b = new Biodata(cm.getId(), (String) r[1]);
            b.setNik("12710100000000" + String.format("%02d", i));   // NIK fiktif
            b.setTempatLahir("Medan");
            b.setTanggalLahir(LocalDate.of(2008, (i % 12) + 1, 10 + i));
            b.setJenisKelamin("L".equals(r[2]) ? "Laki-laki" : "Perempuan");
            b.setAgama("Katolik");
            b.setAlamat("Jl. Contoh No. " + (10 + i));
            b.setKota("Medan");
            b.setNoHp("08120000000" + i);
            b.setAsalSekolah((String) r[3]);
            b.setJurusanSekolah("IPA");
            b.setTahunLulus(LocalDate.now().getYear());
            b.setNamaOrangTua("Orang Tua " + r[1]);
            biodataRepo.save(b);

            Pendaftaran p = new Pendaftaran(cm.getId());
            p.setPilihan1Id(prodi.get((Integer) r[6] % prodi.size()).getId());
            p.setPilihan2Id(prodi.get(((Integer) r[6] + 1) % prodi.size()).getId());
            p.setJalur((JalurMasuk) r[4]);
            StatusPendaftaran status = (StatusPendaftaran) r[5];
            if (status != StatusPendaftaran.DRAFT) p.ajukan();
            p.setStatus(status);
            if (status == StatusPendaftaran.PERBAIKAN) p.setCatatan("Perbaiki dokumen: Ijazah / SKL (file buram)");
            pendaftaranRepo.save(p);

            if (status == StatusPendaftaran.DRAFT) continue;
            for (JenisDokumen j : JenisDokumen.values()) {
                if (!j.isWajib()) continue;
                Dokumen d = new Dokumen(p.getId(), j, j.name().toLowerCase() + ".pdf",
                        "uploads/" + p.getNoPendaftaran() + "/" + j.name().toLowerCase() + ".pdf", 350_000);
                if (status == StatusPendaftaran.PERBAIKAN && j == JenisDokumen.IJAZAH) d.tolak("File buram", "Panitia PMB");
                else if (status != StatusPendaftaran.DIAJUKAN) d.setujui("Panitia PMB");
                dokumenRepo.save(d);
            }
            if (status == StatusPendaftaran.LULUS || status == StatusPendaftaran.TIDAK_LULUS
                    || "agnes".equals(r[0])) {
                Seleksi s = new Seleksi(p.getId());
                boolean lulus = status != StatusPendaftaran.TIDAK_LULUS;
                s.setNilaiTes(lulus ? 85 : 55);
                s.setNilaiRapor(lulus ? 88 : 62);
                s.setNilaiWawancara(lulus ? 82 : 60);
                s.hitungNilaiAkhir(p.getJalur());
                if (status != StatusPendaftaran.TERVERIFIKASI) s.publikasikan();
                if (s.getHasil() == id.ac.ust.pmb.model.HasilSeleksi.LULUS) s.setProdiDiterimaId(p.getPilihan1Id());
                seleksiRepo.save(s);
            }
        }
    }
}
