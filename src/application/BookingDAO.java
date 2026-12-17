package application;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {

    // PreparedStatement: the ? are placeholders. User input is never concatenated into the SQL.
    private static final String INSERT_SQL =
            "INSERT INTO service_booking (customer_id, customer_name, phone_number, "
            + "vehicle_registration, vehicle_model, service_type, appointment_date, appointment_time) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SELECT_SQL =
            "SELECT booking_id, customer_id, customer_name, phone_number, vehicle_registration, "
            + "vehicle_model, service_type, appointment_date, appointment_time "
            + "FROM service_booking ORDER BY booking_id DESC";

    // JDBC: saves one booking and returns the new booking_id.
    public int insert(ServiceBooking booking) throws SQLException {
        // try-with-resources: connection and statement close automatically, even if there is an error.
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            // PreparedStatement: fill each ? in order (the first one is 1).
            statement.setString(1, booking.getCustomerId());
            statement.setString(2, booking.getCustomerName());
            statement.setString(3, booking.getPhoneNumber());
            statement.setString(4, booking.getVehicleRegistration());
            statement.setString(5, booking.getVehicleModel());
            statement.setString(6, booking.getServiceType());
            statement.setDate(7, Date.valueOf(booking.getAppointmentDate()));
            statement.setString(8, booking.getAppointmentTime());

            // executeUpdate() runs the INSERT.
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    // JDBC: reads all the bookings.
    public List<ServiceBooking> findAll() throws SQLException {
        List<ServiceBooking> bookings = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_SQL);
             // executeQuery() runs the SELECT. All three resources close automatically.
             ResultSet rows = statement.executeQuery()) {

            // Each row of the ResultSet becomes one ServiceBooking object.
            while (rows.next()) {
                bookings.add(new ServiceBooking(
                        rows.getInt("booking_id"),
                        rows.getString("customer_id"),
                        rows.getString("customer_name"),
                        rows.getString("phone_number"),
                        rows.getString("vehicle_registration"),
                        rows.getString("vehicle_model"),
                        rows.getString("service_type"),
                        rows.getDate("appointment_date").toLocalDate(),
                        rows.getString("appointment_time")));
            }
        }
        return bookings;
    }
}