package oop_2.maluti_airline.model;

import javafx.beans.property.*;
import java.time.LocalDate;

public class ReservedSeat {
    private final StringProperty fCode;
    private final IntegerProperty tResEcoSeat;
    private final IntegerProperty tResExeSeat;
    private final ObjectProperty<LocalDate> tDate;
    private final IntegerProperty waitingNo;

    public ReservedSeat(String fCode, int tResEcoSeat, int tResExeSeat,
                        LocalDate tDate, int waitingNo) {
        this.fCode = new SimpleStringProperty(fCode);
        this.tResEcoSeat = new SimpleIntegerProperty(tResEcoSeat);
        this.tResExeSeat = new SimpleIntegerProperty(tResExeSeat);
        this.tDate = new SimpleObjectProperty<>(tDate);
        this.waitingNo = new SimpleIntegerProperty(waitingNo);
    }

    // Getters
    public String getFCode() { return fCode.get(); }
    public int getTResEcoSeat() { return tResEcoSeat.get(); }
    public int getTResExeSeat() { return tResExeSeat.get(); }
    public LocalDate getTDate() { return tDate.get(); }
    public int getWaitingNo() { return waitingNo.get(); }

    // Setters
    public void setFCode(String value) { fCode.set(value); }
    public void setTResEcoSeat(int value) { tResEcoSeat.set(value); }
    public void setTResExeSeat(int value) { tResExeSeat.set(value); }
    public void setTDate(LocalDate value) { tDate.set(value); }
    public void setWaitingNo(int value) { waitingNo.set(value); }

    // Property methods
    public StringProperty fCodeProperty() { return fCode; }
    public IntegerProperty tResEcoSeatProperty() { return tResEcoSeat; }
    public IntegerProperty tResExeSeatProperty() { return tResExeSeat; }
    public ObjectProperty<LocalDate> tDateProperty() { return tDate; }
    public IntegerProperty waitingNoProperty() { return waitingNo; }

    @Override
    public String toString() {
        return "ReservedSeat{" +
                "fCode='" + getFCode() + '\'' +
                ", tResEcoSeat=" + getTResEcoSeat() +
                ", tResExeSeat=" + getTResExeSeat() +
                ", tDate=" + getTDate() +
                ", waitingNo=" + getWaitingNo() +
                '}';
    }
}