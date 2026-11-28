/**
 * Signals that a player action violates a game rule.
 */
public class InvalidActionException extends Exception {
    private static final long serialVersionUID = 1L;

    /**
     * @param message the reason the action is invalid
     */
    public InvalidActionException(String message) {
        super(message);
    }
}
