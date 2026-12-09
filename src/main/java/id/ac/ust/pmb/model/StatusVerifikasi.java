package id.ac.ust.pmb.model;

public enum StatusVerifikasi {
    MENUNGGU("Menunggu"), VALID("Valid"), DITOLAK("Ditolak");

    private final String label;

    StatusVerifikasi(String label) { this.label = label; }

    public String getLabel() { return label; }

    @Override
    public String toString() { return label; }
}
