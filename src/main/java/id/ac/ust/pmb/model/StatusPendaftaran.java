package id.ac.ust.pmb.model;

public enum StatusPendaftaran {
    DRAFT("Draft"),
    DIAJUKAN("Menunggu Verifikasi"),
    PERBAIKAN("Perlu Perbaikan"),
    TERVERIFIKASI("Terverifikasi"),
    LULUS("Lulus Seleksi"),
    TIDAK_LULUS("Tidak Lulus");

    private final String label;

    StatusPendaftaran(String label) { this.label = label; }

    public String getLabel() { return label; }

    @Override
    public String toString() { return label; }
}
