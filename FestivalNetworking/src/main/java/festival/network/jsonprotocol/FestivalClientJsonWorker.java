package festival.network.jsonprotocol;

import com.google.gson.Gson;
import festival.model.Employee;
import festival.model.Show;
import festival.model.Ticket;
import festival.network.dto.DTOUtils;
import festival.network.dto.UserDTO;
import festival.network.utils.SecurityUtils;
import festival.services.FestivalException;
import festival.services.IFestivalObserver;
import festival.services.IFestivalServices;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;

import java.time.LocalTime;
import java.time.LocalDateTime;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.time.LocalDate;

/**
 * Server-side worker thread dedicated to handling a single client connection.
 * It processes incoming JSON requests, invokes the corresponding server business logic,
 * and sends back JSON responses. It also acts as an Observer to push live updates to the client.
 */
public class FestivalClientJsonWorker implements Runnable, IFestivalObserver {
    private final IFestivalServices server;
    private final Socket connection;

    private BufferedReader input;
    private PrintWriter output;
    private Gson gsonFormatter;
    private volatile boolean connected;

    private static final Logger logger = LogManager.getLogger(FestivalClientJsonWorker.class);

    public FestivalClientJsonWorker(IFestivalServices server, Socket connection) {
        this.server = server;
        this.connection = connection;

        this.gsonFormatter = new GsonBuilder()
                // Learn gson how to read and write LocalDate
                .registerTypeAdapter(LocalDate.class, new TypeAdapter<LocalDate>() {
                    @Override
                    public void write(JsonWriter out, LocalDate value) throws IOException {
                        if (value == null) out.nullValue();
                        else out.value(value.toString());
                    }
                    @Override
                    public LocalDate read(JsonReader in) throws IOException {
                        if (in.peek() == JsonToken.NULL) {
                            in.nextNull();
                            return null;
                        }
                        return LocalDate.parse(in.nextString());
                    }
                })
                // Learn gson how to read and write (LocalTime)
                .registerTypeAdapter(LocalTime.class, new TypeAdapter<LocalTime>() {
                    @Override
                    public void write(JsonWriter out, LocalTime value) throws IOException {
                        if (value == null) out.nullValue();
                        else out.value(value.toString());
                    }
                    @Override
                    public LocalTime read(JsonReader in) throws IOException {
                        if (in.peek() == JsonToken.NULL) {
                            in.nextNull();
                            return null;
                        }
                        return LocalTime.parse(in.nextString());
                    }
                })
                // Learn gson how to read and write (LocalDateTime)
                .registerTypeAdapter(LocalDateTime.class, new TypeAdapter<LocalDateTime>() {
                    @Override
                    public void write(JsonWriter out, LocalDateTime value) throws IOException {
                        if (value == null) out.nullValue();
                        else out.value(value.toString());
                    }
                    @Override
                    public LocalDateTime read(JsonReader in) throws IOException {
                        if (in.peek() == JsonToken.NULL) {
                            in.nextNull();
                            return null;
                        }
                        return LocalDateTime.parse(in.nextString());
                    }
                })
                .create();
        try {
            this.output = new PrintWriter(connection.getOutputStream(), true); // auto-flush enabled
            this.input = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            this.connected = true;
            logger.info("Worker initialized for a new client connection.");
        } catch (IOException e) {
            logger.error("Error initializing worker connection", e);
        }
    }

    /**
     * Main loop of the thread. Listens continuously for incoming network requests.
     */
    @Override
    public void run() {
        while (connected) {
            try {
                // This line blocks the thread until the client sends a message
                String requestLine = input.readLine();
                if (requestLine == null) {
                    logger.warn("Client disconnected unexpectedly.");
                    connected = false;
                    break;
                }

                logger.debug("Received request: {}", requestLine);
                Request request = gsonFormatter.fromJson(requestLine, Request.class);
                Response response = handleRequest(request);

                if (response != null) {
                    sendResponse(response);
                }
            } catch (IOException e) {
                if (connected) {
                    logger.error("Error reading from client stream", e);
                    connected = false;
                }
            }
        }
        closeConnection();
    }

    /**
     * Closes the socket and streams safely.
     */
    private void closeConnection() {
        try {
            if (input != null) input.close();
            if (output != null) output.close();
            if (connection != null) connection.close();
            logger.info("Worker connection closed safely.");
        } catch (IOException e) {
            logger.error("Error closing connection", e);
        }
    }


    // OBSERVER IMPLEMENTATION (Pushing live updates from Server to Client)
    // ==============================================================================================

    @Override
    public void ticketSold(Show updatedShow) throws FestivalException {
        Response resp = JsonProtocolUtils.createUpdateResponse(updatedShow);
        logger.info("Live update triggered: Notifying client about sold tickets for show ID {}", updatedShow.getId());
        try {
            sendResponse(resp);
        } catch (IOException e) {
            throw new FestivalException("Error sending live update to client: " + e.getMessage());
        }
    }


    // REQUEST ROUTING
    // ==============================================================================================

    /**
     * Routes the incoming request to the appropriate processing method based on its RequestType.
     */
    private Response handleRequest(Request request) {
        if (request == null || request.getType() == null) {
            return JsonProtocolUtils.createErrorResponse("Invalid request format.");
        }

        switch (request.getType()) {
            case LOGIN:
                return processLoginRequest(request);
            case LOGOUT:
                return processLogoutRequest(request);
            case GET_ALL_SHOWS:
                return processGetAllShowsRequest(request);
            case GET_SHOWS_BY_DATE:
                return processGetShowsByDateRequest(request);
            case BUY_TICKET:
                return processBuyTicketRequest(request);
            default:
                return JsonProtocolUtils.createErrorResponse("Unknown request type.");
        }
    }


    // SPECIFIC REQUEST PROCESSORS
    // ==============================================================================================

    private Response processLoginRequest(Request request) {
        UserDTO userDTO = parsePayload(request, UserDTO.class);
        Employee employee = DTOUtils.getFromDTO(userDTO);

        String decodedPassword = SecurityUtils.decode(employee.getPassword());
        employee = new Employee(employee.getUsername(), decodedPassword);

        System.out.println("PAROLA DECODIFICATĂ ESTE: [" + decodedPassword + "]");

        logger.info("Processing LOGIN request for user: {}", employee.getUsername());

        try {
            server.login(employee, this);
            return JsonProtocolUtils.createOkResponse();
        } catch (FestivalException e) {
            connected = false; // Disconnect if login fails
            return JsonProtocolUtils.createErrorResponse(e.getMessage());
        }
    }

    private Response processLogoutRequest(Request request) {
        UserDTO userDTO = parsePayload(request, UserDTO.class);
        Employee employee = DTOUtils.getFromDTO(userDTO);
        logger.info("Processing LOGOUT request for user: {}", employee.getUsername());

        try {
            server.logout(employee, this);
            connected = false; // Graceful disconnection
            return JsonProtocolUtils.createOkResponse();
        } catch (FestivalException e) {
            return JsonProtocolUtils.createErrorResponse(e.getMessage());
        }
    }

    private Response processGetAllShowsRequest(Request request) {
        logger.info("Processing GET_ALL_SHOWS request");
        try {
            Iterable<Show> shows = server.getAllShows();
            return JsonProtocolUtils.createOkResponse(shows);
        } catch (FestivalException e) {
            return JsonProtocolUtils.createErrorResponse(e.getMessage());
        }
    }

    private Response processGetShowsByDateRequest(Request request) {
        String dateString = parsePayload(request, String.class);
        LocalDate date = LocalDate.parse(dateString);
        logger.info("Processing GET_SHOWS_BY_DATE request for date: {}", date);

        try {
            Iterable<Show> shows = server.getShowsByDate(date);
            return JsonProtocolUtils.createOkResponse(shows);
        } catch (FestivalException e) {
            return JsonProtocolUtils.createErrorResponse(e.getMessage());
        }
    }

    private Response processBuyTicketRequest(Request request) {
        Ticket ticket = parsePayload(request, Ticket.class);
        logger.info("Processing BUY_TICKET request for show ID: {}", ticket.getShowId());

        try {
            server.buyTicket(ticket);
            return JsonProtocolUtils.createOkResponse();
        } catch (FestivalException e) {
            return JsonProtocolUtils.createErrorResponse(e.getMessage());
        }
    }


    // UTILITIES
    // ==============================================================================================

    /**
     * Helper method to safely extract and convert generic JSON payloads into strongly-typed Java objects.
     */
    private <T> T parsePayload(Request request, Class<T> classOfT) {
        return gsonFormatter.fromJson(gsonFormatter.toJson(request.getPayload()), classOfT);
    }

    /**
     * Thread-safe method to send a response back to the client.
     */
    private void sendResponse(Response response) throws IOException {
        String responseLine = gsonFormatter.toJson(response);
        logger.debug("Sending response: {}", responseLine);
        // Synchronized to prevent multiple threads from writing to the same stream simultaneously
        synchronized (output) {
            output.println(responseLine);
            output.flush();
        }
    }
}