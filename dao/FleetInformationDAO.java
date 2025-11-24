package oop_2.maluti_airline.dao;

import oop_2.maluti_airline.DatabaseConnection;
import oop_2.maluti_airline.model.FleetInformation;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FleetInformationDAO {

    /**
     * Adds a new fleet record to the database.
     */
    public void addFleet(FleetInformation fleet) {
        String sql = """
            INSERT INTO fleet_information 
            (fleet_id, no_aircraft, club_pre_capacity, eco_capacity, engine_type, cruise_speed, air_length, wing_spam)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, fleet.getFleetId());
            pstmt.setString(2, fleet.getNoAircraft());
            pstmt.setString(3, fleet.getClubPreCapacity());
            pstmt.setString(4, fleet.getEcoCapacity());
            pstmt.setString(5, fleet.getEngineType());
            pstmt.setString(6, fleet.getCruiseSpeed());
            pstmt.setString(7, fleet.getAirLength());
            pstmt.setString(8, fleet.getWingSpan());

            pstmt.executeUpdate();
            System.out.println("✅ Fleet added successfully!");

        } catch (SQLException e) {
            System.err.println("❌ Error adding fleet: " + e.getMessage());
        }
    }

    /**
     * Retrieves all fleet records from the database.
     */
    public List<FleetInformation> getAllFleets() {
        List<FleetInformation> fleets = new ArrayList<>();
        String sql = "SELECT * FROM fleet_information ORDER BY fleet_id";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                FleetInformation fleet = new FleetInformation(
                        rs.getInt("fleet_id"),
                        rs.getString("no_aircraft"),
                        rs.getString("club_pre_capacity"),
                        rs.getString("eco_capacity"),
                        rs.getString("engine_type"),
                        rs.getString("cruise_speed"),
                        rs.getString("air_length"),
                        rs.getString("wing_spam")
                );
                fleets.add(fleet);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error retrieving fleets: " + e.getMessage());
        }

        return fleets;
    }

    /**
     * Retrieves a single fleet record by its ID.
     */
    public FleetInformation getFleetById(int fleetId) {
        FleetInformation fleet = null;
        String sql = "SELECT * FROM fleet_information WHERE fleet_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, fleetId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                fleet = new FleetInformation(
                        rs.getInt("fleet_id"),
                        rs.getString("no_aircraft"),
                        rs.getString("club_pre_capacity"),
                        rs.getString("eco_capacity"),
                        rs.getString("engine_type"),
                        rs.getString("cruise_speed"),
                        rs.getString("air_length"),
                        rs.getString("wing_spam")
                );
            }

        } catch (SQLException e) {
            System.err.println("❌ Error retrieving fleet: " + e.getMessage());
        }

        return fleet;
    }

    /**
     * Updates existing fleet information.
     */
    public void updateFleet(FleetInformation fleet) {
        String sql = """
            UPDATE fleet_information
            SET no_aircraft = ?, club_pre_capacity = ?, eco_capacity = ?, 
                engine_type = ?, cruise_speed = ?, air_length = ?, wing_spam = ?
            WHERE fleet_id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, fleet.getNoAircraft());
            pstmt.setString(2, fleet.getClubPreCapacity());
            pstmt.setString(3, fleet.getEcoCapacity());
            pstmt.setString(4, fleet.getEngineType());
            pstmt.setString(5, fleet.getCruiseSpeed());
            pstmt.setString(6, fleet.getAirLength());
            pstmt.setString(7, fleet.getWingSpan());
            pstmt.setInt(8, fleet.getFleetId());

            int updated = pstmt.executeUpdate();
            if (updated > 0)
                System.out.println("✅ Fleet updated successfully!");
            else
                System.out.println("⚠️ No fleet found with ID " + fleet.getFleetId());

        } catch (SQLException e) {
            System.err.println("❌ Error updating fleet: " + e.getMessage());
        }
    }

    /**
     * Deletes a fleet by its ID.
     */
    public void deleteFleet(int fleetId) {
        String sql = "DELETE FROM fleet_information WHERE fleet_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, fleetId);
            int deleted = pstmt.executeUpdate();

            if (deleted > 0)
                System.out.println("✅ Fleet deleted successfully!");
            else
                System.out.println("⚠️ No fleet found with ID " + fleetId);

        } catch (SQLException e) {
            System.err.println("❌ Error deleting fleet: " + e.getMessage());
        }
    }
}
