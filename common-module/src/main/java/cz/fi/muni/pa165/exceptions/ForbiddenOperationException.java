package cz.fi.muni.pa165.exceptions;

/**
 * Thrown when a user is authenticated but not allowed to perform the specific operation.
 */
public class ForbiddenOperationException extends AbstractBusinessException {

    public ForbiddenOperationException(String message) {
        super(message);
    }

    public ForbiddenOperationException(String message, Throwable cause) {
        super(message, cause);
    }

    public ForbiddenOperationException(Throwable cause) {
        super(cause);
    }

    public ForbiddenOperationException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}