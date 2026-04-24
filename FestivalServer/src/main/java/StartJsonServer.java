import festival.network.utils.AbstractServer;
import festival.network.utils.FestivalJsonConcurrentServer;
import festival.network.utils.ServerException;
import festival.server.FestivalServicesImpl;
import festival.services.IFestivalServices;
import festival.persistence.ArtistDbRepository;
import festival.persistence.EmployeeDbRepository;
import festival.persistence.ShowDbRepository;
import festival.persistence.TicketDbRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.Properties;

/**
 * Main entry point for the Server Application.
 * Initializes the database connections, business logic, and binds the TCP network port.
 */
public class StartJsonServer {
    private static final int defaultPort = 55555;
    private static final Logger logger = LogManager.getLogger(StartJsonServer.class);

    public static void main(String[] args) {
        // 1. Load server configuration properties
        Properties serverProps = new Properties();
        try {
            serverProps.load(StartJsonServer.class.getResourceAsStream("/server.properties"));
            logger.info("Server properties loaded successfully.");
        } catch (IOException e) {
            logger.fatal("Cannot find server.properties: ", e);
            return;
        }

        // 2. Initialize Repositories
        EmployeeDbRepository employeeRepo = new EmployeeDbRepository(serverProps);
        ShowDbRepository showRepo = new ShowDbRepository(serverProps);
        TicketDbRepository ticketRepo = new TicketDbRepository(serverProps);
        ArtistDbRepository artistRepo = new ArtistDbRepository(serverProps);

        // 3. Initialize Business Logic (The Chef)
        IFestivalServices festivalServerImpl = new FestivalServicesImpl(employeeRepo, showRepo, ticketRepo, artistRepo);

        // 4. Read the port from config or fall back to default
        int serverPort = defaultPort;
        try {
            serverPort = Integer.parseInt(serverProps.getProperty("server.port"));
        } catch (NumberFormatException nef) {
            logger.warn("Wrong port number in properties. Using default: {}", defaultPort);
        }

        // 5. Start the Network Server (The Manager)
        logger.info("Starting concurrent JSON server on port: {}", serverPort);
        AbstractServer server = new FestivalJsonConcurrentServer(serverPort, festivalServerImpl);

        try {
            server.start();
        } catch (ServerException e) {
            logger.fatal("Error starting the server: ", e);
        }
    }
}