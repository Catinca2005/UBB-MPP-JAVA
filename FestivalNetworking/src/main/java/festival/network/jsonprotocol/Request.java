package festival.network.jsonprotocol;

/**
 * Represents a standard network request sent from the Client to the Server.
 * It encapsulates the type of operation to be performed and the necessary data (payload).
 */
public class Request {
    private RequestType type;
    private Object payload;

    public Request() {
    }

    public RequestType getType() {
        return type;
    }

    public void setType(RequestType type) {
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
        return "Request{" +
                "type=" + type +
                ", payload=" + payload +
                '}';
    }
}