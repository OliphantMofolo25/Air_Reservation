package oop_2.maluti_airline.dao;

import oop_2.maluti_airline.DatabaseConnection;
import oop_2.maluti_airline.model.FlightInformation;
import oop_2.maluti_airline.model.Fare;
import oop_2.maluti_airline.model.ReservedSeat;
import oop_2.maluti_airline.model.Seat;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class FlightDAO {

    private final FareDAO fareDAO;

    public FlightDAO() {
        this.fareDAO = new FareDAO();
    }

    /**
     * Get ALL available flight routes from fare table
     */
    public List<FlightInformation> getAllFlights() {
        List<FlightInformation> flights = new ArrayList<>();

        List<Fare> fares = fareDAO.getAllFares();

        for (Fare fare : fares) {
            FlightInformation flight = convertFareToFlightInformation(fare);
            flights.add(flight);
        }

        return flights;
    }

    /**
     * Get UPCOMING flight routes only (from today onward)
     */
    public List<FlightInformation> getUpcomingFlights() {
        List<FlightInformation> flights = new ArrayList<>();

        List<Fare> fares = fareDAO.getAllFares();

        LocalDateTime now = LocalDateTime.now();
        for (Fare fare : fares) {
            if (fare.getDTime().isAfter(now) || fare.getDTime().toLocalDate().equals(now.toLocalDate())) {
                FlightInformation flight = convertFareToFlightInformation(fare);
                flights.add(flight);
            }
        }

        return flights;
    }

    /**
     * Get flight routes for a specific date
     */
    public List<FlightInformation> getFlightsByDate(LocalDate travelDate) {
        List<FlightInformation> flights = new ArrayList<>();

        List<Fare> fares = fareDAO.getAllFares();

        for (Fare fare : fares) {
            if (fare.getDTime().toLocalDate().equals(travelDate)) {
                FlightInformation flight = convertFareToFlightInformation(fare);
                flights.add(flight);
            }
        }

        System.out.println("✅ Found " + flights.size() + " flights for date: " + travelDate);
        return flights;
    }

    /**
     * Get flight routes by source and destination
     */
    public List<FlightInformation> getFlightsByRoute(String source, String destination) {
        List<FlightInformation> flights = new ArrayList<>();

        List<Fare> fares = fareDAO.getFaresByRoute(source, destination);

        for (Fare fare : fares) {
            FlightInformation flight = convertFareToFlightInformation(fare);
            flights.add(flight);
        }

        return flights;
    }

    /**
     * Get flight routes by route and date
     */
    public List<FlightInformation> getFlightsByRouteAndDate(String source, String destination, LocalDate travelDate) {
        List<FlightInformation> flights = new ArrayList<>();

        List<Fare> allFares = fareDAO.getAllFares();

        for (Fare fare : allFares) {
            boolean matchesSource = source == null || source.isEmpty() || fare.getSPlace().equalsIgnoreCase(source);
            boolean matchesDestination = destination == null || destination.isEmpty() || fare.getDPlace().equalsIgnoreCase(destination);
            boolean matchesDate = fare.getDTime().toLocalDate().equals(travelDate);

            if (matchesSource && matchesDestination && matchesDate) {
                FlightInformation flight = convertFareToFlightInformation(fare);
                flights.add(flight);
            }
        }

        return flights;
    }

    /**
     * Get flights with available seats for specific criteria
     */
    public List<FlightInformation> getFlightsWithAvailableSeats(String source, String destination, LocalDate date, String seatClass) {
        List<FlightInformation> flights = new ArrayList<>();

        try {
            List<FlightInformation> dateFlights = getFlightsByDate(date);

            List<FlightInformation> filteredFlights = dateFlights;

            if (source != null && !source.isEmpty()) {
                filteredFlights = filteredFlights.stream()
                        .filter(flight -> source.equalsIgnoreCase(flight.getSource()))
                        .toList();
            }

            if (destination != null && !destination.isEmpty()) {
                filteredFlights = filteredFlights.stream()
                        .filter(flight -> destination.equalsIgnoreCase(flight.getDestination()))
                        .toList();
            }

            if (seatClass != null && !seatClass.isEmpty()) {
                String classCode = convertToClassCode(seatClass);
                filteredFlights = filteredFlights.stream()
                        .filter(flight -> classCode.equalsIgnoreCase(flight.getClassCode()))
                        .toList();
            }

            flights.addAll(filteredFlights);

            System.out.println("✅ Found " + flights.size() + " flights for:");
            System.out.println("   Date: " + date);
            System.out.println("   Source: " + (source != null ? source : "All"));
            System.out.println("   Destination: " + (destination != null ? destination : "All"));
            System.out.println("   Class: " + (seatClass != null ? seatClass : "All"));

        } catch (Exception e) {
            System.err.println("❌ Error getting flights with available seats: " + e.getMessage());
            e.printStackTrace();
        }

        return flights;
    }

    /**
     * Convert Fare object to FlightInformation object
     */
    private FlightInformation convertFareToFlightInformation(Fare fare) {
        int flightCode;
        try {
            flightCode = Integer.parseInt(fare.getFCode());
        } catch (NumberFormatException e) {
            flightCode = Math.abs(fare.getFCode().hashCode()) % 10000;
        }

        FlightInformation flight = new FlightInformation(
                flightCode,
                generateFlightDisplayName(fare),
                convertClassCodeToDisplay(fare.getCCode()),
                getDefaultSeatsByClass(fare.getCCode()),
                getDefaultSeatsByClass(fare.getCCode()),
                1
        );

        flight.setSource(fare.getSPlace());
        flight.setDestination(fare.getDPlace());
        flight.setDepartureTime(fare.getDTime().toString());
        flight.setArrivalTime(fare.getATime().toString());
        flight.setClassCode(fare.getCCode());
        flight.setBaseFare(fare.getFare());
        flight.setDisplayName(generateFlightDisplayName(fare));
        flight.setRoute(fare.getSPlace() + " → " + fare.getDPlace());
        flight.setDepartureDateTime(fare.getDTime());

        return flight;
    }

    /**
     * Generate flight display name from Fare data
     */
    private String generateFlightDisplayName(Fare fare) {
        return String.format("MA%s: %s → %s", fare.getFCode(), fare.getSPlace(), fare.getDPlace());
    }

    /**
     * Convert class code to display format
     */
    private String convertClassCodeToDisplay(String classCode) {
        if (classCode == null) return "Economic";

        switch (classCode.toUpperCase()) {
            case "ECO": return "Economic";
            case "BUS": return "Business";
            case "PREM": return "Premium";
            case "FIRST": return "First Class";
            case "EXEC": return "Executive";
            default: return classCode;
        }
    }

    /**
     * Convert display class name to database class code
     */
    private String convertToClassCode(String className) {
        if (className == null) return "ECO";

        switch (className.toLowerCase()) {
            case "economic": return "ECO";
            case "business": return "BUS";
            case "premium": return "PREM";
            case "first class": return "FIRST";
            case "executive": return "EXEC";
            default: return "ECO";
        }
    }

    /**
     * Get default seats based on class
     */
    private int getDefaultSeatsByClass(String classCode) {
        if (classCode == null) return 150;

        switch (classCode.toUpperCase()) {
            case "ECO": return 180;
            case "BUS": return 50;
            case "PREM": return 30;
            case "FIRST": return 20;
            case "EXEC": return 40;
            default: return 150;
        }
    }

    /**
     * Get flight by flight code using FareDAO
     */
    public FlightInformation getFlightByCode(String flightCode) {
        Fare fare = fareDAO.getFareByFlightCode(flightCode);

        if (fare != null) {
            return convertFareToFlightInformation(fare);
        }

        return null;
    }

    public FlightInformation getFlightByCode(int flightCode) {
        return getFlightByCode(String.valueOf(flightCode));
    }

    /**
     * Search flights with advanced filters using FareDAO
     */
    public List<FlightInformation> searchFlights(String source, String destination, LocalDate date, String seatClass) {
        List<FlightInformation> flights = new ArrayList<>();

        List<Fare> allFares = fareDAO.getAllFares();

        for (Fare fare : allFares) {
            boolean matchesSource = source == null || source.isEmpty() || fare.getSPlace().equalsIgnoreCase(source);
            boolean matchesDestination = destination == null || destination.isEmpty() || fare.getDPlace().equalsIgnoreCase(destination);
            boolean matchesDate = date == null || fare.getDTime().toLocalDate().equals(date);
            boolean matchesClass = seatClass == null || seatClass.isEmpty() ||
                    convertToClassCode(seatClass).equalsIgnoreCase(fare.getCCode());

            if (matchesSource && matchesDestination && matchesDate && matchesClass) {
                FlightInformation flight = convertFareToFlightInformation(fare);
                flights.add(flight);
            }
        }

        return flights;
    }

    /**
     * Get available flights by route with seat availability
     */
    public List<FlightInformation> getAvailableFlightsByRoute(String source, String destination, LocalDate travelDate, String seatClass) {
        return getFlightsWithAvailableSeats(source, destination, travelDate, seatClass);
    }

    /**
     * Get available seat count
     */
    public int getAvailableSeatCount(String flightCode, LocalDate date, String seatClass) {
        switch (seatClass.toLowerCase()) {
            case "economic": return 150;
            case "executive": return 50;
            case "business": return 30;
            case "first class": return 20;
            case "premium": return 40;
            default: return 100;
        }
    }

    /**
     * Get base fare amount using FareDAO
     */
    public double getBaseFareAmount(String flightCode, String seatClass) {
        return fareDAO.getBaseFareAmount(flightCode, seatClass);
    }

    /**
     * Get available seats for a specific flight, date, class, and location preference
     */
    public List<Seat> getAvailableSeats(String flightCode, LocalDate date, String seatClass, String location) {
        List<Seat> availableSeats = new ArrayList<>();

        try {
            FlightInformation flight = getFlightByCode(flightCode);
            if (flight == null) {
                return availableSeats;
            }

            ReservedSeat reservedSeat = getReservedSeats(flightCode, date);

            List<Seat> allSeats = generateSeatMap(flight, seatClass);

            List<String> reservedSeatNumbers = getReservedSeatNumbers(flightCode, date, seatClass);

            for (Seat seat : allSeats) {
                boolean isAvailable = !reservedSeatNumbers.contains(seat.getSeatNumber());

                if (location != null && !location.isEmpty()) {
                    if (seat.getLocation().equals(location) && isAvailable) {
                        seat.setAvailable(true);
                        availableSeats.add(seat);
                    }
                } else {
                    if (isAvailable) {
                        seat.setAvailable(true);
                        availableSeats.add(seat);
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("❌ Error retrieving available seats: " + e.getMessage());
            e.printStackTrace();
        }

        return availableSeats;
    }

    /**
     * Get reserved seat numbers for a specific flight, date, and class
     */
    private List<String> getReservedSeatNumbers(String flightCode, LocalDate date, String seatClass) {
        List<String> reservedSeatNumbers = new ArrayList<>();
        String sql = """
                SELECT seat_number 
                FROM reservation 
                WHERE flight_code = ? AND travel_date = ? AND seat_class = ? AND status = 'Confirmed'
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, flightCode);
            pstmt.setDate(2, Date.valueOf(date));
            pstmt.setString(3, seatClass);

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                reservedSeatNumbers.add(rs.getString("seat_number"));
            }

        } catch (SQLException e) {
            System.err.println("❌ Error retrieving reserved seat numbers: " + e.getMessage());
            e.printStackTrace();
        }

        return reservedSeatNumbers;
    }

    /**
     * Get reserved seats information for a flight and date
     */
    public ReservedSeat getReservedSeats(String flightCode, LocalDate date) {
        String sql = "SELECT * FROM reserved_seat WHERE f_code = ? AND t_date = ?";
        ReservedSeat reservedSeat = null;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, flightCode);
            pstmt.setDate(2, Date.valueOf(date));

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                reservedSeat = new ReservedSeat(
                        rs.getString("f_code"),
                        rs.getInt("t_res_eco_seat"),
                        rs.getInt("t_res_exe_seat"),
                        rs.getDate("t_date").toLocalDate(),
                        rs.getInt("waiting_no")
                );
            } else {
                reservedSeat = new ReservedSeat(flightCode, 0, 0, date, 0);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error retrieving reserved seats: " + e.getMessage());
            e.printStackTrace();
        }

        return reservedSeat;
    }

    /**
     * Generate seat map for a flight based on class
     */
    private List<Seat> generateSeatMap(FlightInformation flight, String seatClass) {
        List<Seat> seats = new ArrayList<>();

        int totalSeats = seatClass.equals("Economic") ? 150 : 50;
        String[] columns = {"A", "B", "C", "D", "E", "F"};
        int seatsPerRow = columns.length;
        int totalRows = (int) Math.ceil((double) totalSeats / seatsPerRow);

        int seatCount = 0;
        for (int row = 1; row <= totalRows; row++) {
            for (String col : columns) {
                if (seatCount >= totalSeats) break;

                String seatNumber = row + col;
                String location = getSeatLocation(col, seatsPerRow);

                seats.add(new Seat(seatNumber, seatClass, location, true,
                        String.valueOf(flight.getFCode()), LocalDate.now().toString()));
                seatCount++;
            }
        }

        return seats;
    }

    /**
     * Determine seat location based on column
     */
    private String getSeatLocation(String column, int totalColumns) {
        if (column.equals("A") || column.equals("F")) {
            return "Window";
        } else if (column.equals("C") || column.equals("D")) {
            return "Middle";
        } else {
            return "Aisle";
        }
    }

    /**
     * Check if a specific seat is available
     */
    public boolean isSeatAvailable(String flightCode, LocalDate date, String seatNumber, String seatClass) {
        String sql = """
                SELECT COUNT(*) as count 
                FROM reservation 
                WHERE flight_code = ? AND travel_date = ? AND seat_number = ? AND seat_class = ? AND status = 'Confirmed'
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, flightCode);
            pstmt.setDate(2, Date.valueOf(date));
            pstmt.setString(3, seatNumber);
            pstmt.setString(4, seatClass);

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("count") == 0;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error checking seat availability: " + e.getMessage());
            e.printStackTrace();
        }

        return true;
    }

    /**
     * Update reserved seats count when a reservation is made
     */
    public boolean updateReservedSeats(String flightCode, LocalDate date, String seatClass, int change) {
        String sql = """
                INSERT INTO reserved_seat (f_code, t_date, t_res_eco_seat, t_res_exe_seat)
                VALUES (?, ?, ?, ?)
                ON CONFLICT (f_code, t_date) 
                DO UPDATE SET 
                    t_res_eco_seat = reserved_seat.t_res_eco_seat + ?,
                    t_res_exe_seat = reserved_seat.t_res_exe_seat + ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            int ecoChange = seatClass.equals("Economic") ? change : 0;
            int exeChange = seatClass.equals("Executive") ? change : 0;

            pstmt.setString(1, flightCode);
            pstmt.setDate(2, Date.valueOf(date));
            pstmt.setInt(3, ecoChange);
            pstmt.setInt(4, exeChange);
            pstmt.setInt(5, ecoChange);
            pstmt.setInt(6, exeChange);

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("✅ Reserved seats updated for flight " + flightCode);
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error updating reserved seats: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Get flight details with complete information including fare and route using FareDAO
     */
    public FlightInformation getFlightWithDetails(int flightCode) {
        return getFlightByCode(String.valueOf(flightCode));
    }

    // CRUD operations for flights
    public boolean addFlight(FlightInformation flight) {
        System.out.println("⚠️ Adding flights directly is not supported. Use FareDAO to add fare routes instead.");
        return false;
    }

    public boolean updateFlight(FlightInformation flight) {
        System.out.println("⚠️ Updating flights directly is not supported. Use FareDAO to update fare routes instead.");
        return false;
    }

    public boolean deleteFlight(int flightCode) {
        System.out.println("⚠️ Deleting flights directly is not supported. Use FareDAO to delete fare routes instead.");
        return false;
    }
}