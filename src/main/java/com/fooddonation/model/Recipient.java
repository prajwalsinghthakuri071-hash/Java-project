package com.fooddonation.model;

import com.fooddonation.interfaces.Notifiable;
import java.sql.Timestamp;

/**
 * Recipient class - extends User, implements Notifiable.
 */
public class Recipient extends User implements Notifiable {

    private static final long serialVersionUID = 3L;
    private int totalReceived;

    public Recipient() {
        super(UserRole.RECIPIENT);
        this.totalReceived = 0;
    }

    public Recipient(String username, String password, String email, String fullName) {
        super(username, password, email, fullName, UserRole.RECIPIENT);
        this.totalReceived = 0;
    }

    public Recipient(int id, String username, String password, String email, String phone,
                     String fullName, String address, String organizationName,
                     Timestamp createdAt, boolean active) {
        super(id, username, password, email, phone, fullName, address,
              UserRole.RECIPIENT, organizationName, createdAt, active);
        this.totalReceived = 0;
    }

    @Override
    public String getDashboardPath() {
        return "/recipient/dashboard";
    }

    @Override
    public String getWelcomeMessage() {
        return "Welcome, " + getFullName() + "! Browse available food donations.";
    }

    // ========== Notifiable interface ==========

    @Override
    public void sendNotification(String title, String message) {
        System.out.println("[NOTIFICATION to " + getUsername() + "] " + title + ": " + message);
    }

    @Override
    public boolean isNotifiable() {
        return isActive();
    }

    // ========== Recipient-specific ==========

    public int getTotalReceived() { return totalReceived; }
    public void setTotalReceived(int totalReceived) { this.totalReceived = totalReceived; }
    public void incrementReceived() { this.totalReceived++; }

    @Override
    public String toString() {
        return "Recipient{" + super.toString() +
                ", totalReceived=" + totalReceived + '}';
    }
}
