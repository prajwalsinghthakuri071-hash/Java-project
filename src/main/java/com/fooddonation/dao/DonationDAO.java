package com.fooddonation.dao;

import com.fooddonation.exception.FoodDonationException;
import com.fooddonation.model.*;
import com.fooddonation.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for FoodDonation operations.
 */
public class DonationDAO implements GenericDAO<FoodDonation> {

    @Override
    public int insert(FoodDonation donation) throws FoodDonationException {
        String sql = "INSERT INTO food_donations (donor_id, food_name, category, quantity, " +
                     "unit, description, expiry_date, pickup_address, pickup_time, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, donation.getDonorId());
            pstmt.setString(2, donation.getFoodName());
            pstmt.setString(3, donation.getCategory() != null ? donation.getCategory().name() : "OTHER");
            pstmt.setInt(4, donation.getQuantity());
            pstmt.setString(5, donation.getUnit());
            pstmt.setString(6, donation.getDescription());
            pstmt.setDate(7, donation.getExpiryDate());
            pstmt.setString(8, donation.getPickupAddress());
            pstmt.setString(9, donation.getPickupTime());
            pstmt.setString(10, donation.getStatus() != null ? donation.getStatus().name() : "AVAILABLE");

            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    donation.setId(id);
                    return id;
                }
            }
            return -1;

        } catch (SQLException e) {
            throw new FoodDonationException("Error creating donation: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(FoodDonation donation) throws FoodDonationException {
        String sql = "UPDATE food_donations SET food_name=?, category=?, quantity=?, unit=?, " +
                     "description=?, expiry_date=?, pickup_address=?, pickup_time=?, status=?, " +
                     "updated_at=CURRENT_TIMESTAMP WHERE id=?";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, donation.getFoodName());
            pstmt.setString(2, donation.getCategory().name());
            pstmt.setInt(3, donation.getQuantity());
            pstmt.setString(4, donation.getUnit());
            pstmt.setString(5, donation.getDescription());
            pstmt.setDate(6, donation.getExpiryDate());
            pstmt.setString(7, donation.getPickupAddress());
            pstmt.setString(8, donation.getPickupTime());
            pstmt.setString(9, donation.getStatus().name());
            pstmt.setInt(10, donation.getId());

            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new FoodDonationException("Error updating donation: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(int id) throws FoodDonationException {
        String sql = "UPDATE food_donations SET status = 'CANCELLED' WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new FoodDonationException("Error deleting donation: " + e.getMessage(), e);
        }
    }

    @Override
    public FoodDonation findById(int id) throws FoodDonationException {
        String sql = "SELECT d.*, u.full_name as donor_name FROM food_donations d " +
                     "JOIN users u ON d.donor_id = u.id WHERE d.id = ?";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToDonation(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new FoodDonationException("Error finding donation: " + e.getMessage(), e);
        }
    }

    @Override
    public List<FoodDonation> findAll() throws FoodDonationException {
        String sql = "SELECT d.*, u.full_name as donor_name FROM food_donations d " +
                     "JOIN users u ON d.donor_id = u.id ORDER BY d.created_at DESC";
        return executeQueryList(sql);
    }

    /**
     * Find available donations (for recipients to browse).
     */
    public List<FoodDonation> findAvailable() throws FoodDonationException {
        String sql = "SELECT d.*, u.full_name as donor_name FROM food_donations d " +
                     "JOIN users u ON d.donor_id = u.id " +
                     "WHERE d.status = 'AVAILABLE' ORDER BY d.created_at DESC";
        return executeQueryList(sql);
    }

    /**
     * Find donations by donor ID.
     */
    public List<FoodDonation> findByDonorId(int donorId) throws FoodDonationException {
        String sql = "SELECT d.*, u.full_name as donor_name FROM food_donations d " +
                     "JOIN users u ON d.donor_id = u.id WHERE d.donor_id = ? ORDER BY d.created_at DESC";

        List<FoodDonation> donations = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, donorId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    donations.add(mapResultSetToDonation(rs));
                }
            }
        } catch (SQLException e) {
            throw new FoodDonationException("Error finding donor's donations: " + e.getMessage(), e);
        }
        return donations;
    }

    /**
     * Find donations by category.
     * Demonstrates: method overloading concept (findBy*)
     */
    public List<FoodDonation> findByCategory(FoodCategory category) throws FoodDonationException {
        String sql = "SELECT d.*, u.full_name as donor_name FROM food_donations d " +
                     "JOIN users u ON d.donor_id = u.id " +
                     "WHERE d.category = ? AND d.status = 'AVAILABLE' ORDER BY d.created_at DESC";

        List<FoodDonation> donations = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, category.name());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    donations.add(mapResultSetToDonation(rs));
                }
            }
        } catch (SQLException e) {
            throw new FoodDonationException("Error finding donations by category: " + e.getMessage(), e);
        }
        return donations;
    }

    /**
     * Update donation status.
     */
    public void updateStatus(int donationId, DonationStatus status) throws FoodDonationException {
        String sql = "UPDATE food_donations SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status.name());
            pstmt.setInt(2, donationId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new FoodDonationException("Error updating donation status: " + e.getMessage(), e);
        }
    }

    /**
     * Count donations by status.
     */
    public int countByStatus(DonationStatus status) throws FoodDonationException {
        String sql = "SELECT COUNT(*) FROM food_donations WHERE status = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status.name());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new FoodDonationException("Error counting donations: " + e.getMessage(), e);
        }
        return 0;
    }

    /**
     * Count total donations.
     */
    public int countAll() throws FoodDonationException {
        String sql = "SELECT COUNT(*) FROM food_donations";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            throw new FoodDonationException("Error counting all donations: " + e.getMessage(), e);
        }
        return 0;
    }

    /**
     * Find expired donations that need status update.
     */
    public List<FoodDonation> findExpired() throws FoodDonationException {
        String sql = "SELECT d.*, u.full_name as donor_name FROM food_donations d " +
                     "JOIN users u ON d.donor_id = u.id " +
                     "WHERE d.expiry_date < CURRENT_DATE AND d.status = 'AVAILABLE'";
        return executeQueryList(sql);
    }

    // ========== Helper methods ==========

    private List<FoodDonation> executeQueryList(String sql) throws FoodDonationException {
        List<FoodDonation> donations = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                donations.add(mapResultSetToDonation(rs));
            }
        } catch (SQLException e) {
            throw new FoodDonationException("Error querying donations: " + e.getMessage(), e);
        }
        return donations;
    }

    private FoodDonation mapResultSetToDonation(ResultSet rs) throws SQLException {
        FoodDonation donation = new FoodDonation();
        donation.setId(rs.getInt("id"));
        donation.setDonorId(rs.getInt("donor_id"));
        donation.setFoodName(rs.getString("food_name"));
        donation.setCategory(FoodCategory.fromString(rs.getString("category")));
        donation.setQuantity(rs.getInt("quantity"));
        donation.setUnit(rs.getString("unit"));
        donation.setDescription(rs.getString("description"));
        donation.setExpiryDate(rs.getDate("expiry_date"));
        donation.setPickupAddress(rs.getString("pickup_address"));
        donation.setPickupTime(rs.getString("pickup_time"));
        donation.setStatus(DonationStatus.fromString(rs.getString("status")));
        donation.setCreatedAt(rs.getTimestamp("created_at"));
        donation.setUpdatedAt(rs.getTimestamp("updated_at"));

        // Try to get donor_name from JOIN
        try {
            donation.setDonorName(rs.getString("donor_name"));
        } catch (SQLException e) {
            // Column might not exist in all queries
        }
        return donation;
    }
}
