package zurich.mcp.crm.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record Customer(
        String id,
        String firstName,
        String lastName,
        String email,
        String phone,
        LocalDate dateOfBirth,
        String city,
        String country,
        CustomerStatus status,
        LocalDateTime createdAt,
        Double totalPurchases
) {

    public String fullName() {
        return firstName + " " + lastName;
    }

    public int age() {
        return LocalDate.now().getYear() - dateOfBirth.getYear();
    }

    public enum CustomerStatus {
        ACTIVE,
        INACTIVE,
        SUSPENDED,
        VIP
    }
}