package id.ac.ust.pmb.model.penilaian;

import id.ac.ust.pmb.model.Seleksi;

/** Jalur reguler: 60% tes tertulis + 40% rapor. */
public class PenilaianReguler implements KriteriaPenilaian {

    @Override
    public double hitung(Seleksi s) {
        return 0.6 * s.getNilaiTes() + 0.4 * s.getNilaiRapor();
    }

    @Override
    public String getDeskripsi() {
        return "Reguler: 60% Tes + 40% Rapor";
    }
}
