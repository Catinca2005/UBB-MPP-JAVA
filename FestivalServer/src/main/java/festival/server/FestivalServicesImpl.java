package festival.server;

import festival.model.Artist;
import festival.model.Employee;
import festival.model.Show;
import festival.model.Ticket;
import festival.services.FestivalException;
import festival.services.IFestivalObserver;
import festival.services.IFestivalServices;
import festival.persistence.ArtistRepository;
import festival.persistence.EmployeeRepository;
import festival.persistence.ShowRepository;
import festival.persistence.TicketRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The core business logic implementation of the Festival Server.
 * Acts as the orchestrator between incoming network requests and the database repositories.
 */
public class FestivalServicesImpl implements IFestivalServices {

    private final EmployeeRepository employeeRepo;
    private final ShowRepository showRepo;
    private final TicketRepository ticketRepo;
    private final ArtistRepository artistRepo;

    // Keeps track of all currently connected and authenticated clients
    private final Map<String, IFestivalObserver> loggedClients;

    // Thread pool used for broadcasting live updates without blocking the main server thread
    private final int defaultThreadsNo = 5;

    private static final Logger logger = LogManager.getLogger(FestivalServicesImpl.class);

    public FestivalServicesImpl(EmployeeRepository employeeRepo, ShowRepository showRepo,
                                TicketRepository ticketRepo, ArtistRepository artistRepo) {
        this.employeeRepo = employeeRepo;
        this.showRepo = showRepo;
        this.ticketRepo = ticketRepo;
        this.artistRepo = artistRepo;
        this.loggedClients = new ConcurrentHashMap<>();
    }

    @Override
    public synchronized void login(Employee employee, IFestivalObserver client) throws FestivalException {
        logger.info("Attempting login for user: {}", employee.getUsername());

        Employee validEmployee = employeeRepo.findByUsernameAndPassword(employee.getUsername(), employee.getPassword());
        if (validEmployee != null) {
            if (loggedClients.containsKey(employee.getUsername())) {
                logger.warn("User {} is already logged in.", employee.getUsername());
                throw new FestivalException("User is already logged in.");
            }
            loggedClients.put(employee.getUsername(), client);
            logger.info("User {} successfully logged in.", employee.getUsername());
        } else {
            logger.warn("Authentication failed for user: {}", employee.getUsername());
            throw new FestivalException("Authentication failed. Invalid username or password.");
        }
    }

    @Override
    public synchronized void logout(Employee employee, IFestivalObserver client) throws FestivalException {
        logger.info("Logging out user: {}", employee.getUsername());
        IFestivalObserver localClient = loggedClients.remove(employee.getUsername());
        if (localClient == null) {
            throw new FestivalException("User " + employee.getUsername() + " is not logged in.");
        }
    }

    @Override
    public Iterable<Show> getAllShows() throws FestivalException {
        logger.info("Fetching all shows from database.");
        return showRepo.findAll();
    }

    @Override
    public Iterable<Artist> getAllArtists() throws FestivalException {
        logger.info("Fetching all artists from database.");
        return artistRepo.findAll();
    }

    @Override
    public Iterable<Show> getShowsByDate(LocalDate date) throws FestivalException {
        logger.info("Fetching shows for date: {}", date);
        return showRepo.findByDate(date);
    }

    @Override
    public synchronized void buyTicket(Ticket ticket) throws FestivalException {
        logger.info("Processing ticket purchase for show ID: {}", ticket.getShowId());

        // Critical Section: Fetch the show to check availability
        Show show = showRepo.findOne(ticket.getShowId());
        if (show == null) {
            throw new FestivalException("Show does not exist.");
        }

        if (show.getAvailableSeats() < ticket.getNumberOfSeats()) {
            throw new FestivalException("Not enough seats available! Only " + show.getAvailableSeats() + " left.");
        }

        // Process the transaction
        show.setAvailableSeats(show.getAvailableSeats() - ticket.getNumberOfSeats());
        show.setSoldSeats(show.getSoldSeats() + ticket.getNumberOfSeats());

        try {
            ticketRepo.add(ticket);
            showRepo.update(show);
            logger.info("Ticket transaction successful. Broadcasting update to all clients.");
        } catch (Exception e) {
            logger.error("Transaction failed: ", e);
            throw new FestivalException("Database transaction failed: " + e.getMessage());
        }

        // Notify all other connected clients about the change
        notifyAllObservers(show);
    }

    /**
     * Asynchronously pushes the updated show data to all currently logged-in clients.
     */
    private void notifyAllObservers(Show updatedShow) {
        ExecutorService executor = Executors.newFixedThreadPool(defaultThreadsNo);
        for (Map.Entry<String, IFestivalObserver> entry : loggedClients.entrySet()) {
            String username = entry.getKey();
            IFestivalObserver client = entry.getValue();

            executor.execute(() -> {
                try {
                    logger.debug("Notifying client '{}' about ticket sale.", username);
                    client.ticketSold(updatedShow);
                } catch (FestivalException e) {
                    logger.error("Failed to notify client '{}': {}", username, e.getMessage());
                }
            });
        }
        executor.shutdown();
    }
}