package festival.network.utils;

/**
 * Custom exception to handle networking-level errors on the server side.
 */
public class ServerException extends Exception {
    public ServerException(String message) {
        super(message);
    }

    public ServerException(String message, Throwable cause) {
        super(message, cause);
    }
}