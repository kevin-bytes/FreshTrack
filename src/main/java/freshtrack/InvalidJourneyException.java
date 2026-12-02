package freshtrack;

/**
 * Thrown when a journey, leg or simulation is set up with invalid data
 * (empty journey, non-positive hours, missing produce, and so on).
 * Unchecked, so existing code that builds legs or runs simulations
 * does not have to change.
 */
public class InvalidJourneyException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InvalidJourneyException(String message) {
        super(message);
    }

    public InvalidJourneyException(String message, Throwable cause) {
        super(message, cause);
    }
}
