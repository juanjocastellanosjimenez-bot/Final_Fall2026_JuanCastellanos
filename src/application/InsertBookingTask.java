package application;

import java.sql.SQLException;
import java.util.function.Consumer;

import javafx.application.Platform;

// Runnable class: does the INSERT in a background thread.
public class InsertBookingTask implements Runnable {

    private final BookingDAO dao;
    private final ServiceBooking booking;
    private final Consumer<Integer> onSuccess;
    private final Consumer<String> onError;

    public InsertBookingTask(BookingDAO dao, ServiceBooking booking,
                             Consumer<Integer> onSuccess, Consumer<String> onError) {
        this.dao = dao;
        this.booking = booking;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    // run() is executed by the new thread after thread.start().
    @Override
    public void run() {
        System.out.println("INSERT running on: " + Thread.currentThread().getName());

        try {
            int newId = dao.insert(booking);

            // Platform.runLater(): sends the UI update to the JavaFX Application Thread.
            Platform.runLater(() -> onSuccess.accept(newId));

        } catch (SQLException e) {
            // Exception handling: database errors are shown to the user, the app does not close.
            e.printStackTrace();
            Platform.runLater(() -> onError.accept(ErrorMessages.from(e)));

        } catch (RuntimeException e) {
            e.printStackTrace();
            Platform.runLater(() -> onError.accept("Unexpected error while saving the booking."));
        }
    }
}