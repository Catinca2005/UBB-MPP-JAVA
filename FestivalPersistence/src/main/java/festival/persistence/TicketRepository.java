package festival.persistence;
import festival.model.Ticket;

public interface TicketRepository extends Repository<Long, Ticket> {
    Iterable<Ticket> findAllByShowId(Long showId);
}