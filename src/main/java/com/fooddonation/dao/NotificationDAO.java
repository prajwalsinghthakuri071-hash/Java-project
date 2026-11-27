package com.fooddonation.dao;

import com.fooddonation.exception.FoodDonationException;
import com.fooddonation.model.Notification;
import com.fooddonation.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for Notification operations.
 */
public class NotificationDAO implements GenericDAO<Notification> {

    @Override
    public int insert(Notification notification) throws FoodDonationException {
        String sql = "INSERT INTO notifications (user_id, title, message, is_read) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, notification.getUserId());
            pstmt.setString(2, notification.getTitle());
            pstmt.setString(3, notification.getMessage());
            pstmt.setBoolean(4, notification.isRead());

            pstmt.executeUpdate();
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    notification.setId(id);
                    return id;
                }
            }
            return -1;
        } catch (SQLException e) {
            throw new FoodDonationException("Error creating notification: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Notification notification) throws FoodDonationException {
        String sql = "UPDATE notifications SET is_read = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setBoolean(1, notification.isRead());
            pstmt.setInt(2, notification.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new FoodDonationException("Error updating notification: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(int id) throws FoodDonationException {
        String sql = "DELETE FROM notifications WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new FoodDonationException("Error deleting notification: " + e.getMessage(), e);
        }
    }

    @Override
    public Notification findById(int id) throws FoodDonationException {
        String sql = "SELECT * FROM notifications WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return mapResultSet(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new FoodDonationException("Error finding notification: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Notification> findAll() throws FoodDonationException {
        String sql = "SELECT * FROM notifications ORDER BY created_at DESC";
        return executeQuery(sql);
    }

    /**
     * Find notifications for a user.
     */
    public List<Notification> findByUserId(int userId) throws FoodDonationException {
        String sql = "SELECT * FROM notifications WHERE user_id = ? ORDER BY created_at DESC";
        List<Notification> notifications = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) notifications.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            throw new FoodDonationException("Error finding user notifications: " + e.getMessage(), e);
        }
        return notifications;
    }

    /**
     * Count unread notifications for a user.
     */
    public int countUnread(int userId) throws FoodDonationException {
        String sql = "SELECT COUNT(*) FROM notifications WHERE user_id = ? AND is_read = FALSE";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new FoodDonationException("Error counting notifications: " + e.getMessage(), e);
        }
        return 0;
    }

    /**
     * Mark all notifications as read for a user.
     */
    public void markAllRead(int userId) throws FoodDonationException {
        String sql = "UPDATE notifications SET is_read = TRUE WHERE user_id = ? AND is_read = FALSE";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new FoodDonationException("Error marking notifications read: " + e.getMessage(), e);
        }
    }

    // ========== Helpers ==========

    private List<Notification> executeQuery(String sql) throws FoodDonationException {
        List<Notification> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) list.add(mapResultSet(rs));
        } catch (SQLException e) {
            throw new FoodDonationException("Error querying notifications: " + e.getMessage(), e);
        }
        return list;
    }

    private Notification mapResultSet(ResultSet rs) throws SQLException {
        Notification n = new Notification();
        n.setId(rs.getInt("id"));
        n.setUserId(rs.getInt("user_id"));
        n.setTitle(rs.getString("title"));
        n.setMessage(rs.getString("message"));
        n.setRead(rs.getBoolean("is_read"));
        n.setCreatedAt(rs.getTimestamp("created_at"));
        return n;
    }
}
