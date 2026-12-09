package id.ac.ust.pmb.model.penilaian;

import id.ac.ust.pmb.model.HasilSeleksi;
import id.ac.ust.pmb.model.Seleksi;

/** Jalur beasiswa: 40% tes + 30% rapor + 30% wawancara, batas lulus lebih tinggi. */
public class PenilaianBeasiswa implements KriteriaPenilaian {

    private static final double BATAS_LULUS_BEASISWA = 80.0;

    @Override
    public double hitung(Seleksi s) {
        return 0.4 * s.getNilaiTes() + 0.3 * s.getNilaiRapor() + 0.3 * s.getNilaiWawancara();
    }

    @Override
    public String getDeskripsi() {
        return "Beasiswa: 40% Tes + 30% Rapor + 30% Wawancara (lulus >= 80)";
    }

    /** Method overriding terhadap default method di interface. */
    @Override
    public HasilSeleksi tentukanHasil(double nilaiAkhir) {
        if (nilaiAkhir >= BATAS_LULUS_BEASISWA) return HasilSeleksi.LULUS;
        if (nilaiAkhir >= BATAS_LULUS) return HasilSeleksi.CADANGAN;
        return HasilSeleksi.TIDAK_LULUS;
    }
}
