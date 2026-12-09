package id.ac.ust.pmb.dao;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import id.ac.ust.pmb.model.Pendaftaran;
import id.ac.ust.pmb.model.StatusPendaftaran;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.List;
import java.util.Optional;

/** Akses collection "pendaftaran". */
public class PendaftaranRepository extends AbstractRepository<Pendaftaran> {

    public PendaftaranRepository() {
        super("pendaftaran");
    }

    @Override
    protected Pendaftaran toEntity(Document d) {
        return Pendaftaran.fromDocument(d);
    }

    @Override
    public List<Pendaftaran> findAll() {
        return findMany(new Document(), Sorts.descending("createdAt"));
    }

    public Optional<Pendaftaran> findByCalonMahasiswa(ObjectId userId) {
        return findOne(Filters.eq("calonMahasiswaId", userId));
    }

    public List<Pendaftaran> findByStatus(StatusPendaftaran status) {
        return findMany(Filters.eq("status", status.name()), Sorts.ascending("tanggalSubmit"));
    }

    public long countByStatus(StatusPendaftaran status) {
        return count(Filters.eq("status", status.name()));
    }

    public long countByProdi(ObjectId prodiId) {
        return count(Filters.and(Filters.eq("pilihan1Id", prodiId), Filters.ne("status", StatusPendaftaran.DRAFT.name())));
    }
}
