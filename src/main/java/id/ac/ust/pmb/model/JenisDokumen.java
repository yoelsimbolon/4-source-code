package id.ac.ust.pmb.model;

public enum JenisDokumen {
    PAS_FOTO("Pas Foto 3x4", true),
    KTP("KTP / Kartu Pelajar", true),
    KARTU_KELUARGA("Kartu Keluarga", true),
    IJAZAH("Ijazah / SKL", true),
    RAPOR("Rapor Semester 1-5", true),
    SERTIFIKAT("Sertifikat Prestasi", false);

    private final String label;
    private final boolean wajib;

    JenisDokumen(String label, boolean wajib) {
        this.label = label;
        this.wajib = wajib;
    }

    public String getLabel() { return label; }
    public boolean isWajib() { return wajib; }

    @Override
    public String toString() { return label; }
}
