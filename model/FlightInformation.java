package oop_2.maluti_airline.model;

import javafx.beans.property.*;
import java.time.LocalDateTime;

public class FlightInformation {
    private final IntegerProperty fCode;
    private final StringProperty fName;
    private final StringProperty cCode;
    private final IntegerProperty tExeSeatNo;
    private final IntegerProperty tEcoSeatNo;
    private final IntegerProperty fleetId;
    private final StringProperty baseFare;

    // ADD THESE NEW PROPERTIES
    private final StringProperty source;
    private final StringProperty destination;
    private final StringProperty departureTime;
    private final StringProperty arrivalTime;
    private final StringProperty classCode;
    private final StringProperty displayName;
    private final StringProperty route;
    private final ObjectProperty<LocalDateTime> departureDateTime;

    // Constructor for DAO/database usage
    public FlightInformation(int fCode, String fName, String cCode, int tExeSeatNo, int tEcoSeatNo, int fleetId) {
        this.fCode = new SimpleIntegerProperty(fCode);
        this.fName = new SimpleStringProperty(fName);
        this.cCode = new SimpleStringProperty(cCode);
        this.tExeSeatNo = new SimpleIntegerProperty(tExeSeatNo);
        this.tEcoSeatNo = new SimpleIntegerProperty(tEcoSeatNo);
        this.fleetId = new SimpleIntegerProperty(fleetId);
        this.baseFare = new SimpleStringProperty(""); // Initialize empty

        // INITIALIZE NEW PROPERTIES
        this.source = new SimpleStringProperty("");
        this.destination = new SimpleStringProperty("");
        this.departureTime = new SimpleStringProperty("");
        this.arrivalTime = new SimpleStringProperty("");
        this.classCode = new SimpleStringProperty("");
        this.displayName = new SimpleStringProperty("");
        this.route = new SimpleStringProperty("");
        this.departureDateTime = new SimpleObjectProperty<>(null);
    }

    // Constructor with base fare
    public FlightInformation(int fCode, String fName, String cCode, int tExeSeatNo, int tEcoSeatNo, int fleetId, String baseFare) {
        this.fCode = new SimpleIntegerProperty(fCode);
        this.fName = new SimpleStringProperty(fName);
        this.cCode = new SimpleStringProperty(cCode);
        this.tExeSeatNo = new SimpleIntegerProperty(tExeSeatNo);
        this.tEcoSeatNo = new SimpleIntegerProperty(tEcoSeatNo);
        this.fleetId = new SimpleIntegerProperty(fleetId);
        this.baseFare = new SimpleStringProperty(baseFare);

        // INITIALIZE NEW PROPERTIES
        this.source = new SimpleStringProperty("");
        this.destination = new SimpleStringProperty("");
        this.departureTime = new SimpleStringProperty("");
        this.arrivalTime = new SimpleStringProperty("");
        this.classCode = new SimpleStringProperty("");
        this.displayName = new SimpleStringProperty("");
        this.route = new SimpleStringProperty("");
        this.departureDateTime = new SimpleObjectProperty<>(null);
    }

    // Constructor with all properties
    public FlightInformation(int fCode, String fName, String cCode, int tExeSeatNo, int tEcoSeatNo, int fleetId,
                             String baseFare, String source, String destination, String departureTime) {
        this.fCode = new SimpleIntegerProperty(fCode);
        this.fName = new SimpleStringProperty(fName);
        this.cCode = new SimpleStringProperty(cCode);
        this.tExeSeatNo = new SimpleIntegerProperty(tExeSeatNo);
        this.tEcoSeatNo = new SimpleIntegerProperty(tEcoSeatNo);
        this.fleetId = new SimpleIntegerProperty(fleetId);
        this.baseFare = new SimpleStringProperty(baseFare);
        this.source = new SimpleStringProperty(source);
        this.destination = new SimpleStringProperty(destination);
        this.departureTime = new SimpleStringProperty(departureTime);
        this.arrivalTime = new SimpleStringProperty("");
        this.classCode = new SimpleStringProperty("");
        this.displayName = new SimpleStringProperty("");
        this.route = new SimpleStringProperty("");
        this.departureDateTime = new SimpleObjectProperty<>(null);
    }

    // Getters
    public int getFCode() { return fCode.get(); }
    public String getFName() { return fName.get(); }
    public String getCCode() { return cCode.get(); }
    public int getTExeSeatNo() { return tExeSeatNo.get(); }
    public int getTEcoSeatNo() { return tEcoSeatNo.get(); }
    public int getFleetId() { return fleetId.get(); }
    public String getBaseFare() { return baseFare.get(); }

    // ADD GETTERS FOR NEW PROPERTIES
    public String getSource() { return source.get(); }
    public String getDestination() { return destination.get(); }
    public String getDepartureTime() { return departureTime.get(); }
    public String getArrivalTime() { return arrivalTime.get(); }
    public String getClassCode() { return classCode.get(); }
    public String getDisplayName() { return displayName.get(); }
    public String getRoute() { return route.get(); }
    public LocalDateTime getDepartureDateTime() { return departureDateTime.get(); }

    // Setters
    public void setFCode(int value) { fCode.set(value); }
    public void setFName(String value) { fName.set(value); }
    public void setCCode(String value) { cCode.set(value); }
    public void setTExeSeatNo(int value) { tExeSeatNo.set(value); }
    public void setTEcoSeatNo(int value) { tEcoSeatNo.set(value); }
    public void setFleetId(int value) { fleetId.set(value); }
    public void setBaseFare(String value) { baseFare.set(value); }

    // ADD SETTERS FOR NEW PROPERTIES
    public void setSource(String value) { source.set(value); }
    public void setDestination(String value) { destination.set(value); }
    public void setDepartureTime(String value) { departureTime.set(value); }
    public void setArrivalTime(String value) { arrivalTime.set(value); }
    public void setClassCode(String value) { classCode.set(value); }
    public void setDisplayName(String value) { displayName.set(value); }
    public void setRoute(String value) { route.set(value); }
    public void setDepartureDateTime(LocalDateTime value) { departureDateTime.set(value); }

    // Property methods (for TableView)
    public IntegerProperty fCodeProperty() { return fCode; }
    public StringProperty fNameProperty() { return fName; }
    public StringProperty cCodeProperty() { return cCode; }
    public IntegerProperty tExeSeatNoProperty() { return tExeSeatNo; }
    public IntegerProperty tEcoSeatNoProperty() { return tEcoSeatNo; }
    public IntegerProperty fleetIdProperty() { return fleetId; }
    public StringProperty baseFareProperty() { return baseFare; }

    // ADD PROPERTY METHODS FOR NEW PROPERTIES
    public StringProperty sourceProperty() { return source; }
    public StringProperty destinationProperty() { return destination; }
    public StringProperty departureTimeProperty() { return departureTime; }
    public StringProperty arrivalTimeProperty() { return arrivalTime; }
    public StringProperty classCodeProperty() { return classCode; }
    public StringProperty displayNameProperty() { return displayName; }
    public StringProperty routeProperty() { return route; }
    public ObjectProperty<LocalDateTime> departureDateTimeProperty() { return departureDateTime; }

    @Override
    public String toString() {
        return "FlightInformation{" +
                "fCode=" + getFCode() +
                ", fName='" + getFName() + '\'' +
                ", cCode='" + getCCode() + '\'' +
                ", tExeSeatNo=" + getTExeSeatNo() +
                ", tEcoSeatNo=" + getTEcoSeatNo() +
                ", fleetId=" + getFleetId() +
                ", baseFare='" + getBaseFare() + '\'' +
                ", source='" + getSource() + '\'' +
                ", destination='" + getDestination() + '\'' +
                ", departureTime='" + getDepartureTime() + '\'' +
                ", arrivalTime='" + getArrivalTime() + '\'' +
                ", classCode='" + getClassCode() + '\'' +
                ", displayName='" + getDisplayName() + '\'' +
                ", route='" + getRoute() + '\'' +
                ", departureDateTime=" + getDepartureDateTime() +
                '}';
    }
}