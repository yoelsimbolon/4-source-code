package id.ac.ust.pmb.service;

import java.util.List;

/** Exception khusus (INHERITANCE dari RuntimeException) untuk kesalahan input. */
public class ValidationException extends RuntimeException {

    private final List<String> errors;

    public ValidationException(List<String> errors) {
        super(String.join("\n", errors));
        this.errors = List.copyOf(errors);
    }

    public ValidationException(String error) {
        this(List.of(error));
    }

    public List<String> getErrors() { return errors; }
}
