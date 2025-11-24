package oop_2.maluti_airline.model;

import javafx.beans.property.*;

public class Seat {
    private final StringProperty seatNumber;
    private final StringProperty seatClass;
    private final StringProperty location;
    private final BooleanProperty available;
    private final StringProperty flightCode;
    private final StringProperty travelDate;

    public Seat(String seatNumber, String seatClass, String location,
                boolean available, String flightCode, String travelDate) {
        this.seatNumber = new SimpleStringProperty(seatNumber);
        this.seatClass = new SimpleStringProperty(seatClass);
        this.location = new SimpleStringProperty(location);
        this.available = new SimpleBooleanProperty(available);
        this.flightCode = new SimpleStringProperty(flightCode);
        this.travelDate = new SimpleStringProperty(travelDate);
    }

    // Getters
    public String getSeatNumber() { return seatNumber.get(); }
    public String getSeatClass() { return seatClass.get(); }
    public String getLocation() { return location.get(); }
    public boolean isAvailable() { return available.get(); }
    public String getFlightCode() { return flightCode.get(); }
    public String getTravelDate() { return travelDate.get(); }

    // Setters
    public void setSeatNumber(String value) { seatNumber.set(value); }
    public void setSeatClass(String value) { seatClass.set(value); }
    public void setLocation(String value) { location.set(value); }
    public void setAvailable(boolean value) { available.set(value); }
    public void setFlightCode(String value) { flightCode.set(value); }
    public void setTravelDate(String value) { travelDate.set(value); }

    // Property methods
    public StringProperty seatNumberProperty() { return seatNumber; }
    public StringProperty seatClassProperty() { return seatClass; }
    public StringProperty locationProperty() { return location; }
    public BooleanProperty availableProperty() { return available; }
    public StringProperty flightCodeProperty() { return flightCode; }
    public StringProperty travelDateProperty() { return travelDate; }

    @Override
    public String toString() {
        return "Seat{" +
                "seatNumber='" + getSeatNumber() + '\'' +
                ", seatClass='" + getSeatClass() + '\'' +
                ", location='" + getLocation() + '\'' +
                ", available=" + isAvailable() +
                ", flightCode='" + getFlightCode() + '\'' +
                ", travelDate='" + getTravelDate() + '\'' +
                '}';
    }
}