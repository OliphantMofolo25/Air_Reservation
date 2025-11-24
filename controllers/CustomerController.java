package oop_2.maluti_airline.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import oop_2.maluti_airline.model.CustomerDetails;
import oop_2.maluti_airline.dao.CustomerDAO;

import java.time.LocalDate;
import java.util.List;

public class CustomerController {

    @FXML private TextField custIdField, custNameField, fatherNameField, telNoField, professionField, securityAnswerField;
    @FXML private RadioButton maleRadio, femaleRadio, otherRadio;
    @FXML private DatePicker dobPicker, travelDatePicker;
    @FXML private TextArea addressArea;
    @FXML private ComboBox<String> securityCombo, concessionCombo;
    @FXML private ProgressBar registrationProgress;
    @FXML private TableView<CustomerDetails> customerTableView;

    private final ObservableList<CustomerDetails> customerList = FXCollections.observableArrayList();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private int nextCustomerId = 1;

    @FXML
    public void initialize() {
        setupForm();
        setupTableView();
        loadCustomerData();
    }

    /** Initializes form defaults and combo box values. */
    private void setupForm() {
        travelDatePicker.setValue(LocalDate.now());

        // Load the next available customer ID from database
        loadNextCustomerId();

        // Setup combo boxes
        securityCombo.getItems().addAll(
                "What is your pet's name?",
                "What city were you born in?",
                "What is your mother's maiden name?",
                "What was your first school?"
        );

        concessionCombo.getItems().addAll(
                "None",
                "Student",
                "Senior Citizen",
                "Cancer Patient",
                "Government Employee"
        );
    }

    /** Loads the next available customer ID from the database */
    private void loadNextCustomerId() {
        List<CustomerDetails> customers = customerDAO.getAllCustomers();
        if (!customers.isEmpty()) {
            // Find the maximum customer ID and add 1
            nextCustomerId = customers.stream()
                    .mapToInt(CustomerDetails::getCustId)
                    .max()
                    .orElse(0) + 1;
        } else {
            nextCustomerId = 1;
        }
        custIdField.setText(String.valueOf(nextCustomerId));
    }

    /** Configures the TableView columns and enables sorting + autosize. */
    private void setupTableView() {
        // Configure table columns
        TableColumn<CustomerDetails, Integer> idColumn =
                (TableColumn<CustomerDetails, Integer>) customerTableView.getColumns().get(0);
        TableColumn<CustomerDetails, String> nameColumn =
                (TableColumn<CustomerDetails, String>) customerTableView.getColumns().get(1);
        TableColumn<CustomerDetails, String> phoneColumn =
                (TableColumn<CustomerDetails, String>) customerTableView.getColumns().get(2);
        TableColumn<CustomerDetails, String> professionColumn =
                (TableColumn<CustomerDetails, String>) customerTableView.getColumns().get(3);
        TableColumn<CustomerDetails, String> concessionColumn =
                (TableColumn<CustomerDetails, String>) customerTableView.getColumns().get(4);
        TableColumn<CustomerDetails, LocalDate> travelDateColumn =
                (TableColumn<CustomerDetails, LocalDate>) customerTableView.getColumns().get(5);

        // ✅ Use ReadOnly wrappers for plain getters (your model doesn't use JavaFX properties)
        idColumn.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue().getCustId()));
        nameColumn.setCellValueFactory(cellData ->
                new ReadOnlyStringWrapper(cellData.getValue().getCustName()));
        phoneColumn.setCellValueFactory(cellData ->
                new ReadOnlyStringWrapper(cellData.getValue().getTelNo()));
        professionColumn.setCellValueFactory(cellData ->
                new ReadOnlyStringWrapper(cellData.getValue().getProfession()));
        concessionColumn.setCellValueFactory(cellData ->
                new ReadOnlyStringWrapper(cellData.getValue().getConcession()));
        travelDateColumn.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue().getTravelDate()));

        // ✅ Enable sorting
        idColumn.setSortable(true);
        nameColumn.setSortable(true);
        travelDateColumn.setSortable(true);

        // ✅ Auto-resize columns to fit content
        customerTableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        customerTableView.setItems(customerList);
    }

    /** Loads customer data from the database */
    private void loadCustomerData() {
        registrationProgress.setProgress(0.3);

        try {
            List<CustomerDetails> customers = customerDAO.getAllCustomers();
            customerList.setAll(customers);
            registrationProgress.setProgress(1.0);

            if (customers.isEmpty()) {
                showAlert("Information", "No customers found in the database.", Alert.AlertType.INFORMATION);
            }
        } catch (Exception e) {
            showAlert("Database Error", "Failed to load customer data: " + e.getMessage(), Alert.AlertType.ERROR);
            registrationProgress.setProgress(0.0);
        }
    }

    /** Saves a customer from form fields into the database and TableView. */
    @FXML
    private void handleSaveCustomer() {
        if (validateForm()) {
            try {
                CustomerDetails customer = createCustomerFromForm();

                // Save to database
                customerDAO.addCustomer(customer);

                // Refresh the table view
                loadCustomerData();

                registrationProgress.setProgress(1.0);
                showAlert("Success", "Customer registered successfully! Customer ID: " + customer.getCustId(),
                        Alert.AlertType.INFORMATION);
                handleClear();

                // Load next customer ID
                loadNextCustomerId();

            } catch (Exception e) {
                showAlert("Database Error", "Failed to save customer: " + e.getMessage(), Alert.AlertType.ERROR);
                registrationProgress.setProgress(0.0);
            }
        }
    }

    /** Creates a CustomerDetails object using current form values. */
    private CustomerDetails createCustomerFromForm() {
        String gender = "";
        if (maleRadio.isSelected()) gender = "Male";
        else if (femaleRadio.isSelected()) gender = "Female";
        else if (otherRadio.isSelected()) gender = "Other";

        // Note: The custId will be auto-generated by the database, so we pass 0 as temporary value
        // The actual ID will be assigned by the database
        return new CustomerDetails(
                0, // Temporary ID - database will auto-generate
                travelDatePicker.getValue(),
                custNameField.getText(),
                fatherNameField.getText(),
                gender,
                dobPicker.getValue(),
                addressArea.getText(),
                telNoField.getText(),
                professionField.getText(),
                securityCombo.getValue() + ": " + securityAnswerField.getText(),
                concessionCombo.getValue()
        );
    }

    /** Clears all form fields to default state. */
    @FXML
    private void handleClear() {
        custNameField.clear();
        fatherNameField.clear();
        telNoField.clear();
        professionField.clear();
        securityAnswerField.clear();
        addressArea.clear();
        dobPicker.setValue(null);
        travelDatePicker.setValue(LocalDate.now());
        securityCombo.getSelectionModel().clearSelection();
        concessionCombo.getSelectionModel().clearSelection();
        registrationProgress.setProgress(0.1);
    }

    /** Validates required form inputs. */
    private boolean validateForm() {
        if (custNameField.getText().isEmpty()) {
            showAlert("Validation Error", "Please enter customer name", Alert.AlertType.ERROR);
            return false;
        }
        if (telNoField.getText().isEmpty()) {
            showAlert("Validation Error", "Please enter telephone number", Alert.AlertType.ERROR);
            return false;
        }
        if (travelDatePicker.getValue() == null) {
            showAlert("Validation Error", "Please select travel date", Alert.AlertType.ERROR);
            return false;
        }
        if (dobPicker.getValue() == null) {
            showAlert("Validation Error", "Please select date of birth", Alert.AlertType.ERROR);
            return false;
        }
        if (securityCombo.getValue() == null || securityAnswerField.getText().isEmpty()) {
            showAlert("Validation Error", "Please select security question and provide an answer", Alert.AlertType.ERROR);
            return false;
        }
        if (concessionCombo.getValue() == null) {
            showAlert("Validation Error", "Please select concession type", Alert.AlertType.ERROR);
            return false;
        }
        return true;
    }

    /** Utility method for showing alerts. */
    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}