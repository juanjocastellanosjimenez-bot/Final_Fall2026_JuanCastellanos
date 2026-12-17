# Vehicle Service Booking System

JavaFX desktop application that saves and shows vehicle service bookings (JDBC + MySQL).

## Requirements
- Eclipse, JDK 25 (compiler compliance 25), JavaFX SDK 25
- MySQL Server and MySQL Connector/J (JAR)
- No Maven, no Gradle

## Setup
1. Run `sql/vehicle_service_db.sql` in MySQL Workbench.
2. Copy `db.properties.example` to `db.properties` in the project root and set your password.
3. In Eclipse create a Java project (JavaSE-25) and add the `src` files.
4. Build Path > Modulepath: add a User Library with the JARs in `javafx-sdk-25/lib`.
5. Build Path > Classpath: add the MySQL Connector/J JAR.
6. Run Configurations > Arguments > VM arguments:
   `--module-path "PATH_TO/javafx-sdk-25/lib" --add-modules javafx.controls --enable-native-access=javafx.graphics`
7. Run `application.Main` as a Java Application.

## Structure
| File | Responsibility |
|---|---|
| Main.java | User interface and button events |
| ServiceBooking.java | Data of one booking |
| DBConnection.java | Opens the JDBC connection |
| BookingDAO.java | INSERT and SELECT with PreparedStatement |
| InsertBookingTask.java | Runnable: background INSERT |
| LoadBookingsTask.java | Runnable: background SELECT |
| InputValidator.java | Form validation |
| ErrorMessages.java | Friendly database error messages |
