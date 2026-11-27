package com.fooddonation.dao;

import com.fooddonation.exception.FoodDonationException;
import com.fooddonation.model.DonationRequest;
import com.fooddonation.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for DonationRequest operations.
 */
public class DonationRequestDAO implements GenericDAO<DonationRequest> {

    @Override
    public int insert(DonationRequest request) throws FoodDonationException {
        String sql = "INSERT INTO donation_requests (donation_id, recipient_id, message, status) " +
                     "VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, request.getDonationId());
            pstmt.setInt(2, request.getRecipientId());
            pstmt.setString(3, request.getMessage());
            pstmt.setString(4, request.getStatus());

            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    request.setId(id);
                    return id;
                }
            }
            return -1;
        } catch (SQLException e) {
            throw new FoodDonationException("Error creating request: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(DonationRequest request) throws FoodDonationException {
        String sql = "UPDATE donation_requests SET status=?, responded_at=CURRENT_TIMESTAMP WHERE id=?";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, request.getStatus());
            pstmt.setInt(2, request.getId());
            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new FoodDonationException("Error updating request: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(int id) throws FoodDonationException {
        String sql = "DELETE FROM donation_requests WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new FoodDonationException("Error deleting request: " + e.getMessage(), e);
        }
    }

    @Override
    public DonationRequest findById(int id) throws FoodDonationException {
        String sql = "SELECT r.*, u.full_name as recipient_name, d.food_name as donation_food_name " +
                     "FROM donation_requests r " +
                     "JOIN users u ON r.recipient_id = u.id " +
                     "JOIN food_donations d ON r.donation_id = d.id WHERE r.id = ?";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToRequest(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new FoodDonationException("Error finding request: " + e.getMessage(), e);
        }
    }

    @Override
    public List<DonationRequest> findAll() throws FoodDonationException {
        String sql = "SELECT r.*, u.full_name as recipient_name, d.food_name as donation_food_name " +
                     "FROM donation_requests r " +
                     "JOIN users u ON r.recipient_id = u.id " +
                     "JOIN food_donations d ON r.donation_id = d.id " +
                     "ORDER BY r.requested_at DESC";
        return executeQuery(sql);
    }

    /**
     * Find requests for a specific donation.
     */
    public List<DonationRequest> findByDonationId(int donationId) throws FoodDonationException {
        String sql = "SELECT r.*, u.full_name as recipient_name, d.food_name as donation_food_name " +
                     "FROM donation_requests r " +
                     "JOIN users u ON r.recipient_id = u.id " +
                     "JOIN food_donations d ON r.donation_id = d.id " +
                     "WHERE r.donation_id = ? ORDER BY r.requested_at DESC";

        List<DonationRequest> requests = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, donationId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    requests.add(mapResultSetToRequest(rs));
                }
            }
        } catch (SQLException e) {
            throw new FoodDonationException("Error finding requests by donation: " + e.getMessage(), e);
        }
        return requests;
    }

    /**
     * Find requests by recipient.
     */
    public List<DonationRequest> findByRecipientId(int recipientId) throws FoodDonationException {
        String sql = "SELECT r.*, u.full_name as recipient_name, d.food_name as donation_food_name " +
                     "FROM donation_requests r " +
                     "JOIN users u ON r.recipient_id = u.id " +
                     "JOIN food_donations d ON r.donation_id = d.id " +
                     "WHERE r.recipient_id = ? ORDER BY r.requested_at DESC";

        List<DonationRequest> requests = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, recipientId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    requests.add(mapResultSetToRequest(rs));
                }
            }
        } catch (SQLException e) {
            throw new FoodDonationException("Error finding requests by recipient: " + e.getMessage(), e);
        }
        return requests;
    }

    /**
     * Count pending requests for a donation.
     */
    public int countPendingByDonation(int donationId) throws FoodDonationException {
        String sql = "SELECT COUNT(*) FROM donation_requests WHERE donation_id = ? AND status = 'PENDING'";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, donationId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new FoodDonationException("Error counting requests: " + e.getMessage(), e);
        }
        return 0;
    }

    // ========== Helpers ==========

    private List<DonationRequest> executeQuery(String sql) throws FoodDonationException {
        List<DonationRequest> requests = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                requests.add(mapResultSetToRequest(rs));
            }
        } catch (SQLException e) {
            throw new FoodDonationException("Error querying requests: " + e.getMessage(), e);
        }
        return requests;
    }

    private DonationRequest mapResultSetToRequest(ResultSet rs) throws SQLException {
        DonationRequest request = new DonationRequest();
        request.setId(rs.getInt("id"));
        request.setDonationId(rs.getInt("donation_id"));
        request.setRecipientId(rs.getInt("recipient_id"));
        request.setMessage(rs.getString("message"));
        request.setStatus(rs.getString("status"));
        request.setRequestedAt(rs.getTimestamp("requested_at"));
        request.setRespondedAt(rs.getTimestamp("responded_at"));

        try {
            request.setRecipientName(rs.getString("recipient_name"));
            request.setDonationFoodName(rs.getString("donation_food_name"));
        } catch (SQLException e) { /* optional columns */ }

        return request;
    }
}
