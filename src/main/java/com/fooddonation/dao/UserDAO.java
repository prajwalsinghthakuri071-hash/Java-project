package com.fooddonation.dao;

import com.fooddonation.exception.*;
import com.fooddonation.model.*;
import com.fooddonation.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for User operations.
 */
public class UserDAO implements GenericDAO<User> {

    /**
     * Insert a new user.
     */
    @Override
    public int insert(User user) throws DuplicateUserException, FoodDonationException {
        String sql = "INSERT INTO users (username, password, email, phone, full_name, " +
                     "address, role, organization_name, active) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getInstance().getConnection();
            pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            // Setting parameters
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword());
            pstmt.setString(3, user.getEmail());
            pstmt.setString(4, user.getPhone());
            pstmt.setString(5, user.getFullName());
            pstmt.setString(6, user.getAddress());
            pstmt.setString(7, user.getRole().name());
            pstmt.setString(8, user.getOrganizationName());
            pstmt.setBoolean(9, user.isActive());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows == 0) {
                throw new FoodDonationException("Creating user failed, no rows affected.");
            }

            // Get generated key
            rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                int generatedId = rs.getInt(1);
                user.setId(generatedId);
                return generatedId;
            }
            return -1;

        } catch (SQLException e) {
            if (e.getMessage().contains("Unique index") || e.getMessage().contains("UNIQUE")) {
                throw new DuplicateUserException(user.getUsername());
            }
            throw new FoodDonationException("Error inserting user: " + e.getMessage(), e);
        } finally {
            // finally block for resource cleanup
            closeResources(rs, pstmt, conn);
        }
    }

    /**
     * Update user details.
     */
    @Override
    public void update(User user) throws FoodDonationException {
        String sql = "UPDATE users SET email=?, phone=?, full_name=?, address=?, " +
                     "organization_name=?, active=? WHERE id=?";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, user.getEmail());
            pstmt.setString(2, user.getPhone());
            pstmt.setString(3, user.getFullName());
            pstmt.setString(4, user.getAddress());
            pstmt.setString(5, user.getOrganizationName());
            pstmt.setBoolean(6, user.isActive());
            pstmt.setInt(7, user.getId());

            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new FoodDonationException("Error updating user: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(int id) throws FoodDonationException {
        String sql = "UPDATE users SET active = FALSE WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new FoodDonationException("Error deleting user: " + e.getMessage(), e);
        }
    }

    /**
     * Find user by ID.
     */
    @Override
    public User findById(int id) throws FoodDonationException {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new FoodDonationException("Error finding user: " + e.getMessage(), e);
        }
    }

    /**
     * Find all users.
     */
    @Override
    public List<User> findAll() throws FoodDonationException {
        String sql = "SELECT * FROM users ORDER BY created_at DESC";
        List<User> users = new ArrayList<>(); // ArrayList

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        } catch (SQLException e) {
            throw new FoodDonationException("Error listing users: " + e.getMessage(), e);
        }
        return users;
    }

    /**
     * Authenticate a user by username and password.
     */
    public User authenticate(String username, String password) throws AuthenticationException, FoodDonationException {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ? AND active = TRUE";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
            throw new AuthenticationException("Invalid username or password");

        } catch (AuthenticationException e) {
            throw e; // re-throw custom exception
        } catch (SQLException e) {
            throw new FoodDonationException("Authentication error: " + e.getMessage(), e);
        }
    }

    /**
     * Find users by role.
     */
    public List<User> findByRole(UserRole role) throws FoodDonationException {
        String sql = "SELECT * FROM users WHERE role = ? AND active = TRUE ORDER BY full_name";
        List<User> users = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, role.name());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    users.add(mapResultSetToUser(rs));
                }
            }
        } catch (SQLException e) {
            throw new FoodDonationException("Error finding users by role: " + e.getMessage(), e);
        }
        return users;
    }

    /**
     * Check if username exists.
     */
    public boolean usernameExists(String username) throws FoodDonationException {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            throw new FoodDonationException("Error checking username: " + e.getMessage(), e);
        }
        return false;
    }

    /**
     * Count users by role.
     */
    public int countByRole(UserRole role) throws FoodDonationException {
        String sql = "SELECT COUNT(*) FROM users WHERE role = ? AND active = TRUE";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, role.name());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new FoodDonationException("Error counting users: " + e.getMessage(), e);
        }
        return 0;
    }

    /**
     * Map a ResultSet row to the appropriate User subclass.
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        UserRole role = UserRole.fromString(rs.getString("role"));
        User user;

        // Type-specific instantiation
        switch (role) {
            case DONOR:
                user = new Donor(
                    rs.getInt("id"), rs.getString("username"), rs.getString("password"),
                    rs.getString("email"), rs.getString("phone"), rs.getString("full_name"),
                    rs.getString("address"), rs.getString("organization_name"),
                    rs.getTimestamp("created_at"), rs.getBoolean("active")
                );
                break;
            case RECIPIENT:
                user = new Recipient(
                    rs.getInt("id"), rs.getString("username"), rs.getString("password"),
                    rs.getString("email"), rs.getString("phone"), rs.getString("full_name"),
                    rs.getString("address"), rs.getString("organization_name"),
                    rs.getTimestamp("created_at"), rs.getBoolean("active")
                );
                break;
            case ADMIN:
                user = new Admin(
                    rs.getInt("id"), rs.getString("username"), rs.getString("password"),
                    rs.getString("email"), rs.getString("phone"), rs.getString("full_name"),
                    rs.getString("address"), rs.getTimestamp("created_at"), rs.getBoolean("active")
                );
                break;
            default:
                user = new Donor(
                    rs.getInt("id"), rs.getString("username"), rs.getString("password"),
                    rs.getString("email"), rs.getString("phone"), rs.getString("full_name"),
                    rs.getString("address"), rs.getString("organization_name"),
                    rs.getTimestamp("created_at"), rs.getBoolean("active")
                );
        }
        return user;
    }

    /**
     * Close JDBC resources safely.
     */
    private void closeResources(ResultSet rs, PreparedStatement pstmt, Connection conn) {
        try { if (rs != null) rs.close(); } catch (SQLException e) { /* log */ }
        try { if (pstmt != null) pstmt.close(); } catch (SQLException e) { /* log */ }
        try { if (conn != null) conn.close(); } catch (SQLException e) { /* log */ }
    }
}
