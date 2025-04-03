package cz.fi.muni.pa165.finance.exceptions;

import org.jetbrains.annotations.NotNull;

public class EntityNotFoundException extends RuntimeException {
    public EntityNotFoundException(String message) {
        super(message);
    }
}
