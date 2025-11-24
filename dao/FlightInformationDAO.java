package oop_2.maluti_airline.dao;

import oop_2.maluti_airline.DatabaseConnection;
import oop_2.maluti_airline.model.FlightInformation;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FlightInformationDAO {

    /**
     * Adds a new flight to the database.
     */
    public void addFlight(FlightInformation flight) {
        String sql = """
            INSERT INTO flight_information (f_code, f_name, c_code, t_exe_seatno, t_eco_seatno, fleet_id)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, flight.getFCode());
            pstmt.setString(2, flight.getFName());
            pstmt.setString(3, flight.getCCode());
            pstmt.setInt(4, flight.getTExeSeatNo());
            pstmt.setInt(5, flight.getTEcoSeatNo());
            pstmt.setInt(6, flight.getFleetId());

            pstmt.executeUpdate();
            System.out.println("✅ Flight added successfully!");

        } catch (SQLException e) {
            System.err.println("❌ Error adding flight: " + e.getMessage());
        }
    }

    /**
     * Retrieves all flight records from the database.
     */
    public List<FlightInformation> getAllFlights() {
        List<FlightInformation> flights = new ArrayList<>();
        String sql = "SELECT * FROM flight_information ORDER BY f_code";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                FlightInformation flight = new FlightInformation(
                        rs.getInt("f_code"),
                        rs.getString("f_name"),
                        rs.getString("c_code"),
                        rs.getInt("t_exe_seatno"),
                        rs.getInt("t_eco_seatno"),
                        rs.getInt("fleet_id")
                );
                flights.add(flight);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error retrieving flights: " + e.getMessage());
        }

        return flights;
    }

    /**
     * Retrieves a single flight by its flight code.
     */
    public FlightInformation getFlightByCode(int fCode) {
        FlightInformation flight = null;
        String sql = "SELECT * FROM flight_information WHERE f_code = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, fCode);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                flight = new FlightInformation(
                        rs.getInt("f_code"),
                        rs.getString("f_name"),
                        rs.getString("c_code"),
                        rs.getInt("t_exe_seatno"),
                        rs.getInt("t_eco_seatno"),
                        rs.getInt("fleet_id")
                );
            }

        } catch (SQLException e) {
            System.err.println("❌ Error retrieving flight: " + e.getMessage());
        }

        return flight;
    }

    /**
     * Updates flight details in the database.
     */
    public void updateFlight(FlightInformation flight) {
        String sql = """
            UPDATE flight_information
            SET f_name = ?, c_code = ?, t_exe_seatno = ?, t_eco_seatno = ?, fleet_id = ?
            WHERE f_code = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, flight.getFName());
            pstmt.setString(2, flight.getCCode());
            pstmt.setInt(3, flight.getTExeSeatNo());
            pstmt.setInt(4, flight.getTEcoSeatNo());
            pstmt.setInt(5, flight.getFleetId());
            pstmt.setInt(6, flight.getFCode());

            int updated = pstmt.executeUpdate();

            if (updated > 0)
                System.out.println("✅ Flight updated successfully!");
            else
                System.out.println("⚠️ No flight found with code " + flight.getFCode());

        } catch (SQLException e) {
            System.err.println("❌ Error updating flight: " + e.getMessage());
        }
    }

    /**
     * Deletes a flight by its code.
     */
    public void deleteFlight(int fCode) {
        String sql = "DELETE FROM flight_information WHERE f_code = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, fCode);
            int deleted = pstmt.executeUpdate();

            if (deleted > 0)
                System.out.println("✅ Flight deleted successfully!");
            else
                System.out.println("⚠️ No flight found with code " + fCode);

        } catch (SQLException e) {
            System.err.println("❌ Error deleting flight: " + e.getMessage());
        }
    }
}
