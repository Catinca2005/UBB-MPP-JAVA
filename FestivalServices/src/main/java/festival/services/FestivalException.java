package festival.services;

/**
 * Custom exception for handling festival business logic errors across the network.
 */
public class FestivalException extends Exception {
    public FestivalException() { }

    public FestivalException(String message) {
        super(message);
    }

    public FestivalException(String message, Throwable cause) {
        super(message, cause);
    }
}