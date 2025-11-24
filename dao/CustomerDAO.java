package oop_2.maluti_airline.dao;

import oop_2.maluti_airline.DatabaseConnection;
import oop_2.maluti_airline.model.CustomerDetails;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    /**
     * Inserts a new customer record into the database.
     */
    public void addCustomer(CustomerDetails customer) {
        String sql = """
                INSERT INTO customer_details 
                (t_date, cust_name, father_name, gender, d_o_b, address, tel_no, profession, security, concession)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Handle null dates safely
            pstmt.setDate(1, customer.getTravelDate() != null ? Date.valueOf(customer.getTravelDate()) : null);
            pstmt.setString(2, customer.getCustName());
            pstmt.setString(3, customer.getFatherName());
            pstmt.setString(4, customer.getGender());
            pstmt.setDate(5, customer.getDateOfBirth() != null ? Date.valueOf(customer.getDateOfBirth()) : null);
            pstmt.setString(6, customer.getAddress());
            pstmt.setString(7, customer.getTelNo());
            pstmt.setString(8, customer.getProfession());
            pstmt.setString(9, customer.getSecurity());
            pstmt.setString(10, customer.getConcession());

            pstmt.executeUpdate();
            System.out.println("✅ Customer added successfully!");

        } catch (SQLException e) {
            System.err.println("❌ Error adding customer: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Fetches all customers from the database with safe null handling.
     */
    public List<CustomerDetails> getAllCustomers() {
        List<CustomerDetails> customers = new ArrayList<>();
        String sql = "SELECT * FROM customer_details ORDER BY cust_id";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                CustomerDetails customer = extractCustomerFromResultSet(rs);
                if (customer != null) {
                    customers.add(customer);
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error retrieving customers: " + e.getMessage());
            e.printStackTrace();
        }

        return customers;
    }

    /**
     * Fetch a customer by their ID with safe null handling.
     */
    public CustomerDetails getCustomerById(int custId) {
        String sql = "SELECT * FROM customer_details WHERE cust_id = ?";
        CustomerDetails customer = null;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, custId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                customer = extractCustomerFromResultSet(rs);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error retrieving customer: " + e.getMessage());
            e.printStackTrace();
        }

        return customer;
    }

    /**
     * Helper method to safely extract CustomerDetails from ResultSet with null handling
     */
    private CustomerDetails extractCustomerFromResultSet(ResultSet rs) throws SQLException {
        try {
            // Handle potentially null dates safely
            Date tDate = rs.getDate("t_date");
            LocalDate travelDate = (tDate != null) ? tDate.toLocalDate() : null;

            Date dobDate = rs.getDate("d_o_b");
            LocalDate dateOfBirth = (dobDate != null) ? dobDate.toLocalDate() : null;

            // Handle other potentially null fields
            String custName = rs.getString("cust_name");
            String fatherName = rs.getString("father_name");
            String gender = rs.getString("gender");
            String address = rs.getString("address");
            String telNo = rs.getString("tel_no");
            String profession = rs.getString("profession");
            String security = rs.getString("security");
            String concession = rs.getString("concession");

            return new CustomerDetails(
                    rs.getInt("cust_id"),
                    travelDate,
                    custName != null ? custName : "",
                    fatherName != null ? fatherName : "",
                    gender != null ? gender : "",
                    dateOfBirth,
                    address != null ? address : "",
                    telNo != null ? telNo : "",
                    profession != null ? profession : "",
                    security != null ? security : "",
                    concession != null ? concession : ""
            );

        } catch (Exception e) {
            System.err.println("❌ Error extracting customer from result set: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Update existing customer details.
     */
    public void updateCustomer(CustomerDetails customer) {
        String sql = """
                UPDATE customer_details
                SET t_date=?, cust_name=?, father_name=?, gender=?, d_o_b=?, address=?, tel_no=?, profession=?, security=?, concession=?
                WHERE cust_id=?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Handle null dates safely
            pstmt.setDate(1, customer.getTravelDate() != null ? Date.valueOf(customer.getTravelDate()) : null);
            pstmt.setString(2, customer.getCustName());
            pstmt.setString(3, customer.getFatherName());
            pstmt.setString(4, customer.getGender());
            pstmt.setDate(5, customer.getDateOfBirth() != null ? Date.valueOf(customer.getDateOfBirth()) : null);
            pstmt.setString(6, customer.getAddress());
            pstmt.setString(7, customer.getTelNo());
            pstmt.setString(8, customer.getProfession());
            pstmt.setString(9, customer.getSecurity());
            pstmt.setString(10, customer.getConcession());
            pstmt.setInt(11, customer.getCustId());

            int updated = pstmt.executeUpdate();
            if (updated > 0) {
                System.out.println("✅ Customer updated successfully!");
            } else {
                System.out.println("⚠️ No customer found with ID " + customer.getCustId());
            }

        } catch (SQLException e) {
            System.err.println("❌ Error updating customer: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Delete a customer by their ID.
     */
    public void deleteCustomer(int custId) {
        String sql = "DELETE FROM customer_details WHERE cust_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, custId);
            int deleted = pstmt.executeUpdate();

            if (deleted > 0) {
                System.out.println("✅ Customer deleted successfully!");
            } else {
                System.out.println("⚠️ No customer found with ID " + custId);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error deleting customer: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Get simplified customer list for dropdowns (only ID and name)
     */
    public List<CustomerDetails> getCustomerListForDropdown() {
        List<CustomerDetails> customers = new ArrayList<>();
        String sql = "SELECT cust_id, cust_name FROM customer_details ORDER BY cust_name";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                // Create minimal customer object with only ID and name
                CustomerDetails customer = new CustomerDetails(
                        rs.getInt("cust_id"),
                        null, // travel date
                        rs.getString("cust_name"),
                        "", // father name
                        "", // gender
                        null, // date of birth
                        "", // address
                        "", // tel no
                        "", // profession
                        "", // security
                        ""  // concession
                );
                customers.add(customer);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error retrieving customer list: " + e.getMessage());
            e.printStackTrace();
        }

        return customers;
    }

    /**
     * Search customers by name
     */
    public List<CustomerDetails> searchCustomersByName(String name) {
        List<CustomerDetails> customers = new ArrayList<>();
        String sql = "SELECT * FROM customer_details WHERE cust_name ILIKE ? ORDER BY cust_name";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + name + "%");
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                CustomerDetails customer = extractCustomerFromResultSet(rs);
                if (customer != null) {
                    customers.add(customer);
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error searching customers: " + e.getMessage());
            e.printStackTrace();
        }

        return customers;
    }
}