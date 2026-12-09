package id.ac.ust.pmb.dao;

import com.mongodb.client.model.Sorts;
import id.ac.ust.pmb.model.ProgramStudi;
import org.bson.Document;

import java.util.List;

/** Akses collection "programStudi". */
public class ProgramStudiRepository extends AbstractRepository<ProgramStudi> {

    public ProgramStudiRepository() {
        super("programStudi");
    }

    @Override
    protected ProgramStudi toEntity(Document d) {
        return ProgramStudi.fromDocument(d);
    }

    /** Method overriding: data prodi selalu diurutkan per fakultas lalu nama. */
    @Override
    public List<ProgramStudi> findAll() {
        return findMany(new Document(), Sorts.ascending("fakultas", "nama"));
    }
}
