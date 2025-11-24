package oop_2.maluti_airline.dao;

import oop_2.maluti_airline.DatabaseConnection;
import oop_2.maluti_airline.model.Fare;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class FareDAO {

    /**
     * Debug method to check database schema
     */
    public void debugDatabaseSchema() {
        System.out.println("🔍 [FareDAO] Debugging database schema...");

        try (Connection conn = DatabaseConnection.getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();

            // Check fare table
            ResultSet rs = meta.getColumns(null, null, "fare", "f_code");
            if (rs.next()) {
                String type = rs.getString("TYPE_NAME");
                int size = rs.getInt("COLUMN_SIZE");
                System.out.println("✅ fare.f_code type: " + type + "(" + size + ")");
            }

            // Check flight_information table
            rs = meta.getColumns(null, null, "flight_information", "f_code");
            if (rs.next()) {
                String type = rs.getString("TYPE_NAME");
                int size = rs.getInt("COLUMN_SIZE");
                System.out.println("✅ flight_information.f_code type: " + type + "(" + size + ")");
            }

        } catch (SQLException e) {
            System.err.println("❌ Error checking schema: " + e.getMessage());
        }
    }

    /**
     * Test method to check flight code query behavior
     */
    public void testFlightCodeQuery(String flightCode) {
        System.out.println("🧪 Testing flight code: '" + flightCode + "'");

        String sql = "SELECT * FROM fare WHERE f_code = ? LIMIT 1";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Try as string first
            pstmt.setString(1, flightCode);
            ResultSet rs = pstmt.executeQuery();
            boolean foundAsString = rs.next();
            System.out.println("✅ Query as STRING: " + (foundAsString ? "FOUND" : "NOT FOUND"));

            // Try as integer if possible
            try {
                int codeInt = Integer.parseInt(flightCode);
                pstmt.setInt(1, codeInt);
                rs = pstmt.executeQuery();
                boolean foundAsInt = rs.next();
                System.out.println("✅ Query as INTEGER: " + (foundAsInt ? "FOUND" : "NOT FOUND"));
            } catch (NumberFormatException e) {
                System.out.println("❌ Cannot parse as integer: " + flightCode);
            }

        } catch (SQLException e) {
            System.err.println("❌ Test query failed: " + e.getMessage());
        }
    }

    /**
     * Adds a new fare (route) record to the database.
     */
    public void addFare(Fare fare) {
        String sql = """
            INSERT INTO fare (route_code, s_place, via, d_place, d_time, a_time, f_code, c_code, fare)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, fare.getRouteCode());
            pstmt.setString(2, fare.getSPlace());
            pstmt.setString(3, fare.getVia());
            pstmt.setString(4, fare.getDPlace());
            pstmt.setTimestamp(5, Timestamp.valueOf(fare.getDTime()));
            pstmt.setTimestamp(6, Timestamp.valueOf(fare.getATime()));
            pstmt.setString(7, fare.getFCode());
            pstmt.setString(8, fare.getCCode());
            pstmt.setString(9, fare.getFare());

            pstmt.executeUpdate();
            System.out.println("✅ Fare route added successfully!");

        } catch (SQLException e) {
            System.err.println("❌ Error adding fare: " + e.getMessage());
        }
    }

    /**
     * Retrieves all fare (route) records from the database.
     */
    public List<Fare> getAllFares() {
        List<Fare> fares = new ArrayList<>();
        String sql = "SELECT * FROM fare ORDER BY route_code";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Fare fare = extractFareFromResultSet(rs);
                fares.add(fare);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error retrieving fares: " + e.getMessage());
        }

        return fares;
    }

    /**
     * Retrieves a fare record by route code.
     */
    public Fare getFareByRouteCode(String routeCode) {
        Fare fare = null;
        String sql = "SELECT * FROM fare WHERE route_code = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, routeCode);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                fare = extractFareFromResultSet(rs);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error retrieving fare by route code: " + e.getMessage());
        }

        return fare;
    }

    /**
     * Get fare information by flight code - UPDATED VERSION
     */
    public Fare getFareByFlightCode(String flightCode) {
        System.out.println("🔍 [FareDAO] Searching for fare with flight code: '" + flightCode + "'");

        String sql = "SELECT * FROM fare WHERE f_code = ?";
        Fare fare = null;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Use setInt if flight code is numeric, otherwise use setString
            try {
                int flightCodeInt = Integer.parseInt(flightCode);
                pstmt.setInt(1, flightCodeInt);
            } catch (NumberFormatException e) {
                pstmt.setString(1, flightCode);
            }

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                fare = extractFareFromResultSet(rs);
                System.out.println("✅ [FareDAO] Found fare for flight: " + flightCode);
            } else {
                System.out.println("⚠️ [FareDAO] No fare found for flight: " + flightCode);
            }

        } catch (SQLException e) {
            System.err.println("❌ [FareDAO] Error retrieving fare by flight code: " + e.getMessage());
            System.err.println("SQL State: " + e.getSQLState());
            System.err.println("Error Code: " + e.getErrorCode());
            e.printStackTrace();
        }

        return fare;
    }

    /**
     * Get complete fare information including route details - FIXED VERSION
     */
    public Fare getFareWithRouteDetails(String flightCode, String seatClass) {
        System.out.println("🔍 [FareDAO] Getting fare with route details for flight: '" + flightCode + "', class: " + seatClass);

        // Use simple JOIN without casting - let PostgreSQL handle the type conversion
        String sql = """
            SELECT f.*, fi.f_name as flight_name 
            FROM fare f 
            LEFT JOIN flight_information fi ON f.f_code = fi.f_code
            WHERE f.f_code = ? AND f.c_code = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Use setInt if flight code is numeric, otherwise use setString
            try {
                int flightCodeInt = Integer.parseInt(flightCode);
                pstmt.setInt(1, flightCodeInt);
            } catch (NumberFormatException e) {
                pstmt.setString(1, flightCode);
            }

            pstmt.setString(2, convertToClassCode(seatClass));

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Fare fare = extractFareFromResultSet(rs);
                System.out.println("✅ [FareDAO] Found fare with route details for flight: " + flightCode);
                return fare;
            } else {
                System.out.println("⚠️ [FareDAO] No fare with route details found for flight: " + flightCode + ", class: " + seatClass);
            }

        } catch (SQLException e) {
            System.err.println("❌ [FareDAO] Error retrieving fare with route details: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Get fares by route (source and destination)
     */
    public List<Fare> getFaresByRoute(String source, String destination) {
        List<Fare> fares = new ArrayList<>();
        String sql = "SELECT * FROM fare WHERE s_place = ? AND d_place = ? ORDER BY d_time";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, source);
            pstmt.setString(2, destination);

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Fare fare = extractFareFromResultSet(rs);
                fares.add(fare);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error retrieving fares by route: " + e.getMessage());
        }

        return fares;
    }

    /**
     * Get base fare amount for a flight and class with Maluti currency - UPDATED VERSION
     */
    public double getBaseFareAmount(String flightCode, String seatClass) {
        System.out.println("🔍 [FareDAO] Getting base fare for flight: '" + flightCode + "', class: " + seatClass);

        String sql = "SELECT fare FROM fare WHERE f_code = ? AND c_code = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Use setInt if flight code is numeric, otherwise use setString
            try {
                int flightCodeInt = Integer.parseInt(flightCode);
                pstmt.setInt(1, flightCodeInt);
            } catch (NumberFormatException e) {
                pstmt.setString(1, flightCode);
            }

            pstmt.setString(2, convertToClassCode(seatClass));

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                String fareString = rs.getString("fare");
                double fareAmount = extractNumericFare(fareString);
                System.out.println("✅ [FareDAO] Base fare found: " + fareAmount + " for flight: " + flightCode);
                return fareAmount;
            } else {
                System.out.println("⚠️ [FareDAO] No base fare found for flight: " + flightCode + ", using default");
            }

        } catch (SQLException e) {
            System.err.println("❌ [FareDAO] Error retrieving base fare amount: " + e.getMessage());
            e.printStackTrace();
        }

        return getDefaultFareByClass(seatClass);
    }

    /**
     * Calculate fare with location premium
     */
    public double calculateFareWithLocation(String flightCode, String seatClass, String location) {
        double baseFare = getBaseFareAmount(flightCode, seatClass);
        return applyLocationPremium(baseFare, location);
    }

    /**
     * Apply location-based premium to base fare
     */
    private double applyLocationPremium(double baseFare, String location) {
        if (location == null) return baseFare;

        switch (location.toLowerCase()) {
            case "window": return baseFare * 1.1;
            case "aisle": return baseFare * 1.05;
            case "middle": return baseFare;
            default: return baseFare;
        }
    }

    /**
     * Get default fare by class (fallback method)
     */
    private double getDefaultFareByClass(String seatClass) {
        switch (seatClass.toLowerCase()) {
            case "economic": return 1500.0;
            case "executive": return 2500.0;
            case "business": return 4000.0;
            case "first class": return 6000.0;
            case "premium": return 3500.0;
            default: return 2000.0;
        }
    }

    /**
     * Check if a route exists between source and destination
     */
    public boolean routeExists(String source, String destination) {
        String sql = "SELECT COUNT(*) as count FROM fare WHERE s_place = ? AND d_place = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, source);
            pstmt.setString(2, destination);

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("count") > 0;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error checking route existence: " + e.getMessage());
        }

        return false;
    }

    /**
     * Get all unique source places
     */
    public List<String> getAllSourcePlaces() {
        List<String> sources = new ArrayList<>();
        String sql = "SELECT DISTINCT s_place FROM fare ORDER BY s_place";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                sources.add(rs.getString("s_place"));
            }

        } catch (SQLException e) {
            System.err.println("❌ Error retrieving source places: " + e.getMessage());
        }

        return sources;
    }

    /**
     * Get all unique destination places
     */
    public List<String> getAllDestinationPlaces() {
        List<String> destinations = new ArrayList<>();
        String sql = "SELECT DISTINCT d_place FROM fare ORDER BY d_place";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                destinations.add(rs.getString("d_place"));
            }

        } catch (SQLException e) {
            System.err.println("❌ Error retrieving destination places: " + e.getMessage());
        }

        return destinations;
    }

    /**
     * Get destinations available from a specific source
     */
    public List<String> getDestinationsFromSource(String source) {
        List<String> destinations = new ArrayList<>();
        String sql = "SELECT DISTINCT d_place FROM fare WHERE s_place = ? ORDER BY d_place";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, source);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                destinations.add(rs.getString("d_place"));
            }

        } catch (SQLException e) {
            System.err.println("❌ Error retrieving destinations from source: " + e.getMessage());
        }

        return destinations;
    }

    /**
     * Get all fares for a specific flight code - UPDATED VERSION
     */
    public List<Fare> getFaresByFlightCode(String flightCode) {
        System.out.println("🔍 [FareDAO] Getting all fares for flight: '" + flightCode + "'");

        List<Fare> fares = new ArrayList<>();
        String sql = "SELECT * FROM fare WHERE f_code = ? ORDER BY c_code";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Use setInt if flight code is numeric, otherwise use setString
            try {
                int flightCodeInt = Integer.parseInt(flightCode);
                pstmt.setInt(1, flightCodeInt);
            } catch (NumberFormatException e) {
                pstmt.setString(1, flightCode);
            }

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Fare fare = extractFareFromResultSet(rs);
                fares.add(fare);
            }

            System.out.println("✅ [FareDAO] Found " + fares.size() + " fares for flight: " + flightCode);

        } catch (SQLException e) {
            System.err.println("❌ [FareDAO] Error retrieving fares by flight code: " + e.getMessage());
            e.printStackTrace();
        }

        return fares;
    }

    /**
     * Get first available fare for a flight - UPDATED VERSION
     */
    public Fare getFirstFareForFlight(String flightCode) {
        System.out.println("🔍 [FareDAO] Getting first fare for flight: '" + flightCode + "'");

        String sql = "SELECT * FROM fare WHERE f_code = ? LIMIT 1";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Use setInt if flight code is numeric, otherwise use setString
            try {
                int flightCodeInt = Integer.parseInt(flightCode);
                pstmt.setInt(1, flightCodeInt);
            } catch (NumberFormatException e) {
                pstmt.setString(1, flightCode);
            }

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Fare fare = extractFareFromResultSet(rs);
                System.out.println("✅ [FareDAO] Found first fare for flight: " + flightCode);
                return fare;
            } else {
                System.out.println("⚠️ [FareDAO] No fares found for flight: " + flightCode);
            }

        } catch (SQLException e) {
            System.err.println("❌ [FareDAO] Error retrieving first fare for flight: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Updates an existing fare record.
     */
    public void updateFare(Fare fare) {
        String sql = """
            UPDATE fare
            SET s_place = ?, via = ?, d_place = ?, 
                d_time = ?, a_time = ?, f_code = ?, c_code = ?, fare = ?
            WHERE route_code = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, fare.getSPlace());
            pstmt.setString(2, fare.getVia());
            pstmt.setString(3, fare.getDPlace());
            pstmt.setTimestamp(4, Timestamp.valueOf(fare.getDTime()));
            pstmt.setTimestamp(5, Timestamp.valueOf(fare.getATime()));
            pstmt.setString(6, fare.getFCode());
            pstmt.setString(7, fare.getCCode());
            pstmt.setString(8, fare.getFare());
            pstmt.setString(9, fare.getRouteCode());

            int updated = pstmt.executeUpdate();
            if (updated > 0)
                System.out.println("✅ Fare updated successfully!");
            else
                System.out.println("⚠️ No fare found for route " + fare.getRouteCode());

        } catch (SQLException e) {
            System.err.println("❌ Error updating fare: " + e.getMessage());
        }
    }

    /**
     * Deletes a fare record by its route code.
     */
    public void deleteFare(String routeCode) {
        String sql = "DELETE FROM fare WHERE route_code = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, routeCode);
            int deleted = pstmt.executeUpdate();

            if (deleted > 0)
                System.out.println("✅ Fare deleted successfully!");
            else
                System.out.println("⚠️ No fare found with route code " + routeCode);

        } catch (SQLException e) {
            System.err.println("❌ Error deleting fare: " + e.getMessage());
        }
    }

    /**
     * Search fares with multiple criteria - UPDATED VERSION
     */
    public List<Fare> searchFares(String source, String destination, String flightCode, String classCode) {
        List<Fare> fares = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM fare WHERE 1=1");
        List<Object> parameters = new ArrayList<>();
        List<Integer> parameterTypes = new ArrayList<>(); // 1 = string, 2 = integer

        if (source != null && !source.isEmpty()) {
            sql.append(" AND s_place = ?");
            parameters.add(source);
            parameterTypes.add(1); // string
        }

        if (destination != null && !destination.isEmpty()) {
            sql.append(" AND d_place = ?");
            parameters.add(destination);
            parameterTypes.add(1); // string
        }

        if (flightCode != null && !flightCode.isEmpty()) {
            sql.append(" AND f_code = ?");
            parameters.add(flightCode);
            // Determine if flight code should be treated as integer or string
            try {
                Integer.parseInt(flightCode);
                parameterTypes.add(2); // integer
            } catch (NumberFormatException e) {
                parameterTypes.add(1); // string
            }
        }

        if (classCode != null && !classCode.isEmpty()) {
            sql.append(" AND c_code = ?");
            parameters.add(classCode);
            parameterTypes.add(1); // string
        }

        sql.append(" ORDER BY d_time");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < parameters.size(); i++) {
                if (parameterTypes.get(i) == 2) {
                    // Integer parameter
                    pstmt.setInt(i + 1, Integer.parseInt(parameters.get(i).toString()));
                } else {
                    // String parameter
                    pstmt.setString(i + 1, parameters.get(i).toString());
                }
            }

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Fare fare = extractFareFromResultSet(rs);
                fares.add(fare);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error searching fares: " + e.getMessage());
        }

        return fares;
    }

    /**
     * Helper method to extract Fare object from ResultSet
     */
    private Fare extractFareFromResultSet(ResultSet rs) throws SQLException {
        return new Fare(
                rs.getString("route_code"),
                rs.getString("s_place"),
                rs.getString("via"),
                rs.getString("d_place"),
                rs.getTimestamp("d_time").toLocalDateTime(),
                rs.getTimestamp("a_time").toLocalDateTime(),
                rs.getString("f_code"),
                rs.getString("c_code"),
                rs.getString("fare")
        );
    }

    /**
     * Helper method to extract numeric value from fare string
     */
    private double extractNumericFare(String fareString) {
        if (fareString == null || fareString.isEmpty()) {
            return 0.0;
        }

        try {
            String numericString = fareString.replaceAll("[^\\d.]", "");
            if (numericString.isEmpty()) {
                return 0.0;
            }
            return Double.parseDouble(numericString);
        } catch (NumberFormatException e) {
            System.err.println("❌ Error parsing fare amount: " + fareString);
            return 0.0;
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
}