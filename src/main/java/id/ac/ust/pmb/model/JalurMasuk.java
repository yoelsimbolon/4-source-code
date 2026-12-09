package id.ac.ust.pmb.model;

public enum JalurMasuk {
    REGULER("Reguler (Tes Tertulis)"),
    PRESTASI("Prestasi (Nilai Rapor)"),
    BEASISWA("Beasiswa");

    private final String label;

    JalurMasuk(String label) { this.label = label; }

    public String getLabel() { return label; }

    @Override
    public String toString() { return label; }
}
