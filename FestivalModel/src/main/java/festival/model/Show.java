package festival.model;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Represents a concert or event within the festival.
 * Tracks scheduling, location, and real-time seat inventory.
 */
public class Show implements Identifiable<Long>, Serializable {
    private Long id;
    private Long artistId;
    private LocalDate date;
    private LocalTime time;
    private String location;
    private int availableSeats;
    private int soldSeats;

    public Show(Long artistId, LocalDate date, LocalTime time, String location, int available, int sold) {
        this.artistId = artistId;
        this.date = date;
        this.time = time;
        this.location = location;
        this.availableSeats = available;
        this.soldSeats = sold;
    }

    @Override public Long getId() { return id; }
    @Override public void setId(Long id) { this.id = id; }

    public Long getArtistId() { return artistId; }
    public void setArtistId(Long artistId) { this.artistId = artistId; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public LocalTime getTime() { return time; }
    public void setTime(LocalTime time) { this.time = time; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public int getAvailableSeats() { return availableSeats; }
    public void setAvailableSeats(int availableSeats) { this.availableSeats = availableSeats; }

    public int getSoldSeats() { return soldSeats; }
    public void setSoldSeats(int soldSeats) { this.soldSeats = soldSeats; }

    public void sellSeats(int quantity) {
        this.availableSeats -= quantity;
        this.soldSeats += quantity;
    }

    public void addAvailableSeats(int quantity) {
        this.availableSeats += quantity;
        this.soldSeats -= quantity;
    }
}