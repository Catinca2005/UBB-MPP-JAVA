package festival.persistence;

import festival.model.Ticket;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * JDBC implementation of TicketRepository.
 * Handles ticket issuance and retrieval from the relational database.
 */
public class TicketDbRepository implements TicketRepository {
    private final JdbcUtils dbUtils;
    private static final Logger logger = LogManager.getLogger();

    public TicketDbRepository(Properties props) {
        logger.info("Initializing TicketDbRepository with properties: {}", props);
        dbUtils = new JdbcUtils(props);
    }

    @Override
    public Iterable<Ticket> findAllByShowId(Long showId) {
        logger.traceEntry("Finding all tickets for show ID: {}", showId);
        Connection con = dbUtils.getConnection();
        List<Ticket> tickets = new ArrayList<>();

        try (PreparedStatement preStmt = con.prepareStatement("SELECT * FROM tickets WHERE show_id = ?")) {
            preStmt.setLong(1, showId);
            try (ResultSet result = preStmt.executeQuery()) {
                while (result.next()) {
                    Ticket ticket = new Ticket(
                            result.getLong("show_id"),
                            result.getString("buyer_name"),
                            result.getInt("number_of_seats")
                    );
                    ticket.setId(result.getLong("id"));
                    tickets.add(ticket);
                }
            }
        } catch (SQLException e) {
            logger.error("Database error in findAllByShowId: ", e);
        }
        return logger.traceExit(tickets);
    }

    @Override
    public void add(Ticket entity) {
        logger.traceEntry("Saving ticket: {}", entity);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("INSERT INTO tickets (show_id, buyer_name, number_of_seats) VALUES (?, ?, ?)")) {
            preStmt.setLong(1, entity.getShowId());
            preStmt.setString(2, entity.getBuyerName());
            preStmt.setInt(3, entity.getNumberOfSeats());
            preStmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error adding ticket to database: ", e);
        }
        logger.traceExit();
    }

    @Override
    public void update(Ticket entity) {
        logger.traceEntry("Updating ticket ID: {}", entity.getId());
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("UPDATE tickets SET show_id=?, buyer_name=?, number_of_seats=? WHERE id=?")) {
            preStmt.setLong(1, entity.getShowId());
            preStmt.setString(2, entity.getBuyerName());
            preStmt.setInt(3, entity.getNumberOfSeats());
            preStmt.setLong(4, entity.getId());
            preStmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error updating ticket record: ", e);
        }
        logger.traceExit();
    }

    @Override
    public void delete(Long id) {
        logger.traceEntry("Deleting ticket ID: {}", id);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("DELETE FROM tickets WHERE id=?")) {
            preStmt.setLong(1, id);
            preStmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error deleting ticket from database: ", e);
        }
        logger.traceExit();
    }

    @Override
    public Ticket findOne(Long id) {
        logger.traceEntry("Searching for ticket ID: {}", id);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("SELECT * FROM tickets WHERE id=?")) {
            preStmt.setLong(1, id);
            try (ResultSet result = preStmt.executeQuery()) {
                if (result.next()) {
                    Ticket ticket = new Ticket(
                            result.getLong("show_id"),
                            result.getString("buyer_name"),
                            result.getInt("number_of_seats")
                    );
                    ticket.setId(result.getLong("id"));
                    return logger.traceExit(ticket);
                }
            }
        } catch (SQLException e) {
            logger.error("Error fetching ticket by ID: ", e);
        }
        return logger.traceExit((Ticket) null);
    }

    @Override
    public Iterable<Ticket> findAll() {
        logger.traceEntry("Retrieving all tickets");
        Connection con = dbUtils.getConnection();
        List<Ticket> tickets = new ArrayList<>();
        try (PreparedStatement preStmt = con.prepareStatement("SELECT * FROM tickets")) {
            try (ResultSet result = preStmt.executeQuery()) {
                while (result.next()) {
                    Ticket ticket = new Ticket(
                            result.getLong("show_id"),
                            result.getString("buyer_name"),
                            result.getInt("number_of_seats")
                    );
                    ticket.setId(result.getLong("id"));
                    tickets.add(ticket);
                }
            }
        } catch (SQLException e) {
            logger.error("Error retrieving ticket list: ", e);
        }
        return logger.traceExit(tickets);
    }
}