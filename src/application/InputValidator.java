package application;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class InputValidator {

    // Input validation: returns the first error message, or null if everything is valid.
    public static String validate(String customerId, String customerName, String phone,
                                  String registration, String model, String serviceType,
                                  LocalDate date, String time) {

        // Required fields
        if (customerId.isBlank()) return "Customer ID is required.";
        if (customerName.isBlank()) return "Customer Name is required.";
        if (phone.isBlank()) return "Phone Number is required.";
        if (registration.isBlank()) return "Vehicle Registration Number is required.";
        if (model.isBlank()) return "Vehicle Make and Model is required.";

        if (customerId.length() > 20) return "Customer ID can have at most 20 characters.";
        if (customerName.length() > 100) return "Customer Name can have at most 100 characters.";
        if (model.length() > 100) return "Vehicle Make and Model can have at most 100 characters.";

        // Phone format: 10 to 15 digits
        int digits = phone.replaceAll("\\D", "").length();
        if (!phone.matches("\\+?[0-9() -]+") || digits < 10 || digits > 15 || phone.length() > 20) {
            return "Invalid phone number. Example: 416-555-1234";
        }

        // Vehicle registration format
        if (!registration.matches("[A-Za-z0-9][A-Za-z0-9 -]{0,8}[A-Za-z0-9]")) {
            return "Invalid vehicle registration. Example: ABCD-123";
        }

        if (serviceType == null) return "Select a Service Type.";
        // Missing or invalid date and time
        if (date == null) return "Appointment date is missing or invalid. Use yyyy-MM-dd.";
        if (time == null) return "Select an Appointment Time.";

        // Date cannot be in the past
        if (date.isBefore(LocalDate.now())) return "Appointment date cannot be earlier than today.";

        if (LocalDateTime.of(date, LocalTime.parse(time)).isBefore(LocalDateTime.now())) {
            return "That time has already passed today. Choose a later time or another date.";
        }

        return null;
    }
}