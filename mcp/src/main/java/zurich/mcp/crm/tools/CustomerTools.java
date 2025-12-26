package zurich.mcp.crm.tools;


import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;
import zurich.mcp.crm.dto.Customer;
import zurich.mcp.crm.dto.Customer.CustomerStatus;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class CustomerTools {

    private final CustomerService customerService;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE;

    public CustomerTools(CustomerService customerService) {
        this.customerService = customerService;
    }

    @McpTool(name = "get_all_customers", description = "Retrieve all customers from the CRM system")
    public String getAllCustomers() {
        List<Customer> customers = customerService.getAllCustomers();
        return formatCustomerList(customers);
    }

    @McpTool(name = "get_customer_by_id", description = "Get a specific customer by their unique ID")
    public String getCustomerById(
            @McpToolParam(description = "The unique customer ID (e.g., C001)", required = true) String customerId) {
        return customerService.getCustomerById(customerId)
                .map(this::formatCustomer)
                .orElse("Customer not found with ID: " + customerId);
    }

    @McpTool(name = "search_customers_by_name", description = "Search customers by first name, last name, or full name (partial match supported)")
    public String searchByName(
            @McpToolParam(description = "Name to search for (can be partial)", required = true) String name) {
        List<Customer> customers = customerService.findByName(name);
        if (customers.isEmpty()) {
            return "No customers found matching name: " + name;
        }
        return formatCustomerList(customers);
    }

    @McpTool(name = "filter_customers_by_city", description = "Get all customers from a specific city")
    public String filterByCity(
            @McpToolParam(description = "City name (e.g., New York, London, Tokyo)", required = true) String city) {
        List<Customer> customers = customerService.findByCity(city);
        if (customers.isEmpty()) {
            return "No customers found in city: " + city;
        }
        return formatCustomerList(customers);
    }

    @McpTool(name = "filter_customers_by_country", description = "Get all customers from a specific country")
    public String filterByCountry(
            @McpToolParam(description = "Country name (e.g., USA, UK, Germany)", required = true) String country) {
        List<Customer> customers = customerService.findByCountry(country);
        if (customers.isEmpty()) {
            return "No customers found in country: " + country;
        }
        return formatCustomerList(customers);
    }

    @McpTool(name = "filter_customers_by_status", description = "Get customers by their account status")
    public String filterByStatus(
            @McpToolParam(description = "Customer status: ACTIVE, INACTIVE, SUSPENDED, or VIP", required = true) String status) {
        try {
            CustomerStatus customerStatus = CustomerStatus.valueOf(status.toUpperCase());
            List<Customer> customers = customerService.findByStatus(customerStatus);
            if (customers.isEmpty()) {
                return "No customers found with status: " + status;
            }
            return formatCustomerList(customers);
        } catch (IllegalArgumentException e) {
            return "Invalid status. Valid values are: ACTIVE, INACTIVE, SUSPENDED, VIP";
        }
    }

    @McpTool(name = "filter_customers_by_age_range", description = "Get customers within a specific age range")
    public String filterByAgeRange(
            @McpToolParam(description = "Minimum age (inclusive)", required = true) int minAge,
            @McpToolParam(description = "Maximum age (inclusive)", required = true) int maxAge) {
        if (minAge > maxAge) {
            return "Error: Minimum age cannot be greater than maximum age";
        }
        List<Customer> customers = customerService.findByAgeRange(minAge, maxAge);
        if (customers.isEmpty()) {
            return "No customers found in age range: " + minAge + " - " + maxAge;
        }
        return formatCustomerList(customers);
    }

    @McpTool(name = "filter_customers_by_min_purchases", description = "Get customers with total purchases above a specified amount")
    public String filterByMinPurchases(
            @McpToolParam(description = "Minimum purchase amount in dollars", required = true) double minAmount) {
        List<Customer> customers = customerService.findByMinPurchases(minAmount);
        if (customers.isEmpty()) {
            return "No customers found with purchases above: $" + minAmount;
        }
        return formatCustomerList(customers);
    }

    @McpTool(name = "filter_customers_created_after", description = "Get customers who registered after a specific date")
    public String filterCreatedAfter(
            @McpToolParam(description = "Date in ISO format (YYYY-MM-DD)", required = true) String dateString) {
        try {
            LocalDate date = LocalDate.parse(dateString, DATE_FORMAT);
            List<Customer> customers = customerService.findCreatedAfter(date);
            if (customers.isEmpty()) {
                return "No customers found created after: " + dateString;
            }
            return formatCustomerList(customers);
        } catch (Exception e) {
            return "Invalid date format. Please use YYYY-MM-DD format (e.g., 2024-01-15)";
        }
    }

    @McpTool(name = "filter_customers_created_between", description = "Get customers who registered between two dates")
    public String filterCreatedBetween(
            @McpToolParam(description = "Start date in ISO format (YYYY-MM-DD)", required = true) String startDateString,
            @McpToolParam(description = "End date in ISO format (YYYY-MM-DD)", required = true) String endDateString) {
        try {
            LocalDate startDate = LocalDate.parse(startDateString, DATE_FORMAT);
            LocalDate endDate = LocalDate.parse(endDateString, DATE_FORMAT);
            if (startDate.isAfter(endDate)) {
                return "Error: Start date cannot be after end date";
            }
            List<Customer> customers = customerService.findCreatedBetween(startDate, endDate);
            if (customers.isEmpty()) {
                return "No customers found created between: " + startDateString + " and " + endDateString;
            }
            return formatCustomerList(customers);
        } catch (Exception e) {
            return "Invalid date format. Please use YYYY-MM-DD format (e.g., 2024-01-15)";
        }
    }

    @McpTool(name = "get_customer_statistics", description = "Get overall customer statistics including counts by country and status")
    public String getStatistics() {
        Map<String, Long> byCountry = customerService.getCustomerCountByCountry();
        Map<CustomerStatus, Long> byStatus = customerService.getCustomerCountByStatus();
        double totalRevenue = customerService.getTotalRevenue();
        int totalCustomers = customerService.getAllCustomers().size();

        StringBuilder sb = new StringBuilder();
        sb.append("=== CUSTOMER STATISTICS ===\n\n");
        sb.append("Total Customers: ").append(totalCustomers).append("\n");
        sb.append("Total Revenue: $").append(String.format("%,.2f", totalRevenue)).append("\n\n");

        sb.append("--- By Country ---\n");
        byCountry.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .forEach(e -> sb.append("  ").append(e.getKey()).append(": ").append(e.getValue()).append("\n"));

        sb.append("\n--- By Status ---\n");
        byStatus.forEach((status, count) ->
                sb.append("  ").append(status).append(": ").append(count).append("\n"));

        return sb.toString();
    }

    @McpTool(name = "get_top_customers", description = "Get top customers ranked by total purchase amount")
    public String getTopCustomers(
            @McpToolParam(description = "Number of top customers to retrieve (default 5)", required = false) Integer limit) {
        int actualLimit = (limit != null && limit > 0) ? limit : 5;
        List<Customer> topCustomers = customerService.getTopCustomersByPurchases(actualLimit);

        StringBuilder sb = new StringBuilder();
        sb.append("=== TOP ").append(actualLimit).append(" CUSTOMERS BY PURCHASES ===\n\n");

        int rank = 1;
        for (Customer c : topCustomers) {
            sb.append(rank++).append(". ").append(c.fullName())
                    .append(" (").append(c.id()).append(")")
                    .append(" - $").append(String.format("%,.2f", c.totalPurchases()))
                    .append(" [").append(c.status()).append("]\n");
        }

        return sb.toString();
    }

    @McpTool(name = "get_vip_customers", description = "Get all VIP customers with their details")
    public String getVipCustomers() {
        List<Customer> vipCustomers = customerService.findByStatus(CustomerStatus.VIP);
        if (vipCustomers.isEmpty()) {
            return "No VIP customers found";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=== VIP CUSTOMERS ===\n\n");
        sb.append(formatCustomerList(vipCustomers));

        double vipRevenue = vipCustomers.stream()
                .mapToDouble(Customer::totalPurchases)
                .sum();
        sb.append("\nTotal VIP Revenue: $").append(String.format("%,.2f", vipRevenue));

        return sb.toString();
    }

    // Helper methods for formatting

    private String formatCustomerList(List<Customer> customers) {
        return customers.stream()
                .map(this::formatCustomerSummary)
                .collect(Collectors.joining("\n---\n"));
    }

    private String formatCustomerSummary(Customer c) {
        return String.format(
                "ID: %s | Name: %s | Email: %s | City: %s, %s | Status: %s | Purchases: $%,.2f",
                c.id(), c.fullName(), c.email(), c.city(), c.country(), c.status(), c.totalPurchases()
        );
    }

    private String formatCustomer(Customer c) {
        return String.format("""
            === CUSTOMER DETAILS ===
            ID: %s
            Name: %s
            Email: %s
            Phone: %s
            Date of Birth: %s (Age: %d)
            Location: %s, %s
            Status: %s
            Customer Since: %s
            Total Purchases: $%,.2f
            """,
                c.id(),
                c.fullName(),
                c.email(),
                c.phone(),
                c.dateOfBirth(),
                c.age(),
                c.city(),
                c.country(),
                c.status(),
                c.createdAt().toLocalDate(),
                c.totalPurchases()
        );
    }
}