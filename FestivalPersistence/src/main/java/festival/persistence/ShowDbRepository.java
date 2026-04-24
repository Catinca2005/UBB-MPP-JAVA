package festival.persistence;

import festival.model.Show;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * JDBC implementation for Show persistence.
 * Manages event scheduling and seat availability in the database.
 */
public class ShowDbRepository implements ShowRepository {
    private final JdbcUtils dbUtils;
    private static final Logger logger = LogManager.getLogger();

    public ShowDbRepository(Properties props) {
        logger.info("Initializing ShowDbRepository with properties: {}", props);
        dbUtils = new JdbcUtils(props);
    }

    @Override
    public Iterable<Show> findByDate(LocalDate date) {
        logger.traceEntry("Searching for shows on date: {}", date);
        Connection con = dbUtils.getConnection();
        List<Show> shows = new ArrayList<>();

        try (PreparedStatement preStmt = con.prepareStatement("SELECT * FROM shows WHERE show_date = ?")) {
            preStmt.setString(1, date.toString());

            try (ResultSet result = preStmt.executeQuery()) {
                while (result.next()) {
                    Long artistId = result.getLong("artist_id");
                    LocalDate showDate = LocalDate.parse(result.getString("show_date"));
                    LocalTime showTime = LocalTime.parse(result.getString("show_time"));
                    String location = result.getString("location");
                    int available = result.getInt("available_seats");
                    int sold = result.getInt("sold_seats");

                    Show show = new Show(artistId, showDate, showTime, location, available, sold);
                    show.setId(result.getLong("id"));

                    shows.add(show);
                }
            }
        } catch (SQLException e) {
            logger.error("Database error in findByDate: ", e);
        }
        return logger.traceExit(shows);
    }

    @Override
    public void add(Show entity) {
        logger.traceEntry("Saving show: {}", entity);
        Connection con = dbUtils.getConnection();
        String sql = "INSERT INTO shows (artist_id, show_date, show_time, location, available_seats, sold_seats) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement preStmt = con.prepareStatement(sql)) {
            preStmt.setLong(1, entity.getArtistId());
            preStmt.setString(2,entity.getDate().toString());
            preStmt.setString(3,entity.getTime().toString());
            preStmt.setString(4,entity.getLocation());
            preStmt.setInt(5,entity.getAvailableSeats());
            preStmt.setInt(6,entity.getSoldSeats());

            preStmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error adding show: ", e);
        }
        logger.traceExit();
    }

    @Override
    public Show findOne(Long id) {
        logger.traceEntry("Finding show ID: {}", id);
        Connection con = dbUtils.getConnection();

        try (PreparedStatement preStmt = con.prepareStatement("SELECT * FROM shows WHERE id = ?")) {
            preStmt.setLong(1, id);
            try (ResultSet result = preStmt.executeQuery()) {
                if (result.next()) {
                    Long artistId = result.getLong("artist_id");
                    LocalDate showDate = LocalDate.parse(result.getString("show_date"));
                    LocalTime showTime = LocalTime.parse(result.getString("show_time"));
                    String location = result.getString("location");
                    int available = result.getInt("available_seats");
                    int sold = result.getInt("sold_seats");

                    Show show = new Show(artistId, showDate, showTime, location, available, sold);
                    show.setId(result.getLong("id"));
                    return logger.traceExit(show);
                }
            }
        } catch (SQLException e) {
            logger.error("Error in findOne: ", e);
        }
        return logger.traceExit((Show) null);
    }

    @Override public void update(Show entity) {
        logger.traceEntry("Updating show ID: {}", entity.getId());
        Connection con = dbUtils.getConnection();

        try (PreparedStatement preStmt = con.prepareStatement("UPDATE shows SET artist_id=?, show_date=?, show_time=?, location=?, available_seats=?, sold_seats=?  WHERE id=?")) {
            preStmt.setLong(1, entity.getArtistId());
            preStmt.setString(2, entity.getDate().toString());
            preStmt.setString(3, entity.getTime().toString());
            preStmt.setString(4, entity.getLocation());
            preStmt.setInt(5, entity.getAvailableSeats());
            preStmt.setInt(6, entity.getSoldSeats());
            preStmt.setLong(7, entity.getId());
            preStmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error updating show record: ", e);
        }
        logger.traceExit();
    }

    @Override public void delete(Long id) {
        logger.traceEntry("Deleting show ID: {}", id);
        Connection con = dbUtils.getConnection();

        try (PreparedStatement preStmt = con.prepareStatement("DELETE FROM shows WHERE id=?")) {
            preStmt.setLong(1, id);
            preStmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error deleting show from database: ", e);
        }
        logger.traceExit();
    }

    @Override public Iterable<Show> findAll() {
        logger.traceEntry("Retrieving all shows");
        Connection con = dbUtils.getConnection();

        List<Show> shows = new ArrayList<>();
        try (PreparedStatement preStmt = con.prepareStatement("SELECT * FROM shows")) {
            try (ResultSet result = preStmt.executeQuery()) {
                while (result.next()) {
                    Long artistId = result.getLong("artist_id");
                    LocalDate showDate = LocalDate.parse(result.getString("show_date"));
                    LocalTime showTime = LocalTime.parse(result.getString("show_time"));
                    String location = result.getString("location");
                    int available = result.getInt("available_seats");
                    int sold = result.getInt("sold_seats");

                    Show show = new Show(artistId, showDate, showTime, location, available, sold);
                    show.setId(result.getLong("id"));
                    shows.add(show);
                }
            }
        } catch (SQLException e) {
            logger.error("Error retrieving show list: ", e);
        }
        return logger.traceExit(shows);
    }
}