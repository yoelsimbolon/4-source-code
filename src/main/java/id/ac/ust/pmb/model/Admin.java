package id.ac.ust.pmb.model;

import org.bson.Document;

/**
 * INHERITANCE: Admin (panitia PMB) adalah turunan User dengan atribut tambahan.
 */
public class Admin extends User {

    private String namaAdmin;
    private String jabatan;

    public Admin() {
        super(Role.ADMIN);
    }

    public Admin(String username, String email, String passwordHash, String namaAdmin, String jabatan) {
        super(username, email, passwordHash, Role.ADMIN);
        this.namaAdmin = namaAdmin;
        this.jabatan = jabatan;
    }

    @Override
    public String getDashboardView() {
        return "adm_dashboard";
    }

    @Override
    public String getRoleLabel() {
        return "Panitia PMB - " + (jabatan == null ? "Admin" : jabatan);
    }

    @Override
    public String getNamaTampilan() {
        return namaAdmin == null ? getUsername() : namaAdmin;
    }

    /** Method overriding: dokumen admin punya field tambahan. */
    @Override
    public Document toDocument() {
        return super.toDocument()
                .append("namaAdmin", namaAdmin)
                .append("jabatan", jabatan);
    }

    @Override
    public void fillFromDocument(Document d) {
        super.fillFromDocument(d);
        this.namaAdmin = d.getString("namaAdmin");
        this.jabatan = d.getString("jabatan");
    }

    /** Perilaku khusus admin: memverifikasi satu dokumen. */
    public void verifikasi(Dokumen dokumen, boolean valid, String catatan) {
        if (valid) {
            dokumen.setujui(getNamaTampilan());
        } else {
            dokumen.tolak(catatan, getNamaTampilan());
        }
    }

    public String getNamaAdmin() { return namaAdmin; }
    public void setNamaAdmin(String namaAdmin) { this.namaAdmin = namaAdmin; }
    public String getJabatan() { return jabatan; }
    public void setJabatan(String jabatan) { this.jabatan = jabatan; }
}
