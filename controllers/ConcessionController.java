package oop_2.maluti_airline.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;

public class ConcessionController {

    @FXML private RadioButton noneRadio, studentRadio, seniorRadio, cancerRadio, govtRadio;
    @FXML private TextField baseFareField;
    @FXML private Label concessionTypeLabel, discountPercentLabel, discountAmountLabel, finalFareLabel, selectedConcessionLabel;
    @FXML private TextArea documentsArea;
    @FXML private ProgressBar concessionProgress;

    private double baseFare = 5000.0; // Base fare in Maloti
    @FXML
    private ToggleGroup concessionGroup = new ToggleGroup();

    @FXML
    public void initialize() {
        // Assign each radio button to the group
        noneRadio.setToggleGroup(concessionGroup);
        studentRadio.setToggleGroup(concessionGroup);
        seniorRadio.setToggleGroup(concessionGroup);
        cancerRadio.setToggleGroup(concessionGroup);
        govtRadio.setToggleGroup(concessionGroup);

        // Set default selection
        noneRadio.setSelected(true);

        // Set base fare in text field with Maloti symbol
        baseFareField.setText(String.format("M%.0f", baseFare));

        // Setup listeners for changes
        setupConcessionTypes();
        calculateFare();
    }

    private void setupConcessionTypes() {
        // Whenever a radio button is selected, recalculate fare
        concessionGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> calculateFare());
    }

    /**
     * Set base fare from flight selection
     */
    public void setBaseFare(double fare) {
        this.baseFare = fare;
        baseFareField.setText(String.format("M%.0f", baseFare));
        calculateFare();
    }

    /**
     * Get the final calculated fare after concession
     */
    public double getFinalFare() {
        return calculateFinalFare();
    }

    /**
     * Get the selected concession type
     */
    public String getConcessionType() {
        if (studentRadio.isSelected()) return "Student";
        if (seniorRadio.isSelected()) return "Senior Citizen";
        if (cancerRadio.isSelected()) return "Cancer Patient";
        if (govtRadio.isSelected()) return "Government Employee";
        return "None";
    }

    /**
     * Get discount percentage for the selected concession
     */
    public double getDiscountPercentage() {
        if (studentRadio.isSelected()) return 15.0;
        if (seniorRadio.isSelected()) return 20.0;
        if (cancerRadio.isSelected()) return 25.0;
        if (govtRadio.isSelected()) return 10.0;
        return 0.0;
    }

    @FXML
    private void handleCalculateFare() {
        calculateFare();
        concessionProgress.setProgress(1.0);
    }

    private void calculateFare() {
        double discountPercent = getDiscountPercentage();
        String concessionType = getConcessionType();
        String documents = getDocumentRequirements(concessionType);

        double discountAmount = (baseFare * discountPercent) / 100;
        double finalFare = baseFare - discountAmount;

        // Update labels with Maloti currency
        concessionTypeLabel.setText(concessionType);
        discountPercentLabel.setText(String.format("%.0f%%", discountPercent));
        discountAmountLabel.setText(String.format("M%.0f", discountAmount));
        finalFareLabel.setText(String.format("M%.0f", finalFare));
        selectedConcessionLabel.setText(concessionType + " (" + discountPercent + "% discount)");
        documentsArea.setText(documents);
    }

    /**
     * Calculate final fare without updating UI
     */
    private double calculateFinalFare() {
        double discountPercent = getDiscountPercentage();
        return baseFare - (baseFare * discountPercent) / 100;
    }

    /**
     * Get document requirements based on concession type
     */
    private String getDocumentRequirements(String concessionType) {
        switch (concessionType) {
            case "Student":
                return "Required Documents:\n" +
                        "• Valid student ID card\n" +
                        "• Current year admission proof\n" +
                        "• Institution verification letter\n" +
                        "• Age proof (if applicable)";

            case "Senior Citizen":
                return "Required Documents:\n" +
                        "• Government issued age proof (60+ years)\n" +
                        "• National ID or passport\n" +
                        "• Recent photograph\n" +
                        "• Pension card (if available)";

            case "Cancer Patient":
                return "Required Documents:\n" +
                        "• Medical certificate from recognized hospital\n" +
                        "• Patient ID and treatment records\n" +
                        "• Doctor's recommendation letter\n" +
                        "• Government medical board certificate";

            case "Government Employee":
                return "Required Documents:\n" +
                        "• Government employee ID card\n" +
                        "• Department verification letter\n" +
                        "• Recent payslip\n" +
                        "• Official travel order (if applicable)";

            default:
                return "For regular fare:\n" +
                        "• No additional documents required\n" +
                        "• Valid ID proof recommended\n" +
                        "• Booking confirmation required";
        }
    }

    @FXML
    private void handleApplyToReservation() {
        double finalFare = calculateFinalFare();
        String concessionType = getConcessionType();

        String message = String.format(
                "Concession applied successfully!\n\n" +
                        "Concession Type: %s\n" +
                        "Base Fare: M%.0f\n" +
                        "Discount: %.0f%%\n" +
                        "Final Fare: M%.0f\n\n" +
                        "Please ensure you carry the required documents for verification.",
                concessionType, baseFare, getDiscountPercentage(), finalFare
        );

        showAlert("Concession Applied", message, Alert.AlertType.INFORMATION);
    }

    /**
     * Reset form to default values
     */
    public void resetForm() {
        noneRadio.setSelected(true);
        baseFare = 5000.0;
        baseFareField.setText(String.format("M%.0f", baseFare));
        concessionProgress.setProgress(0.0);
        calculateFare();
    }

    /**
     * Check if concession requires document verification
     */
    public boolean requiresDocumentVerification() {
        return !noneRadio.isSelected();
    }

    /**
     * Get concession details for database storage
     */
    public String getConcessionDetails() {
        String concessionType = getConcessionType();
        double discountPercent = getDiscountPercentage();
        double finalFare = calculateFinalFare();

        return String.format("%s|%.1f|%.0f|%.0f",
                concessionType, discountPercent, baseFare, finalFare);
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}