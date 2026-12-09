package id.ac.ust.pmb.model;

import org.bson.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * ABSTRACTION + INHERITANCE: kelas induk untuk semua pengguna (CalonMahasiswa, Admin).
 * Disimpan di collection "users".
 */
public abstract class User extends BaseEntity implements Validatable {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    // ENCAPSULATION: semua atribut private
    private String username;
    private String email;
    private String passwordHash;
    private final Role role;
    private boolean aktif = true;

    protected User(Role role) {
        super();
        this.role = role;
    }

    protected User(String username, String email, String passwordHash, Role role) {
        this(role);
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    // ---------- POLYMORPHISM: tiap subclass punya perilaku berbeda ----------

    /** Nama file FXML dashboard yang dituju setelah login. */
    public abstract String getDashboardView();

    /** Label peran untuk ditampilkan di UI. */
    public abstract String getRoleLabel();

    /** Nama yang ditampilkan di header aplikasi. */
    public abstract String getNamaTampilan();

    // ---------- getter & setter ----------
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username == null ? null : username.trim().toLowerCase(); }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email == null ? null : email.trim().toLowerCase(); }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public Role getRole() { return role; }

    public boolean isAktif() { return aktif; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }

    @Override
    public List<String> validate() {
        List<String> err = new ArrayList<>();
        if (username == null || username.length() < 4) err.add("Username minimal 4 karakter.");
        if (email == null || !EMAIL.matcher(email).matches()) err.add("Format email tidak valid.");
        if (passwordHash == null || passwordHash.isBlank()) err.add("Password belum diisi.");
        return err;
    }

    @Override
    public Document toDocument() {
        return baseDocument()
                .append("username", username)
                .append("email", email)
                .append("passwordHash", passwordHash)
                .append("role", role.name())
                .append("aktif", aktif);
    }

    /** Mengisi atribut umum User dari dokumen. Dipanggil oleh repository. */
    public void fillFromDocument(Document d) {
        fillBase(d);
        this.username = d.getString("username");
        this.email = d.getString("email");
        this.passwordHash = d.getString("passwordHash");
        this.aktif = d.getBoolean("aktif", true);
    }
}
