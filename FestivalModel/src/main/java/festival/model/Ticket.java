package festival.model;

import java.io.Serializable;

/*
* Data model for ticket transactions, linking a buyer to a specific show event
*/
public class Ticket implements Identifiable<Long>, Serializable {
    private Long id;
    private Long showId;
    private String buyerName;
    private int numberOfSeats;

    public Ticket(Long showId, String buyerName, int numberOfSeats) {
        this.showId = showId;
        this.buyerName = buyerName;
        this.numberOfSeats = numberOfSeats;
    }

    @Override public Long getId() { return id; }
    @Override public void setId(Long id) { this.id = id; }
    public Long getShowId() { return showId; }
    public String getBuyerName() { return buyerName; }
    public int getNumberOfSeats() { return numberOfSeats; }

    public void setNumberOfSeats(int numberOfSeats) {
        this.numberOfSeats = numberOfSeats;
    }

    public void updateSeats(int newAmount) { this.numberOfSeats = newAmount; }
}