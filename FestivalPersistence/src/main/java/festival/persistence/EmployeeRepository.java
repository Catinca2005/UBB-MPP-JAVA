package festival.persistence;
import festival.model.Employee;

public interface EmployeeRepository extends Repository<Long, Employee> {
    Employee findByUsernameAndPassword(String username, String password);
}