package oop_2.maluti_airline.dao;

import oop_2.maluti_airline.DatabaseConnection;
import oop_2.maluti_airline.model.Reservation;
import oop_2.maluti_airline.model.ReservedSeat;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReservationDAO {

    /**
     * Creates a NEW database connection for each operation
     * This prevents connection sharing issues
     */
    private Connection getNewConnection() throws SQLException {
        Connection conn = DatabaseConnection.getConnection();
        // Verify the connection is valid and not closed
        if (conn == null || conn.isClosed()) {
            throw new SQLException("Database connection is closed or null");
        }
        return conn;
    }

    /**
     * Creates a new reservation with proper error handling
     */
    public int createReservation(Reservation reservation) {
        String sql = """
                INSERT INTO reservation 
                (customer_id, flight_code, travel_date, seat_class, seat_number, seat_location, 
                 fare, status, reservation_time, waiting_number)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING pnr_number
                """;

        try (Connection conn = getNewConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Set all parameters
            pstmt.setInt(1, reservation.getCustomerId());
            pstmt.setString(2, reservation.getFlightCode());
            pstmt.setDate(3, Date.valueOf(reservation.getTravelDate()));
            pstmt.setString(4, reservation.getSeatClass());
            pstmt.setString(5, reservation.getSeatNumber());
            pstmt.setString(6, reservation.getSeatLocation());
            pstmt.setDouble(7, reservation.getFare());
            pstmt.setString(8, reservation.getStatus());
            pstmt.setTimestamp(9, Timestamp.valueOf(reservation.getReservationTime()));
            pstmt.setInt(10, reservation.getWaitingNumber());

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                int pnr = rs.getInt("pnr_number");
                System.out.println("✅ Reservation created successfully! PNR: " + pnr);

                // Update reserved seats count in separate operation
                updateReservedSeatsCount(reservation.getFlightCode(), reservation.getTravelDate(),
                        reservation.getSeatClass(), 1, reservation.getWaitingNumber());
                return pnr;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error creating reservation: " + e.getMessage());
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * Updates an existing reservation
     */
    public boolean updateReservation(Reservation reservation) {
        String sql = """
                UPDATE reservation 
                SET customer_id = ?, flight_code = ?, travel_date = ?, seat_class = ?, 
                    seat_number = ?, seat_location = ?, fare = ?, status = ?, 
                    reservation_time = ?, waiting_number = ?
                WHERE pnr_number = ?
                """;

        try (Connection conn = getNewConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, reservation.getCustomerId());
            pstmt.setString(2, reservation.getFlightCode());
            pstmt.setDate(3, Date.valueOf(reservation.getTravelDate()));
            pstmt.setString(4, reservation.getSeatClass());
            pstmt.setString(5, reservation.getSeatNumber());
            pstmt.setString(6, reservation.getSeatLocation());
            pstmt.setDouble(7, reservation.getFare());
            pstmt.setString(8, reservation.getStatus());
            pstmt.setTimestamp(9, Timestamp.valueOf(reservation.getReservationTime()));
            pstmt.setInt(10, reservation.getWaitingNumber());
            pstmt.setInt(11, reservation.getPnrNumber());

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("✅ Reservation updated successfully! PNR: " + reservation.getPnrNumber());
                return true;
            } else {
                System.out.println("⚠️ No reservation found with PNR: " + reservation.getPnrNumber());
                return false;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error updating reservation: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * SIMPLE AND RELIABLE cancellation method
     * Uses direct SQL with minimal operations
     */
    public boolean cancelReservation(int pnrNumber) {
        System.out.println("🚨 [ReservationDAO] Cancelling reservation PNR: " + pnrNumber);

        // First, get reservation details to update reserved seats
        Reservation reservation = getReservationByPnr(pnrNumber);
        if (reservation == null) {
            System.err.println("❌ Cannot cancel - reservation not found: PNR=" + pnrNumber);
            return false;
        }

        // Update reservation status
        String updateSql = "UPDATE reservation SET status = 'Cancelled' WHERE pnr_number = ?";

        try (Connection conn = getNewConnection();
             PreparedStatement pstmt = conn.prepareStatement(updateSql)) {

            pstmt.setInt(1, pnrNumber);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("✅ Reservation status updated to 'Cancelled' for PNR: " + pnrNumber);

                // Update reserved seats (decrement count)
                updateReservedSeatsCount(reservation.getFlightCode(), reservation.getTravelDate(),
                        reservation.getSeatClass(), -1, 0);
                return true;
            } else {
                System.err.println("❌ No rows affected when updating PNR: " + pnrNumber);
                return false;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error cancelling reservation: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Updates reservation status only
     */
    public boolean updateReservationStatus(int pnrNumber, String status) {
        System.out.println("🔄 Updating reservation status: PNR=" + pnrNumber + ", Status=" + status);

        String sql = "UPDATE reservation SET status = ? WHERE pnr_number = ?";

        try (Connection conn = getNewConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status);
            pstmt.setInt(2, pnrNumber);

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("✅ Reservation status updated to '" + status + "' for PNR: " + pnrNumber);
                return true;
            } else {
                System.out.println("⚠️ No reservation found with PNR: " + pnrNumber);
                return false;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error updating reservation status: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * FIXED: Updates reserved seats count (both increment and decrement)
     * Fixed ambiguous column reference issue
     */
    private void updateReservedSeatsCount(String flightCode, LocalDate travelDate, String seatClass, int change, int waitingNumber) {
        String sql;

        if ("Economic".equalsIgnoreCase(seatClass)) {
            sql = """
                INSERT INTO reserved_seat (f_code, t_res_eco_seat, t_res_exe_seat, t_date, waiting_no)
                VALUES (?, ?, 0, ?, ?)
                ON CONFLICT (f_code, t_date) 
                DO UPDATE SET 
                    t_res_eco_seat = GREATEST(reserved_seat.t_res_eco_seat + ?, 0),
                    waiting_no = ?
                """;
        } else {
            sql = """
                INSERT INTO reserved_seat (f_code, t_res_eco_seat, t_res_exe_seat, t_date, waiting_no)
                VALUES (?, 0, ?, ?, ?)
                ON CONFLICT (f_code, t_date) 
                DO UPDATE SET 
                    t_res_exe_seat = GREATEST(reserved_seat.t_res_exe_seat + ?, 0),
                    waiting_no = ?
                """;
        }

        try (Connection conn = getNewConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if ("Economic".equalsIgnoreCase(seatClass)) {
                pstmt.setString(1, flightCode);
                pstmt.setInt(2, Math.max(change, 0)); // Only positive for initial insert
                pstmt.setDate(3, Date.valueOf(travelDate));
                pstmt.setInt(4, waitingNumber);
                pstmt.setInt(5, change); // Can be positive or negative for update
                pstmt.setInt(6, waitingNumber);
            } else {
                pstmt.setString(1, flightCode);
                pstmt.setInt(2, Math.max(change, 0)); // Only positive for initial insert
                pstmt.setDate(3, Date.valueOf(travelDate));
                pstmt.setInt(4, waitingNumber);
                pstmt.setInt(5, change); // Can be positive or negative for update
                pstmt.setInt(6, waitingNumber);
            }

            pstmt.executeUpdate();
            System.out.println("✅ Reserved seats updated for flight: " + flightCode +
                    " (" + seatClass + "), change: " + change);

        } catch (SQLException e) {
            System.err.println("❌ Error updating reserved seats count: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * ALTERNATIVE SIMPLE METHOD: Updates reserved seats without ON CONFLICT
     * Use this if the above method still has issues
     */
    private void updateReservedSeatsSimple(String flightCode, LocalDate travelDate, String seatClass, int change) {
        // First check if record exists
        String checkSql = "SELECT COUNT(*) FROM reserved_seat WHERE f_code = ? AND t_date = ?";
        String updateSql, insertSql;

        if ("Economic".equalsIgnoreCase(seatClass)) {
            updateSql = "UPDATE reserved_seat SET t_res_eco_seat = GREATEST(t_res_eco_seat + ?, 0) WHERE f_code = ? AND t_date = ?";
            insertSql = "INSERT INTO reserved_seat (f_code, t_res_eco_seat, t_res_exe_seat, t_date, waiting_no) VALUES (?, ?, 0, ?, 0)";
        } else {
            updateSql = "UPDATE reserved_seat SET t_res_exe_seat = GREATEST(t_res_exe_seat + ?, 0) WHERE f_code = ? AND t_date = ?";
            insertSql = "INSERT INTO reserved_seat (f_code, t_res_eco_seat, t_res_exe_seat, t_date, waiting_no) VALUES (?, 0, ?, ?, 0)";
        }

        try (Connection conn = getNewConnection()) {
            // Check if record exists
            boolean recordExists = false;
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, flightCode);
                checkStmt.setDate(2, Date.valueOf(travelDate));
                ResultSet rs = checkStmt.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    recordExists = true;
                }
            }

            if (recordExists) {
                // Update existing record
                try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                    updateStmt.setInt(1, change);
                    updateStmt.setString(2, flightCode);
                    updateStmt.setDate(3, Date.valueOf(travelDate));
                    int rowsUpdated = updateStmt.executeUpdate();
                    System.out.println("✅ Updated reserved seats for flight: " + flightCode +
                            " (" + seatClass + "), change: " + change + ", rows updated: " + rowsUpdated);
                }
            } else {
                // Insert new record (only if adding seats, not removing)
                if (change > 0) {
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                        if ("Economic".equalsIgnoreCase(seatClass)) {
                            insertStmt.setString(1, flightCode);
                            insertStmt.setInt(2, change);
                            insertStmt.setDate(3, Date.valueOf(travelDate));
                        } else {
                            insertStmt.setString(1, flightCode);
                            insertStmt.setInt(2, change);
                            insertStmt.setDate(3, Date.valueOf(travelDate));
                        }
                        insertStmt.executeUpdate();
                        System.out.println("✅ Created new reserved seats record for flight: " + flightCode);
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error in simple reserved seats update: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * LEGACY: Updates reserved seats count after reservation is created
     * Kept for backward compatibility
     */
    private void updateReservedSeatsCount(Reservation reservation) {
        // Use the simple method as fallback
        updateReservedSeatsSimple(reservation.getFlightCode(), reservation.getTravelDate(),
                reservation.getSeatClass(), 1);
    }

    /**
     * Gets reserved seats for a specific flight and date
     */
    public ReservedSeat getReservedSeats(String flightCode, LocalDate travelDate) {
        String sql = "SELECT * FROM reserved_seat WHERE f_code = ? AND t_date = ?";
        ReservedSeat reservedSeat = null;

        try (Connection conn = getNewConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, flightCode);
            pstmt.setDate(2, Date.valueOf(travelDate));

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                reservedSeat = new ReservedSeat(
                        rs.getString("f_code"),
                        rs.getInt("t_res_eco_seat"),
                        rs.getInt("t_res_exe_seat"),
                        rs.getDate("t_date").toLocalDate(),
                        rs.getInt("waiting_no")
                );
            }

        } catch (SQLException e) {
            System.err.println("❌ Error retrieving reserved seats: " + e.getMessage());
        }

        return reservedSeat;
    }

    /**
     * Gets the next waiting number for a flight, date, and class
     */
    public int getNextWaitingNumber(String flightCode, LocalDate date, String seatClass) {
        String sql = """
                SELECT COALESCE(MAX(waiting_number), 0) + 1 as next_waiting 
                FROM reservation 
                WHERE flight_code = ? AND travel_date = ? AND seat_class = ? AND status = 'Waiting'
                """;

        try (Connection conn = getNewConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, flightCode);
            pstmt.setDate(2, Date.valueOf(date));
            pstmt.setString(3, seatClass);

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("next_waiting");
            }
        } catch (SQLException e) {
            System.err.println("❌ Error getting next waiting number: " + e.getMessage());
        }
        return 1;
    }

    /**
     * Gets all reservations with customer names
     */
    public List<Reservation> getAllReservations() {
        List<Reservation> reservations = new ArrayList<>();
        String sql = """
                SELECT r.*, c.cust_name 
                FROM reservation r 
                JOIN customer_details c ON r.customer_id = c.cust_id 
                ORDER BY r.reservation_time DESC
                """;

        try (Connection conn = getNewConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Reservation reservation = new Reservation(
                        rs.getInt("pnr_number"),
                        rs.getInt("customer_id"),
                        rs.getString("flight_code"),
                        rs.getDate("travel_date").toLocalDate(),
                        rs.getString("seat_class"),
                        rs.getString("seat_number"),
                        rs.getString("seat_location"),
                        rs.getDouble("fare"),
                        rs.getString("status"),
                        rs.getTimestamp("reservation_time").toLocalDateTime(),
                        rs.getInt("waiting_number")
                );
                reservations.add(reservation);
            }
            System.out.println("✅ Retrieved " + reservations.size() + " reservations");

        } catch (SQLException e) {
            System.err.println("❌ Error retrieving reservations: " + e.getMessage());
        }
        return reservations;
    }

    /**
     * Gets only active (confirmed) reservations
     */
    public List<Reservation> getActiveReservations() {
        List<Reservation> reservations = new ArrayList<>();
        String sql = """
                SELECT r.*, c.cust_name 
                FROM reservation r 
                JOIN customer_details c ON r.customer_id = c.cust_id 
                WHERE r.status = 'Confirmed'
                ORDER BY r.reservation_time DESC
                """;

        try (Connection conn = getNewConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Reservation reservation = new Reservation(
                        rs.getInt("pnr_number"),
                        rs.getInt("customer_id"),
                        rs.getString("flight_code"),
                        rs.getDate("travel_date").toLocalDate(),
                        rs.getString("seat_class"),
                        rs.getString("seat_number"),
                        rs.getString("seat_location"),
                        rs.getDouble("fare"),
                        rs.getString("status"),
                        rs.getTimestamp("reservation_time").toLocalDateTime(),
                        rs.getInt("waiting_number")
                );
                reservations.add(reservation);
            }
            System.out.println("✅ Retrieved " + reservations.size() + " active reservations");

        } catch (SQLException e) {
            System.err.println("❌ Error retrieving active reservations: " + e.getMessage());
        }
        return reservations;
    }

    /**
     * Gets reservation by PNR number
     */
    public Reservation getReservationByPnr(int pnrNumber) {
        String sql = "SELECT * FROM reservation WHERE pnr_number = ?";
        Reservation reservation = null;

        try (Connection conn = getNewConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, pnrNumber);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                reservation = new Reservation(
                        rs.getInt("pnr_number"),
                        rs.getInt("customer_id"),
                        rs.getString("flight_code"),
                        rs.getDate("travel_date").toLocalDate(),
                        rs.getString("seat_class"),
                        rs.getString("seat_number"),
                        rs.getString("seat_location"),
                        rs.getDouble("fare"),
                        rs.getString("status"),
                        rs.getTimestamp("reservation_time").toLocalDateTime(),
                        rs.getInt("waiting_number")
                );
                System.out.println("✅ Found reservation PNR: " + pnrNumber);
            } else {
                System.out.println("⚠️ No reservation found with PNR: " + pnrNumber);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error retrieving reservation: " + e.getMessage());
        }
        return reservation;
    }

    /**
     * Gets reservations by customer ID
     */
    public List<Reservation> getReservationsByCustomer(int customerId) {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservation WHERE customer_id = ? ORDER BY reservation_time DESC";

        try (Connection conn = getNewConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Reservation reservation = new Reservation(
                        rs.getInt("pnr_number"),
                        rs.getInt("customer_id"),
                        rs.getString("flight_code"),
                        rs.getDate("travel_date").toLocalDate(),
                        rs.getString("seat_class"),
                        rs.getString("seat_number"),
                        rs.getString("seat_location"),
                        rs.getDouble("fare"),
                        rs.getString("status"),
                        rs.getTimestamp("reservation_time").toLocalDateTime(),
                        rs.getInt("waiting_number")
                );
                reservations.add(reservation);
            }
            System.out.println("✅ Retrieved " + reservations.size() + " reservations for customer: " + customerId);

        } catch (SQLException e) {
            System.err.println("❌ Error retrieving customer reservations: " + e.getMessage());
        }
        return reservations;
    }

    /**
     * Gets reservations by flight code and date
     */
    public List<Reservation> getReservationsByFlight(String flightCode, LocalDate travelDate) {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservation WHERE flight_code = ? AND travel_date = ? ORDER BY seat_number";

        try (Connection conn = getNewConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, flightCode);
            pstmt.setDate(2, Date.valueOf(travelDate));
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Reservation reservation = new Reservation(
                        rs.getInt("pnr_number"),
                        rs.getInt("customer_id"),
                        rs.getString("flight_code"),
                        rs.getDate("travel_date").toLocalDate(),
                        rs.getString("seat_class"),
                        rs.getString("seat_number"),
                        rs.getString("seat_location"),
                        rs.getDouble("fare"),
                        rs.getString("status"),
                        rs.getTimestamp("reservation_time").toLocalDateTime(),
                        rs.getInt("waiting_number")
                );
                reservations.add(reservation);
            }
            System.out.println("✅ Retrieved " + reservations.size() + " reservations for flight: " + flightCode);

        } catch (SQLException e) {
            System.err.println("❌ Error retrieving flight reservations: " + e.getMessage());
        }
        return reservations;
    }

    /**
     * NEW: Verifies if a reservation exists and returns its current status
     */
    public String getReservationStatus(int pnrNumber) {
        String sql = "SELECT status FROM reservation WHERE pnr_number = ?";

        try (Connection conn = getNewConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, pnrNumber);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getString("status");
            }
        } catch (SQLException e) {
            System.err.println("❌ Error getting reservation status: " + e.getMessage());
        }
        return null;
    }

    /**
     * NEW: Counts reservations by status
     */
    public int getReservationCountByStatus(String status) {
        String sql = "SELECT COUNT(*) as count FROM reservation WHERE status = ?";

        try (Connection conn = getNewConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("count");
            }
        } catch (SQLException e) {
            System.err.println("❌ Error counting reservations by status: " + e.getMessage());
        }
        return 0;
    }
}