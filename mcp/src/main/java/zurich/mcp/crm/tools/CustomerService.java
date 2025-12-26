package zurich.mcp.crm.tools;


import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import zurich.mcp.crm.dto.Customer;
import zurich.mcp.crm.dto.Customer.CustomerStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CustomerService {

    private final Map<String, Customer> customers = new HashMap<>();

    @PostConstruct
    public void init() {
        loadSampleCustomers();
    }

    private void loadSampleCustomers() {
        List<Customer> sampleCustomers = List.of(
                new Customer(
                        "C001", "John", "Doe", "john.doe@email.com", "+1-555-0101",
                        LocalDate.of(1985, 3, 15), "New York", "USA",
                        CustomerStatus.VIP, LocalDateTime.now().minusYears(3), 15420.50
                ),
                new Customer(
                        "C002", "Jane", "Smith", "jane.smith@email.com", "+1-555-0102",
                        LocalDate.of(1990, 7, 22), "Los Angeles", "USA",
                        CustomerStatus.ACTIVE, LocalDateTime.now().minusYears(2), 8750.00
                ),
                new Customer(
                        "C003", "Michael", "Johnson", "m.johnson@email.com", "+1-555-0103",
                        LocalDate.of(1978, 11, 8), "Chicago", "USA",
                        CustomerStatus.ACTIVE, LocalDateTime.now().minusMonths(6), 3200.75
                ),
                new Customer(
                        "C004", "Emily", "Brown", "emily.brown@email.com", "+44-20-5550104",
                        LocalDate.of(1995, 1, 30), "London", "UK",
                        CustomerStatus.ACTIVE, LocalDateTime.now().minusMonths(3), 5600.00
                ),
                new Customer(
                        "C005", "Hans", "Mueller", "hans.mueller@email.com", "+49-30-5550105",
                        LocalDate.of(1982, 5, 12), "Berlin", "Germany",
                        CustomerStatus.VIP, LocalDateTime.now().minusYears(4), 22100.00
                ),
                new Customer(
                        "C006", "Sophie", "Martin", "sophie.martin@email.com", "+33-1-5550106",
                        LocalDate.of(1988, 9, 25), "Paris", "France",
                        CustomerStatus.INACTIVE, LocalDateTime.now().minusYears(1), 1200.00
                ),
                new Customer(
                        "C007", "Marco", "Rossi", "marco.rossi@email.com", "+39-06-5550107",
                        LocalDate.of(1975, 12, 3), "Rome", "Italy",
                        CustomerStatus.SUSPENDED, LocalDateTime.now().minusMonths(8), 450.00
                ),
                new Customer(
                        "C008", "Anna", "Kowalski", "anna.kowalski@email.com", "+48-22-5550108",
                        LocalDate.of(1992, 4, 18), "Warsaw", "Poland",
                        CustomerStatus.ACTIVE, LocalDateTime.now().minusWeeks(2), 980.50
                ),
                new Customer(
                        "C009", "Carlos", "Garcia", "carlos.garcia@email.com", "+34-91-5550109",
                        LocalDate.of(1980, 8, 7), "Madrid", "Spain",
                        CustomerStatus.VIP, LocalDateTime.now().minusYears(5), 35000.00
                ),
                new Customer(
                        "C010", "Yuki", "Tanaka", "yuki.tanaka@email.com", "+81-3-5550110",
                        LocalDate.of(1998, 2, 14), "Tokyo", "Japan",
                        CustomerStatus.ACTIVE, LocalDateTime.now().minusDays(45), 2100.00
                ),
                new Customer(
                        "C011", "John", "Williams", "john.williams@email.com", "+1-555-0111",
                        LocalDate.of(1970, 6, 20), "Boston", "USA",
                        CustomerStatus.INACTIVE, LocalDateTime.now().minusYears(2), 6800.00
                ),
                new Customer(
                        "C012", "Maria", "Santos", "maria.santos@email.com", "+55-11-5550112",
                        LocalDate.of(1993, 10, 11), "São Paulo", "Brazil",
                        CustomerStatus.ACTIVE, LocalDateTime.now().minusMonths(4), 4300.25
                )
        );

        sampleCustomers.forEach(c -> customers.put(c.id(), c));
    }

    public List<Customer> getAllCustomers() {
        return new ArrayList<>(customers.values());
    }

    public Optional<Customer> getCustomerById(String id) {
        return Optional.ofNullable(customers.get(id));
    }

    public List<Customer> findByName(String name) {
        String searchTerm = name.toLowerCase();
        return customers.values().stream()
                .filter(c -> c.firstName().toLowerCase().contains(searchTerm) ||
                        c.lastName().toLowerCase().contains(searchTerm) ||
                        c.fullName().toLowerCase().contains(searchTerm))
                .collect(Collectors.toList());
    }

    public List<Customer> findByCity(String city) {
        return customers.values().stream()
                .filter(c -> c.city().equalsIgnoreCase(city))
                .collect(Collectors.toList());
    }

    public List<Customer> findByCountry(String country) {
        return customers.values().stream()
                .filter(c -> c.country().equalsIgnoreCase(country))
                .collect(Collectors.toList());
    }

    public List<Customer> findByStatus(CustomerStatus status) {
        return customers.values().stream()
                .filter(c -> c.status() == status)
                .collect(Collectors.toList());
    }

    public List<Customer> findByAgeRange(int minAge, int maxAge) {
        return customers.values().stream()
                .filter(c -> c.age() >= minAge && c.age() <= maxAge)
                .collect(Collectors.toList());
    }

    public List<Customer> findByMinPurchases(double minAmount) {
        return customers.values().stream()
                .filter(c -> c.totalPurchases() >= minAmount)
                .collect(Collectors.toList());
    }

    public List<Customer> findCreatedAfter(LocalDate date) {
        return customers.values().stream()
                .filter(c -> c.createdAt().toLocalDate().isAfter(date))
                .collect(Collectors.toList());
    }

    public List<Customer> findCreatedBetween(LocalDate startDate, LocalDate endDate) {
        return customers.values().stream()
                .filter(c -> {
                    LocalDate created = c.createdAt().toLocalDate();
                    return !created.isBefore(startDate) && !created.isAfter(endDate);
                })
                .collect(Collectors.toList());
    }

    public Map<String, Long> getCustomerCountByCountry() {
        return customers.values().stream()
                .collect(Collectors.groupingBy(Customer::country, Collectors.counting()));
    }

    public Map<CustomerStatus, Long> getCustomerCountByStatus() {
        return customers.values().stream()
                .collect(Collectors.groupingBy(Customer::status, Collectors.counting()));
    }

    public double getTotalRevenue() {
        return customers.values().stream()
                .mapToDouble(Customer::totalPurchases)
                .sum();
    }

    public List<Customer> getTopCustomersByPurchases(int limit) {
        return customers.values().stream()
                .sorted(Comparator.comparing(Customer::totalPurchases).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }
}