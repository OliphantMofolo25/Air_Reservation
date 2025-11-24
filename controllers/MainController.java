package oop_2.maluti_airline.controllers;

import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;

public class MainController implements Initializable {

    @FXML private MenuBar menuBar;
    @FXML private MenuItem newReservationMenuItem;
    @FXML private MenuItem exitMenuItem;
    @FXML private MenuItem customerManagementMenuItem;
    @FXML private MenuItem flightDetailsMenuItem;
    @FXML private MenuItem reservationsMenuItem;
    @FXML private MenuItem cancellationsMenuItem;
    @FXML private MenuItem concessionTypesMenuItem;
    @FXML private MenuItem flightStatusMenuItem;
    @FXML private MenuItem revenueReportMenuItem;
    @FXML private MenuItem aboutMenuItem;

    @FXML private Pagination pagination;
    @FXML private ScrollPane scrollPane;
    @FXML private VBox contentVBox;
    @FXML private Label statusLabel;
    @FXML private Label totalReservationsLabel;
    @FXML private Label activeFlightsLabel;
    @FXML private Label totalCustomersLabel;
    @FXML private TabPane mainTabPane;
    @FXML private ImageView image1;
    @FXML private ImageView image2;

    // Tab references
    @FXML private Tab reservationsTab;
    @FXML private Tab customersTab;
    @FXML private Tab flightsTab;
    @FXML private Tab cancellationsTab;
    @FXML private Tab concessionTab;
    @FXML private Tab reportsTab;

    private static final int ITEMS_PER_PAGE = 5;
    private static final int TOTAL_ITEMS = 20;
    private Map<String, Boolean> tabLoadedMap;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        tabLoadedMap = new HashMap<>();
        setupMenuAnimations();
        setupTabAnimations();
        setupPagination();
        setupScrollPane();
        setupImageEffects();
        updateDashboard();
    }

    private void setupMenuAnimations() {
        setupMenuHoverEffects();
    }

    private void setupMenuHoverEffects() {
        if (menuBar == null) return;

        for (Menu menu : menuBar.getMenus()) {
            menu.addEventHandler(MouseEvent.MOUSE_ENTERED, e -> {
                menu.setStyle("-fx-text-fill: #3498db; -fx-font-weight: bold;");
            });

            menu.addEventHandler(MouseEvent.MOUSE_EXITED, e -> {
                menu.setStyle("-fx-text-fill: white; -fx-font-weight: normal;");
            });

            for (MenuItem menuItem : menu.getItems()) {
                menuItem.addEventHandler(MouseEvent.MOUSE_ENTERED, e -> {
                    menuItem.setStyle("-fx-text-fill: #3498db; -fx-font-weight: bold; -fx-background-color: #ecf0f1;");
                });

                menuItem.addEventHandler(MouseEvent.MOUSE_EXITED, e -> {
                    menuItem.setStyle("-fx-text-fill: #2c3e50; -fx-font-weight: normal; -fx-background-color: transparent;");
                });
            }
        }
    }

    private void setupTabAnimations() {
        mainTabPane.getSelectionModel().selectedItemProperty().addListener((observable, oldTab, newTab) -> {
            if (newTab != null && newTab.getContent() != null) {
                // Load tab content when selected
                loadTabContent(newTab);

                ScaleTransition st = new ScaleTransition(Duration.millis(300), newTab.getContent());
                st.setFromX(0.95);
                st.setFromY(0.95);
                st.setToX(1.0);
                st.setToY(1.0);
                st.play();

                if (statusLabel != null) {
                    statusLabel.setText("Viewing: " + newTab.getText() + " - Maluti Airline © 2024");
                }
            }
        });
    }

    private void loadTabContent(Tab tab) {
        String tabId = tab.getId();
        if (tabId == null || tabLoadedMap.getOrDefault(tabId, false)) {
            return;
        }

        try {
            String fxmlPath = getFxmlPathForTab(tabId);
            if (fxmlPath != null) {
                Parent content = FXMLLoader.load(getClass().getResource(fxmlPath));
                tab.setContent(content);
                tabLoadedMap.put(tabId, true);

                // Update status to show successful load
                if (statusLabel != null) {
                    statusLabel.setText(tab.getText() + " Loaded - Maluti Airline © 2024");
                }
            }
        } catch (Exception e) {
            // Show error in the tab content
            VBox errorContent = new VBox(10);
            errorContent.setStyle("-fx-padding: 20; -fx-alignment: center;");
            errorContent.getChildren().addAll(
                    new Label("Error loading " + tab.getText()),
                    new Label("Please check if the FXML file exists: " + e.getMessage())
            );
            tab.setContent(errorContent);
            tabLoadedMap.put(tabId, true);

            showAlert("Load Error", "Cannot load " + tab.getText() + ": " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private String getFxmlPathForTab(String tabId) {
        switch (tabId) {
            case "reservationsTab":
                return "/oop_2/maluti_airline/Fxml/ReservationForm.fxml";
            case "customersTab":
                return "/oop_2/maluti_airline/Fxml/CustomerForm.fxml";
            case "flightsTab":
                return "/oop_2/maluti_airline/Fxml/FlightDetails.fxml";
            case "cancellationsTab":
                return "/oop_2/maluti_airline/Fxml/CancellationForm.fxml";
            case "concessionTab":
                return "/oop_2/maluti_airline/Fxml/ConcessionForm.fxml";
            case "reportsTab":
                return "/oop_2/maluti_airline/Fxml/Reports.fxml"; // You might need to create this
            default:
                return null;
        }
    }

    // Tab navigation methods
    @FXML
    private void showReservationsTab() {
        playClickAnimation();
        mainTabPane.getSelectionModel().select(reservationsTab);
    }

    @FXML
    private void showCustomersTab() {
        playClickAnimation();
        mainTabPane.getSelectionModel().select(customersTab);
    }

    @FXML
    private void showFlightsTab() {
        playClickAnimation();
        mainTabPane.getSelectionModel().select(flightsTab);
    }

    @FXML
    private void showCancellationsTab() {
        playClickAnimation();
        mainTabPane.getSelectionModel().select(cancellationsTab);
    }

    @FXML
    private void showConcessionTab() {
        playClickAnimation();
        mainTabPane.getSelectionModel().select(concessionTab);
    }

    @FXML
    private void showReportsTab() {
        playClickAnimation();
        mainTabPane.getSelectionModel().select(reportsTab);
    }

    private void setupImageEffects() {
        setupImageHoverEffect(image1);
        setupImageHoverEffect(image2);
        setupFloatingAnimation(image1, 2000, 5);
        setupFloatingAnimation(image2, 2500, 3);
    }

    private void setupImageHoverEffect(ImageView imageView) {
        if (imageView == null) return;

        ColorAdjust colorAdjust = new ColorAdjust();
        colorAdjust.setBrightness(0.0);
        imageView.setEffect(colorAdjust);

        imageView.addEventHandler(MouseEvent.MOUSE_ENTERED, e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(300), imageView);
            st.setToX(1.03);
            st.setToY(1.03);
            st.play();
            colorAdjust.setBrightness(0.05);
        });

        imageView.addEventHandler(MouseEvent.MOUSE_EXITED, e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(300), imageView);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
            colorAdjust.setBrightness(0.0);
        });
    }

    private void setupFloatingAnimation(ImageView imageView, int duration, double distance) {
        if (imageView == null) return;

        TranslateTransition tt = new TranslateTransition(Duration.millis(duration), imageView);
        tt.setFromY(0);
        tt.setToY(-distance);
        tt.setCycleCount(TranslateTransition.INDEFINITE);
        tt.setAutoReverse(true);
        tt.play();
    }

    @FXML
    private void handleExit() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Exit Application");
        alert.setHeaderText("Confirm Exit");
        alert.setContentText("Are you sure you want to exit Maluti Airline?");

        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            System.exit(0);
        }
    }

    @FXML
    private void handleAbout() {
        playClickAnimation();
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About Maluti Airline");
        alert.setHeaderText("Maluti Airline Reservation System");
        alert.setContentText("Version 2.0\n\n" +
                "A comprehensive airline reservation system built with JavaFX.\n\n" +
                "Features:\n" +
                "• Customer Management\n" +
                "• Flight Reservations\n" +
                "• Ticket Cancellations\n" +
                "• Fare Concessions\n" +
                "• Real-time Dashboard\n\n" +
                "© 2024 Maluti Airline. All rights reserved.");
        alert.showAndWait();
    }

    private void setupPagination() {
        pagination.setPageCount((int) Math.ceil((double) TOTAL_ITEMS / ITEMS_PER_PAGE));
        pagination.setPageFactory(this::createPage);
    }

    private VBox createPage(int pageIndex) {
        VBox pageBox = new VBox(8);
        int startItem = pageIndex * ITEMS_PER_PAGE;

        for (int i = startItem; i < startItem + ITEMS_PER_PAGE && i < TOTAL_ITEMS; i++) {
            Label item = createActivityItem(i + 1);
            pageBox.getChildren().add(item);
        }

        return pageBox;
    }

    private Label createActivityItem(int itemNumber) {
        Label item = new Label("Reservation #" + itemNumber + " - Customer " + itemNumber +
                " - Flight MA" + itemNumber + " - " +
                (itemNumber % 3 == 0 ? "Confirmed" : "Pending"));
        item.setStyle("-fx-padding: 12; -fx-border-color: #e0e0e0; -fx-border-width: 1; -fx-background-color: #f8f9fa; -fx-background-radius: 6; -fx-border-radius: 6;");
        item.setPrefWidth(850);

        item.addEventHandler(MouseEvent.MOUSE_ENTERED, e -> {
            item.setStyle("-fx-padding: 12; -fx-border-color: #3498db; -fx-border-width: 1; -fx-background-color: #ecf0f1; -fx-background-radius: 6; -fx-border-radius: 6;");
        });

        item.addEventHandler(MouseEvent.MOUSE_EXITED, e -> {
            item.setStyle("-fx-padding: 12; -fx-border-color: #e0e0e0; -fx-border-width: 1; -fx-background-color: #f8f9fa; -fx-background-radius: 6; -fx-border-radius: 6;");
        });

        return item;
    }

    private void setupScrollPane() {
        VBox scrollContent = new VBox(8);

        for (int i = 1; i <= 8; i++) {
            Label item = createActivityItem(i);
            scrollContent.getChildren().add(item);
        }

        scrollPane.setContent(scrollContent);
        scrollPane.setFitToWidth(true);
    }

    private void updateDashboard() {
        animateNumberChange(totalReservationsLabel, "125");
        animateNumberChange(activeFlightsLabel, "15");
        animateNumberChange(totalCustomersLabel, "89");
    }

    private void animateNumberChange(Label label, String newValue) {
        if (label == null) return;

        ScaleTransition scaleIn = new ScaleTransition(Duration.millis(200), label);
        scaleIn.setFromX(1.0);
        scaleIn.setFromY(1.0);
        scaleIn.setToX(1.2);
        scaleIn.setToY(1.2);

        ScaleTransition scaleOut = new ScaleTransition(Duration.millis(200), label);
        scaleOut.setFromX(1.2);
        scaleOut.setFromY(1.2);
        scaleOut.setToX(1.0);
        scaleOut.setToY(1.0);

        scaleIn.setOnFinished(e -> {
            label.setText(newValue);
            scaleOut.play();
        });

        scaleIn.play();
    }

    private void playClickAnimation() {
        if (statusLabel != null) {
            FadeTransition ft = new FadeTransition(Duration.millis(100), statusLabel);
            ft.setFromValue(1.0);
            ft.setToValue(0.7);
            ft.setAutoReverse(true);
            ft.setCycleCount(2);
            ft.play();
        }
    }

    @FXML
    private void handleRefreshDashboard() {
        playClickAnimation();

        if (totalReservationsLabel != null) {
            FadeTransition ft = new FadeTransition(Duration.millis(300), totalReservationsLabel);
            ft.setFromValue(1.0);
            ft.setToValue(0.6);
            ft.setAutoReverse(true);
            ft.setCycleCount(2);

            ft.setOnFinished(e -> updateDashboard());
            ft.play();
        } else {
            updateDashboard();
        }

        if (statusLabel != null) {
            statusLabel.setText("Dashboard Refreshed - Maluti Airline © 2024");
        }
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}