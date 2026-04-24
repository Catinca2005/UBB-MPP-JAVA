package festival.network.jsonprotocol;

import festival.model.Employee;
import festival.model.Show;
import festival.model.Ticket;
import festival.network.dto.DTOUtils;

import java.time.LocalDate;

/**
 * Utility class containing static factory methods for generating standardized JSON Requests and Responses.
 * It ensures consistent creation of network envelopes across the entire application.
 */
public class JsonProtocolUtils {
    // RESPONSE FACTORIES (Created by the Server, sent to the Client)

    /**
     * Creates a standard OK response for operations that do not return any data.
     */
    public static Response createOkResponse() {
        Response resp = new Response();
        resp.setType(ResponseType.OK);
        return resp;
    }

    /**
     * Creates an OK response that includes a payload.
     * @param payload The data requested by the client.
     */
    public static Response createOkResponse(Object payload) {
        Response resp = new Response();
        resp.setType(ResponseType.OK);
        resp.setPayload(payload);
        return resp;
    }

    /**
     * Creates an ERROR response containing a descriptive message.
     * @param errorMessage The reason for the failure ("Invalid password", "Sold out").
     */
    public static Response createErrorResponse(String errorMessage) {
        Response resp = new Response();
        resp.setType(ResponseType.ERROR);
        resp.setPayload(errorMessage);
        return resp;
    }

    /**
     * Creates an UPDATE response to notify a client about a change that happened on the server.
     * @param updatedShow The show entity containing the newly updated seat counts.
     */
    public static Response createUpdateResponse(Show updatedShow) {
        Response resp = new Response();
        resp.setType(ResponseType.UPDATE);
        resp.setPayload(updatedShow);
        return resp;
    }


    // REQUEST FACTORIES (Created by the Client, sent to the Server)


    /**
     * Creates a login request. The Employee entity is safely converted to a lightweight UserDTO.
     */
    public static Request createLoginRequest(Employee employee) {
        Request req = new Request();
        req.setType(RequestType.LOGIN);
        req.setPayload(DTOUtils.getDTO(employee));
        return req;
    }

    /**
     * Creates a logout request.
     */
    public static Request createLogoutRequest(Employee employee) {
        Request req = new Request();
        req.setType(RequestType.LOGOUT);
        req.setPayload(DTOUtils.getDTO(employee));
        return req;
    }

    /**
     * Creates a request to fetch all available shows from the database.
     * No payload is required for this operation.
     */
    public static Request createGetAllShowsRequest() {
        Request req = new Request();
        req.setType(RequestType.GET_ALL_SHOWS);
        return req;
    }

    /**
     * Creates a request to fetch shows scheduled for a specific date.
     * @param date The date to filter by. Converted to an ISO String for safe JSON transmission.
     */
    public static Request createGetShowsByDateRequest(LocalDate date) {
        Request req = new Request();
        req.setType(RequestType.GET_SHOWS_BY_DATE);
        req.setPayload(date.toString());
        return req;
    }

    /**
     * Creates a request representing a ticket purchase attempt.
     * @param ticket The ticket entity containing the buyer's name, requested seats, and show ID.
     */
    public static Request createBuyTicketRequest(Ticket ticket) {
        Request req = new Request();
        req.setType(RequestType.BUY_TICKET);
        req.setPayload(ticket);
        return req;
    }
}