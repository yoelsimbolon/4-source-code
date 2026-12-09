package id.ac.ust.pmb.model.penilaian;

import id.ac.ust.pmb.model.JalurMasuk;

/** Memilih objek KriteriaPenilaian yang tepat untuk tiap jalur masuk. */
public final class PenilaianFactory {

    private PenilaianFactory() { }

    public static KriteriaPenilaian untukJalur(JalurMasuk jalur) {
        return switch (jalur) {
            case PRESTASI -> new PenilaianPrestasi();
            case BEASISWA -> new PenilaianBeasiswa();
            default -> new PenilaianReguler();
        };
    }
}
