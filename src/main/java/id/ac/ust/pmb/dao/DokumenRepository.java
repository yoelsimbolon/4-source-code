package id.ac.ust.pmb.dao;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import id.ac.ust.pmb.model.Dokumen;
import id.ac.ust.pmb.model.JenisDokumen;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.List;
import java.util.Optional;

/** Akses collection "dokumen". */
public class DokumenRepository extends AbstractRepository<Dokumen> {

    public DokumenRepository() {
        super("dokumen");
    }

    @Override
    protected Dokumen toEntity(Document d) {
        return Dokumen.fromDocument(d);
    }

    public List<Dokumen> findByPendaftaran(ObjectId pendaftaranId) {
        return findMany(Filters.eq("pendaftaranId", pendaftaranId), Sorts.ascending("jenis"));
    }

    public Optional<Dokumen> findByJenis(ObjectId pendaftaranId, JenisDokumen jenis) {
        return findOne(Filters.and(Filters.eq("pendaftaranId", pendaftaranId), Filters.eq("jenis", jenis.name())));
    }

    public long deleteByPendaftaran(ObjectId pendaftaranId) {
        return collection.deleteMany(Filters.eq("pendaftaranId", pendaftaranId)).getDeletedCount();
    }
}
