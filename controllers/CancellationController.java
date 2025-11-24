package oop_2.maluti_airline.controllers;

import javafx.animation.FadeTransition;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import oop_2.maluti_airline.dao.CancellationDAO;
import oop_2.maluti_airline.dao.ReservationDAO;
import oop_2.maluti_airline.model.Cancellation;
import oop_2.maluti_airline.model.Reservation;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

public class CancellationController {
    @FXML private TextField custCodeSearchField;
    @FXML private ComboBox<String> searchTypeCombo;
    @FXML private TableView<Reservation> reservationTableView;
    @FXML private TableView<Cancellation> cancellationTableView;
    @FXML private Label selectedCustCodeLabel, selectedFlightClassLabel, selectedSeatNoLabel;
    @FXML private Label daysLeftLabel, hoursLeftLabel, basicAmountLabel, cancellationChargeLabel, refundAmountLabel;
    @FXML private Label cancellationMessageLabel;
    @FXML private VBox confirmationBox;
    @FXML private ProgressBar cancellationProgress;
    @FXML private Button searchButton;
    @FXML private Button cancelButton;

    private ObservableList<Reservation> reservationList = FXCollections.observableArrayList();
    private ObservableList<Cancellation> cancellationList = FXCollections.observableArrayList();
    private final CancellationDAO cancellationDAO = new CancellationDAO();
    private final ReservationDAO reservationDAO = new ReservationDAO();

    @FXML
    public void initialize() {
        // Ensure the table exists before doing anything
        cancellationDAO.checkTableExists();

        setupForm();
        setupVisualEffects();
        setupReservationTableView();
        setupCancellationTableView();
        loadActiveReservations();
        loadCancellations();
    }

    private void setupForm() {
        searchTypeCombo.getItems().addAll("Customer ID", "Flight Number", "PNR Number", "All Reservations");
        searchTypeCombo.setValue("All Reservations");
    }

    private void setupVisualEffects() {
        // DropShadow effect for cancel button
        DropShadow dropShadow = new DropShadow();
        dropShadow.setColor(Color.RED);
        dropShadow.setRadius(10);
        dropShadow.setSpread(0.2);
        cancelButton.setEffect(dropShadow);

        // Fade transition for search button
        FadeTransition fadeTransition = new FadeTransition(Duration.seconds(1.5), searchButton);
        fadeTransition.setFromValue(1.0);
        fadeTransition.setToValue(0.6);
        fadeTransition.setCycleCount(FadeTransition.INDEFINITE);
        fadeTransition.setAutoReverse(true);
        fadeTransition.play();
    }

    private void setupReservationTableView() {
        // Clear existing columns
        reservationTableView.getColumns().clear();

        // Create columns for reservations
        TableColumn<Reservation, Integer> pnrColumn = new TableColumn<>("PNR");
        TableColumn<Reservation, Integer> custIdColumn = new TableColumn<>("Customer ID");
        TableColumn<Reservation, String> flightCodeColumn = new TableColumn<>("Flight");
        TableColumn<Reservation, String> seatClassColumn = new TableColumn<>("Class");
        TableColumn<Reservation, String> seatNumberColumn = new TableColumn<>("Seat");
        TableColumn<Reservation, String> travelDateColumn = new TableColumn<>("Travel Date");
        TableColumn<Reservation, Double> fareColumn = new TableColumn<>("Fare");
        TableColumn<Reservation, String> statusColumn = new TableColumn<>("Status");

        // Set cell value factories
        pnrColumn.setCellValueFactory(cellData -> cellData.getValue().pnrNumberProperty().asObject());
        custIdColumn.setCellValueFactory(cellData -> cellData.getValue().customerIdProperty().asObject());
        flightCodeColumn.setCellValueFactory(cellData -> cellData.getValue().flightCodeProperty());
        seatClassColumn.setCellValueFactory(cellData -> cellData.getValue().seatClassProperty());
        seatNumberColumn.setCellValueFactory(cellData -> cellData.getValue().seatNumberProperty());
        travelDateColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        cellData.getValue().getTravelDate().toString()
                )
        );
        fareColumn.setCellValueFactory(cellData -> cellData.getValue().fareProperty().asObject());
        statusColumn.setCellValueFactory(cellData -> cellData.getValue().statusProperty());

        // Add cell factories for better formatting
        fareColumn.setCellFactory(column -> new TableCell<Reservation, Double>() {
            @Override
            protected void updateItem(Double amount, boolean empty) {
                super.updateItem(amount, empty);
                if (empty || amount == null) {
                    setText(null);
                } else {
                    setText(String.format("M%.2f", amount));
                }
            }
        });

        // Set column widths
        pnrColumn.setPrefWidth(80);
        custIdColumn.setPrefWidth(90);
        flightCodeColumn.setPrefWidth(100);
        seatClassColumn.setPrefWidth(80);
        seatNumberColumn.setPrefWidth(70);
        travelDateColumn.setPrefWidth(100);
        fareColumn.setPrefWidth(90);
        statusColumn.setPrefWidth(90);

        // Add columns to table
        reservationTableView.getColumns().addAll(
                pnrColumn, custIdColumn, flightCodeColumn, seatClassColumn,
                seatNumberColumn, travelDateColumn, fareColumn, statusColumn
        );

        reservationTableView.setItems(reservationList);

        // Add selection listener
        reservationTableView.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        loadCancellationDetails(newSelection);
                    }
                });

        // Add context menu for reservations
        setupReservationContextMenu();
    }

    private void setupCancellationTableView() {
        // Clear existing columns
        cancellationTableView.getColumns().clear();

        // Create columns for cancellations - UPDATED for new data types
        TableColumn<Cancellation, Integer> cancelIdColumn = new TableColumn<>("Cancel ID");
        TableColumn<Cancellation, Integer> custCodeColumn = new TableColumn<>("Customer Code");
        TableColumn<Cancellation, String> flightClassColumn = new TableColumn<>("Class");
        TableColumn<Cancellation, Integer> seatNoColumn = new TableColumn<>("Seat No");
        TableColumn<Cancellation, Integer> daysLeftColumn = new TableColumn<>("Days Left");
        TableColumn<Cancellation, Integer> hoursLeftColumn = new TableColumn<>("Hours Left");
        TableColumn<Cancellation, String> basicAmountColumn = new TableColumn<>("Basic Amount"); // Display as formatted string
        TableColumn<Cancellation, Double> refundAmountColumn = new TableColumn<>("Refund Amount");

        // Set cell value factories with null safety - UPDATED property names
        cancelIdColumn.setCellValueFactory(cellData -> {
            Cancellation cancellation = cellData.getValue();
            return cancellation != null ? cancellation.cancelIdProperty().asObject()
                    : new SimpleIntegerProperty(0).asObject();
        });

        custCodeColumn.setCellValueFactory(cellData -> {
            Cancellation cancellation = cellData.getValue();
            return cancellation != null ? cancellation.custCodeProperty().asObject()
                    : new SimpleIntegerProperty(0).asObject();
        });

        flightClassColumn.setCellValueFactory(cellData -> {
            Cancellation cancellation = cellData.getValue();
            return cancellation != null ? cancellation.flightClassProperty()
                    : new SimpleStringProperty("");
        });

        seatNoColumn.setCellValueFactory(cellData -> {
            Cancellation cancellation = cellData.getValue();
            return cancellation != null ? cancellation.seatNoProperty().asObject()
                    : new SimpleIntegerProperty(0).asObject();
        });

        daysLeftColumn.setCellValueFactory(cellData -> {
            Cancellation cancellation = cellData.getValue();
            return cancellation != null ? cancellation.daysLeftProperty().asObject()
                    : new SimpleIntegerProperty(0).asObject();
        });

        hoursLeftColumn.setCellValueFactory(cellData -> {
            Cancellation cancellation = cellData.getValue();
            return cancellation != null ? cancellation.hoursLeftProperty().asObject()
                    : new SimpleIntegerProperty(0).asObject();
        });

        // FIXED: Use formatted string for display instead of property binding
        basicAmountColumn.setCellValueFactory(cellData -> {
            Cancellation cancellation = cellData.getValue();
            if (cancellation != null) {
                return new SimpleStringProperty(cancellation.getFormattedBasicAmount());
            } else {
                return new SimpleStringProperty("");
            }
        });

        refundAmountColumn.setCellValueFactory(cellData -> {
            Cancellation cancellation = cellData.getValue();
            return cancellation != null ? cancellation.cancelAmountProperty().asObject()
                    : new SimpleDoubleProperty(0.0).asObject();
        });

        // Add cell factories for better formatting
        basicAmountColumn.setCellFactory(column -> new TableCell<Cancellation, String>() {
            @Override
            protected void updateItem(String amount, boolean empty) {
                super.updateItem(amount, empty);
                if (empty || amount == null) {
                    setText(null);
                } else {
                    setText(amount);
                    setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");
                }
            }
        });

        refundAmountColumn.setCellFactory(column -> new TableCell<Cancellation, Double>() {
            @Override
            protected void updateItem(Double amount, boolean empty) {
                super.updateItem(amount, empty);
                if (empty || amount == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(String.format("M%.2f", amount));
                    // Use the model's color coding method
                    Cancellation cancellation = getTableRow() != null ? getTableRow().getItem() : null;
                    if (cancellation != null) {
                        setStyle("-fx-text-fill: " + cancellation.getRefundStatusColor() + "; -fx-font-weight: bold;");
                    } else {
                        // Fallback color coding based on refund amount
                        if (amount > 0) {
                            setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                        } else {
                            setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                        }
                    }
                }
            }
        });

        daysLeftColumn.setCellFactory(column -> new TableCell<Cancellation, Integer>() {
            @Override
            protected void updateItem(Integer days, boolean empty) {
                super.updateItem(days, empty);
                if (empty || days == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(String.valueOf(days));
                    // Color coding based on days left
                    if (days >= 15) {
                        setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                    } else if (days >= 7) {
                        setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");
                    } else if (days >= 2) {
                        setStyle("-fx-text-fill: #e67e22; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                    }
                }
            }
        });

        // Add status column using model's cancellation status
        TableColumn<Cancellation, String> statusColumn = new TableColumn<>("Status");
        statusColumn.setCellValueFactory(cellData -> {
            Cancellation cancellation = cellData.getValue();
            return cancellation != null ?
                    new SimpleStringProperty(cancellation.getCancellationStatus()) :
                    new SimpleStringProperty("");
        });

        statusColumn.setCellFactory(column -> new TableCell<Cancellation, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    // Color coding based on status
                    switch (status) {
                        case "Full Refund":
                            setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                            break;
                        case "Partial Refund":
                            setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");
                            break;
                        case "Low Refund":
                            setStyle("-fx-text-fill: #e67e22; -fx-font-weight: bold;");
                            break;
                        case "Minimal Refund":
                            setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                            break;
                        case "No Refund":
                            setStyle("-fx-text-fill: #7f8c8d; -fx-font-weight: bold;");
                            break;
                        default:
                            setStyle("-fx-text-fill: black; -fx-font-weight: normal;");
                    }
                }
            }
        });

        // Set column widths
        cancelIdColumn.setPrefWidth(80);
        custCodeColumn.setPrefWidth(100);
        flightClassColumn.setPrefWidth(80);
        seatNoColumn.setPrefWidth(70);
        daysLeftColumn.setPrefWidth(80);
        hoursLeftColumn.setPrefWidth(80);
        basicAmountColumn.setPrefWidth(100);
        refundAmountColumn.setPrefWidth(110);
        statusColumn.setPrefWidth(120);

        // Add columns to table
        cancellationTableView.getColumns().addAll(
                cancelIdColumn, custCodeColumn, flightClassColumn, seatNoColumn,
                daysLeftColumn, hoursLeftColumn, basicAmountColumn, refundAmountColumn, statusColumn
        );

        cancellationTableView.setItems(cancellationList);

        // Add context menu for additional actions
        setupCancellationContextMenu();
    }

    private void setupReservationContextMenu() {
        ContextMenu contextMenu = new ContextMenu();

        MenuItem refreshItem = new MenuItem("Refresh Data");
        refreshItem.setOnAction(e -> handleRefresh());

        MenuItem viewDetailsItem = new MenuItem("View Reservation Details");
        viewDetailsItem.setOnAction(e -> {
            Reservation selected = reservationTableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                showReservationDetails(selected);
            }
        });

        contextMenu.getItems().addAll(viewDetailsItem, new SeparatorMenuItem(), refreshItem);
        reservationTableView.setContextMenu(contextMenu);
    }

    private void setupCancellationContextMenu() {
        ContextMenu contextMenu = new ContextMenu();

        MenuItem refreshItem = new MenuItem("Refresh Data");
        refreshItem.setOnAction(e -> handleRefresh());

        MenuItem viewDetailsItem = new MenuItem("View Cancellation Details");
        viewDetailsItem.setOnAction(e -> {
            Cancellation selected = cancellationTableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                showCancellationDetails(selected);
            }
        });

        contextMenu.getItems().addAll(viewDetailsItem, new SeparatorMenuItem(), refreshItem);
        cancellationTableView.setContextMenu(contextMenu);
    }

    /**
     * Handles viewing detailed information for selected items
     * Shows different details based on what's selected in the tables
     */
    @FXML
    private void handleViewDetails() {
        boolean reservationSelected = reservationTableView.getSelectionModel().getSelectedItem() != null;
        boolean cancellationSelected = cancellationTableView.getSelectionModel().getSelectedItem() != null;

        if (reservationSelected && cancellationSelected) {
            // Both selected - ask user which one to view
            ChoiceDialog<String> dialog = new ChoiceDialog<>("Reservation", "Reservation", "Cancellation");
            dialog.setTitle("View Details");
            dialog.setHeaderText("Multiple Items Selected");
            dialog.setContentText("Which details would you like to view?");

            Optional<String> result = dialog.showAndWait();
            result.ifPresent(choice -> {
                if ("Reservation".equals(choice)) {
                    showReservationDetails(reservationTableView.getSelectionModel().getSelectedItem());
                } else {
                    showCancellationDetails(cancellationTableView.getSelectionModel().getSelectedItem());
                }
            });
        }
        else if (reservationSelected) {
            showReservationDetails(reservationTableView.getSelectionModel().getSelectedItem());
        }
        else if (cancellationSelected) {
            showCancellationDetails(cancellationTableView.getSelectionModel().getSelectedItem());
        }
        else {
            showAlert("No Selection",
                    "Please select a reservation from the Active Reservations table " +
                            "or a cancellation from the Cancellation History table to view details.",
                    Alert.AlertType.INFORMATION);
        }
    }

    private void showReservationDetails(Reservation reservation) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Reservation Details");
        alert.setHeaderText("Reservation Details - PNR: " + reservation.getPnrNumber());
        alert.setContentText(String.format(
                "Customer ID: %d\n" +
                        "Flight: %s | Class: %s\n" +
                        "Seat Number: %s\n" +
                        "Travel Date: %s\n" +
                        "Fare: M%.2f\n" +
                        "Status: %s",
                reservation.getCustomerId(),
                reservation.getFlightCode(),
                reservation.getSeatClass(),
                reservation.getSeatNumber(),
                reservation.getTravelDate().toString(),
                reservation.getFare(),
                reservation.getStatus()
        ));
        alert.showAndWait();
    }

    private void showCancellationDetails(Cancellation cancellation) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Cancellation Details");
        alert.setHeaderText("Cancellation Details - ID: " + cancellation.getCancelId());
        // Use the model's built-in method for detailed information
        alert.setContentText(cancellation.getCancellationDetails());
        alert.showAndWait();
    }

    private void loadActiveReservations() {
        try {
            cancellationProgress.setProgress(0.3);
            List<Reservation> reservations = reservationDAO.getAllReservations();
            reservationList.clear();

            // Filter only confirmed reservations
            for (Reservation reservation : reservations) {
                if ("Confirmed".equals(reservation.getStatus())) {
                    reservationList.add(reservation);
                }
            }

            cancellationProgress.setProgress(0.6);

            if (reservationList.isEmpty()) {
                showAlert("Information", "No active reservations found.", Alert.AlertType.INFORMATION);
            }

        } catch (Exception e) {
            showAlert("Error", "Failed to load reservations: " + e.getMessage(), Alert.AlertType.ERROR);
        } finally {
            cancellationProgress.setProgress(1.0);
        }
    }

    private void loadCancellations() {
        try {
            List<Cancellation> cancellations = cancellationDAO.getAllCancellations();
            cancellationList.setAll(cancellations);
        } catch (Exception e) {
            showAlert("Error", "Failed to load cancellations: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleSearchReservations() {
        String searchText = custCodeSearchField.getText().trim();
        String searchType = searchTypeCombo.getValue();

        if (searchType == null) {
            showAlert("Error", "Please select a search type", Alert.AlertType.ERROR);
            return;
        }

        try {
            cancellationProgress.setProgress(0.3);

            if ("All Reservations".equals(searchType) || searchText.isEmpty()) {
                loadActiveReservations();
            } else {
                filterReservations(searchText, searchType);
            }

            cancellationProgress.setProgress(1.0);

        } catch (Exception e) {
            showAlert("Search Error", "Failed to search reservations: " + e.getMessage(), Alert.AlertType.ERROR);
            cancellationProgress.setProgress(0.0);
        }
    }

    private void filterReservations(String searchText, String searchType) {
        ObservableList<Reservation> filteredList = FXCollections.observableArrayList();

        for (Reservation reservation : reservationList) {
            boolean matches = false;

            switch (searchType) {
                case "Customer ID":
                    matches = String.valueOf(reservation.getCustomerId()).contains(searchText);
                    break;
                case "Flight Number":
                    matches = reservation.getFlightCode().toLowerCase().contains(searchText.toLowerCase());
                    break;
                case "PNR Number":
                    matches = String.valueOf(reservation.getPnrNumber()).contains(searchText);
                    break;
            }

            if (matches) {
                filteredList.add(reservation);
            }
        }

        reservationTableView.setItems(filteredList);

        if (filteredList.isEmpty()) {
            showAlert("Search Results", "No reservations found matching your criteria.", Alert.AlertType.INFORMATION);
        }
    }

    @FXML
    private void handleConfirmCancellation() {
        Reservation selectedReservation = reservationTableView.getSelectionModel().getSelectedItem();
        if (selectedReservation != null) {
            // Calculate cancellation details first
            double basicAmount = selectedReservation.getFare();
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime travelDateTime = selectedReservation.getTravelDate().atStartOfDay();

            long daysLeft = ChronoUnit.DAYS.between(now, travelDateTime);
            long hoursLeft = ChronoUnit.HOURS.between(now, travelDateTime);
            double refundAmount = calculateRefundAmount(basicAmount, (int) daysLeft);

            // Show confirmation dialog with details
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirm Cancellation");
            alert.setHeaderText("Cancel Reservation - PNR: " + selectedReservation.getPnrNumber());
            alert.setContentText(String.format(
                    "Are you sure you want to cancel this reservation?\n\n" +
                            "Customer ID: %d\n" +
                            "Flight: %s | Seat: %s\n" +
                            "Travel Date: %s\n" +
                            "Days Left: %d | Hours Left: %d\n" +
                            "Basic Fare: M%.2f\n" +
                            "Refund Amount: M%.2f\n\n" +
                            "This action cannot be undone.",
                    selectedReservation.getCustomerId(),
                    selectedReservation.getFlightCode(),
                    selectedReservation.getSeatNumber(),
                    selectedReservation.getTravelDate(),
                    daysLeft,
                    hoursLeft,
                    basicAmount,
                    refundAmount
            ));

            if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                processCancellation(selectedReservation);
            }
        } else {
            showAlert("Selection Error", "Please select a reservation to cancel", Alert.AlertType.WARNING);
        }
    }

    /**
     * ENHANCED: Process cancellation with better error handling and status updates
     */
    private void processCancellation(Reservation reservation) {
        try {
            cancellationProgress.setProgress(0.3);

            // Calculate cancellation details
            double basicAmount = reservation.getFare();
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime travelDateTime = reservation.getTravelDate().atStartOfDay();

            long daysLeft = ChronoUnit.DAYS.between(now, travelDateTime);
            long hoursLeft = ChronoUnit.HOURS.between(now, travelDateTime);
            double refundAmount = calculateRefundAmount(basicAmount, (int) daysLeft);

            // Create cancellation using builder pattern
            Cancellation cancellation = Cancellation.builder()
                    .withCustCode(reservation.getCustomerId())
                    .withFlightClass(reservation.getSeatClass())
                    .withSeatNo(Cancellation.extractSeatNumber(reservation.getSeatNumber()))
                    .withDaysLeft((int) daysLeft)
                    .withHoursLeft((int) hoursLeft)
                    .withBasicAmount(basicAmount)
                    .withCancelAmount(refundAmount)
                    .build();

            cancellationProgress.setProgress(0.6);

            // Step 1: Create cancellation record
            boolean cancellationCreated = cancellationDAO.createCancellation(cancellation);

            if (cancellationCreated) {
                System.out.println("✅ Cancellation record created successfully");

                // Step 2: Update reservation status using ReservationDAO for better reliability
                boolean statusUpdated = reservationDAO.cancelReservation(reservation.getPnrNumber());

                if (statusUpdated) {
                    cancellationProgress.setProgress(1.0);

                    // Update UI
                    reservationList.remove(reservation);
                    loadCancellations(); // Refresh cancellation list
                    clearSelection();

                    // Show success message
                    confirmationBox.setVisible(true);
                    cancellationMessageLabel.setText(
                            "Reservation PNR: " + reservation.getPnrNumber() +
                                    " has been cancelled successfully.\n" +
                                    "Refund amount: M" + String.format("%.2f", refundAmount) +
                                    " will be processed as per policy."
                    );

                    showAlert("Success",
                            "Reservation cancelled successfully!\n" +
                                    "PNR: " + reservation.getPnrNumber() + "\n" +
                                    "Refund Amount: M" + String.format("%.2f", refundAmount),
                            Alert.AlertType.INFORMATION);

                } else {
                    // Cancellation created but status update failed
                    cancellationProgress.setProgress(0.0);
                    System.err.println("❌ Cancellation recorded but failed to update reservation status for PNR: " + reservation.getPnrNumber());

                    showAlert("Partial Success",
                            "Cancellation recorded but failed to update reservation status.\n" +
                                    "Please contact administrator to manually update PNR: " + reservation.getPnrNumber() +
                                    "\nRefund Amount: M" + String.format("%.2f", refundAmount),
                            Alert.AlertType.WARNING);
                }

            } else {
                cancellationProgress.setProgress(0.0);
                showAlert("Error", "Failed to process cancellation. Please try again.", Alert.AlertType.ERROR);
            }

        } catch (Exception e) {
            cancellationProgress.setProgress(0.0);
            System.err.println("❌ Error in processCancellation: " + e.getMessage());
            e.printStackTrace();
            showAlert("Cancellation Error", "Failed to cancel reservation: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void loadCancellationDetails(Reservation reservation) {
        if (reservation == null) return;

        try {
            // Calculate time-based details
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime travelDateTime = reservation.getTravelDate().atStartOfDay();

            long daysLeft = ChronoUnit.DAYS.between(now, travelDateTime);
            long hoursLeft = ChronoUnit.HOURS.between(now, travelDateTime);

            double basicAmount = reservation.getFare();
            double refundAmount = calculateRefundAmount(basicAmount, (int) daysLeft);
            double cancellationCharge = basicAmount - refundAmount;

            // Update labels
            selectedCustCodeLabel.setText(String.valueOf(reservation.getCustomerId()));
            selectedFlightClassLabel.setText(reservation.getSeatClass());
            selectedSeatNoLabel.setText(reservation.getSeatNumber());

            daysLeftLabel.setText(daysLeft + " days");
            hoursLeftLabel.setText(hoursLeft + " hours");

            basicAmountLabel.setText(String.format("M%.2f", basicAmount));
            cancellationChargeLabel.setText(String.format("M%.2f", cancellationCharge));
            refundAmountLabel.setText(String.format("M%.2f", refundAmount));

            // Use the model's color coding method
            Cancellation tempCancellation = Cancellation.builder()
                    .withBasicAmount(basicAmount)
                    .withCancelAmount(refundAmount)
                    .build();

            refundAmountLabel.setStyle("-fx-text-fill: " + tempCancellation.getRefundStatusColor() + "; -fx-font-weight: bold;");

        } catch (Exception e) {
            showAlert("Error", "Failed to load cancellation details: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private double calculateRefundAmount(double basicAmount, int daysLeft) {
        // Use the static method from Cancellation model
        return Cancellation.calculateRefundAmount(basicAmount, daysLeft);
    }

    @FXML
    private void handleClearSearch() {
        custCodeSearchField.clear();
        searchTypeCombo.setValue("All Reservations");
        loadActiveReservations();
        clearSelection();
    }

    private void clearSelection() {
        selectedCustCodeLabel.setText("-");
        selectedFlightClassLabel.setText("-");
        selectedSeatNoLabel.setText("-");
        daysLeftLabel.setText("-");
        hoursLeftLabel.setText("-");
        basicAmountLabel.setText("-");
        cancellationChargeLabel.setText("-");
        refundAmountLabel.setText("-");
        refundAmountLabel.setStyle("-fx-text-fill: black; -fx-font-weight: normal;");
        confirmationBox.setVisible(false);
        reservationTableView.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleRefresh() {
        loadActiveReservations();
        loadCancellations();
        clearSelection();
        showAlert("Refreshed", "Data has been refreshed successfully.", Alert.AlertType.INFORMATION);
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}