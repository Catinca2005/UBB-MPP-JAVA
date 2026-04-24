package festival.persistence;

import festival.model.Artist;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * JDBC implementation for Artist persistence.
 * Manages artist records within the festival database.
 */
public class ArtistDbRepository implements ArtistRepository {
    private final JdbcUtils dbUtils;
    private static final Logger logger = LogManager.getLogger();

    public ArtistDbRepository(Properties props) {
        logger.info("Initializing ArtistDbRepository with properties: {}", props);
        dbUtils = new JdbcUtils(props);
    }

    @Override
    public void add(Artist entity) {
        logger.traceEntry("Saving artist: {}", entity);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("INSERT INTO artists (name) VALUES (?)")) {
            preStmt.setString(1, entity.getName());
            preStmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error adding artist to database: ", e);
        }
        logger.traceExit();
    }

    @Override
    public void update(Artist entity) {
        logger.traceEntry("Updating artist ID: {}", entity.getId());
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("UPDATE artists SET name=? WHERE id=?")) {
            preStmt.setString(1, entity.getName());
            preStmt.setLong(2, entity.getId());
            preStmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error updating artist record: ", e);
        }
        logger.traceExit();
    }

    @Override
    public void delete(Long id) {
        logger.traceEntry("Deleting artist ID: {}", id);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("DELETE FROM artists WHERE id=?")) {
            preStmt.setLong(1, id);
            preStmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error deleting artist from database: ", e);
        }
        logger.traceExit();
    }

    @Override
    public Artist findOne(Long id) {
        logger.traceEntry("Searching for artist ID: {}", id);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("SELECT * FROM artists WHERE id=?")) {
            preStmt.setLong(1, id);
            try (ResultSet result = preStmt.executeQuery()) {
                if (result.next()) {
                    Artist artist = new Artist(result.getString("name"));
                    artist.setId(result.getLong("id"));
                    return logger.traceExit(artist);
                }
            }
        } catch (SQLException e) {
            logger.error("Error fetching artist by ID: ", e);
        }
        return logger.traceExit((Artist) null);
    }

    @Override
    public Iterable<Artist> findAll() {
        logger.traceEntry("Retrieving all artists");
        Connection con = dbUtils.getConnection();
        List<Artist> artists = new ArrayList<>();
        try (PreparedStatement preStmt = con.prepareStatement("SELECT * FROM artists")) {
            try (ResultSet result = preStmt.executeQuery()) {
                while (result.next()) {
                    Artist artist = new Artist(result.getString("name"));
                    artist.setId(result.getLong("id"));
                    artists.add(artist);
                }
            }
        } catch (SQLException e) {
            logger.error("Error retrieving artist list: ", e);
        }
        return logger.traceExit(artists);
    }
}