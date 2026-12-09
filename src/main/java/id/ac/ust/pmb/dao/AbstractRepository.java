package id.ac.ust.pmb.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import id.ac.ust.pmb.config.DatabaseConnection;
import id.ac.ust.pmb.model.BaseEntity;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * ABSTRACTION + INHERITANCE: implementasi CRUD umum. Subclass cukup menentukan
 * nama collection dan cara mengubah Document menjadi objek (toEntity).
 */
public abstract class AbstractRepository<T extends BaseEntity> implements Repository<T> {

    protected final MongoCollection<Document> collection;

    protected AbstractRepository(String namaCollection) {
        this.collection = DatabaseConnection.getInstance().getDatabase().getCollection(namaCollection);
    }

    /** Setiap repository wajib tahu cara membentuk objeknya sendiri. */
    protected abstract T toEntity(Document doc);

    @Override
    public T save(T entity) {
        Document doc = entity.toDocument();
        if (entity.getId() == null) {
            collection.insertOne(doc);                 // CREATE
            entity.setId(doc.getObjectId("_id"));      // ObjectId dibuat otomatis
        } else {
            collection.replaceOne(Filters.eq("_id", entity.getId()), doc);   // UPDATE
        }
        return entity;
    }

    @Override
    public Optional<T> findById(ObjectId id) {
        if (id == null) return Optional.empty();
        Document d = collection.find(Filters.eq("_id", id)).first();     // READ
        return Optional.ofNullable(d).map(this::toEntity);
    }

    @Override
    public List<T> findAll() {
        return findMany(new Document(), null);
    }

    @Override
    public boolean delete(ObjectId id) {
        return collection.deleteOne(Filters.eq("_id", id)).getDeletedCount() > 0;   // DELETE
    }

    @Override
    public long count() {
        return collection.countDocuments();
    }

    public long count(Bson filter) {
        return collection.countDocuments(filter);
    }

    protected List<T> findMany(Bson filter, Bson sort) {
        List<T> hasil = new ArrayList<>();
        var cursor = collection.find(filter);
        if (sort != null) cursor = cursor.sort(sort);
        for (Document d : cursor) {
            hasil.add(toEntity(d));
        }
        return hasil;
    }

    protected Optional<T> findOne(Bson filter) {
        return Optional.ofNullable(collection.find(filter).first()).map(this::toEntity);
    }
}
