package application;

import java.sql.SQLException;
import java.util.List;
import java.util.function.Consumer;

import javafx.application.Platform;

// Runnable class: does the SELECT in a background thread.
public class LoadBookingsTask implements Runnable {

    private final BookingDAO dao;
    private final Consumer<List<ServiceBooking>> onSuccess;
    private final Consumer<String> onError;

    public LoadBookingsTask(BookingDAO dao, Consumer<List<ServiceBooking>> onSuccess,
                            Consumer<String> onError) {
        this.dao = dao;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    // run() is executed by the new thread after thread.start().
    @Override
    public void run() {
        System.out.println("SELECT running on: " + Thread.currentThread().getName());

        try {
            List<ServiceBooking> bookings = dao.findAll();
            // Platform.runLater(): the table is updated on the JavaFX Application Thread.
            Platform.runLater(() -> onSuccess.accept(bookings));

        } catch (SQLException e) {
            // Exception handling: database errors are shown to the user.
            e.printStackTrace();
            Platform.runLater(() -> onError.accept(ErrorMessages.from(e)));

        } catch (RuntimeException e) {
            e.printStackTrace();
            Platform.runLater(() -> onError.accept("Unexpected error while loading the bookings."));
        }
    }
}