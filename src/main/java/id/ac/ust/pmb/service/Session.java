package id.ac.ust.pmb.service;

import id.ac.ust.pmb.model.Admin;
import id.ac.ust.pmb.model.CalonMahasiswa;
import id.ac.ust.pmb.model.User;
import org.bson.types.ObjectId;

/** Menyimpan pengguna yang sedang login (Singleton). */
public final class Session {

    private static final Session INSTANCE = new Session();

    private User currentUser;
    private ObjectId selectedPendaftaranId;   // dipakai admin saat membuka detail

    private Session() { }

    public static Session get() { return INSTANCE; }

    public User getUser() { return currentUser; }
    public void setUser(User user) { this.currentUser = user; }

    public CalonMahasiswa getCalonMahasiswa() {
        if (currentUser instanceof CalonMahasiswa cm) return cm;
        throw new IllegalStateException("Pengguna bukan calon mahasiswa.");
    }

    public Admin getAdmin() {
        if (currentUser instanceof Admin a) return a;
        throw new IllegalStateException("Pengguna bukan admin.");
    }

    public ObjectId getSelectedPendaftaranId() { return selectedPendaftaranId; }
    public void setSelectedPendaftaranId(ObjectId id) { this.selectedPendaftaranId = id; }

    public void clear() {
        currentUser = null;
        selectedPendaftaranId = null;
    }
}
