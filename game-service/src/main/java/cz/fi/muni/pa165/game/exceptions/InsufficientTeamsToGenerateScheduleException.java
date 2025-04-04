package cz.fi.muni.pa165.game.exceptions;

public class InsufficientTeamsToGenerateScheduleException extends RuntimeException {
    public InsufficientTeamsToGenerateScheduleException(String message) {
        super(message);
    }
}
