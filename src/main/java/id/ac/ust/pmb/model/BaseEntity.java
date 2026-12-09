package id.ac.ust.pmb.model;

import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.Date;

/**
 * ABSTRACTION: kelas induk abstrak untuk semua entitas yang disimpan di MongoDB.
 * Setiap subclass WAJIB mengimplementasikan toDocument() dengan caranya sendiri.
 */
public abstract class BaseEntity {

    // ENCAPSULATION: atribut protected/private, diakses lewat getter-setter
    private ObjectId id;
    private Date createdAt;

    protected BaseEntity() {
        this.createdAt = new Date();
    }

    public ObjectId getId() { return id; }
    public void setId(ObjectId id) { this.id = id; }

    public String getIdHex() { return id == null ? "-" : id.toHexString(); }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    /** Mengubah objek Java menjadi dokumen BSON (dipakai saat insert/update). */
    public abstract Document toDocument();

    /** Field umum yang dimiliki semua dokumen. */
    protected Document baseDocument() {
        Document doc = new Document();
        if (id != null) {
            doc.append("_id", id);
        }
        doc.append("createdAt", createdAt);
        return doc;
    }

    /** Mengisi field umum dari dokumen hasil query. */
    public void fillBase(Document doc) {
        this.id = doc.getObjectId("_id");
        Date d = doc.getDate("createdAt");
        if (d != null) {
            this.createdAt = d;
        }
    }
}
