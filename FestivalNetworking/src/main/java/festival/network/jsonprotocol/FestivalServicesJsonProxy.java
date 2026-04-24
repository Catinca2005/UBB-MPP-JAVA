package festival.network.jsonprotocol;

import com.google.gson.Gson;
import festival.model.Artist;
import festival.model.Employee;
import festival.model.Show;
import festival.model.Ticket;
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
import java.util.Arrays;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * The RPC Proxy acting as the Client-side representative of the Server.
 * It intercepts local method calls, serializes them into JSON requests, sends them over TCP sockets,
 * and deserializes the server's JSON responses back into Java objects.
 */
public class FestivalServicesJsonProxy implements IFestivalServices {
    private final String host;
    private final int port;

    private IFestivalObserver client;
    private BufferedReader input;
    private PrintWriter output;
    private Gson gsonFormatter;
    private Socket connection;

    // Queue used to handle synchronous responses from the server
    private final BlockingQueue<Response> qresponses;
    private volatile boolean finished;

    private static final Logger logger = LogManager.getLogger(FestivalServicesJsonProxy.class);

    public FestivalServicesJsonProxy(String host, int port) {
        this.host = host;
        this.port = port;
        this.qresponses = new LinkedBlockingQueue<>();
    }

    @Override
    public void login(Employee employee, IFestivalObserver client) throws FestivalException {
        initializeConnection();

        // Encode the password before sending it over the network
        String encodedPassword = SecurityUtils.encode(employee.getPassword());
        Employee secureEmployee = new Employee(employee.getUsername(), encodedPassword);
        Request req = JsonProtocolUtils.createLoginRequest(secureEmployee);
        sendRequest(req);

        Response response = readResponse();

        if (response.getType() == ResponseType.OK) {
            this.client = client;
            logger.info("Login successful for user: {}", employee.getUsername());
            return;
        }
        if (response.getType() == ResponseType.ERROR) {
            String err = response.getPayload().toString();
            closeConnection();
            logger.error("Login failed: {}", err);
            throw new FestivalException(err);
        }
    }

    @Override
    public void logout(Employee employee, IFestivalObserver client) throws FestivalException {
        Request req = JsonProtocolUtils.createLogoutRequest(employee);
        sendRequest(req);
        Response response = readResponse();
        closeConnection();

        if (response.getType() == ResponseType.ERROR) {
            String err = response.getPayload().toString();
            throw new FestivalException(err);
        }
    }

    @Override
    public Iterable<Show> getAllShows() throws FestivalException {
        Request req = JsonProtocolUtils.createGetAllShowsRequest();
        sendRequest(req);
        Response response = readResponse();

        if (response.getType() == ResponseType.ERROR) {
            throw new FestivalException(response.getPayload().toString());
        }

        // Gson parses generic payloads as Maps. We convert it back to a JSON string temporarily
        // and parse it directly into a strongly typed Array to ensure Type Safety.
        Show[] shows = gsonFormatter.fromJson(gsonFormatter.toJson(response.getPayload()), Show[].class);
        return Arrays.asList(shows);
    }

    @Override
    public Iterable<Artist> getAllArtists() throws FestivalException {

        throw new FestivalException("Method not explicitly requested in network protocol yet.");
    }

    @Override
    public Iterable<Show> getShowsByDate(LocalDate date) throws FestivalException {
        Request req = JsonProtocolUtils.createGetShowsByDateRequest(date);
        sendRequest(req);
        Response response = readResponse();

        if (response.getType() == ResponseType.ERROR) {
            throw new FestivalException(response.getPayload().toString());
        }

        Show[] shows = gsonFormatter.fromJson(gsonFormatter.toJson(response.getPayload()), Show[].class);
        return Arrays.asList(shows);
    }

    @Override
    public void buyTicket(Ticket ticket) throws FestivalException {
        Request req = JsonProtocolUtils.createBuyTicketRequest(ticket);
        sendRequest(req);
        Response response = readResponse();

        if (response.getType() == ResponseType.ERROR) {
            throw new FestivalException(response.getPayload().toString());
        }
    }

    // ==============================================================================================
    // NETWORK INFRASTRUCTURE METHODS
    // ==============================================================================================

    private void initializeConnection() throws FestivalException {
        try {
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
            connection = new Socket(host, port);
            output = new PrintWriter(connection.getOutputStream(), true);
            input = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            finished = false;
            startReader();
            logger.info("Connection initialized on {}:{}", host, port);
        } catch (IOException e) {
            logger.error("Failed to initialize connection", e);
            throw new FestivalException("Error connecting to server: " + e.getMessage());
        }
    }

    private void closeConnection() {
        finished = true;
        try {
            if (input != null) input.close();
            if (output != null) output.close();
            if (connection != null) connection.close();
            client = null;
            logger.info("Connection closed safely.");
        } catch (IOException e) {
            logger.error("Error closing connection", e);
        }
    }

    private void sendRequest(Request request) throws FestivalException {
        String reqLine = gsonFormatter.toJson(request);
        try {
            output.println(reqLine);
            // Autoflush is enabled on PrintWriter, but we can flush explicitly just in case
            output.flush();
            logger.debug("Sent request: {}", reqLine);
        } catch (Exception e) {
            logger.error("Error sending request", e);
            throw new FestivalException("Error sending request to server.");
        }
    }

    private Response readResponse() throws FestivalException {
        Response response = null;
        try {
            // Blocks the current thread until the ReaderThread puts a response in the queue
            response = qresponses.take();
            logger.debug("Processed response from queue: {}", response.getType());
        } catch (InterruptedException e) {
            logger.error("Error reading response from queue", e);
            throw new FestivalException("Thread interrupted while waiting for response.");
        }
        return response;
    }

    private void startReader() {
        Thread tw = new Thread(new ReaderThread());
        tw.start();
    }

    private void handleUpdate(Response response) {
        if (response.getType() == ResponseType.UPDATE) {
            Show updatedShow = gsonFormatter.fromJson(gsonFormatter.toJson(response.getPayload()), Show.class);
            logger.info("Live update received for show ID: {}", updatedShow.getId());
            try {
                // Notifies the JavaFX Controller
                client.ticketSold(updatedShow);
            } catch (FestivalException e) {
                logger.error("Error notifying client of update", e);
            }
        }
    }

    private boolean isUpdate(Response response) {
        return response.getType() == ResponseType.UPDATE;
    }

    /**
     * Background thread responsible for continuously listening to the TCP input stream.
     * It segregates asynchronous updates (Live Notifications) from synchronous responses.
     */
    private class ReaderThread implements Runnable {
        public void run() {
            while (!finished) {
                try {
                    String responseLine = input.readLine();
                    if (responseLine == null) {
                        logger.warn("Server closed the connection unexpectedly.");
                        break;
                    }

                    logger.debug("Raw JSON received: {}", responseLine);
                    Response response = gsonFormatter.fromJson(responseLine, Response.class);

                    if (isUpdate(response)) {
                        handleUpdate(response);
                    } else {
                        // Put regular responses in the queue for the main thread to pick up
                        try {
                            qresponses.put(response);
                        } catch (InterruptedException e) {
                            logger.error("Error placing response in queue", e);
                        }
                    }
                } catch (IOException e) {
                    if (!finished) {
                        logger.error("Reading error from server stream", e);
                    }
                }
            }
        }
    }
}