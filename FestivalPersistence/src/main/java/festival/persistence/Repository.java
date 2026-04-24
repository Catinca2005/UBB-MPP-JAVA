package festival.persistence;
import festival.model.Identifiable;

public interface Repository<ID, T extends Identifiable<ID>> {
    void add(T elem);
    void update(T elem);
    void delete(ID id);
    T findOne(ID id);
    Iterable<T> findAll();
}