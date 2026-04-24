package festival.model;

import java.io.Serializable;

/**
 * Entity representing staff members with secure credentials for system authentication
 */
public class Employee implements Identifiable<Long>, Serializable {
    private Long id;
    private String username;
    private String password;

    public Employee(String username, String password) {
        this.username = username; this.password = password;
    }

    @Override public Long getId() { return id; }
    @Override public void setId(Long id) { this.id = id; }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}