package id.ac.ust.pmb.model.penilaian;

import id.ac.ust.pmb.model.HasilSeleksi;
import id.ac.ust.pmb.model.Seleksi;

/**
 * ABSTRACTION: kontrak cara menghitung nilai akhir seleksi.
 * Setiap jalur masuk punya implementasi berbeda (POLYMORPHISM).
 */
public interface KriteriaPenilaian {

    double BATAS_LULUS = 70.0;
    double BATAS_CADANGAN = 60.0;

    double hitung(Seleksi s);

    String getDeskripsi();

    default HasilSeleksi tentukanHasil(double nilaiAkhir) {
        if (nilaiAkhir >= BATAS_LULUS) return HasilSeleksi.LULUS;
        if (nilaiAkhir >= BATAS_CADANGAN) return HasilSeleksi.CADANGAN;
        return HasilSeleksi.TIDAK_LULUS;
    }
}
