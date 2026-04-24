package festival.services;

import festival.model.Show;

/**
 * Contract for the client. The server uses this to push real-time notifications to connected clients.
 */
public interface IFestivalObserver {
    /**
     * Called by the server when a ticket is sold by ANY employee.
     * @param updatedShow The show that just had tickets sold (contains the new available/sold seats).
     * @throws FestivalException if the notification fails.
     */
    void ticketSold(Show updatedShow) throws FestivalException;
}