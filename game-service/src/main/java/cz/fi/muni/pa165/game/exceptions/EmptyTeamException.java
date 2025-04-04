package cz.fi.muni.pa165.game.exceptions;

public class EmptyTeamException extends RuntimeException {
    public EmptyTeamException(String message) {
        super(message);
    }
}
