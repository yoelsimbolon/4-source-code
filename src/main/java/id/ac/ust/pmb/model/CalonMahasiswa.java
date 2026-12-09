package id.ac.ust.pmb.model;

/**
 * INHERITANCE: CalonMahasiswa adalah turunan User.
 * COMPOSITION: memiliki objek Biodata (disimpan di collection "calonMahasiswa").
 */
public class CalonMahasiswa extends User {

    private Biodata biodata;

    public CalonMahasiswa() {
        super(Role.CALON_MAHASISWA);
    }

    public CalonMahasiswa(String username, String email, String passwordHash) {
        super(username, email, passwordHash, Role.CALON_MAHASISWA);
    }

    @Override
    public String getDashboardView() {
        return "mhs_dashboard";
    }

    @Override
    public String getRoleLabel() {
        return "Calon Mahasiswa";
    }

    @Override
    public String getNamaTampilan() {
        if (biodata != null && biodata.getNamaLengkap() != null && !biodata.getNamaLengkap().isBlank()) {
            return biodata.getNamaLengkap();
        }
        return getUsername();
    }

    public Biodata getBiodata() { return biodata; }
    public void setBiodata(Biodata biodata) { this.biodata = biodata; }
}
