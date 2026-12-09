package id.ac.ust.pmb.dao;

import com.mongodb.client.model.Filters;
import id.ac.ust.pmb.model.Biodata;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.Optional;

/** Akses collection "calonMahasiswa" (biodata). */
public class BiodataRepository extends AbstractRepository<Biodata> {

    public BiodataRepository() {
        super("calonMahasiswa");
    }

    @Override
    protected Biodata toEntity(Document d) {
        return Biodata.fromDocument(d);
    }

    public Optional<Biodata> findByUserId(ObjectId userId) {
        return findOne(Filters.eq("userId", userId));
    }
}
