package festival.services;

import festival.model.Artist;
import festival.model.Employee;
import festival.model.Show;
import festival.model.Ticket;

import java.time.LocalDate;

/**
 * Contract for the server. Defines all operations a client application can request.
 */
public interface IFestivalServices {

    // 1. Authentication
    void login(Employee employee, IFestivalObserver client) throws FestivalException;
    void logout(Employee employee, IFestivalObserver client) throws FestivalException;

    // 2. Data Retrieval (For tables)
    Iterable<Show> getAllShows() throws FestivalException;
    Iterable<Artist> getAllArtists() throws FestivalException;
    Iterable<Show> getShowsByDate(LocalDate date) throws FestivalException;

    // 3. Transactions
    /**
     * Attempts to buy a ticket. If successful, the server will notify all other logged-in observers.
     * @param ticket The ticket to be saved.
     * @throws FestivalException if not enough seats are available.
     */
    void buyTicket(Ticket ticket) throws FestivalException;
}