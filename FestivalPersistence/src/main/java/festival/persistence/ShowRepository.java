package festival.persistence;
import festival.model.Show;
import java.time.LocalDate;

public interface ShowRepository extends Repository<Long, Show> {
    Iterable<Show> findByDate(LocalDate date);
}