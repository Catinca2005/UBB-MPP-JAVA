package festival.persistence;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/*
* Utility for centralized database connection management using properties-based configuration
* */
public class JdbcUtils {
    private Properties props;
    private Connection instance = null;

    public JdbcUtils(Properties props) { this.props = props; }

    public Connection getConnection() {
        try {
            if (instance == null || instance.isClosed()) {
                String url = props.getProperty("jdbc.url");
                instance = DriverManager.getConnection(url);
            }
        } catch (SQLException e) {
            System.err.println("Eroare la conectare: " + e);
        }
        return instance;
    }
}