package application;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.function.Function;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;

public class Main extends Application {

    private final TextField customerIdField = new TextField();
    private final TextField customerNameField = new TextField();
    private final TextField phoneField = new TextField();
    private final TextField registrationField = new TextField();
    private final TextField modelField = new TextField();
    private final ComboBox<String> serviceTypeBox = new ComboBox<>();
    private final DatePicker datePicker = new DatePicker();
    private final ComboBox<String> timeBox = new ComboBox<>();

    private final Button bookButton = new Button("Book Service");
    private final Button viewButton = new Button("View Bookings");

    private final TableView<ServiceBooking> table = new TableView<>();
    private final Label statusLabel = new Label("Ready.");

    private final BookingDAO dao = new BookingDAO();

    // Builds the window. BorderPane is the main layout.
    @Override
    public void start(Stage stage) {
        setUpChoices();
        setUpTable();
        setUpEvents();

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));

        Label title = new Label("Vehicle Service Booking System");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        BorderPane.setMargin(title, new Insets(0, 0, 15, 0));

        root.setTop(title);
        root.setLeft(createForm());
        root.setCenter(table);
        root.setBottom(statusLabel);

        BorderPane.setMargin(table, new Insets(0, 0, 0, 15));
        BorderPane.setMargin(statusLabel, new Insets(15, 0, 0, 0));
        statusLabel.setWrapText(true);

        stage.setTitle("Vehicle Service Booking System");
        stage.setScene(new Scene(root, 1300, 600));
        stage.show();
    }

    // GridPane arranges the form in rows and columns.
    private GridPane createForm() {
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);

        form.addRow(0, new Label("Customer ID:"), customerIdField);
        form.addRow(1, new Label("Customer Name:"), customerNameField);
        form.addRow(2, new Label("Phone Number:"), phoneField);
        form.addRow(3, new Label("Vehicle Registration:"), registrationField);
        form.addRow(4, new Label("Vehicle Make and Model:"), modelField);
        form.addRow(5, new Label("Service Type:"), serviceTypeBox);
        form.addRow(6, new Label("Appointment Date:"), datePicker);
        form.addRow(7, new Label("Appointment Time:"), timeBox);

        HBox buttons = new HBox(10, bookButton, viewButton);
        form.add(buttons, 1, 8);

        return form;
    }

    private void setUpChoices() {
        serviceTypeBox.getItems().addAll(
                "Oil Change", "Tire Service", "Brake Inspection", "General Maintenance");
        timeBox.getItems().addAll(
                "09:00", "10:00", "11:00", "12:00", "13:00", "14:00", "15:00", "16:00");

        serviceTypeBox.setPromptText("Select a service");
        timeBox.setPromptText("Select a time");
        serviceTypeBox.setMaxWidth(Double.MAX_VALUE);
        timeBox.setMaxWidth(Double.MAX_VALUE);
        datePicker.setPromptText("yyyy-MM-dd");

        DateTimeFormatter format =
                DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

        // Input validation: an invalid typed date becomes null instead of crashing.
        datePicker.setConverter(new StringConverter<LocalDate>() {
            @Override
            public String toString(LocalDate date) {
                return date == null ? "" : format.format(date);
            }

            @Override
            public LocalDate fromString(String text) {
                try {
                    return LocalDate.parse(text.trim(), format);
                } catch (DateTimeParseException e) {
                    return null;
                }
            }
        });
    }

    private void setUpTable() {
        addColumn("ID", 45, b -> String.valueOf(b.getBookingId()));
        addColumn("Customer ID", 90, ServiceBooking::getCustomerId);
        addColumn("Name", 120, ServiceBooking::getCustomerName);
        addColumn("Phone", 120, ServiceBooking::getPhoneNumber);
        addColumn("Plate", 80, ServiceBooking::getVehicleRegistration);
        addColumn("Vehicle", 120, ServiceBooking::getVehicleModel);
        addColumn("Service", 130, ServiceBooking::getServiceType);
        addColumn("Date", 90, b -> b.getAppointmentDate().toString());
        addColumn("Time", 55, ServiceBooking::getAppointmentTime);
        table.setPlaceholder(new Label("Click View Bookings to load the records."));
    }

    private void addColumn(String header, int width, Function<ServiceBooking, String> value) {
        TableColumn<ServiceBooking, String> column = new TableColumn<>(header);
        column.setPrefWidth(width);
        column.setCellValueFactory(cell -> new SimpleStringProperty(value.apply(cell.getValue())));
        table.getColumns().add(column);
    }

    // Event handling: connects each button to its method.
    private void setUpEvents() {
        bookButton.setOnAction(event -> handleBookService());
        viewButton.setOnAction(event -> handleViewBookings());
    }

    // Book Service: collect values, validate, then INSERT in the background.
    private void handleBookService() {
        try {
            String customerId = customerIdField.getText().trim();
            String name = customerNameField.getText().trim();
            String phone = phoneField.getText().trim();
            String registration = registrationField.getText().trim();
            String model = modelField.getText().trim();
            String service = serviceTypeBox.getValue();
            LocalDate date = datePicker.getValue();
            String time = timeBox.getValue();

            // Input validation: if there is an error, show it and stop.
            String error = InputValidator.validate(
                    customerId, name, phone, registration, model, service, date, time);
            if (error != null) {
                showError(error);
                return;
            }

            ServiceBooking booking = new ServiceBooking(0, customerId, name, phone,
                    registration.toUpperCase(), model, service, date, time);

            bookButton.setDisable(true);
            showInfo("Saving booking...");

            runInBackground(new InsertBookingTask(dao, booking,
                    this::onBookingSaved,
                    message -> {
                        bookButton.setDisable(false);
                        showError(message);
                    }), "insert-booking-thread");

        } catch (RuntimeException e) {
            // Exception handling: safety net for unexpected errors.
            e.printStackTrace();
            bookButton.setDisable(false);
            showError("Unexpected error. Please check the form and try again.");
        }
    }

    // View Bookings: SELECT in the background and fill the TableView.
    private void handleViewBookings() {
        viewButton.setDisable(true);
        showInfo("Loading bookings...");

        runInBackground(new LoadBookingsTask(dao,
                this::onBookingsLoaded,
                message -> {
                    viewButton.setDisable(false);
                    showError(message);
                }), "load-bookings-thread");
    }

    // Background thread: start() creates a new thread. Calling run() directly would not.
    private void runInBackground(Runnable task, String threadName) {
        Thread thread = new Thread(task, threadName);
        thread.setDaemon(true);
        thread.start();
    }

    private void onBookingSaved(int newId) {
        bookButton.setDisable(false);
        clearForm();
        showSuccess("Booking saved successfully. Booking ID: " + newId);
    }

    private void onBookingsLoaded(List<ServiceBooking> bookings) {
        viewButton.setDisable(false);
        table.setItems(FXCollections.observableArrayList(bookings));
        showSuccess(bookings.size() + " booking(s) loaded.");
    }

    private void clearForm() {
        customerIdField.clear();
        customerNameField.clear();
        phoneField.clear();
        registrationField.clear();
        modelField.clear();
        serviceTypeBox.setValue(null);
        datePicker.setValue(null);
        datePicker.getEditor().clear();
        timeBox.setValue(null);
    }

    private void showSuccess(String message) { showStatus(message, "green"); }
    private void showError(String message)   { showStatus(message, "red"); }
    private void showInfo(String message)    { showStatus(message, "black"); }

    private void showStatus(String message, String color) {
        statusLabel.setText(message);
        statusLabel.setStyle("-fx-text-fill: " + color + ";");
    }

    public static void main(String[] args) {
        launch(args);
    }
}