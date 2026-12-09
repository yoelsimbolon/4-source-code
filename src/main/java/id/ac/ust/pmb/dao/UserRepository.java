package id.ac.ust.pmb.dao;

import com.mongodb.client.model.Filters;
import id.ac.ust.pmb.model.Admin;
import id.ac.ust.pmb.model.CalonMahasiswa;
import id.ac.ust.pmb.model.Role;
import id.ac.ust.pmb.model.User;
import org.bson.Document;

import java.util.Optional;

/** Akses collection "users". */
public class UserRepository extends AbstractRepository<User> {

    public UserRepository() {
        super("users");
    }

    /**
     * POLYMORPHISM: satu method mengembalikan tipe User, namun objek sebenarnya
     * bisa CalonMahasiswa atau Admin tergantung field "role".
     */
    @Override
    protected User toEntity(Document d) {
        Role role = Role.valueOf(d.getString("role"));
        User user = (role == Role.ADMIN) ? new Admin() : new CalonMahasiswa();
        user.fillFromDocument(d);
        return user;
    }

    public Optional<User> findByUsername(String username) {
        return findOne(Filters.eq("username", username.trim().toLowerCase()));
    }

    public boolean existsUsername(String username) {
        return count(Filters.eq("username", username.trim().toLowerCase())) > 0;
    }

    public boolean existsEmail(String email) {
        return count(Filters.eq("email", email.trim().toLowerCase())) > 0;
    }

    public long countByRole(Role role) {
        return count(Filters.eq("role", role.name()));
    }
}
