package id.ac.ust.pmb.model;

public enum HasilSeleksi {
    BELUM("Belum Ditentukan"), LULUS("Lulus"), CADANGAN("Cadangan"), TIDAK_LULUS("Tidak Lulus");

    private final String label;

    HasilSeleksi(String label) { this.label = label; }

    public String getLabel() { return label; }

    @Override
    public String toString() { return label; }
}
