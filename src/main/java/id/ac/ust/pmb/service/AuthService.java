package id.ac.ust.pmb.service;

import id.ac.ust.pmb.dao.BiodataRepository;
import id.ac.ust.pmb.dao.UserRepository;
import id.ac.ust.pmb.model.Biodata;
import id.ac.ust.pmb.model.CalonMahasiswa;
import id.ac.ust.pmb.model.User;
import id.ac.ust.pmb.util.PasswordUtil;

import java.util.ArrayList;
import java.util.List;

/** Registrasi akun, login, dan logout. */
public class AuthService {

    private final UserRepository userRepo = new UserRepository();
    private final BiodataRepository biodataRepo = new BiodataRepository();

    public CalonMahasiswa register(String namaLengkap, String username, String email,
                                   String password, String konfirmasi) {
        List<String> err = new ArrayList<>();
        if (namaLengkap == null || namaLengkap.isBlank()) err.add("Nama lengkap wajib diisi.");
        if (password == null || password.length() < 6) err.add("Password minimal 6 karakter.");
        else if (!password.equals(konfirmasi)) err.add("Konfirmasi password tidak sama.");

        CalonMahasiswa cm = new CalonMahasiswa(username, email,
                password == null ? null : PasswordUtil.hash(password));
        err.addAll(cm.validate());
        if (err.isEmpty()) {
            if (userRepo.existsUsername(cm.getUsername())) err.add("Username sudah digunakan.");
            if (userRepo.existsEmail(cm.getEmail())) err.add("Email sudah terdaftar.");
        }
        if (!err.isEmpty()) throw new ValidationException(err);

        userRepo.save(cm);                                            // insert ke "users"
        Biodata b = new Biodata(cm.getId(), namaLengkap.trim());
        biodataRepo.save(b);                                          // insert ke "calonMahasiswa"
        cm.setBiodata(b);
        return cm;
    }

    public User login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new ValidationException("Username dan password wajib diisi.");
        }
        User user = userRepo.findByUsername(username)
                .filter(u -> PasswordUtil.verify(password, u.getPasswordHash()))
                .orElseThrow(() -> new ValidationException("Username atau password salah."));
        if (!user.isAktif()) throw new ValidationException("Akun dinonaktifkan. Hubungi panitia PMB.");

        if (user instanceof CalonMahasiswa cm) {
            biodataRepo.findByUserId(cm.getId()).ifPresent(cm::setBiodata);
        }
        Session.get().setUser(user);
        return user;
    }

    public void logout() {
        Session.get().clear();
    }
}
