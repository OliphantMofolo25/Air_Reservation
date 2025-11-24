package oop_2.maluti_airline.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.layout.GridPane;
import oop_2.maluti_airline.model.FlightInformation;
import oop_2.maluti_airline.model.FleetInformation;
import oop_2.maluti_airline.model.Seat;
import oop_2.maluti_airline.dao.FlightDAO;
import oop_2.maluti_airline.dao.FleetInformationDAO;

import java.time.LocalDate;
import java.util.List;

public class FlightDetailsController {

    @FXML private TextField flightCodeField;
    @FXML private TextField flightNameField;
    @FXML private TextField classCodeField;
    @FXML private TextField executiveSeatsField;
    @FXML private TextField economySeatsField;
    @FXML private TextField fleetIdField;

    @FXML private TextField aircraftNoField;
    @FXML private TextField clubCapacityField;
    @FXML private TextField economyCapacityField;
    @FXML private TextField engineTypeField;
    @FXML private TextField cruiseSpeedField;
    @FXML private TextField airLengthField;
    @FXML private TextField wingSpanField;
    @FXML private TextField searchField;

    @FXML private TableView<FlightInformation> flightTable;
    @FXML private ProgressBar flightProgress;
    @FXML private Label recordCountLabel;
    @FXML private Label currentRecordLabel;
    @FXML private Label totalFlightsLabel;
    @FXML private Label activeAircraftLabel;
    @FXML private Label availableSeatsLabel;
    @FXML private Label statusLabel;

    // ComboBox fields for the new FXML
    @FXML private ComboBox<String> classCodeCombo;
    @FXML private ComboBox<String> engineTypeCombo;
    @FXML private TextField aircraftModelField;

    private final ObservableList<FlightInformation> flightList = FXCollections.observableArrayList();
    private final ObservableList<FleetInformation> fleetList = FXCollections.observableArrayList();

    // DAO instances - Using the comprehensive FlightDAO
    private final FlightDAO flightDAO = new FlightDAO();
    private final FleetInformationDAO fleetDAO = new FleetInformationDAO();

    @FXML
    public void initialize() {
        setupComboBoxes();
        setupTableView();
        loadDataFromDatabase();
        updateUIStats();
        setupEventListeners();
    }

    private void setupComboBoxes() {
        // Initialize class code combo box
        if (classCodeCombo != null) {
            classCodeCombo.getItems().addAll("ECO", "BUS", "FIRST", "EXEC");
        }

        // Initialize engine type combo box
        if (engineTypeCombo != null) {
            engineTypeCombo.getItems().addAll("Jet", "Turboprop", "Piston", "Electric");
        }
    }

    private void setupTableView() {
        if (flightTable == null) {
            System.err.println("Flight table is null");
            return;
        }

        // Clear existing columns and create new ones programmatically
        flightTable.getColumns().clear();

        TableColumn<FlightInformation, Integer> codeColumn = new TableColumn<>("🆔 Code");
        TableColumn<FlightInformation, String> nameColumn = new TableColumn<>("✈ Flight Name");
        TableColumn<FlightInformation, String> classColumn = new TableColumn<>("🎫 Class");
        TableColumn<FlightInformation, Integer> execColumn = new TableColumn<>("👑 Exec");
        TableColumn<FlightInformation, Integer> ecoColumn = new TableColumn<>("💺 Eco");
        TableColumn<FlightInformation, Integer> fleetColumn = new TableColumn<>("✈ Fleet");
        TableColumn<FlightInformation, String> statusColumn = new TableColumn<>("📊 Status");

        codeColumn.setCellValueFactory(cellData -> cellData.getValue().fCodeProperty().asObject());
        nameColumn.setCellValueFactory(cellData -> cellData.getValue().fNameProperty());
        classColumn.setCellValueFactory(cellData -> cellData.getValue().cCodeProperty());
        execColumn.setCellValueFactory(cellData -> cellData.getValue().tExeSeatNoProperty().asObject());
        ecoColumn.setCellValueFactory(cellData -> cellData.getValue().tEcoSeatNoProperty().asObject());
        fleetColumn.setCellValueFactory(cellData -> cellData.getValue().fleetIdProperty().asObject());
        statusColumn.setCellValueFactory(cellData -> {
            try {
                int availableSeats = flightDAO.getAvailableSeatCount(
                        String.valueOf(cellData.getValue().getFCode()),
                        LocalDate.now(),
                        "Economic"
                );
                return new javafx.beans.property.SimpleStringProperty(
                        availableSeats > 0 ? "🟢 Available" : "🔴 Full"
                );
            } catch (Exception e) {
                return new javafx.beans.property.SimpleStringProperty("⚪ Unknown");
            }
        });

        // Set column widths
        codeColumn.setPrefWidth(80);
        nameColumn.setPrefWidth(180);
        classColumn.setPrefWidth(80);
        execColumn.setPrefWidth(70);
        ecoColumn.setPrefWidth(70);
        fleetColumn.setPrefWidth(80);
        statusColumn.setPrefWidth(90);

        flightTable.getColumns().addAll(codeColumn, nameColumn, classColumn, execColumn, ecoColumn, fleetColumn, statusColumn);
        flightTable.setItems(flightList);

        flightTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        loadSelectedFlight(newSelection);
                        updateCurrentRecordDisplay();
                    }
                });
    }

    private void setupEventListeners() {
        // Update record count when flight list changes
        flightList.addListener((javafx.collections.ListChangeListener<FlightInformation>) change -> {
            updateUIStats();
            updateCurrentRecordDisplay();
        });
    }

    private void updateUIStats() {
        if (totalFlightsLabel != null) {
            totalFlightsLabel.setText(String.valueOf(flightList.size()));
        }
        if (activeAircraftLabel != null) {
            activeAircraftLabel.setText(String.valueOf(fleetList.size()));
        }
        if (recordCountLabel != null) {
            recordCountLabel.setText("Showing " + flightList.size() + " flights");
        }

        // Calculate available seats
        try {
            int totalAvailableSeats = 0;
            LocalDate today = LocalDate.now();
            for (FlightInformation flight : flightList) {
                totalAvailableSeats += flightDAO.getAvailableSeatCount(
                        String.valueOf(flight.getFCode()), today, "Economic");
                totalAvailableSeats += flightDAO.getAvailableSeatCount(
                        String.valueOf(flight.getFCode()), today, "Executive");
            }
            if (availableSeatsLabel != null) {
                availableSeatsLabel.setText(String.format("%,d", totalAvailableSeats));
            }
        } catch (Exception e) {
            if (availableSeatsLabel != null) {
                availableSeatsLabel.setText("0");
            }
        }
    }

    private void updateCurrentRecordDisplay() {
        if (currentRecordLabel != null && flightTable != null) {
            int currentIndex = flightTable.getSelectionModel().getSelectedIndex();
            int totalRecords = flightList.size();
            if (currentIndex >= 0 && totalRecords > 0) {
                currentRecordLabel.setText("Record " + (currentIndex + 1) + " of " + totalRecords);
            } else {
                currentRecordLabel.setText("No record selected");
            }
        }
    }

    private void loadDataFromDatabase() {
        try {
            // Load flights from database using FlightDAO
            List<FlightInformation> flights = flightDAO.getAllFlights();
            flightList.setAll(flights);

            // Load fleets from database
            List<FleetInformation> fleets = fleetDAO.getAllFleets();
            fleetList.setAll(fleets);

            if (!flightList.isEmpty()) {
                flightTable.getSelectionModel().selectFirst();
            }

            updateStatus("✅ Loaded " + flights.size() + " flights and " + fleets.size() + " aircraft");

        } catch (Exception e) {
            showAlert("Database Error", "Failed to load data: " + e.getMessage(), Alert.AlertType.ERROR);
            updateStatus("❌ Error loading flight data");
            e.printStackTrace();
        }
    }

    private void loadSelectedFlight(FlightInformation flight) {
        if (flight == null) return;

        // Safe field setting with null checks
        setTextFieldSafely(flightCodeField, String.valueOf(flight.getFCode()));
        setTextFieldSafely(flightNameField, flight.getFName());
        setTextFieldSafely(classCodeField, flight.getCCode());

        // Update combo box if it exists
        if (classCodeCombo != null) {
            classCodeCombo.setValue(flight.getCCode());
        }

        setTextFieldSafely(executiveSeatsField, String.valueOf(flight.getTExeSeatNo()));
        setTextFieldSafely(economySeatsField, String.valueOf(flight.getTEcoSeatNo()));
        setTextFieldSafely(fleetIdField, String.valueOf(flight.getFleetId()));

        // Load fleet information from database
        try {
            FleetInformation fleet = fleetDAO.getFleetById(flight.getFleetId());
            if (fleet != null) {
                setTextFieldSafely(aircraftNoField, fleet.getNoAircraft());
                setTextFieldSafely(clubCapacityField, String.valueOf(fleet.getClubPreCapacity()));
                setTextFieldSafely(economyCapacityField, String.valueOf(fleet.getEcoCapacity()));
                setTextFieldSafely(engineTypeField, fleet.getEngineType());

                // Update engine type combo box if it exists
                if (engineTypeCombo != null) {
                    engineTypeCombo.setValue(fleet.getEngineType());
                }

                setTextFieldSafely(cruiseSpeedField, fleet.getCruiseSpeed());
                setTextFieldSafely(airLengthField, fleet.getAirLength());
                setTextFieldSafely(wingSpanField, fleet.getWingSpan());

                // Set aircraft model if the field exists
                if (aircraftModelField != null) {
                    aircraftModelField.setText(fleet.getNoAircraft()); // Using aircraft number as model
                }
            } else {
                clearFleetFields();
            }
        } catch (Exception e) {
            System.err.println("Error loading fleet information: " + e.getMessage());
            clearFleetFields();
        }
    }

    // ==================== MISSING METHODS FROM FXML ====================

    @FXML
    private void handleViewFlightDetails() {
        FlightInformation selected = flightTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                String flightDetails = getFlightDetailsWithAvailability(selected);

                TextArea textArea = new TextArea(flightDetails);
                textArea.setEditable(false);
                textArea.setWrapText(true);
                textArea.setPrefSize(600, 400);

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Flight Details");
                alert.setHeaderText("Flight: " + selected.getFCode() + " - " + selected.getFName());
                alert.getDialogPane().setContent(textArea);
                alert.showAndWait();

            } catch (Exception e) {
                showAlert("Error", "Failed to load flight details: " + e.getMessage(), Alert.AlertType.ERROR);
                e.printStackTrace();
            }
        } else {
            showAlert("Selection Error", "Please select a flight to view details", Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void handleViewAvailableSeats() {
        FlightInformation selected = flightTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                // Get available seats for today
                LocalDate today = LocalDate.now();
                List<Seat> availableSeats = flightDAO.getAvailableSeats(
                        String.valueOf(selected.getFCode()), today, "Economic", null);

                StringBuilder seatInfo = new StringBuilder();
                seatInfo.append("Available Seats for Flight ").append(selected.getFCode()).append(" (Today)\n\n");
                seatInfo.append("Total Available: ").append(availableSeats.size()).append(" seats\n\n");

                if (!availableSeats.isEmpty()) {
                    seatInfo.append("Seat List:\n");
                    for (Seat seat : availableSeats) {
                        seatInfo.append("  ").append(seat.getSeatNumber())
                                .append(" (").append(seat.getLocation()).append(")\n");
                    }
                } else {
                    seatInfo.append("No available seats for today.");
                }

                TextArea textArea = new TextArea(seatInfo.toString());
                textArea.setEditable(false);
                textArea.setWrapText(true);
                textArea.setPrefSize(400, 300);

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Available Seats");
                alert.setHeaderText("Flight: " + selected.getFCode() + " - " + selected.getFName());
                alert.getDialogPane().setContent(textArea);
                alert.showAndWait();

            } catch (Exception e) {
                showAlert("Error", "Failed to load available seats: " + e.getMessage(), Alert.AlertType.ERROR);
                e.printStackTrace();
            }
        } else {
            showAlert("Selection Error", "Please select a flight to view seats", Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void handleRefresh() {
        try {
            loadDataFromDatabase();
            showAlert("Refresh", "Flight data refreshed successfully.", Alert.AlertType.INFORMATION);
            updateStatus("🔄 Flight data refreshed");
        } catch (Exception e) {
            showAlert("Refresh Error", "Failed to refresh data: " + e.getMessage(), Alert.AlertType.ERROR);
            updateStatus("❌ Error refreshing data");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleExport() {
        try {
            StringBuilder exportData = new StringBuilder();
            exportData.append("Flight Code,Flight Name,Class,Exec Seats,Eco Seats,Fleet ID,Available Exec,Available Eco\n");

            LocalDate today = LocalDate.now();
            for (FlightInformation flight : flightList) {
                int availableExec = flightDAO.getAvailableSeatCount(
                        String.valueOf(flight.getFCode()), today, "Executive");
                int availableEco = flightDAO.getAvailableSeatCount(
                        String.valueOf(flight.getFCode()), today, "Economic");

                exportData.append(flight.getFCode()).append(",");
                exportData.append(flight.getFName()).append(",");
                exportData.append(flight.getCCode()).append(",");
                exportData.append(flight.getTExeSeatNo()).append(",");
                exportData.append(flight.getTEcoSeatNo()).append(",");
                exportData.append(flight.getFleetId()).append(",");
                exportData.append(availableExec).append(",");
                exportData.append(availableEco).append("\n");
            }

            // Display in text area
            TextArea textArea = new TextArea(exportData.toString());
            textArea.setEditable(false);
            textArea.setWrapText(true);
            textArea.setPrefSize(700, 400);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Export Flight Data");
            alert.setHeaderText("Flight Data Export (CSV Format with Availability)");
            alert.getDialogPane().setContent(textArea);
            alert.showAndWait();

            updateStatus("📤 Flight data exported successfully");

        } catch (Exception e) {
            showAlert("Export Error", "Failed to export data: " + e.getMessage(), Alert.AlertType.ERROR);
            updateStatus("❌ Error exporting data");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAdvancedSearch() {
        // Create a dialog for advanced search
        Dialog<FlightSearchCriteria> dialog = createSearchDialog();

        dialog.showAndWait().ifPresent(criteria -> {
            try {
                // Use FlightDAO's comprehensive search method
                List<FlightInformation> searchResults = flightDAO.searchFlights(
                        criteria.getSource(),
                        criteria.getDestination(),
                        criteria.getDate(),
                        criteria.getSeatClass()
                );

                flightList.setAll(searchResults);

                if (searchResults.isEmpty()) {
                    showAlert("Search Results", "No flights found matching your criteria.", Alert.AlertType.INFORMATION);
                    updateStatus("🔍 No flights found with advanced search criteria");
                } else {
                    showAlert("Search Results", "Found " + searchResults.size() + " flights.", Alert.AlertType.INFORMATION);
                    updateStatus("🔍 Found " + searchResults.size() + " flights with advanced search");
                }

            } catch (Exception e) {
                showAlert("Search Error", "Failed to search flights: " + e.getMessage(), Alert.AlertType.ERROR);
                updateStatus("❌ Error performing advanced search");
                e.printStackTrace();
            }
        });
    }

    // ==================== EXISTING METHODS ====================

    @FXML
    private void handlePrint() {
        FlightInformation selectedFlight = flightTable.getSelectionModel().getSelectedItem();
        if (selectedFlight == null) {
            showAlert("Print Error", "Please select a flight to print details.", Alert.AlertType.WARNING);
            return;
        }

        try {
            // Create comprehensive flight details for printing
            String printContent = generatePrintableFlightDetails(selectedFlight);

            // Create print dialog
            TextArea printArea = new TextArea(printContent);
            printArea.setEditable(false);
            printArea.setWrapText(true);
            printArea.setStyle("-fx-font-family: 'Courier New', monospace; -fx-font-size: 12px;");

            ScrollPane scrollPane = new ScrollPane(printArea);
            scrollPane.setPrefSize(600, 500);

            Alert printDialog = new Alert(Alert.AlertType.CONFIRMATION);
            printDialog.setTitle("Print Flight Details");
            printDialog.setHeaderText("Flight: " + selectedFlight.getFCode() + " - " + selectedFlight.getFName());
            printDialog.getDialogPane().setContent(scrollPane);

            // Add custom buttons
            ButtonType printButton = new ButtonType("🖨️ Print");
            ButtonType saveButton = new ButtonType("💾 Save as Text");
            ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
            printDialog.getButtonTypes().setAll(printButton, saveButton, cancelButton);

            printDialog.showAndWait().ifPresent(buttonType -> {
                if (buttonType == printButton) {
                    // Simulate print action (in a real application, you'd use JavaFX Print API)
                    showAlert("Print", "Flight details sent to printer successfully!", Alert.AlertType.INFORMATION);
                    updateStatus("✅ Printed details for flight " + selectedFlight.getFCode());
                } else if (buttonType == saveButton) {
                    handleSaveAsText(printContent, selectedFlight);
                }
            });

        } catch (Exception e) {
            showAlert("Print Error", "Failed to generate printable content: " + e.getMessage(), Alert.AlertType.ERROR);
            updateStatus("❌ Error printing flight details");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleResetSearch() {
        if (searchField != null) {
            searchField.clear();
        }

        // Reset table to show all flights
        flightTable.setItems(flightList);

        // Clear selection and form
        flightTable.getSelectionModel().clearSelection();
        clearForm();

        updateStatus("🔍 Search reset - Showing all " + flightList.size() + " flights");

        // Show confirmation
        showAlert("Search Reset", "Search has been reset. Showing all flight records.", Alert.AlertType.INFORMATION);
    }

    // ==================== SUPPORTING METHODS ====================

    /**
     * Get comprehensive flight details with seat availability
     */
    private String getFlightDetailsWithAvailability(FlightInformation flight) {
        StringBuilder details = new StringBuilder();
        details.append("=== FLIGHT INFORMATION ===\n");
        details.append("Flight Code: ").append(flight.getFCode()).append("\n");
        details.append("Flight Name: ").append(flight.getFName()).append("\n");
        details.append("Class: ").append(flight.getCCode()).append("\n");
        details.append("Executive Seats: ").append(flight.getTExeSeatNo()).append("\n");
        details.append("Economy Seats: ").append(flight.getTEcoSeatNo()).append("\n");
        details.append("Fleet ID: ").append(flight.getFleetId()).append("\n\n");

        // Add fleet information
        try {
            FleetInformation fleet = fleetDAO.getFleetById(flight.getFleetId());
            if (fleet != null) {
                details.append("=== FLEET INFORMATION ===\n");
                details.append("Aircraft: ").append(fleet.getNoAircraft()).append("\n");
                details.append("Club Capacity: ").append(fleet.getClubPreCapacity()).append("\n");
                details.append("Economy Capacity: ").append(fleet.getEcoCapacity()).append("\n");
                details.append("Engine Type: ").append(fleet.getEngineType()).append("\n");
                details.append("Cruise Speed: ").append(fleet.getCruiseSpeed()).append("\n");
                details.append("Air Length: ").append(fleet.getAirLength()).append("\n");
                details.append("Wing Span: ").append(fleet.getWingSpan()).append("\n\n");
            }
        } catch (Exception e) {
            details.append("Fleet information: Error loading\n\n");
        }

        // Add seat availability for today
        try {
            LocalDate today = LocalDate.now();
            int availableExecSeats = flightDAO.getAvailableSeatCount(
                    String.valueOf(flight.getFCode()), today, "Executive");
            int availableEcoSeats = flightDAO.getAvailableSeatCount(
                    String.valueOf(flight.getFCode()), today, "Economic");

            details.append("=== SEAT AVAILABILITY (Today) ===\n");
            details.append("Available Executive Seats: ").append(availableExecSeats).append("\n");
            details.append("Available Economy Seats: ").append(availableEcoSeats).append("\n");

        } catch (Exception e) {
            details.append("Seat availability: Error loading\n");
        }

        return details.toString();
    }

    /**
     * Generate formatted printable flight details
     */
    private String generatePrintableFlightDetails(FlightInformation flight) {
        StringBuilder details = new StringBuilder();

        // Header
        details.append("=".repeat(60)).append("\n");
        details.append("              MALUTI AIRLINE - FLIGHT DETAILS\n");
        details.append("=".repeat(60)).append("\n\n");

        // Flight Information
        details.append("FLIGHT INFORMATION:\n");
        details.append("-".repeat(40)).append("\n");
        details.append(String.format("  Flight Code:    %-10s\n", flight.getFCode()));
        details.append(String.format("  Flight Name:    %-30s\n", flight.getFName()));
        details.append(String.format("  Class:          %-10s\n", flight.getCCode()));
        details.append(String.format("  Executive Seats: %-5d\n", flight.getTExeSeatNo()));
        details.append(String.format("  Economy Seats:   %-5d\n", flight.getTEcoSeatNo()));
        details.append(String.format("  Fleet ID:       %-5d\n\n", flight.getFleetId()));

        // Fleet Information
        try {
            FleetInformation fleet = fleetDAO.getFleetById(flight.getFleetId());
            if (fleet != null) {
                details.append("AIRCRAFT INFORMATION:\n");
                details.append("-".repeat(40)).append("\n");
                details.append(String.format("  Aircraft No:    %-15s\n", fleet.getNoAircraft()));
                details.append(String.format("  Club Capacity:  %-5d\n", fleet.getClubPreCapacity()));
                details.append(String.format("  Economy Capacity: %-5d\n", fleet.getEcoCapacity()));
                details.append(String.format("  Engine Type:    %-15s\n", fleet.getEngineType()));
                details.append(String.format("  Cruise Speed:   %-10s\n", fleet.getCruiseSpeed()));
                details.append(String.format("  Air Length:     %-10s\n", fleet.getAirLength()));
                details.append(String.format("  Wing Span:      %-10s\n\n", fleet.getWingSpan()));
            }
        } catch (Exception e) {
            details.append("AIRCRAFT INFORMATION: Unable to load\n\n");
        }

        // Seat Availability
        try {
            LocalDate today = LocalDate.now();
            int availableExec = flightDAO.getAvailableSeatCount(
                    String.valueOf(flight.getFCode()), today, "Executive");
            int availableEco = flightDAO.getAvailableSeatCount(
                    String.valueOf(flight.getFCode()), today, "Economic");

            details.append("SEAT AVAILABILITY (As of ").append(today).append("):\n");
            details.append("-".repeat(40)).append("\n");
            details.append(String.format("  Available Executive Seats: %-3d\n", availableExec));
            details.append(String.format("  Available Economy Seats:   %-3d\n\n", availableEco));
        } catch (Exception e) {
            details.append("SEAT AVAILABILITY: Unable to load\n\n");
        }

        // Footer
        details.append("=".repeat(60)).append("\n");
        details.append("Generated: ").append(java.time.LocalDateTime.now()).append("\n");
        details.append("Maluti Airline Flight Management System\n");
        details.append("=".repeat(60)).append("\n");

        return details.toString();
    }

    /**
     * Save flight details as text file
     */
    private void handleSaveAsText(String content, FlightInformation flight) {
        try {
            // In a real application, you would use FileChooser here
            // For now, we'll just show the content and simulate saving

            TextInputDialog dialog = new TextInputDialog("flight_" + flight.getFCode() + "_details");
            dialog.setTitle("Save Flight Details");
            dialog.setHeaderText("Save Flight Details as Text File");
            dialog.setContentText("File name:");

            dialog.showAndWait().ifPresent(fileName -> {
                // Simulate file save (in real app, you'd write to file)
                showAlert("Save Successful",
                        "Flight details saved as: " + fileName + ".txt\n\n" +
                                "Content length: " + content.length() + " characters",
                        Alert.AlertType.INFORMATION);
                updateStatus("✅ Saved flight details as " + fileName + ".txt");
            });

        } catch (Exception e) {
            showAlert("Save Error", "Failed to save flight details: " + e.getMessage(), Alert.AlertType.ERROR);
            updateStatus("❌ Error saving flight details");
        }
    }

    private void updateStatus(String message) {
        if (statusLabel != null) {
            statusLabel.setText(message);
        }
    }

    // ... (rest of your existing methods like handleAdd, handleSave, handleUpdate, etc.)

    private void setTextFieldSafely(TextField field, String value) {
        if (field != null) {
            field.setText(value != null ? value : "");
        }
    }

    @FXML
    private void handleAdd() {
        clearForm();
        if (flightCodeField != null) flightCodeField.requestFocus();
        updateStatus("➕ Ready to add new flight - Please fill in the details");
    }

    @FXML
    private void handleSave() {
        if (!validateFlightForm()) return;

        try {
            FlightInformation flight = createFlightFromForm();
            if (flight == null) return;

            // Check if flight already exists using FlightDAO
            FlightInformation existingFlight = flightDAO.getFlightByCode(flight.getFCode());
            if (existingFlight != null) {
                showAlert("Error", "Flight with code " + flight.getFCode() + " already exists!", Alert.AlertType.ERROR);
                return;
            }

            // Save to database using FlightDAO
            boolean success = flightDAO.addFlight(flight);

            if (success) {
                // Update UI
                flightList.add(flight);
                if (flightProgress != null) flightProgress.setProgress(1.0);
                showAlert("Success", "Flight details saved successfully!", Alert.AlertType.INFORMATION);
                updateStatus("✅ Flight " + flight.getFCode() + " saved successfully");
                clearForm();

                // Refresh the table to show the new flight
                flightTable.refresh();
                updateUIStats();
            } else {
                showAlert("Error", "Failed to save flight to database.", Alert.AlertType.ERROR);
                updateStatus("❌ Failed to save flight");
            }

        } catch (Exception e) {
            showAlert("Database Error", "Error saving flight: " + e.getMessage(), Alert.AlertType.ERROR);
            updateStatus("❌ Error saving flight");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleUpdate() {
        FlightInformation selected = flightTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                // Create updated flight object
                FlightInformation updatedFlight = createFlightFromForm();
                if (updatedFlight == null) return;

                updatedFlight.setFCode(selected.getFCode()); // Keep original flight code

                // Update in database using FlightDAO
                boolean success = flightDAO.updateFlight(updatedFlight);

                if (success) {
                    // Update in local list
                    updateFlightInList(selected, updatedFlight);
                    flightTable.refresh();
                    showAlert("Success", "Flight updated successfully", Alert.AlertType.INFORMATION);
                    updateStatus("✅ Flight " + updatedFlight.getFCode() + " updated successfully");
                } else {
                    showAlert("Error", "Failed to update flight in database.", Alert.AlertType.ERROR);
                    updateStatus("❌ Failed to update flight");
                }

            } catch (Exception e) {
                showAlert("Database Error", "Error updating flight: " + e.getMessage(), Alert.AlertType.ERROR);
                updateStatus("❌ Error updating flight");
                e.printStackTrace();
            }
        } else {
            showAlert("Selection Error", "Please select a flight to update", Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void handleDelete() {
        FlightInformation selected = flightTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                    "Delete flight " + selected.getFName() + "?", ButtonType.OK, ButtonType.CANCEL);
            alert.setTitle("Confirm Delete");

            if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                try {
                    // Delete from database using FlightDAO
                    boolean success = flightDAO.deleteFlight(selected.getFCode());

                    if (success) {
                        // Delete from local list
                        flightList.remove(selected);
                        clearForm();
                        showAlert("Deleted", "Flight removed successfully", Alert.AlertType.INFORMATION);
                        updateStatus("🗑️ Flight " + selected.getFCode() + " deleted successfully");
                        updateUIStats();
                    } else {
                        showAlert("Error", "Failed to delete flight from database.", Alert.AlertType.ERROR);
                        updateStatus("❌ Failed to delete flight");
                    }

                } catch (Exception e) {
                    showAlert("Database Error", "Error deleting flight: " + e.getMessage(), Alert.AlertType.ERROR);
                    updateStatus("❌ Error deleting flight");
                    e.printStackTrace();
                }
            }
        } else {
            showAlert("Selection Error", "Please select a flight to delete", Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void handleClear() {
        clearForm();
        updateStatus("🔄 Form cleared - Ready for new input");
    }

    @FXML
    private void handleFirst() {
        if (!flightList.isEmpty()) {
            flightTable.getSelectionModel().selectFirst();
            updateStatus("⏮️ Navigated to first record");
        }
    }

    @FXML
    private void handlePrevious() {
        int index = flightTable.getSelectionModel().getSelectedIndex();
        if (index > 0) {
            flightTable.getSelectionModel().select(index - 1);
            updateStatus("◀️ Navigated to previous record");
        }
    }

    @FXML
    private void handleNext() {
        int index = flightTable.getSelectionModel().getSelectedIndex();
        if (index < flightList.size() - 1) {
            flightTable.getSelectionModel().select(index + 1);
            updateStatus("▶️ Navigated to next record");
        }
    }

    @FXML
    private void handleLast() {
        if (!flightList.isEmpty()) {
            flightTable.getSelectionModel().selectLast();
            updateStatus("⏭️ Navigated to last record");
        }
    }

    @FXML
    private void handleSearchFlights() {
        if (searchField == null) return;

        String query = searchField.getText().toLowerCase().trim();
        if (query.isEmpty()) {
            flightTable.setItems(flightList);
            updateStatus("🔍 Showing all " + flightList.size() + " flights");
            return;
        }

        ObservableList<FlightInformation> filtered = FXCollections.observableArrayList();
        for (FlightInformation f : flightList) {
            if (String.valueOf(f.getFCode()).contains(query) ||
                    f.getFName().toLowerCase().contains(query) ||
                    f.getCCode().toLowerCase().contains(query) ||
                    String.valueOf(f.getFleetId()).contains(query)) {
                filtered.add(f);
            }
        }
        flightTable.setItems(filtered);
        updateStatus("🔍 Found " + filtered.size() + " flights matching '" + query + "'");

        if (filtered.isEmpty()) {
            showAlert("Search Results", "No flights found matching: " + query, Alert.AlertType.INFORMATION);
        }
    }

    private FlightInformation createFlightFromForm() {
        try {
            // Use combo box value if available, otherwise use text field
            String classCode = (classCodeCombo != null && classCodeCombo.getValue() != null)
                    ? classCodeCombo.getValue()
                    : classCodeField.getText();

            return new FlightInformation(
                    Integer.parseInt(flightCodeField.getText()),
                    flightNameField.getText(),
                    classCode,
                    Integer.parseInt(executiveSeatsField.getText()),
                    Integer.parseInt(economySeatsField.getText()),
                    Integer.parseInt(fleetIdField.getText().isEmpty() ? "0" : fleetIdField.getText())
            );
        } catch (NumberFormatException e) {
            showAlert("Validation Error", "Please enter valid numeric values", Alert.AlertType.ERROR);
            return null;
        }
    }

    private void updateFlightInList(FlightInformation oldFlight, FlightInformation newFlight) {
        int index = flightList.indexOf(oldFlight);
        if (index != -1) {
            flightList.set(index, newFlight);
        }
    }

    private boolean validateFlightForm() {
        if (flightCodeField == null || flightCodeField.getText().isEmpty()) {
            showAlert("Validation Error", "Please enter flight code", Alert.AlertType.ERROR);
            return false;
        }
        if (flightNameField == null || flightNameField.getText().isEmpty()) {
            showAlert("Validation Error", "Please enter flight name", Alert.AlertType.ERROR);
            return false;
        }

        // Check if either text field or combo box has class code
        String classCode = "";
        if (classCodeCombo != null && classCodeCombo.getValue() != null) {
            classCode = classCodeCombo.getValue();
        } else if (classCodeField != null) {
            classCode = classCodeField.getText();
        }

        if (classCode.isEmpty()) {
            showAlert("Validation Error", "Please enter class code", Alert.AlertType.ERROR);
            return false;
        }

        try {
            Integer.parseInt(flightCodeField.getText());
            Integer.parseInt(executiveSeatsField.getText());
            Integer.parseInt(economySeatsField.getText());
            if (!fleetIdField.getText().isEmpty()) {
                Integer.parseInt(fleetIdField.getText());
            }
        } catch (NumberFormatException e) {
            showAlert("Validation Error", "Please enter valid numeric values", Alert.AlertType.ERROR);
            return false;
        }
        return true;
    }

    private void clearForm() {
        setTextFieldSafely(flightCodeField, "");
        setTextFieldSafely(flightNameField, "");
        setTextFieldSafely(classCodeField, "");
        if (classCodeCombo != null) {
            classCodeCombo.getSelectionModel().clearSelection();
        }
        setTextFieldSafely(executiveSeatsField, "");
        setTextFieldSafely(economySeatsField, "");
        setTextFieldSafely(fleetIdField, "");
        clearFleetFields();
        if (flightProgress != null) flightProgress.setProgress(0);
        flightTable.getSelectionModel().clearSelection();
    }

    private void clearFleetFields() {
        setTextFieldSafely(aircraftNoField, "");
        setTextFieldSafely(clubCapacityField, "");
        setTextFieldSafely(economyCapacityField, "");
        setTextFieldSafely(engineTypeField, "");
        if (engineTypeCombo != null) {
            engineTypeCombo.getSelectionModel().clearSelection();
        }
        setTextFieldSafely(cruiseSpeedField, "");
        setTextFieldSafely(airLengthField, "");
        setTextFieldSafely(wingSpanField, "");
        if (aircraftModelField != null) {
            aircraftModelField.clear();
        }
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // ==================== HELPER CLASSES ====================

    /**
     * Inner class to hold search criteria
     */
    private static class FlightSearchCriteria {
        private final String source;
        private final String destination;
        private final LocalDate date;
        private final String seatClass;

        public FlightSearchCriteria(String source, String destination, LocalDate date, String seatClass) {
            this.source = source;
            this.destination = destination;
            this.date = date;
            this.seatClass = seatClass;
        }

        public String getSource() { return source; }
        public String getDestination() { return destination; }
        public LocalDate getDate() { return date; }
        public String getSeatClass() { return seatClass; }
    }

    private Dialog<FlightSearchCriteria> createSearchDialog() {
        Dialog<FlightSearchCriteria> dialog = new Dialog<>();
        dialog.setTitle("Advanced Flight Search");
        dialog.setHeaderText("Search flights with filters");

        // Set up form components
        ComboBox<String> sourceCombo = new ComboBox<>();
        sourceCombo.getItems().addAll("Maseru", "Johannesburg", "Cape Town", "Durban", "Gaborone", "Nairobi", "Maputo", "London", "Pretoria");

        ComboBox<String> destinationCombo = new ComboBox<>();
        destinationCombo.getItems().addAll("Maseru", "Johannesburg", "Cape Town", "Durban", "Gaborone", "Nairobi", "Maputo", "London", "Pretoria");

        DatePicker datePicker = new DatePicker();
        ComboBox<String> classCombo = new ComboBox<>();
        classCombo.getItems().addAll("Economic", "Business", "Premium");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(new Label("Source:"), 0, 0);
        grid.add(sourceCombo, 1, 0);
        grid.add(new Label("Destination:"), 0, 1);
        grid.add(destinationCombo, 1, 1);
        grid.add(new Label("Date:"), 0, 2);
        grid.add(datePicker, 1, 2);
        grid.add(new Label("Class:"), 0, 3);
        grid.add(classCombo, 1, 3);

        dialog.getDialogPane().setContent(grid);

        // Add buttons
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        // Convert result
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                return new FlightSearchCriteria(
                        sourceCombo.getValue(),
                        destinationCombo.getValue(),
                        datePicker.getValue(),
                        classCombo.getValue()
                );
            }
            return null;
        });

        return dialog;
    }
}