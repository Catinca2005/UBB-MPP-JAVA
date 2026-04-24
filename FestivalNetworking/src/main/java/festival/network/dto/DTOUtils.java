package festival.network.dto;

import festival.model.Employee;

/**
 * Utility class for mapping Domain Entities to Data Transfer Objects (DTOs) and vice versa.
 */
public class DTOUtils {

    /**
     * Converts a UserDTO received from the network back into a Domain Employee entity.
     * @param usdto The Data Transfer Object containing the credentials.
     * @return A new Employee instance.
     */
    public static Employee getFromDTO(UserDTO usdto) {
        String username = usdto.getUsername();
        String pass = usdto.getPassword();
        return new Employee(username, pass);
    }

    /**
     * Converts a Domain Employee entity into a UserDTO for network transmission.
     * @param employee The Domain entity to be converted.
     * @return A UserDTO ready to be serialized.
     */
    public static UserDTO getDTO(Employee employee) {
        String username = employee.getUsername();
        String pass = employee.getPassword();
        return new UserDTO(username, pass);
    }

    /**
     * Converts an array of Domain Employee entities into an array of UserDTOs.
     * @param employees Array of Domain entities.
     * @return Array of Data Transfer Objects.
     */
    public static UserDTO[] getDTO(Employee[] employees) {
        UserDTO[] employeeDTOs = new UserDTO[employees.length];
        for (int i = 0; i < employees.length; i++) {
            employeeDTOs[i] = getDTO(employees[i]);
        }
        return employeeDTOs;
    }

    /**
     * Converts an array of UserDTOs back into an array of Domain Employee entities.
     * @param users Array of Data Transfer Objects.
     * @return Array of Domain entities.
     */
    public static Employee[] getFromDTO(UserDTO[] users) {
        Employee[] employees = new Employee[users.length];
        for (int i = 0; i < users.length; i++) {
            employees[i] = getFromDTO(users[i]);
        }
        return employees;
    }
}