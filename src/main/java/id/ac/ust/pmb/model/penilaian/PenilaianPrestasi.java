package id.ac.ust.pmb.model.penilaian;

import id.ac.ust.pmb.model.Seleksi;

/** Jalur prestasi: 70% rapor + 30% wawancara (tanpa tes tertulis). */
public class PenilaianPrestasi implements KriteriaPenilaian {

    @Override
    public double hitung(Seleksi s) {
        return 0.7 * s.getNilaiRapor() + 0.3 * s.getNilaiWawancara();
    }

    @Override
    public String getDeskripsi() {
        return "Prestasi: 70% Rapor + 30% Wawancara";
    }
}
