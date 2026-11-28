/**
 * Signals that a castle configuration file is missing or malformed.
 */
public class InvalidCastleFileException extends Exception {
    private static final long serialVersionUID = 1L;

    /**
     * @param message the reason the file is invalid
     */
    public InvalidCastleFileException(String message) {
        super(message);
    }
}
