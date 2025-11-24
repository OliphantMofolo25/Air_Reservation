package oop_2.maluti_airline.dao;

import oop_2.maluti_airline.DatabaseConnection;
import oop_2.maluti_airline.model.Cancellation;
import oop_2.maluti_airline.model.Reservation;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class CancellationDAO {

    /**
     * Creates the cancellation table if it doesn't exist
     * FIXED: Changed basic_amount from TEXT to NUMERIC to match Java type
     */
    public void createTableIfNotExists() {
        String sql = """
            CREATE TABLE IF NOT EXISTS cancellation (
                cancel_id SERIAL PRIMARY KEY,
                cust_code INT REFERENCES customer_details(cust_id),
                class TEXT,
                s_no INT,
                days_left INT,
                hours_left INT,
                basic_amount NUMERIC(10,2),  -- CHANGED FROM TEXT TO NUMERIC
                cancel_amount NUMERIC(10,2)
            )
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate(sql);
            System.out.println("✅ Cancellation table checked/created successfully");

        } catch (SQLException e) {
            System.err.println("❌ Error creating cancellation table: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Creates a new cancellation record from Cancellation object
     * FIXED: Now uses setDouble for basic_amount instead of setString
     */
    public boolean createCancellation(Cancellation cancellation) {
        // First ensure the table exists
        createTableIfNotExists();

        String sql = """
            INSERT INTO cancellation 
            (cust_code, class, s_no, days_left, hours_left, basic_amount, cancel_amount)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // Set parameters with null safety
            pstmt.setInt(1, cancellation.getCustCode());
            pstmt.setString(2, cancellation.getFlightClass() != null ? cancellation.getFlightClass() : "");
            pstmt.setInt(3, cancellation.getSeatNo());
            pstmt.setInt(4, cancellation.getDaysLeft());
            pstmt.setInt(5, cancellation.getHoursLeft());

            // FIXED: Use setDouble for numeric column instead of setString
            pstmt.setDouble(6, cancellation.getBasicAmount()); // Now expects double, not String

            pstmt.setDouble(7, cancellation.getCancelAmount());

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        cancellation.setCancelId(generatedKeys.getInt(1));
                        System.out.println("✅ Cancellation created successfully: " + cancellation.getCancelId());
                        return true;
                    }
                }
            }
            return false;

        } catch (SQLException e) {
            System.err.println("❌ Error creating cancellation: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Overloaded method for backward compatibility
     * Creates cancellation from reservation
     * FIXED: Now passes double instead of formatted string for basic_amount
     */
    public boolean createCancellation(Reservation reservation) {
        if (reservation == null) {
            System.err.println("Cannot create cancellation: Reservation is null");
            return false;
        }

        try {
            // Calculate cancellation details
            double basicAmount = reservation.getFare();
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime travelDateTime = reservation.getTravelDate().atStartOfDay();

            long daysLeft = ChronoUnit.DAYS.between(now, travelDateTime);
            long hoursLeft = ChronoUnit.HOURS.between(now, travelDateTime);

            // Ensure non-negative values
            daysLeft = Math.max(0, daysLeft);
            hoursLeft = Math.max(0, hoursLeft);

            double refundAmount = Cancellation.calculateRefundAmount(basicAmount, (int) daysLeft);

            // Create cancellation using builder pattern
            Cancellation cancellation = Cancellation.builder()
                    .withCustCode(reservation.getCustomerId())
                    .withFlightClass(reservation.getSeatClass())
                    .withSeatNo(Cancellation.extractSeatNumber(reservation.getSeatNumber()))
                    .withDaysLeft((int) daysLeft)
                    .withHoursLeft((int) hoursLeft)
                    .withBasicAmount(basicAmount) // CHANGED: Now passing double, not formatted string
                    .withCancelAmount(refundAmount)
                    .build();

            // Save the cancellation
            boolean cancellationSaved = createCancellation(cancellation);

            if (cancellationSaved) {
                // Update reservation status - ENHANCED with debugging
                return updateReservationStatus(reservation.getPnrNumber(), "Cancelled");
            }

            return false;

        } catch (Exception e) {
            System.err.println("❌ Error creating cancellation from reservation: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * UPDATE - FIXED: Uses setDouble for basic_amount
     */
    public boolean updateCancellation(Cancellation cancellation) {
        if (cancellation == null || cancellation.getCancelId() <= 0) {
            System.err.println("Invalid cancellation object for update");
            return false;
        }

        String sql = """
            UPDATE cancellation SET 
            cust_code = ?, class = ?, s_no = ?, days_left = ?, 
            hours_left = ?, basic_amount = ?, cancel_amount = ?
            WHERE cancel_id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, cancellation.getCustCode());
            pstmt.setString(2, cancellation.getFlightClass() != null ? cancellation.getFlightClass() : "");
            pstmt.setInt(3, cancellation.getSeatNo());
            pstmt.setInt(4, cancellation.getDaysLeft());
            pstmt.setInt(5, cancellation.getHoursLeft());

            // FIXED: Use setDouble instead of setString
            pstmt.setDouble(6, cancellation.getBasicAmount());

            pstmt.setDouble(7, cancellation.getCancelAmount());
            pstmt.setInt(8, cancellation.getCancelId());

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("✅ Cancellation updated successfully: " + cancellation.getCancelId());
                return true;
            } else {
                System.out.println("⚠️ No cancellation found with ID: " + cancellation.getCancelId());
                return false;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error updating cancellation: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * READ - Retrieves all cancellation records from the database
     */
    public List<Cancellation> getAllCancellations() {
        List<Cancellation> cancellations = new ArrayList<>();
        // First ensure the table exists
        createTableIfNotExists();

        String sql = "SELECT * FROM cancellation ORDER BY cancel_id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Cancellation cancellation = extractCancellationFromResultSet(rs);
                if (cancellation != null) {
                    cancellations.add(cancellation);
                }
            }
            System.out.println("✅ Retrieved " + cancellations.size() + " cancellations");

        } catch (SQLException e) {
            System.err.println("❌ Error retrieving cancellations: " + e.getMessage());
            e.printStackTrace();
        }

        return cancellations;
    }

    /**
     * READ - Gets cancellation by ID
     */
    public Cancellation getCancellationById(int cancelId) {
        // First ensure the table exists
        createTableIfNotExists();

        String sql = "SELECT * FROM cancellation WHERE cancel_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, cancelId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractCancellationFromResultSet(rs);
                } else {
                    System.out.println("⚠️ No cancellation found with ID: " + cancelId);
                    return null;
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error retrieving cancellation by ID: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * READ - Gets cancellations by customer code
     */
    public List<Cancellation> getCancellationsByCustomer(int custCode) {
        List<Cancellation> cancellations = new ArrayList<>();
        // First ensure the table exists
        createTableIfNotExists();

        String sql = "SELECT * FROM cancellation WHERE cust_code = ? ORDER BY cancel_id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, custCode);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Cancellation cancellation = extractCancellationFromResultSet(rs);
                    if (cancellation != null) {
                        cancellations.add(cancellation);
                    }
                }
            }

            System.out.println("✅ Retrieved " + cancellations.size() + " cancellations for customer: " + custCode);

        } catch (SQLException e) {
            System.err.println("❌ Error retrieving cancellations by customer: " + e.getMessage());
            e.printStackTrace();
        }

        return cancellations;
    }

    /**
     * DELETE - Deletes a cancellation record with proper error handling
     */
    public boolean deleteCancellation(int cancelId) {
        // First ensure the table exists
        createTableIfNotExists();

        String sql = "DELETE FROM cancellation WHERE cancel_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, cancelId);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("✅ Cancellation record deleted: " + cancelId);
                return true;
            } else {
                System.out.println("⚠️ No cancellation found with ID: " + cancelId);
                return false;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error deleting cancellation: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Updates reservation status after cancellation - ENHANCED with debugging
     */
    public boolean updateReservationStatus(int pnrNumber, String status) {
        String sql = "UPDATE reservation SET status = ? WHERE pnr_number = ?";

        System.out.println("🔄 Attempting to update reservation status: PNR=" + pnrNumber + ", Status=" + status);

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status != null ? status : "Cancelled");
            pstmt.setInt(2, pnrNumber);

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("✅ Reservation status updated to '" + status + "' for PNR: " + pnrNumber);

                // Verify the update worked
                verifyReservationStatus(pnrNumber, status);

                return true;
            } else {
                System.out.println("⚠️ No reservation found with PNR: " + pnrNumber);

                // Debug: Check if reservation exists
                checkReservationExists(pnrNumber);
                return false;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error updating reservation status: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Debug method to verify reservation exists
     */
    private void checkReservationExists(int pnrNumber) {
        String sql = "SELECT pnr_number, status FROM reservation WHERE pnr_number = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, pnrNumber);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                System.out.println("🔍 Reservation found - PNR: " + rs.getInt("pnr_number") +
                        ", Current Status: " + rs.getString("status"));
            } else {
                System.out.println("❌ Reservation NOT FOUND in database - PNR: " + pnrNumber);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error checking reservation existence: " + e.getMessage());
        }
    }

    /**
     * Verify the status was actually updated
     */
    private void verifyReservationStatus(int pnrNumber, String expectedStatus) {
        String sql = "SELECT status FROM reservation WHERE pnr_number = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, pnrNumber);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String actualStatus = rs.getString("status");
                System.out.println("✅ Verification - PNR " + pnrNumber + " status: " + actualStatus);

                if (!expectedStatus.equals(actualStatus)) {
                    System.err.println("❌ STATUS MISMATCH - Expected: " + expectedStatus +
                            ", Actual: " + actualStatus);
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error verifying reservation status: " + e.getMessage());
        }
    }

    /**
     * Gets total refund amount for statistics
     */
    public double getTotalRefundAmount() {
        // First ensure the table exists
        createTableIfNotExists();

        String sql = "SELECT SUM(cancel_amount) as total_refund FROM cancellation";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                double total = rs.getDouble("total_refund");
                return rs.wasNull() ? 0.0 : total;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error calculating total refund amount: " + e.getMessage());
            e.printStackTrace();
        }

        return 0.0;
    }

    /**
     * Gets cancellation count for statistics
     */
    public int getCancellationCount() {
        // First ensure the table exists
        createTableIfNotExists();

        String sql = "SELECT COUNT(*) as total_count FROM cancellation";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("total_count");
            }

        } catch (SQLException e) {
            System.err.println("❌ Error getting cancellation count: " + e.getMessage());
            e.printStackTrace();
        }

        return 0;
    }

    /**
     * Extract cancellation from ResultSet - UPDATED for new data types
     * FIXED: Now gets basic_amount as double instead of string
     */
    private Cancellation extractCancellationFromResultSet(ResultSet rs) {
        try {
            return new Cancellation(
                    rs.getInt("cancel_id"),
                    rs.getInt("cust_code"),
                    rs.getString("class"),
                    rs.getInt("s_no"),
                    rs.getInt("days_left"),
                    rs.getInt("hours_left"),
                    rs.getDouble("basic_amount"), // CHANGED: getDouble instead of getString
                    rs.getDouble("cancel_amount")
            );
        } catch (SQLException e) {
            System.err.println("❌ Error extracting cancellation from ResultSet: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public boolean saveCancellation(Cancellation cancellation) {
        return createCancellation(cancellation);
    }

    /**
     * Debug method to check if table exists
     */
    public void checkTableExists() {
        String sql = """
            SELECT table_name 
            FROM information_schema.tables 
            WHERE table_schema = 'public' 
            AND table_name = 'cancellation'
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                System.out.println("✅ Table 'cancellation' exists");
            } else {
                System.out.println("❌ Table 'cancellation' does NOT exist - creating it now");
                createTableIfNotExists();
            }

        } catch (SQLException e) {
            System.err.println("❌ Error checking table: " + e.getMessage());
        }
    }

    /**
     * Migration method to update existing table schema if needed
     */
    public void migrateTableSchema() {
        String checkColumnSql = """
            SELECT data_type 
            FROM information_schema.columns 
            WHERE table_name = 'cancellation' 
            AND column_name = 'basic_amount'
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(checkColumnSql)) {

            if (rs.next()) {
                String dataType = rs.getString("data_type");
                if ("text".equalsIgnoreCase(dataType)) {
                    // Migrate from TEXT to NUMERIC
                    String migrateSql = """
                        ALTER TABLE cancellation 
                        ALTER COLUMN basic_amount TYPE NUMERIC(10,2) 
                        USING basic_amount::NUMERIC
                        """;
                    stmt.executeUpdate(migrateSql);
                    System.out.println("✅ Migrated basic_amount from TEXT to NUMERIC");
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error migrating table schema: " + e.getMessage());
            // If migration fails, drop and recreate table
            recreateTable();
        }
    }

    /**
     * Recreates the table with correct schema
     */
    private void recreateTable() {
        String dropSql = "DROP TABLE IF EXISTS cancellation CASCADE";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate(dropSql);
            createTableIfNotExists();
            System.out.println("✅ Recreated cancellation table with correct schema");

        } catch (SQLException e) {
            System.err.println("❌ Error recreating table: " + e.getMessage());
        }
    }
}