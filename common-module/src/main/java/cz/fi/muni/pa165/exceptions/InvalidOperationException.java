package cz.fi.muni.pa165.exceptions;

/**
 * Thrown when a requested operation is invalid or not allowed in the current context.
 */
public class InvalidOperationException extends AbstractBusinessException {
    public InvalidOperationException(String message) {
        super(message);
    }
}