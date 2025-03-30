package cz.fi.muni.pa165.exceptions;

import lombok.extern.slf4j.Slf4j;

/**
 * Base class for all custom business logic exceptions.
 * Provides consistent logging and constructor flexibility.
 */
@Slf4j
public abstract class AbstractBusinessException extends RuntimeException {

    public AbstractBusinessException(String message) {
        super(message);
        log.warn("[{}] {}", getClass().getSimpleName(), message);
    }

    public AbstractBusinessException(String message, Throwable cause) {
        super(message, cause);
        log.warn("[{}] {} | Caused by: {}", getClass().getSimpleName(), message, cause.toString());
    }

    public AbstractBusinessException(Throwable cause) {
        super(cause);
        log.warn("[{}] Caused by: {}", getClass().getSimpleName(), cause.toString());
    }

    public AbstractBusinessException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
        log.warn("[{}] {} | Caused by: {}", getClass().getSimpleName(), message, cause.toString());
    }
}