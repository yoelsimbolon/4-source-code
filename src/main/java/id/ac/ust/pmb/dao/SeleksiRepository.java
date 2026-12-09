package id.ac.ust.pmb.dao;

import com.mongodb.client.model.Filters;
import id.ac.ust.pmb.model.Seleksi;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.Optional;

/** Akses collection "seleksi". */
public class SeleksiRepository extends AbstractRepository<Seleksi> {

    public SeleksiRepository() {
        super("seleksi");
    }

    @Override
    protected Seleksi toEntity(Document d) {
        return Seleksi.fromDocument(d);
    }

    public Optional<Seleksi> findByPendaftaran(ObjectId pendaftaranId) {
        return findOne(Filters.eq("pendaftaranId", pendaftaranId));
    }

    public long deleteByPendaftaran(ObjectId pendaftaranId) {
        return collection.deleteMany(Filters.eq("pendaftaranId", pendaftaranId)).getDeletedCount();
    }
}
