package festival.network.jsonprotocol;

/**
 * Represents a standard network response sent from the Server back to the Client.
 * It encapsulates the status of the operation and the requested data or error details (payload).
 */
public class Response {
    private ResponseType type;
    private Object payload;

    public Response() {
    }

    public ResponseType getType() {
        return type;
    }

    public void setType(ResponseType type) {
        this.type = type;
    }

    public Object getPayload() {
        return payload;
    }

    public void setPayload(Object payload) {
        this.payload = payload;
    }

    @Override
    public String toString() {
        return "Response{" +
                "type=" + type +
                ", payload=" + payload +
                '}';
    }
}