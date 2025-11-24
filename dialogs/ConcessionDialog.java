package oop_2.maluti_airline.dialogs;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import oop_2.maluti_airline.util.ConcessionCalculator;

public class ConcessionDialog extends Dialog<ConcessionDialog.ConcessionResult> {

    private final double baseFare;
    private ComboBox<String> concessionCombo;
    private Label baseFareLabel, discountLabel, finalFareLabel, savingsLabel;
    private TextArea documentsArea;

    public ConcessionDialog(double baseFare) {
        this.baseFare = baseFare;

        setTitle("Apply Concession Discount");
        setHeaderText("Select concession type to apply discount");

        getDialogPane().setPrefSize(500, 400);

        VBox content = createContent();
        getDialogPane().setContent(content);

        ButtonType applyButton = new ButtonType("Apply Concession", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(applyButton, ButtonType.CANCEL);

        setResultConverter(dialogButton -> {
            if (dialogButton == applyButton) {
                return new ConcessionResult(
                        concessionCombo.getValue(),
                        ConcessionCalculator.getDiscountPercentage(concessionCombo.getValue())
                );
            }
            return null;
        });

        concessionCombo.valueProperty().addListener((obs, oldVal, newVal) -> updateFareDisplay());

        concessionCombo.getSelectionModel().selectFirst();
        updateFareDisplay();
    }

    private VBox createContent() {
        VBox content = new VBox(15);
        content.setPadding(new Insets(20));

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(10);
        grid.setPadding(new Insets(10, 0, 10, 0));

        // Concession type selection
        grid.add(new Label("Concession Type:"), 0, 0);
        concessionCombo = new ComboBox<>();
        concessionCombo.getItems().addAll("None", "Student", "Senior Citizen", "Cancer Patient", "Government Employee");
        concessionCombo.setPrefWidth(200);
        grid.add(concessionCombo, 1, 0);

        // Fare display
        grid.add(new Label("Base Fare:"), 0, 1);
        baseFareLabel = new Label(ConcessionCalculator.formatFare(baseFare));
        baseFareLabel.setStyle("-fx-font-weight: bold;");
        grid.add(baseFareLabel, 1, 1);

        grid.add(new Label("Discount:"), 0, 2);
        discountLabel = new Label("0%");
        discountLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
        grid.add(discountLabel, 1, 2);

        grid.add(new Label("Final Fare:"), 0, 3);
        finalFareLabel = new Label(ConcessionCalculator.formatFare(baseFare));
        finalFareLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #27ae60; -fx-font-size: 14px;");
        grid.add(finalFareLabel, 1, 3);

        grid.add(new Label("You Save:"), 0, 4);
        savingsLabel = new Label(ConcessionCalculator.formatFare(0));
        savingsLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
        grid.add(savingsLabel, 1, 4);

        // Documents section
        Label documentsTitle = new Label("Required Documents:");
        documentsTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        documentsArea = new TextArea();
        documentsArea.setPrefHeight(120);
        documentsArea.setEditable(false);
        documentsArea.setWrapText(true);
        documentsArea.setStyle("-fx-control-inner-background: #f8f9fa;");

        content.getChildren().addAll(grid, documentsTitle, documentsArea);

        return content;
    }

    private void updateFareDisplay() {
        String concessionType = concessionCombo.getValue();
        double discountRate = ConcessionCalculator.getDiscountRate(concessionType);
        double discountAmount = baseFare * discountRate;
        double finalFare = baseFare - discountAmount;

        discountLabel.setText(String.format("%.0f%%", discountRate * 100));
        finalFareLabel.setText(ConcessionCalculator.formatFare(finalFare));
        savingsLabel.setText(ConcessionCalculator.formatFare(discountAmount));

        // Update documents
        documentsArea.setText(ConcessionCalculator.getDocumentRequirements(concessionType));

        // Highlight savings
        if (discountRate > 0) {
            savingsLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
        } else {
            savingsLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-weight: bold;");
        }
    }

    public static class ConcessionResult {
        private final String concessionType;
        private final double discountPercentage;

        public ConcessionResult(String concessionType, double discountPercentage) {
            this.concessionType = concessionType;
            this.discountPercentage = discountPercentage;
        }

        public String getConcessionType() { return concessionType; }
        public double getDiscountPercentage() { return discountPercentage; }
    }
}