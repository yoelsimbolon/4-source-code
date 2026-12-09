package id.ac.ust.pmb.model;

public enum KategoriPengumuman {
    UMUM("Umum"), JADWAL("Jadwal"), SELEKSI("Hasil Seleksi");

    private final String label;

    KategoriPengumuman(String label) { this.label = label; }

    public String getLabel() { return label; }

    @Override
    public String toString() { return label; }
}
