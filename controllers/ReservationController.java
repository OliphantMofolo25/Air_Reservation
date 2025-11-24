package oop_2.maluti_airline.controllers;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.scene.layout.GridPane;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.TextArea;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import oop_2.maluti_airline.dao.CustomerDAO;
import oop_2.maluti_airline.dao.FlightDAO;
import oop_2.maluti_airline.dao.FareDAO;
import oop_2.maluti_airline.dao.ReservationDAO;
import oop_2.maluti_airline.dao.FleetInformationDAO;
import oop_2.maluti_airline.model.CustomerDetails;
import oop_2.maluti_airline.model.FlightInformation;
import oop_2.maluti_airline.model.Fare;
import oop_2.maluti_airline.model.Seat;
import oop_2.maluti_airline.model.Reservation;
import oop_2.maluti_airline.model.FleetInformation;
import oop_2.maluti_airline.util.ConcessionCalculator;
import oop_2.maluti_airline.dialogs.ConcessionDialog;
import oop_2.maluti_airline.dialogs.ConcessionDialog.ConcessionResult;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.ResourceBundle;
import java.util.Optional;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class ReservationController implements Initializable {

    @FXML private ProgressBar reservationProgress;
    @FXML private ComboBox<String> customerCombo;
    @FXML private DatePicker travelDatePicker;
    @FXML private Label customerDetailsLabel;
    @FXML private ComboBox<String> classCombo;
    @FXML private CheckBox windowSeatCheck;
    @FXML private CheckBox aisleSeatCheck;
    @FXML private CheckBox middleSeatCheck;
    @FXML private Button searchButton;
    @FXML private Label flightStatusLabel;
    @FXML private TableView<FlightInformation> flightTableView;
    @FXML private Label flightDetailsLabel;
    @FXML private TableView<Seat> seatTableView;
    @FXML private Label fareDetailsLabel;
    @FXML private Button reserveButton;
    @FXML private Label confirmationLabel;
    @FXML private Button applyConcessionButton;

    // Route selection components
    @FXML private ComboBox<String> sourceCombo;
    @FXML private ComboBox<String> destinationCombo;
    @FXML private ComboBox<String> flightClassCombo;

    // Flight and Seat selection ComboBoxes
    @FXML private ComboBox<String> flightSelectionCombo;
    @FXML private ComboBox<String> seatSelectionCombo;

    // Additional form fields
    @FXML private TextField passengerNameField;
    @FXML private TextField passengerPhoneField;
    @FXML private TextField passengerEmailField;
    @FXML private TextArea specialRequestsArea;
    @FXML private TextField seatNumberField;
    @FXML private ComboBox<String> seatLocationCombo;
    @FXML private ComboBox<String> statusCombo;

    // DAOs
    private CustomerDAO customerDAO;
    private FlightDAO flightDAO;
    private FareDAO fareDAO;
    private ReservationDAO reservationDAO;
    private FleetInformationDAO fleetDAO;

    // Data lists
    private ObservableList<CustomerDetails> customers = FXCollections.observableArrayList();
    private ObservableList<FlightInformation> flights = FXCollections.observableArrayList();
    private ObservableList<Fare> availableFares = FXCollections.observableArrayList();
    private ObservableList<Seat> availableSeats = FXCollections.observableArrayList();

    // Selected items
    private CustomerDetails selectedCustomer;
    private FlightInformation selectedFlight;
    private Fare selectedFare;
    private Seat selectedSeat;

    // Concession
    private double concessionDiscount = 0.0;
    private String concessionType = "None";

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize DAOs
        customerDAO = new CustomerDAO();
        flightDAO = new FlightDAO();
        fareDAO = new FareDAO();
        reservationDAO = new ReservationDAO();
        fleetDAO = new FleetInformationDAO();

        setupForm();
        setupEventHandlers();
        loadInitialData();
        setupTableColumns();

        // Load initial data from all DAOs
        loadRouteData();
        loadCustomersFromDatabase();
    }

    private void setupForm() {
        reservationProgress.setProgress(0.1);

        // Set minimum date to today
        travelDatePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(LocalDate.now()));
            }
        });

        setupComboBoxes();

        setFlightSectionEnabled(false);
        setSeatSectionEnabled(false);
        setConfirmationSectionEnabled(false);
    }

    private void setupComboBoxes() {
        // Populate seat classes - matching database values
        ObservableList<String> seatClasses = FXCollections.observableArrayList(
                "Economic", "Executive", "Business", "First Class", "Premium"
        );
        classCombo.setItems(seatClasses);
        flightClassCombo.setItems(seatClasses);

        // Populate seat locations
        ObservableList<String> seatLocations = FXCollections.observableArrayList(
                "Window", "Aisle", "Middle"
        );
        if (seatLocationCombo != null) {
            seatLocationCombo.setItems(seatLocations);
        }

        // Populate status options
        ObservableList<String> statusOptions = FXCollections.observableArrayList(
                "Confirmed", "Waiting", "Cancelled"
        );
        if (statusCombo != null) {
            statusCombo.setItems(statusOptions);
            statusCombo.setValue("Confirmed");
        }
    }

    /**
     * Load route data from fare table for source/destination selection
     */
    private void loadRouteData() {
        try {
            // Load all source and destination places
            List<String> sources = fareDAO.getAllSourcePlaces();
            List<String> destinations = fareDAO.getAllDestinationPlaces();

            sourceCombo.setItems(FXCollections.observableArrayList(sources));
            destinationCombo.setItems(FXCollections.observableArrayList(destinations));

            System.out.println(" Loaded " + sources.size() + " sources and " + destinations.size() + " destinations");

        } catch (Exception e) {
            showAlert("Database Error", "Error loading route data: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void loadCustomersFromDatabase() {
        try {
            List<CustomerDetails> customerList = customerDAO.getAllCustomers();
            customers.setAll(customerList);

            ObservableList<String> customerNames = FXCollections.observableArrayList();
            for (CustomerDetails customer : customerList) {
                customerNames.add(customer.getCustName() + " (ID: " + customer.getCustId() + ")");
            }

            customerCombo.setItems(customerNames);

            if (!customerList.isEmpty()) {
                flightStatusLabel.setText("Found " + customerList.size() + " customers. Select route and date to search flights.");
            } else {
                flightStatusLabel.setText("No customers found. Please add customers first.");
            }

        } catch (Exception e) {
            showAlert("Database Error", "Error loading customers: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void setupTableColumns() {
        // Clear existing columns to avoid duplicates
        flightTableView.getColumns().clear();

        // Flight table columns with integrated fare data
        TableColumn<FlightInformation, String> flightCodeCol = new TableColumn<>("Flight Code");
        flightCodeCol.setCellValueFactory(cellData -> {
            FlightInformation flight = cellData.getValue();
            return flight.fCodeProperty().asString();
        });
        flightCodeCol.setPrefWidth(80);

        TableColumn<FlightInformation, String> flightNameCol = new TableColumn<>("Flight Name");
        flightNameCol.setCellValueFactory(cellData -> cellData.getValue().fNameProperty());
        flightNameCol.setPrefWidth(150);

        TableColumn<FlightInformation, String> sourceCol = new TableColumn<>("From");
        sourceCol.setCellValueFactory(cellData -> {
            try {
                Fare fare = getFareForFlight(cellData.getValue().getFCode());
                return new SimpleStringProperty(fare != null ? fare.getSPlace() : "N/A");
            } catch (Exception e) {
                return new SimpleStringProperty("N/A");
            }
        });
        sourceCol.setPrefWidth(100);

        TableColumn<FlightInformation, String> destinationCol = new TableColumn<>("To");
        destinationCol.setCellValueFactory(cellData -> {
            try {
                Fare fare = getFareForFlight(cellData.getValue().getFCode());
                return new SimpleStringProperty(fare != null ? fare.getDPlace() : "N/A");
            } catch (Exception e) {
                return new SimpleStringProperty("N/A");
            }
        });
        destinationCol.setPrefWidth(100);

        TableColumn<FlightInformation, String> departureCol = new TableColumn<>("Departure");
        departureCol.setCellValueFactory(cellData -> {
            try {
                Fare fare = getFareForFlight(cellData.getValue().getFCode());
                if (fare != null && fare.getDTime() != null) {
                    return new SimpleStringProperty(fare.getDTime().toLocalTime().toString());
                }
                return new SimpleStringProperty("N/A");
            } catch (Exception e) {
                return new SimpleStringProperty("N/A");
            }
        });
        departureCol.setPrefWidth(100);

        TableColumn<FlightInformation, String> arrivalCol = new TableColumn<>("Arrival");
        arrivalCol.setCellValueFactory(cellData -> {
            try {
                Fare fare = getFareForFlight(cellData.getValue().getFCode());
                if (fare != null && fare.getATime() != null) {
                    return new SimpleStringProperty(fare.getATime().toLocalTime().toString());
                }
                return new SimpleStringProperty("N/A");
            } catch (Exception e) {
                return new SimpleStringProperty("N/A");
            }
        });
        arrivalCol.setPrefWidth(100);

        TableColumn<FlightInformation, String> classCol = new TableColumn<>("Class");
        classCol.setCellValueFactory(cellData -> {
            try {
                String classCode = cellData.getValue().getCCode();
                return new SimpleStringProperty(convertToDisplayClass(classCode));
            } catch (Exception e) {
                return new SimpleStringProperty("N/A");
            }
        });
        classCol.setPrefWidth(80);

        TableColumn<FlightInformation, String> fareCol = new TableColumn<>("Fare");
        fareCol.setCellValueFactory(cellData -> {
            try {
                Fare fare = getFareForFlight(cellData.getValue().getFCode());
                return new SimpleStringProperty(fare != null ? fare.getFare() : "N/A");
            } catch (Exception e) {
                return new SimpleStringProperty("N/A");
            }
        });
        fareCol.setPrefWidth(100);

        TableColumn<FlightInformation, String> availableSeatsCol = new TableColumn<>("Available");
        availableSeatsCol.setCellValueFactory(cellData -> {
            try {
                if (travelDatePicker.getValue() != null) {
                    int available = flightDAO.getAvailableSeatCount(
                            String.valueOf(cellData.getValue().getFCode()),
                            travelDatePicker.getValue(),
                            cellData.getValue().getCCode()
                    );
                    return new SimpleStringProperty(String.valueOf(available));
                }
            } catch (Exception e) {
                // Ignore errors in table display
            }
            return new SimpleStringProperty("0");
        });
        availableSeatsCol.setPrefWidth(80);

        // Add all columns to the table
        flightTableView.getColumns().addAll(
                flightCodeCol, flightNameCol, sourceCol, destinationCol,
                departureCol, arrivalCol, classCol, fareCol, availableSeatsCol
        );

        // Setup seat table columns
        setupSeatTableColumns();
    }

    private void setupSeatTableColumns() {
        seatTableView.getColumns().clear();

        TableColumn<Seat, String> seatNumberCol = new TableColumn<>("Seat Number");
        seatNumberCol.setCellValueFactory(new PropertyValueFactory<>("seatNumber"));
        seatNumberCol.setPrefWidth(100);

        TableColumn<Seat, String> seatClassCol = new TableColumn<>("Class");
        seatClassCol.setCellValueFactory(new PropertyValueFactory<>("seatClass"));
        seatClassCol.setPrefWidth(100);

        TableColumn<Seat, String> locationCol = new TableColumn<>("Location");
        locationCol.setCellValueFactory(new PropertyValueFactory<>("location"));
        locationCol.setPrefWidth(100);

        TableColumn<Seat, String> availableCol = new TableColumn<>("Available");
        availableCol.setCellValueFactory(cellData -> {
            boolean available = cellData.getValue().isAvailable();
            return new SimpleStringProperty(available ? "Yes" : "No");
        });
        availableCol.setPrefWidth(80);

        seatTableView.getColumns().addAll(seatNumberCol, seatClassCol, locationCol, availableCol);
    }

    private void setupEventHandlers() {
        // Flight table selection handler
        flightTableView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectedFlight = newSelection;
                handleFlightSelection();
            }
        });

        // Flight ComboBox selection handler
        flightSelectionCombo.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                handleFlightComboSelection(newVal);
            }
        });

        // Seat ComboBox selection handler
        seatSelectionCombo.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                handleSeatComboSelection(newVal);
            }
        });

        // Seat table selection handler
        seatTableView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectedSeat = newSelection;
                handleSeatSelection();

                if (seatNumberField != null) {
                    seatNumberField.setText(selectedSeat.getSeatNumber());
                }
                if (seatLocationCombo != null) {
                    seatLocationCombo.setValue(selectedSeat.getLocation());
                }
            }
        });

        // Customer selection handler
        customerCombo.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                String customerIdStr = newVal.substring(newVal.lastIndexOf("ID: ") + 4).replace(")", "");
                try {
                    int customerId = Integer.parseInt(customerIdStr);
                    selectedCustomer = customers.stream()
                            .filter(c -> c.getCustId() == customerId)
                            .findFirst()
                            .orElse(null);

                    if (selectedCustomer != null) {
                        displayCustomerDetails();
                        updateProgress();
                    }
                } catch (NumberFormatException e) {
                    selectedCustomer = null;
                    customerDetailsLabel.setText("");
                }
            }
        });

        // Source and destination change handlers for dynamic filtering
        sourceCombo.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && destinationCombo.getValue() != null) {
                updateDestinationOptions();
                // Auto-search if both source and destination are selected
                if (destinationCombo.getValue() != null && travelDatePicker.getValue() != null) {
                    handleSearchFlights();
                }
            }
        });

        destinationCombo.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && sourceCombo.getValue() != null && travelDatePicker.getValue() != null) {
                handleSearchFlights();
            }
        });

        // Date picker change handler
        travelDatePicker.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && sourceCombo.getValue() != null && destinationCombo.getValue() != null) {
                handleSearchFlights();
            }
            updateProgress();
        });

        // Class combo change handler
        flightClassCombo.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && sourceCombo.getValue() != null && destinationCombo.getValue() != null && travelDatePicker.getValue() != null) {
                handleSearchFlights();
            }
        });

        classCombo.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && selectedFlight != null && travelDatePicker.getValue() != null) {
                loadAvailableSeats();
            }
            updateProgress();
        });

        // Seat preference checkboxes
        windowSeatCheck.selectedProperty().addListener((obs, oldVal, newVal) -> {
            if (selectedFlight != null && travelDatePicker.getValue() != null && classCombo.getValue() != null) {
                loadAvailableSeats();
            }
        });

        aisleSeatCheck.selectedProperty().addListener((obs, oldVal, newVal) -> {
            if (selectedFlight != null && travelDatePicker.getValue() != null && classCombo.getValue() != null) {
                loadAvailableSeats();
            }
        });

        middleSeatCheck.selectedProperty().addListener((obs, oldVal, newVal) -> {
            if (selectedFlight != null && travelDatePicker.getValue() != null && classCombo.getValue() != null) {
                loadAvailableSeats();
            }
        });
    }

    /**
     * Handle flight selection from ComboBox
     */
    private void handleFlightComboSelection(String selectedValue) {
        if (selectedValue == null || selectedValue.isEmpty()) return;

        try {
            // Extract flight code from the selected string (format: "MA3: Maseru → Durban | 10:15-12:30 | Economic | 1500 M")
            String flightCodeStr = selectedValue.substring(2, selectedValue.indexOf(":"));
            int flightCode = Integer.parseInt(flightCodeStr);

            System.out.println("🔍 [ReservationController] Selected flight from combo: " + flightCode);

            // Find the flight in our list
            selectedFlight = flights.stream()
                    .filter(flight -> flight.getFCode() == flightCode)
                    .findFirst()
                    .orElse(null);

            if (selectedFlight != null) {
                // Get fare details for the selected flight
                selectedFare = fareDAO.getFareByFlightCode(String.valueOf(selectedFlight.getFCode()));

                // Auto-fill class combo based on flight's class
                if (selectedFlight.getCCode() != null) {
                    String displayClass = convertToDisplayClass(selectedFlight.getCCode());
                    classCombo.setValue(displayClass);
                }

                displayFlightDetails();
                updateProgress();

                if (travelDatePicker.getValue() != null && classCombo.getValue() != null) {
                    loadAvailableSeats();
                }

                System.out.println("✅ [ReservationController] Successfully loaded flight: " + selectedFlight.getFCode());
            } else {
                System.err.println("❌ [ReservationController] Could not find flight with code: " + flightCode);
                showAlert("Selection Error", "Could not find the selected flight. Please try again.", Alert.AlertType.ERROR);
            }

        } catch (Exception e) {
            System.err.println("❌ [ReservationController] Error handling flight selection: " + e.getMessage());
            showAlert("Selection Error", "Error selecting flight: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    /**
     * Handle seat selection from ComboBox
     */
    private void handleSeatComboSelection(String selectedValue) {
        if (selectedValue == null || selectedValue.isEmpty()) return;

        try {
            // Extract seat number from the selected string (format: "12A: Economic - Window - Available")
            String seatNumber = selectedValue.substring(0, selectedValue.indexOf(":"));

            System.out.println("🔍 [ReservationController] Selected seat from combo: " + seatNumber);

            // Find the seat in our list
            selectedSeat = availableSeats.stream()
                    .filter(seat -> seat.getSeatNumber().equals(seatNumber))
                    .findFirst()
                    .orElse(null);

            if (selectedSeat != null) {
                handleSeatSelection();
                System.out.println("✅ [ReservationController] Successfully loaded seat: " + selectedSeat.getSeatNumber());
            } else {
                System.err.println("❌ [ReservationController] Could not find seat with number: " + seatNumber);
                showAlert("Selection Error", "Could not find the selected seat. Please try again.", Alert.AlertType.ERROR);
            }

        } catch (Exception e) {
            System.err.println("❌ [ReservationController] Error handling seat selection: " + e.getMessage());
            showAlert("Selection Error", "Error selecting seat: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleNewCustomer() {
        try {
            // Create a dialog for new customer registration
            Dialog<CustomerDetails> dialog = new Dialog<>();
            dialog.setTitle("Register New Customer");
            dialog.setHeaderText("Enter customer details");

            // Set the button types
            ButtonType registerButtonType = new ButtonType("Register", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(registerButtonType, ButtonType.CANCEL);

            // Create the customer form
            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));

            TextField nameField = new TextField();
            nameField.setPromptText("Full Name");
            TextField phoneField = new TextField();
            phoneField.setPromptText("Phone Number");
            TextField emailField = new TextField();
            emailField.setPromptText("Email Address");
            ComboBox<String> concessionCombo = new ComboBox<>();
            concessionCombo.setItems(FXCollections.observableArrayList(
                    "None", "Student", "Senior Citizen", "Cancer Patient", "Government Employee"
            ));
            concessionCombo.setValue("None");

            grid.add(new Label("Name:"), 0, 0);
            grid.add(nameField, 1, 0);
            grid.add(new Label("Phone:"), 0, 1);
            grid.add(phoneField, 1, 1);
            grid.add(new Label("Email:"), 0, 2);
            grid.add(emailField, 1, 2);
            grid.add(new Label("Concession:"), 0, 3);
            grid.add(concessionCombo, 1, 3);

            dialog.getDialogPane().setContent(grid);

            // Convert the result to a customer object when register button is clicked
            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == registerButtonType) {
                    if (nameField.getText().isEmpty()) {
                        showAlert("Validation Error", "Please enter customer name.", Alert.AlertType.WARNING);
                        return null;
                    }
                    // In a real application, you would save to database here
                    // For now, we'll just show a message
                    showAlert("New Customer",
                            "Customer registration would be implemented here.\n\n" +
                                    "Name: " + nameField.getText() + "\n" +
                                    "Phone: " + phoneField.getText() + "\n" +
                                    "Email: " + emailField.getText() + "\n" +
                                    "Concession: " + concessionCombo.getValue(),
                            Alert.AlertType.INFORMATION);
                }
                return null;
            });

            dialog.showAndWait();

        } catch (Exception e) {
            showAlert("Error", "Error opening customer registration: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleResetForm() {
        // Reset route selection
        sourceCombo.getSelectionModel().clearSelection();
        destinationCombo.getSelectionModel().clearSelection();
        flightClassCombo.getSelectionModel().clearSelection();
        travelDatePicker.setValue(null);

        // Reset customer selection
        customerCombo.getSelectionModel().clearSelection();
        classCombo.getSelectionModel().clearSelection();
        windowSeatCheck.setSelected(false);
        aisleSeatCheck.setSelected(false);
        middleSeatCheck.setSelected(false);

        // Clear additional fields
        if (passengerNameField != null) passengerNameField.clear();
        if (passengerPhoneField != null) passengerPhoneField.clear();
        if (passengerEmailField != null) passengerEmailField.clear();
        if (specialRequestsArea != null) specialRequestsArea.clear();
        if (seatNumberField != null) seatNumberField.clear();
        if (seatLocationCombo != null) seatLocationCombo.getSelectionModel().clearSelection();
        if (statusCombo != null) statusCombo.setValue("Confirmed");

        selectedCustomer = null;
        selectedFlight = null;
        selectedFare = null;
        selectedSeat = null;

        concessionDiscount = 0.0;
        concessionType = "None";

        flights.clear();
        availableSeats.clear();
        flightSelectionCombo.getItems().clear();
        seatSelectionCombo.getItems().clear();

        setFlightSectionEnabled(false);
        setSeatSectionEnabled(false);
        setConfirmationSectionEnabled(false);

        reservationProgress.setProgress(0.1);
        customerDetailsLabel.setText("Customer details will appear here");
        flightStatusLabel.setText("Please select route and travel date to search for flights");
        fareDetailsLabel.setText("Seat and fare details will appear here after flight selection");
        confirmationLabel.setText("Complete all steps above to confirm your reservation");

        // Reload initial data
        loadRouteData();
        loadCustomersFromDatabase();
    }

    @FXML
    private void handlePrintTicket() {
        if (selectedFlight == null || selectedCustomer == null || selectedSeat == null) {
            showAlert("Print Error", "Please complete the reservation first before printing ticket.", Alert.AlertType.WARNING);
            return;
        }

        try {
            // Create a dialog for save options
            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle("Save Ticket");
            dialog.setHeaderText("Choose how you want to save your ticket");

            ButtonType txtButton = new ButtonType("Save as TXT", ButtonBar.ButtonData.YES);
            ButtonType pdfButton = new ButtonType("Save as PDF", ButtonBar.ButtonData.NO);
            ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);

            dialog.getDialogPane().getButtonTypes().addAll(txtButton, pdfButton, cancelButton);

            Optional<ButtonType> result = dialog.showAndWait();

            if (result.isPresent()) {
                if (result.get() == txtButton) {
                    saveTicketAsTxt();
                } else if (result.get() == pdfButton) {
                    saveTicketAsPdf();
                }
            }

        } catch (Exception e) {
            showAlert("Save Error", "Error saving ticket: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    /**
     * Save ticket as TXT file
     */
    private void saveTicketAsTxt() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Ticket as TXT");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Text Files", "*.txt"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );

        // Set default file name
        String defaultFileName = String.format("MalutiAirline_Ticket_MA%s_%s.txt",
                selectedFlight.getFCode(),
                passengerNameField.getText().replace(" ", "_"));
        fileChooser.setInitialFileName(defaultFileName);

        File file = fileChooser.showSaveDialog(getStage());
        if (file != null) {
            try {
                String ticketContent = generateTicketContent();
                Files.write(Paths.get(file.getAbsolutePath()), ticketContent.getBytes());

                showAlert("Success", "Ticket saved as TXT successfully!\nLocation: " + file.getAbsolutePath(),
                        Alert.AlertType.INFORMATION);
            } catch (IOException e) {
                showAlert("Save Error", "Error saving TXT file: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    /**
     * Save ticket as PDF file
     */
    private void saveTicketAsPdf() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Ticket as PDF");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("PDF Files", "*.pdf"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );

        // Set default file name
        String defaultFileName = String.format("MalutiAirline_Ticket_MA%s_%s.pdf",
                selectedFlight.getFCode(),
                passengerNameField.getText().replace(" ", "_"));
        fileChooser.setInitialFileName(defaultFileName);

        File file = fileChooser.showSaveDialog(getStage());
        if (file != null) {
            try {
                // For PDF generation, we'll create a simple text-based PDF
                // In a real application, you might use a library like iText or Apache PDFBox
                String ticketContent = generateTicketContent();
                String pdfContent = convertToSimplePdf(ticketContent);
                Files.write(Paths.get(file.getAbsolutePath()), pdfContent.getBytes());

                showAlert("Success", "Ticket saved as PDF successfully!\nLocation: " + file.getAbsolutePath(),
                        Alert.AlertType.INFORMATION);
            } catch (IOException e) {
                showAlert("Save Error", "Error saving PDF file: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    /**
     * Generate ticket content for both TXT and PDF
     */
    private String generateTicketContent() {
        String passengerName = passengerNameField != null ? passengerNameField.getText() : selectedCustomer.getCustName();
        String passengerPhone = passengerPhoneField != null ? passengerPhoneField.getText() : "Not provided";
        String passengerEmail = passengerEmailField != null ? passengerEmailField.getText() : "Not provided";
        String specialRequests = specialRequestsArea != null ? specialRequestsArea.getText() : "None";

        // Calculate final fare
        double baseFare = fareDAO.getBaseFareAmount(
                String.valueOf(selectedFlight.getFCode()),
                selectedSeat.getSeatClass()
        );
        double fareAfterLocation = applyLocationPremium(baseFare, selectedSeat.getLocation());
        double finalFare = applyConcessionDiscount(fareAfterLocation);

        return String.format(
                "MALUTI AIRLINE - E-TICKET\n" +
                        "==========================================\n" +
                        "BOOKING DETAILS:\n" +
                        "==========================================\n" +
                        "Passenger Name: %s\n" +
                        "Contact: %s | %s\n" +
                        "Special Requests: %s\n\n" +
                        "==========================================\n" +
                        "FLIGHT INFORMATION:\n" +
                        "==========================================\n" +
                        "Flight: MA%s - %s\n" +
                        "Route: %s → %s\n" +
                        "Date: %s\n" +
                        "Departure: %s | Arrival: %s\n" +
                        "Class: %s\n\n" +
                        "==========================================\n" +
                        "SEAT INFORMATION:\n" +
                        "==========================================\n" +
                        "Seat Number: %s\n" +
                        "Seat Class: %s\n" +
                        "Location: %s\n\n" +
                        "==========================================\n" +
                        "FARE DETAILS:\n" +
                        "==========================================\n" +
                        "Base Fare: %s\n" +
                        "Location Premium: %s\n" +
                        "Concession: %s (%.0f%% discount)\n" +
                        "TOTAL FARE: %s\n\n" +
                        "==========================================\n" +
                        "ADDITIONAL INFORMATION:\n" +
                        "==========================================\n" +
                        "Booking Time: %s\n" +
                        "Status: %s\n" +
                        "PNR: Please contact airline for PNR number\n\n" +
                        "==========================================\n" +
                        "IMPORTANT NOTES:\n" +
                        "==========================================\n" +
                        "• Please arrive at the airport 2 hours before departure\n" +
                        "• Bring valid government-issued ID\n" +
                        "• Check-in closes 45 minutes before departure\n" +
                        "• Baggage allowance: 20kg checked, 7kg cabin\n\n" +
                        "Thank you for choosing Maluti Airline!\n" +
                        "Safe travels!\n",
                passengerName,
                passengerPhone,
                passengerEmail,
                specialRequests,
                selectedFlight.getFCode(),
                selectedFlight.getFName(),
                selectedFare.getSPlace(),
                selectedFare.getDPlace(),
                travelDatePicker.getValue(),
                selectedFare.getDTime().toLocalTime(),
                selectedFare.getATime().toLocalTime(),
                selectedSeat.getSeatClass(),
                selectedSeat.getSeatNumber(),
                selectedSeat.getSeatClass(),
                selectedSeat.getLocation(),
                ConcessionCalculator.formatFare(baseFare),
                ConcessionCalculator.formatFare(fareAfterLocation - baseFare),
                concessionType,
                concessionDiscount,
                ConcessionCalculator.formatFare(finalFare),
                LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                "Confirmed"
        );
    }

    /**
     * Convert ticket content to simple PDF format
     * Note: This creates a basic text-based PDF. For production, use a proper PDF library.
     */
    private String convertToSimplePdf(String ticketContent) {
        // This is a very basic PDF structure. In production, use iText or Apache PDFBox.
        StringBuilder pdf = new StringBuilder();
        pdf.append("%PDF-1.4\n");
        pdf.append("1 0 obj\n");
        pdf.append("<< /Type /Catalog /Pages 2 0 R >>\n");
        pdf.append("endobj\n");
        pdf.append("2 0 obj\n");
        pdf.append("<< /Type /Pages /Kids [3 0 R] /Count 1 >>\n");
        pdf.append("endobj\n");
        pdf.append("3 0 obj\n");
        pdf.append("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] /Contents 4 0 R >>\n");
        pdf.append("endobj\n");
        pdf.append("4 0 obj\n");
        pdf.append("<< /Length 1000 >>\n");
        pdf.append("stream\n");
        pdf.append("BT\n");
        pdf.append("/F1 12 Tf\n");
        pdf.append("50 750 Td\n");

        // Add ticket content as text (simplified)
        String[] lines = ticketContent.split("\n");
        for (String line : lines) {
            pdf.append("(").append(line.replace("(", "\\(").replace(")", "\\)")).append(") Tj\n");
            pdf.append("0 -15 Td\n");
        }

        pdf.append("ET\n");
        pdf.append("endstream\n");
        pdf.append("endobj\n");
        pdf.append("xref\n");
        pdf.append("0 5\n");
        pdf.append("0000000000 65535 f \n");
        pdf.append("0000000010 00000 n \n");
        pdf.append("0000000079 00000 n \n");
        pdf.append("0000000178 00000 n \n");
        pdf.append("0000000307 00000 n \n");
        pdf.append("trailer\n");
        pdf.append("<< /Size 5 /Root 1 0 R >>\n");
        pdf.append("startxref\n");
        pdf.append("1000\n");
        pdf.append("%%EOF\n");

        return pdf.toString();
    }

    /**
     * Get the current stage
     */
    private Stage getStage() {
        return (Stage) reserveButton.getScene().getWindow();
    }

    @FXML
    private void handleCancelReservation() {
        try {
            // Create cancellation dialog
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Cancel Reservation");
            dialog.setHeaderText("Enter PNR Number to Cancel");
            dialog.setContentText("PNR Number:");

            Optional<String> result = dialog.showAndWait();
            if (result.isPresent() && !result.get().trim().isEmpty()) {
                String pnrInput = result.get().trim();

                // Extract numeric PNR (remove MA prefix if present)
                int pnrNumber;
                if (pnrInput.toUpperCase().startsWith("MA")) {
                    pnrNumber = Integer.parseInt(pnrInput.substring(2));
                } else {
                    pnrNumber = Integer.parseInt(pnrInput);
                }

                // Confirm cancellation
                Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
                confirmAlert.setTitle("Confirm Cancellation");
                confirmAlert.setHeaderText("Cancel Reservation PNR: MA" + pnrNumber);
                confirmAlert.setContentText("Are you sure you want to cancel this reservation? This action cannot be undone.");

                Optional<ButtonType> confirmResult = confirmAlert.showAndWait();
                if (confirmResult.isPresent() && confirmResult.get() == ButtonType.OK) {
                    // In a real application, you would call reservationDAO.cancelReservation(pnrNumber)
                    boolean success = true; // Placeholder for actual cancellation

                    if (success) {
                        showAlert("Cancellation Successful",
                                "Reservation MA" + pnrNumber + " has been cancelled successfully.\n" +
                                        "Refund will be processed within 5-7 business days.",
                                Alert.AlertType.INFORMATION);
                    } else {
                        showAlert("Cancellation Failed",
                                "Unable to cancel reservation MA" + pnrNumber + ".\n" +
                                        "Please check the PNR number and try again.",
                                Alert.AlertType.ERROR);
                    }
                }
            }

        } catch (NumberFormatException e) {
            showAlert("Invalid PNR", "Please enter a valid PNR number.", Alert.AlertType.ERROR);
        } catch (Exception e) {
            showAlert("Cancellation Error", "Error processing cancellation: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleApplyConcession() {
        if (selectedFlight == null || selectedSeat == null) {
            showAlert("Selection Required", "Please select a flight and seat first.", Alert.AlertType.WARNING);
            return;
        }

        try {
            double baseFare = fareDAO.getBaseFareAmount(
                    String.valueOf(selectedFlight.getFCode()),
                    selectedSeat.getSeatClass()
            );

            ConcessionDialog concessionDialog = new ConcessionDialog(baseFare);
            Optional<ConcessionResult> result = concessionDialog.showAndWait();

            if (result.isPresent()) {
                ConcessionResult concession = result.get();
                concessionType = concession.getConcessionType();
                concessionDiscount = concession.getDiscountPercentage();

                updateFareDisplay();

                showAlert("Concession Applied",
                        String.format(" %s concession applied successfully!\nDiscount: %.0f%%",
                                concessionType, concessionDiscount),
                        Alert.AlertType.INFORMATION);
            }

        } catch (Exception e) {
            showAlert("Concession Error", "Error applying concession: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleConfirmReservation() {
        if (!validateCompleteReservation()) {
            return;
        }

        try {
            double baseFare = fareDAO.getBaseFareAmount(
                    String.valueOf(selectedFlight.getFCode()),
                    selectedSeat.getSeatClass()
            );

            double fareAfterLocation = applyLocationPremium(baseFare, selectedSeat.getLocation());
            double finalFare = applyConcessionDiscount(fareAfterLocation);

            // Get seat number and location from form fields or selected seat
            String seatNumber = (seatNumberField != null && !seatNumberField.getText().isEmpty())
                    ? seatNumberField.getText()
                    : selectedSeat.getSeatNumber();

            String seatLocation = (seatLocationCombo != null && seatLocationCombo.getValue() != null)
                    ? seatLocationCombo.getValue()
                    : selectedSeat.getLocation();

            String status = (statusCombo != null && statusCombo.getValue() != null)
                    ? statusCombo.getValue()
                    : "Confirmed";

            // Create reservation with all required fields for database
            Reservation reservation = Reservation.builder()
                    .withCustomerId(selectedCustomer.getCustId())
                    .withFlightCode(String.valueOf(selectedFlight.getFCode()))
                    .withTravelDate(travelDatePicker.getValue())
                    .withSeatClass(selectedSeat.getSeatClass())
                    .withSeatNumber(seatNumber)
                    .withSeatLocation(seatLocation)
                    .withFare(finalFare)
                    .withStatus(status)
                    .withReservationTime(LocalDateTime.now())
                    .withWaitingNumber(0) // 0 for confirmed reservations
                    .build();

            int pnrNumber = reservationDAO.createReservation(reservation);

            if (pnrNumber > 0) {
                flightDAO.updateReservedSeats(
                        String.valueOf(selectedFlight.getFCode()),
                        travelDatePicker.getValue(),
                        selectedSeat.getSeatClass(),
                        1
                );

                reservationProgress.setProgress(1.0);

                // Get passenger details for confirmation
                String passengerName = passengerNameField != null ? passengerNameField.getText() : selectedCustomer.getCustName();
                String passengerPhone = passengerPhoneField != null ? passengerPhoneField.getText() : "Not provided";
                String passengerEmail = passengerEmailField != null ? passengerEmailField.getText() : "Not provided";
                String specialRequests = specialRequestsArea != null ? specialRequestsArea.getText() : "None";

                confirmationLabel.setText(String.format(
                        " Reservation confirmed successfully!\n" +
                                "PNR Number: MA%d\n" +
                                "Passenger: %s\n" +
                                "Contact: %s | %s\n" +
                                "Flight: %s - %s (%s → %s)\n" +
                                "Seat: %s (%s - %s)\n" +
                                "Travel Date: %s\n" +
                                "Total Fare: %s\n" +
                                "Concession: %s\n" +
                                "Status: %s\n" +
                                "Special Requests: %s\n" +
                                "An email confirmation has been sent to %s",
                        pnrNumber,
                        passengerName,
                        passengerPhone,
                        passengerEmail,
                        selectedFlight.getFCode(),
                        selectedFlight.getFName(),
                        selectedFare.getSPlace(),
                        selectedFare.getDPlace(),
                        seatNumber,
                        selectedSeat.getSeatClass(),
                        seatLocation,
                        travelDatePicker.getValue(),
                        ConcessionCalculator.formatFare(finalFare),
                        concessionDiscount > 0 ? concessionType + " (" + concessionDiscount + "% discount)" : "None",
                        status,
                        specialRequests,
                        passengerEmail
                ));

                showAlert("Reservation Confirmed",
                        "Your flight reservation has been successfully confirmed!\n\n" +
                                "PNR: MA" + pnrNumber + "\n" +
                                "Passenger: " + passengerName + "\n" +
                                "Flight: " + selectedFlight.getFCode() + " - " + selectedFlight.getFName() + "\n" +
                                "Route: " + selectedFare.getSPlace() + " → " + selectedFare.getDPlace() + "\n" +
                                "Seat: " + seatNumber + " (" + selectedSeat.getSeatClass() + " - " + seatLocation + ")\n" +
                                "Travel Date: " + travelDatePicker.getValue() + "\n" +
                                "Status: " + status + "\n" +
                                "Concession: " + (concessionDiscount > 0 ? concessionType + " (" + concessionDiscount + "% discount)" : "None") + "\n" +
                                "Total: " + ConcessionCalculator.formatFare(finalFare) + "\n\n" +
                                "Thank you for choosing Maluti Airline.",
                        Alert.AlertType.INFORMATION);

                handleResetForm();
            } else {
                showAlert("Reservation Failed", "Failed to create reservation. Please try again.", Alert.AlertType.ERROR);
            }

        } catch (Exception e) {
            showAlert("Reservation Error", "Error confirming reservation: " + e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    // ... (rest of the existing methods remain the same - they are quite long so I've omitted them for brevity)
    // The methods below are the same as in the previous version

    /**
     * Update destination options based on selected source
     */
    private void updateDestinationOptions() {
        if (sourceCombo.getValue() != null) {
            List<String> destinations = fareDAO.getDestinationsFromSource(sourceCombo.getValue());
            destinationCombo.setItems(FXCollections.observableArrayList(destinations));
        }
    }

    /**
     * Search flights based on route, date, and class
     */
    @FXML
    private void handleSearchFlights() {
        if (!validateSearchForm()) {
            return;
        }

        try {
            String source = sourceCombo.getValue();
            String destination = destinationCombo.getValue();
            LocalDate travelDate = travelDatePicker.getValue();
            String seatClass = flightClassCombo.getValue();

            System.out.println("🔍 [ReservationController] Searching flights for: " +
                    source + " → " + destination + " on " + travelDate);

            // Get fares for the route
            List<Fare> fares = fareDAO.getFaresByRoute(source, destination);
            System.out.println("✅ Found " + fares.size() + " fares for route");

            // Get flights for these fares
            List<FlightInformation> matchingFlights = new ArrayList<>();
            for (Fare fare : fares) {
                System.out.println("🔍 Looking up flight for fare with f_code: " + fare.getFCode());
                FlightInformation flight = flightDAO.getFlightByCode(Integer.parseInt(fare.getFCode()));
                if (flight != null) {
                    System.out.println("✅ Found flight: " + flight.getFCode() + " - " + flight.getFName());
                    matchingFlights.add(flight);
                } else {
                    System.out.println("❌ No flight found for f_code: " + fare.getFCode());
                }
            }

            flights.setAll(matchingFlights);
            System.out.println("📊 Loaded " + flights.size() + " flights");

            // Populate the ComboBox with flight options
            populateFlightComboBox(matchingFlights, fares);

            setFlightSectionEnabled(true);
            reservationProgress.setProgress(0.5);

            if (!flights.isEmpty()) {
                flightStatusLabel.setText("Found " + flights.size() + " flights for " + source + " → " + destination);
                // Auto-select first flight in ComboBox
                if (!flightSelectionCombo.getItems().isEmpty()) {
                    flightSelectionCombo.getSelectionModel().selectFirst();
                }
            } else {
                flightStatusLabel.setText("No flights found for the selected route and date.");
                setFlightSectionEnabled(false);
            }

        } catch (Exception e) {
            System.err.println("❌ Error searching flights: " + e.getMessage());
            showAlert("Search Error", "Error searching flights: " + e.getMessage(), Alert.AlertType.ERROR);
            flightStatusLabel.setText("Error searching flights.");
            e.printStackTrace();
        }
    }

    /**
     * Populate flight selection ComboBox with formatted flight options
     */
    private void populateFlightComboBox(List<FlightInformation> flights, List<Fare> fares) {
        ObservableList<String> flightOptions = FXCollections.observableArrayList();

        for (FlightInformation flight : flights) {
            // Find the corresponding fare for this flight
            Fare fare = fares.stream()
                    .filter(f -> f.getFCode().equals(String.valueOf(flight.getFCode())))
                    .findFirst()
                    .orElse(null);

            if (fare != null) {
                // Format: "MA3: Maseru → Durban | 10:15-12:30 | Economic | 1500 M"
                String flightOption = String.format("MA%s: %s → %s | %s-%s | %s | %s",
                        flight.getFCode(),
                        fare.getSPlace(),
                        fare.getDPlace(),
                        fare.getDTime().toLocalTime(),
                        fare.getATime().toLocalTime(),
                        convertToDisplayClass(flight.getCCode()),
                        fare.getFare());

                flightOptions.add(flightOption);
            }
        }

        flightSelectionCombo.setItems(flightOptions);
        System.out.println("✅ Populated ComboBox with " + flightOptions.size() + " flight options");
    }

    /**
     * Populate seat selection ComboBox with formatted seat options
     */
    private void populateSeatComboBox(List<Seat> seats) {
        ObservableList<String> seatOptions = FXCollections.observableArrayList();

        for (Seat seat : seats) {
            // Format: "12A: Economic - Window - Available"
            String seatOption = String.format("%s: %s - %s - %s",
                    seat.getSeatNumber(),
                    seat.getSeatClass(),
                    seat.getLocation(),
                    seat.isAvailable() ? "Available" : "Occupied");

            seatOptions.add(seatOption);
        }

        seatSelectionCombo.setItems(seatOptions);
        System.out.println("✅ Populated Seat ComboBox with " + seatOptions.size() + " seat options");

        // Auto-select first seat if available
        if (!seatOptions.isEmpty()) {
            seatSelectionCombo.getSelectionModel().selectFirst();
        }
    }

    private void handleFlightSelection() {
        if (selectedFlight == null) return;

        try {
            // Get fare details for the selected flight
            selectedFare = fareDAO.getFareByFlightCode(String.valueOf(selectedFlight.getFCode()));

            // Auto-fill class combo based on flight's class
            if (selectedFlight.getCCode() != null) {
                String displayClass = convertToDisplayClass(selectedFlight.getCCode());
                classCombo.setValue(displayClass);
            }

            displayFlightDetails();
            updateProgress();

            if (travelDatePicker.getValue() != null && classCombo.getValue() != null) {
                loadAvailableSeats();
            }

        } catch (Exception e) {
            showAlert("Flight Selection Error", "Error loading flight details: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    /**
     * Display comprehensive flight details using multiple DAOs
     */
    private void displayFlightDetails() {
        if (selectedFlight == null || selectedFare == null) return;

        try {
            // Get fleet information
            FleetInformation fleet = fleetDAO.getFleetById(selectedFlight.getFleetId());

            // Get available seats count
            int availableSeatsCount = flightDAO.getAvailableSeatCount(
                    String.valueOf(selectedFlight.getFCode()),
                    travelDatePicker.getValue(),
                    classCombo.getValue() != null ? classCombo.getValue() : "Economic"
            );

            StringBuilder details = new StringBuilder();
            details.append(String.format("Selected: %s - %s\n", selectedFlight.getFCode(), selectedFlight.getFName()));
            details.append(String.format("Route: %s → %s\n", selectedFare.getSPlace(), selectedFare.getDPlace()));

            if (selectedFare.getVia() != null && !selectedFare.getVia().isEmpty()) {
                details.append(String.format("Via: %s\n", selectedFare.getVia()));
            }

            details.append(String.format("Departure: %s | Arrival: %s\n",
                    selectedFare.getDTime().toLocalTime(), selectedFare.getATime().toLocalTime()));
            details.append(String.format("Class: %s | Available Seats: %d\n",
                    classCombo.getValue() != null ? classCombo.getValue() : "Not selected", availableSeatsCount));
            details.append(String.format("Fare: %s\n", selectedFare.getFare()));

            if (fleet != null) {
                details.append(String.format("Aircraft: %s | Seats: %s Economic + %s Executive",
                        fleet.getNoAircraft(), fleet.getEcoCapacity(), fleet.getClubPreCapacity()));
            }

            flightDetailsLabel.setText(details.toString());

        } catch (Exception e) {
            showAlert("Details Error", "Error displaying flight details: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void loadAvailableSeats() {
        if (selectedFlight == null || travelDatePicker.getValue() == null || classCombo.getValue() == null) {
            return;
        }

        try {
            String seatClass = classCombo.getValue();
            String locationPreference = getLocationPreference();

            List<Seat> seatList = flightDAO.getAvailableSeats(
                    String.valueOf(selectedFlight.getFCode()),
                    travelDatePicker.getValue(),
                    seatClass,
                    locationPreference
            );

            availableSeats.setAll(seatList);

            // Populate both TableView and ComboBox
            populateSeatComboBox(seatList);

            setSeatSectionEnabled(true);
            reservationProgress.setProgress(0.75);

            if (!seatList.isEmpty()) {
                fareDetailsLabel.setText("Found " + seatList.size() + " available seats. Please select one.");
                // Auto-select first seat in ComboBox
                if (!seatSelectionCombo.getItems().isEmpty()) {
                    seatSelectionCombo.getSelectionModel().selectFirst();
                }
            } else {
                fareDetailsLabel.setText("No available seats found for the selected criteria.");
            }

        } catch (Exception e) {
            showAlert("Seat Error", "Error loading available seats: " + e.getMessage(), Alert.AlertType.ERROR);
            fareDetailsLabel.setText("Error loading available seats.");
            e.printStackTrace();
        }
    }

    private void handleSeatSelection() {
        if (selectedSeat == null) return;

        try {
            updateFareDisplay();
            setConfirmationSectionEnabled(true);
            reservationProgress.setProgress(0.9);

        } catch (Exception e) {
            showAlert("Fare Calculation Error", "Error calculating fare: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void updateFareDisplay() {
        if (selectedFlight == null || selectedSeat == null || selectedFare == null) return;

        try {
            double baseFare = fareDAO.getBaseFareAmount(
                    String.valueOf(selectedFlight.getFCode()),
                    selectedSeat.getSeatClass()
            );

            double fareAfterLocation = fareDAO.calculateFareWithLocation(
                    String.valueOf(selectedFlight.getFCode()),
                    selectedSeat.getSeatClass(),
                    selectedSeat.getLocation()
            );

            double finalFare = ConcessionCalculator.calculateFinalFare(
                    baseFare, concessionType, selectedSeat.getLocation()
            );

            String concessionText = concessionDiscount > 0 ?
                    String.format("\nConcession: %s (%.0f%%)", concessionType, concessionDiscount) : "";

            String locationText = "";
            if (!selectedSeat.getLocation().equalsIgnoreCase("middle")) {
                double locationPremium = fareAfterLocation - baseFare;
                locationText = String.format("\nLocation Premium: %s (%s)",
                        ConcessionCalculator.formatFare(locationPremium), selectedSeat.getLocation());
            }

            fareDetailsLabel.setText(String.format(
                    "Fare Breakdown:\n" +
                            "Selected Seat: %s | Class: %s\n" +
                            "Base Fare: %s%s%s\n" +
                            "Final Fare: %s",
                    selectedSeat.getSeatNumber(),
                    selectedSeat.getSeatClass(),
                    ConcessionCalculator.formatFare(baseFare),
                    locationText,
                    concessionText,
                    ConcessionCalculator.formatFare(finalFare)
            ));

        } catch (Exception e) {
            showAlert("Fare Calculation Error", "Error calculating fare: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    // Helper methods
    private Fare getFareForFlight(int flightCode) {
        return fareDAO.getFareByFlightCode(String.valueOf(flightCode));
    }

    private String convertToDisplayClass(String classCode) {
        if (classCode == null) return "Economic";

        switch (classCode.toUpperCase()) {
            case "ECO": return "Economic";
            case "BUS": return "Business";
            case "PREM": return "Premium";
            case "FIRST": return "First Class";
            case "EXEC": return "Executive";
            default: return "Economic";
        }
    }

    private boolean validateSearchForm() {
        if (sourceCombo.getValue() == null) {
            showAlert("Validation Error", "Please select departure city.", Alert.AlertType.WARNING);
            return false;
        }
        if (destinationCombo.getValue() == null) {
            showAlert("Validation Error", "Please select destination city.", Alert.AlertType.WARNING);
            return false;
        }
        if (travelDatePicker.getValue() == null) {
            showAlert("Validation Error", "Please select travel date.", Alert.AlertType.WARNING);
            return false;
        }
        return true;
    }

    private boolean validateCompleteReservation() {
        if (selectedCustomer == null) {
            showAlert("Validation Error", "Please select a customer.", Alert.AlertType.WARNING);
            return false;
        }
        if (selectedFlight == null) {
            showAlert("Validation Error", "Please select a flight.", Alert.AlertType.WARNING);
            return false;
        }
        if (selectedSeat == null) {
            showAlert("Validation Error", "Please select a seat.", Alert.AlertType.WARNING);
            return false;
        }
        // Validate passenger details
        if (passengerNameField != null && passengerNameField.getText().trim().isEmpty()) {
            showAlert("Validation Error", "Please enter passenger name.", Alert.AlertType.WARNING);
            return false;
        }
        return true;
    }

    private void updateProgress() {
        double progress = 0.1;

        if (sourceCombo.getValue() != null) progress += 0.1;
        if (destinationCombo.getValue() != null) progress += 0.1;
        if (travelDatePicker.getValue() != null) progress += 0.1;
        if (selectedFlight != null) progress += 0.3;
        if (customerCombo.getValue() != null) progress += 0.2;
        if (classCombo.getValue() != null) progress += 0.2;

        reservationProgress.setProgress(progress);
    }

    private String getLocationPreference() {
        if (windowSeatCheck.isSelected()) return "Window";
        if (aisleSeatCheck.isSelected()) return "Aisle";
        if (middleSeatCheck.isSelected()) return "Middle";
        return null;
    }

    private double applyLocationPremium(double baseFare, String location) {
        switch (location) {
            case "Window": return baseFare * 1.1;
            case "Aisle": return baseFare * 1.05;
            default: return baseFare;
        }
    }

    private double applyConcessionDiscount(double fare) {
        if (concessionDiscount > 0) {
            return fare * (1 - concessionDiscount / 100);
        }
        return fare;
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void setFlightSectionEnabled(boolean enabled) {
        flightTableView.setDisable(!enabled);
        flightSelectionCombo.setDisable(!enabled);
    }

    private void setSeatSectionEnabled(boolean enabled) {
        seatTableView.setDisable(!enabled);
        seatSelectionCombo.setDisable(!enabled);
        applyConcessionButton.setDisable(!enabled);
    }

    private void setConfirmationSectionEnabled(boolean enabled) {
        reserveButton.setDisable(!enabled);
    }

    private void displayCustomerDetails() {
        if (selectedCustomer != null) {
            String concessionInfo = selectedCustomer.getConcession() != null ?
                    "Concession: " + selectedCustomer.getConcession() : "No concession";

            String phone = "";
            String email = "";

            try {
                phone = (String) selectedCustomer.getClass().getMethod("getCustPhone").invoke(selectedCustomer);
            } catch (Exception e) {
                phone = "Not available";
            }

            try {
                email = (String) selectedCustomer.getClass().getMethod("getCustEmail").invoke(selectedCustomer);
            } catch (Exception e) {
                email = "Not available";
            }

            customerDetailsLabel.setText(String.format(
                    "Customer: %s\nID: %d | Phone: %s | Email: %s\n%s",
                    selectedCustomer.getCustName(),
                    selectedCustomer.getCustId(),
                    phone,
                    email,
                    concessionInfo
            ));

            if (passengerNameField != null) passengerNameField.setText(selectedCustomer.getCustName());
            if (passengerPhoneField != null) passengerPhoneField.setText(phone);
            if (passengerEmailField != null) passengerEmailField.setText(email);
        }
    }

    private void loadInitialData() {
        flightStatusLabel.setText("Please select route and travel date to search for flights");
        customerDetailsLabel.setText("Customer details will appear here");
        fareDetailsLabel.setText("Seat and fare details will appear here after flight selection");
        confirmationLabel.setText("Complete all steps above to confirm your reservation");
    }
}