package festival.model;
import java.io.Serializable;

/*
 * Represents a performer scheduled for one or multiple festival shows
 */
public class Artist implements Identifiable<Long>, Serializable {
    private Long id;
    private String name;

    public Artist(String name) { this.name = name; }
    @Override public Long getId() { return id; }
    @Override public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
}