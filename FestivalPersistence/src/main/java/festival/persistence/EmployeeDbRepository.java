package festival.persistence;

import festival.model.Employee;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * JDBC implementation of the EmployeeRepository.
 * Manages Employee persistence in a relational database.
 */
public class EmployeeDbRepository implements EmployeeRepository {
    private final JdbcUtils dbUtils;
    private static final Logger logger = LogManager.getLogger();

    public EmployeeDbRepository(Properties props) {
        logger.info("Initializing EmployeeDbRepository with properties: {} ", props);
        dbUtils = new JdbcUtils(props);
    }

    @Override
    public Employee findByUsernameAndPassword(String username, String password) {
        logger.traceEntry("Authenticating employee: {}", username);
        Connection con = dbUtils.getConnection();

        try (PreparedStatement preStmt = con.prepareStatement("SELECT * FROM employees WHERE username=? AND password=?")) {
            preStmt.setString(1, username);
            preStmt.setString(2, password);
            try (ResultSet result = preStmt.executeQuery()) {
                if (result.next()) {
                    Employee employee = new Employee(result.getString("username"), result.getString("password"));
                    employee.setId(result.getLong("id"));
                    return logger.traceExit(employee);
                }
            }
        } catch (SQLException e) {
            logger.error("Error in findByUsernameAndPassword: ", e);
        }
        return logger.traceExit((Employee) null);
    }

    @Override
    public void add(Employee entity) {
        logger.traceEntry("Saving employee: {}", entity);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("INSERT INTO employees (username, password) VALUES (?, ?)")) {
            preStmt.setString(1, entity.getUsername());
            preStmt.setString(2, entity.getPassword());
            preStmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error adding employee to database: ", e);
        }
        logger.traceExit();
    }

    @Override
    public void update(Employee entity) {
        logger.traceEntry("Updating employee ID: {}", entity.getId());
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("UPDATE employees SET username=?, password=? WHERE id=?")) {
            preStmt.setString(1, entity.getUsername());
            preStmt.setString(2, entity.getPassword());
            preStmt.setLong(3, entity.getId());
            preStmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error updating employee record: ", e);
        }
        logger.traceExit();
    }

    @Override
    public void delete(Long id) {
        logger.traceEntry("Deleting employee ID: {}", id);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("DELETE FROM employees WHERE id=?")) {
            preStmt.setLong(1, id);
            preStmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error deleting employee from database: ", e);
        }
        logger.traceExit();
    }

    @Override
    public Employee findOne(Long id) {
        logger.traceEntry("Searching for employee ID: {}", id);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("SELECT * FROM employees WHERE id=?")) {
            preStmt.setLong(1, id);
            try (ResultSet result = preStmt.executeQuery()) {
                if (result.next()) {
                    Employee employee = new Employee(result.getString("username"), result.getString("password"));
                    employee.setId(result.getLong("id"));
                    return logger.traceExit(employee);
                }
            }
        } catch (SQLException e) {
            logger.error("Error fetching employee by ID: ", e);
        }
        return logger.traceExit((Employee) null);
    }

    @Override
    public Iterable<Employee> findAll() {
        logger.traceEntry("Retrieving all employees");
        Connection con = dbUtils.getConnection();
        List<Employee> employees = new ArrayList<>();
        try (PreparedStatement preStmt = con.prepareStatement("SELECT * FROM employees")) {
            try (ResultSet result = preStmt.executeQuery()) {
                while (result.next()) {
                    Employee employee = new Employee(result.getString("username"), result.getString("password"));
                    employee.setId(result.getLong("id"));
                    employees.add(employee);
                }
            }
        } catch (SQLException e) {
            logger.error("Error retrieving employee list: ", e);
        }
        return logger.traceExit(employees);
    }
}