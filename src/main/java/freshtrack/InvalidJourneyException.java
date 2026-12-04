package freshtrack;

public class InvalidJourneyException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InvalidJourneyException(String message) {
        super(message);
    }

    public InvalidJourneyException(String message, Throwable cause) {
        super(message, cause);
    }
}
