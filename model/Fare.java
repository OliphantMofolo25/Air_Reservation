package oop_2.maluti_airline.model;

import java.time.LocalDateTime;

public class Fare {
    private String routeCode;
    private String sPlace;
    private String via;
    private String dPlace;
    private LocalDateTime dTime;
    private LocalDateTime aTime;
    private String fCode;
    private String cCode;
    private String fare;

    public Fare(String routeCode, String sPlace, String via, String dPlace,
                LocalDateTime dTime, LocalDateTime aTime, String fCode,
                String cCode, String fare) {
        this.routeCode = routeCode;
        this.sPlace = sPlace;
        this.via = via;
        this.dPlace = dPlace;
        this.dTime = dTime;
        this.aTime = aTime;
        this.fCode = fCode;
        this.cCode = cCode;
        this.fare = fare;
    }

    // Getters and Setters
    public String getRouteCode() { return routeCode; }
    public void setRouteCode(String routeCode) { this.routeCode = routeCode; }

    public String getSPlace() { return sPlace; }
    public void setSPlace(String sPlace) { this.sPlace = sPlace; }

    public String getVia() { return via; }
    public void setVia(String via) { this.via = via; }

    public String getDPlace() { return dPlace; }
    public void setDPlace(String dPlace) { this.dPlace = dPlace; }

    public LocalDateTime getDTime() { return dTime; }
    public void setDTime(LocalDateTime dTime) { this.dTime = dTime; }

    public LocalDateTime getATime() { return aTime; }
    public void setATime(LocalDateTime aTime) { this.aTime = aTime; }

    public String getFCode() { return fCode; }
    public void setFCode(String fCode) { this.fCode = fCode; }

    public String getCCode() { return cCode; }
    public void setCCode(String cCode) { this.cCode = cCode; }

    public String getFare() { return fare; }
    public void setFare(String fare) { this.fare = fare; }

    @Override
    public String toString() {
        return "Fare{" +
                "routeCode='" + routeCode + '\'' +
                ", sPlace='" + sPlace + '\'' +
                ", via='" + via + '\'' +
                ", dPlace='" + dPlace + '\'' +
                ", dTime=" + dTime +
                ", aTime=" + aTime +
                ", fCode='" + fCode + '\'' +
                ", cCode='" + cCode + '\'' +
                ", fare='" + fare + '\'' +
                '}';
    }
}