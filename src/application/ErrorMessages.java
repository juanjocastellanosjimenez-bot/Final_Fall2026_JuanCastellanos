package application;

import java.sql.SQLException;

public class ErrorMessages {

    // Exception handling: turns SQLState codes into clear messages.
    // 08 = connection, 28 = login, 42 = missing database/table, 22 = bad data
    public static String from(SQLException e) {
        String state = e.getSQLState() == null ? "" : e.getSQLState();

        if (state.startsWith("08")) {
            return "Cannot connect to the database. Check that MySQL is running, "
                    + "the JDBC driver is added and db.properties is correct.";
        }
        if (state.startsWith("28")) {
            return "Database login failed. Check the user and password in db.properties.";
        }
        if (state.startsWith("42")) {
            return "Database or table not found. Run the SQL script vehicle_service_db.sql.";
        }
        if (state.startsWith("22")) {
            return "One value is too long or has the wrong format.";
        }
        return "Database error: " + e.getMessage();
    }
}