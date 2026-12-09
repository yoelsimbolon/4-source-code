package id.ac.ust.pmb.dao;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import id.ac.ust.pmb.model.Pengumuman;
import org.bson.Document;

import java.util.List;

/** Akses collection "pengumuman". */
public class PengumumanRepository extends AbstractRepository<Pengumuman> {

    public PengumumanRepository() {
        super("pengumuman");
    }

    @Override
    protected Pengumuman toEntity(Document d) {
        return Pengumuman.fromDocument(d);
    }

    @Override
    public List<Pengumuman> findAll() {
        return findMany(new Document(), Sorts.descending("tanggalTerbit"));
    }

    public List<Pengumuman> findAktif() {
        return findMany(Filters.eq("aktif", true), Sorts.descending("tanggalTerbit"));
    }
}
