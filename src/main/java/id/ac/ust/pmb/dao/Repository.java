package id.ac.ust.pmb.dao;

import org.bson.types.ObjectId;

import java.util.List;
import java.util.Optional;

/**
 * ABSTRACTION (interface generik): operasi CRUD standar untuk semua entitas.
 */
public interface Repository<T> {

    T save(T entity);                       // Create & Update

    Optional<T> findById(ObjectId id);      // Read (satu)

    List<T> findAll();                      // Read (semua)

    boolean delete(ObjectId id);            // Delete

    long count();
}
