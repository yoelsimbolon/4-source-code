package id.ac.ust.pmb.model;

import java.util.List;

/**
 * ABSTRACTION (interface): kontrak bagi objek yang datanya bisa divalidasi.
 */
public interface Validatable {

    /** @return daftar pesan kesalahan; kosong berarti data valid. */
    List<String> validate();

    default boolean isValid() {
        return validate().isEmpty();
    }
}
