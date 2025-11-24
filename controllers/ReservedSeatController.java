    package oop_2.maluti_airline.controllers;

    import javafx.fxml.FXML;
    import javafx.scene.control.*;
    import javafx.collections.FXCollections;
    import javafx.collections.ObservableList;
    import javafx.scene.control.cell.PropertyValueFactory;
    import oop_2.maluti_airline.model.ReservedSeat;
    import java.time.LocalDate;

    public class ReservedSeatController {

        @FXML private TextField flightCodeField, ecoSeatsField, exeSeatsField, waitingNoField;
        @FXML private DatePicker travelDatePicker;
        @FXML private TableView<ReservedSeat> seatStatusTable;
        @FXML private ProgressBar reservationProgress;
        @FXML private Label totalEcoSeatsLabel, reservedEcoSeatsLabel, availableEcoSeatsLabel;
        @FXML private Label totalExeSeatsLabel, reservedExeSeatsLabel, availableExeSeatsLabel;
        @FXML private Label waitingListCountLabel, nextAvailableLabel;

        private ObservableList<ReservedSeat> reservedSeatList = FXCollections.observableArrayList();
        private final int TOTAL_ECO_SEATS = 150;
        private final int TOTAL_EXE_SEATS = 50;

        @FXML
        public void initialize() {
            setupTableView();
            updateSeatAvailability();
            travelDatePicker.setValue(LocalDate.now());
        }

        private void setupTableView() {
            // Create columns if they don't exist
            if (seatStatusTable.getColumns().isEmpty()) {
                createTableColumns();
            }

            // Use PropertyValueFactory with getter method names
            TableColumn<ReservedSeat, String> flightCodeColumn = (TableColumn<ReservedSeat, String>) seatStatusTable.getColumns().get(0);
            TableColumn<ReservedSeat, LocalDate> travelDateColumn = (TableColumn<ReservedSeat, LocalDate>) seatStatusTable.getColumns().get(1);
            TableColumn<ReservedSeat, Integer> ecoReservedColumn = (TableColumn<ReservedSeat, Integer>) seatStatusTable.getColumns().get(2);
            TableColumn<ReservedSeat, Integer> exeReservedColumn = (TableColumn<ReservedSeat, Integer>) seatStatusTable.getColumns().get(3);
            TableColumn<ReservedSeat, Integer> waitingListColumn = (TableColumn<ReservedSeat, Integer>) seatStatusTable.getColumns().get(4);

            // Use PropertyValueFactory with getter method names (without "get")
            flightCodeColumn.setCellValueFactory(new PropertyValueFactory<>("fCode"));
            travelDateColumn.setCellValueFactory(new PropertyValueFactory<>("tDate"));
            ecoReservedColumn.setCellValueFactory(new PropertyValueFactory<>("tResEcoSeat"));
            exeReservedColumn.setCellValueFactory(new PropertyValueFactory<>("tResExeSeat"));
            waitingListColumn.setCellValueFactory(new PropertyValueFactory<>("waitingNo"));

            seatStatusTable.setItems(reservedSeatList);

            seatStatusTable.getSelectionModel().selectedItemProperty().addListener(
                    (obs, oldSelection, newSelection) -> {
                        if (newSelection != null) {
                            loadSelectedReservation(newSelection);
                        }
                    });
        }

        private void createTableColumns() {
            TableColumn<ReservedSeat, String> flightCodeColumn = new TableColumn<>("Flight Code");
            TableColumn<ReservedSeat, LocalDate> travelDateColumn = new TableColumn<>("Travel Date");
            TableColumn<ReservedSeat, Integer> ecoReservedColumn = new TableColumn<>("Eco Seats");
            TableColumn<ReservedSeat, Integer> exeReservedColumn = new TableColumn<>("Exe Seats");
            TableColumn<ReservedSeat, Integer> waitingListColumn = new TableColumn<>("Waiting List");

            seatStatusTable.getColumns().addAll(flightCodeColumn, travelDateColumn, ecoReservedColumn, exeReservedColumn, waitingListColumn);
        }

        private void loadSelectedReservation(ReservedSeat reservedSeat) {
            flightCodeField.setText(reservedSeat.getFCode());
            travelDatePicker.setValue(reservedSeat.getTDate());
            ecoSeatsField.setText(String.valueOf(reservedSeat.getTResEcoSeat()));
            exeSeatsField.setText(String.valueOf(reservedSeat.getTResExeSeat()));
            waitingNoField.setText(String.valueOf(reservedSeat.getWaitingNo()));
        }

        @FXML
        private void handleUpdateSeats() {
            if (validateForm()) {
                ReservedSeat selected = seatStatusTable.getSelectionModel().getSelectedItem();
                ReservedSeat updatedSeat = createReservedSeatFromForm();

                if (selected != null) {
                    int index = reservedSeatList.indexOf(selected);
                    reservedSeatList.set(index, updatedSeat);
                } else {
                    reservedSeatList.add(updatedSeat);
                }

                reservationProgress.setProgress(1.0);
                showAlert("Success", "Seat reservation updated successfully", Alert.AlertType.INFORMATION);
                updateSeatAvailability();
                handleClear();
            }
        }

        @FXML
        private void handleClear() {
            flightCodeField.clear();
            ecoSeatsField.clear();
            exeSeatsField.clear();
            waitingNoField.clear();
            travelDatePicker.setValue(LocalDate.now());
            seatStatusTable.getSelectionModel().clearSelection();
            reservationProgress.setProgress(0);
        }

        @FXML
        private void handleRefreshStatus() {
            updateSeatAvailability();
            showAlert("Status Updated", "Seat availability status has been refreshed", Alert.AlertType.INFORMATION);
        }

        @FXML
        private void handleProcessWaitingList() {
            int waitingCount = calculateTotalWaitingList();
            if (waitingCount > 0) {
                showAlert("Waiting List", "Processing " + waitingCount + " passengers from waiting list", Alert.AlertType.INFORMATION);
            } else {
                showAlert("Waiting List", "No passengers in waiting list", Alert.AlertType.INFORMATION);
            }
        }

        private ReservedSeat createReservedSeatFromForm() {
            return new ReservedSeat(
                    flightCodeField.getText(),
                    Integer.parseInt(ecoSeatsField.getText()),
                    Integer.parseInt(exeSeatsField.getText()),
                    travelDatePicker.getValue(),
                    Integer.parseInt(waitingNoField.getText())
            );
        }

        private void updateSeatAvailability() {
            int totalReservedEco = 0;
            int totalReservedExe = 0;
            int totalWaiting = 0;

            for (ReservedSeat seat : reservedSeatList) {
                totalReservedEco += seat.getTResEcoSeat();
                totalReservedExe += seat.getTResExeSeat();
                totalWaiting += seat.getWaitingNo();
            }

            totalEcoSeatsLabel.setText(String.valueOf(TOTAL_ECO_SEATS));
            totalExeSeatsLabel.setText(String.valueOf(TOTAL_EXE_SEATS));

            reservedEcoSeatsLabel.setText(String.valueOf(totalReservedEco));
            reservedExeSeatsLabel.setText(String.valueOf(totalReservedExe));

            availableEcoSeatsLabel.setText(String.valueOf(TOTAL_ECO_SEATS - totalReservedEco));
            availableExeSeatsLabel.setText(String.valueOf(TOTAL_EXE_SEATS - totalReservedExe));

            waitingListCountLabel.setText(totalWaiting + " passengers");
            nextAvailableLabel.setText(totalWaiting > 0 ? "Processing..." : "No waiting");

            updateAvailabilityColors();
        }

        private void updateAvailabilityColors() {
            int availableEco = TOTAL_ECO_SEATS - Integer.parseInt(reservedEcoSeatsLabel.getText());
            int availableExe = TOTAL_EXE_SEATS - Integer.parseInt(reservedExeSeatsLabel.getText());

            availableEcoSeatsLabel.setStyle(
                    availableEco < 10 ? "-fx-text-fill: #e74c3c;" :
                            availableEco < 30 ? "-fx-text-fill: #f39c12;" :
                                    "-fx-text-fill: #27ae60;"
            );

            availableExeSeatsLabel.setStyle(
                    availableExe < 5 ? "-fx-text-fill: #e74c3c;" :
                            availableExe < 15 ? "-fx-text-fill: #f39c12;" :
                                    "-fx-text-fill: #27ae60;"
            );
        }

        private int calculateTotalWaitingList() {
            int total = 0;
            for (ReservedSeat seat : reservedSeatList) {
                total += seat.getWaitingNo();
            }
            return total;
        }

        private boolean validateForm() {
            if (flightCodeField.getText().isEmpty()) {
                showAlert("Validation Error", "Please enter flight code", Alert.AlertType.ERROR);
                return false;
            }
            try {
                int ecoSeats = Integer.parseInt(ecoSeatsField.getText());
                int exeSeats = Integer.parseInt(exeSeatsField.getText());
                int waitingNo = Integer.parseInt(waitingNoField.getText());

                if (ecoSeats < 0 || exeSeats < 0 || waitingNo < 0) {
                    showAlert("Validation Error", "Seat numbers cannot be negative", Alert.AlertType.ERROR);
                    return false;
                }

                if (ecoSeats > TOTAL_ECO_SEATS) {
                    showAlert("Validation Error", "Economy seats cannot exceed " + TOTAL_ECO_SEATS, Alert.AlertType.ERROR);
                    return false;
                }

                if (exeSeats > TOTAL_EXE_SEATS) {
                    showAlert("Validation Error", "Executive seats cannot exceed " + TOTAL_EXE_SEATS, Alert.AlertType.ERROR);
                    return false;
                }

            } catch (NumberFormatException e) {
                showAlert("Validation Error", "Please enter valid numbers for seats and waiting list", Alert.AlertType.ERROR);
                return false;
            }
            if (travelDatePicker.getValue() == null) {
                showAlert("Validation Error", "Please select travel date", Alert.AlertType.ERROR);
                return false;
            }
            return true;
        }

        private void showAlert(String title, String message, Alert.AlertType type) {
            Alert alert = new Alert(type);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        }
    }