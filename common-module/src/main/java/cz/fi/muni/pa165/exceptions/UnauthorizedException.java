package cz.fi.muni.pa165.exceptions;

/**
 * Thrown when a user is not authorized to perform the requested operation.
 */
public class UnauthorizedException extends AbstractBusinessException {

    public UnauthorizedException(String message) {
        super(message);
    }
}