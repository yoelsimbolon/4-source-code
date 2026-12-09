package id.ac.ust.pmb.service;

import id.ac.ust.pmb.model.JalurMasuk;
import id.ac.ust.pmb.model.StatusPendaftaran;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Rekapitulasi data pendaftaran untuk dashboard & laporan. */
public class LaporanService {

    public Map<StatusPendaftaran, Long> rekapStatus(List<PendaftarView> data) {
        Map<StatusPendaftaran, Long> m = new EnumMap<>(StatusPendaftaran.class);
        for (StatusPendaftaran s : StatusPendaftaran.values()) m.put(s, 0L);
        data.forEach(v -> m.merge(v.getPendaftaran().getStatus(), 1L, Long::sum));
        return m;
    }

    public Map<String, Long> rekapProdi(List<PendaftarView> data) {
        Map<String, Long> m = new TreeMap<>();
        data.stream().filter(v -> v.getPendaftaran().getPilihan1() != null)
                .forEach(v -> m.merge(v.getPendaftaran().getPilihan1().getNama(), 1L, Long::sum));
        return m;
    }

    public Map<JalurMasuk, Long> rekapJalur(List<PendaftarView> data) {
        Map<JalurMasuk, Long> m = new EnumMap<>(JalurMasuk.class);
        for (JalurMasuk j : JalurMasuk.values()) m.put(j, 0L);
        data.forEach(v -> m.merge(v.getPendaftaran().getJalur(), 1L, Long::sum));
        return m;
    }

    public void exportCsv(List<PendaftarView> data, File file) throws IOException {
        try (PrintWriter w = new PrintWriter(file, StandardCharsets.UTF_8)) {
            w.println("No Pendaftaran;Nama;Email;Asal Sekolah;Prodi Pilihan 1;Prodi Pilihan 2;Jalur;Status;Tanggal Submit;Nilai Akhir;Hasil");
            for (PendaftarView v : data) {
                w.println(String.join(";", v.getNoPendaftaran(), v.getNama(), v.getEmail(), v.getAsalSekolah(),
                        v.getProdi1(), v.getProdi2(), v.getJalur(), v.getStatus(), v.getTanggal(),
                        v.getNilaiAkhir(), v.getHasil()));
            }
        }
    }
}
