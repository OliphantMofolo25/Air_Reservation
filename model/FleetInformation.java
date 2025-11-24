package oop_2.maluti_airline.model;

public class FleetInformation {
    private int fleetId;
    private String noAircraft;
    private String clubPreCapacity;
    private String ecoCapacity;
    private String engineType;
    private String cruiseSpeed;
    private String airLength;
    private String wingSpan; // fixed from "wingSpam"

    // Constructor
    public FleetInformation(int fleetId, String noAircraft, String clubPreCapacity, String ecoCapacity,
                            String engineType, String cruiseSpeed, String airLength, String wingSpan) {
        this.fleetId = fleetId;
        this.noAircraft = noAircraft;
        this.clubPreCapacity = clubPreCapacity;
        this.ecoCapacity = ecoCapacity;
        this.engineType = engineType;
        this.cruiseSpeed = cruiseSpeed;
        this.airLength = airLength;
        this.wingSpan = wingSpan; // fixed
    }

    // Getters and Setters
    public int getFleetId() { return fleetId; }
    public void setFleetId(int fleetId) { this.fleetId = fleetId; }

    public String getNoAircraft() { return noAircraft; }
    public void setNoAircraft(String noAircraft) { this.noAircraft = noAircraft; }

    public String getClubPreCapacity() { return clubPreCapacity; }
    public void setClubPreCapacity(String clubPreCapacity) { this.clubPreCapacity = clubPreCapacity; }

    public String getEcoCapacity() { return ecoCapacity; }
    public void setEcoCapacity(String ecoCapacity) { this.ecoCapacity = ecoCapacity; }

    public String getEngineType() { return engineType; }
    public void setEngineType(String engineType) { this.engineType = engineType; }

    public String getCruiseSpeed() { return cruiseSpeed; }
    public void setCruiseSpeed(String cruiseSpeed) { this.cruiseSpeed = cruiseSpeed; }

    public String getAirLength() { return airLength; }
    public void setAirLength(String airLength) { this.airLength = airLength; }

    public String getWingSpan() { return wingSpan; } // fixed
    public void setWingSpan(String wingSpan) { this.wingSpan = wingSpan; } // fixed

    // To display details in console or UI
    @Override
    public String toString() {
        return "FleetInformation{" +
                "fleetId=" + fleetId +
                ", noAircraft='" + noAircraft + '\'' +
                ", clubPreCapacity='" + clubPreCapacity + '\'' +
                ", ecoCapacity='" + ecoCapacity + '\'' +
                ", engineType='" + engineType + '\'' +
                ", cruiseSpeed='" + cruiseSpeed + '\'' +
                ", airLength='" + airLength + '\'' +
                ", wingSpan='" + wingSpan + '\'' +
                '}';
    }
}
