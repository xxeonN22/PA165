package cz.fi.muni.pa165.exceptions;

/**
 * Thrown when a request is syntactically correct but semantically invalid (e.g. wrong format or logic).
 */
public class InvalidRequestException extends AbstractBusinessException {

    public InvalidRequestException(String message) {
        super(message);
    }

    public InvalidRequestException(String message, Throwable cause) {
        super(message, cause);
    }

    public InvalidRequestException(Throwable cause) {
        super(cause);
    }

    public InvalidRequestException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}