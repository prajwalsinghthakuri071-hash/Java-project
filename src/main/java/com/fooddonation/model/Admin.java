package com.fooddonation.model;

import java.sql.Timestamp;

/**
 * Admin class - extends User with final methods.
 */
public class Admin extends User {

    private static final long serialVersionUID = 4L;

    public Admin() {
        super(UserRole.ADMIN);
    }

    public Admin(String username, String password, String email, String fullName) {
        super(username, password, email, fullName, UserRole.ADMIN);
    }

    public Admin(int id, String username, String password, String email, String phone,
                 String fullName, String address, Timestamp createdAt, boolean active) {
        super(id, username, password, email, phone, fullName, address,
              UserRole.ADMIN, null, createdAt, active);
    }

    @Override
    public String getDashboardPath() {
        return "/admin/dashboard";
    }

    @Override
    public String getWelcomeMessage() {
        return "Welcome, Admin " + getFullName() + "! System control panel ready.";
    }

    /**
     * Final method - cannot be overridden by subclasses.
     */
    public final boolean hasFullAccess() {
        return true;
    }

    /**
     * Access protected static member from parent.
     */
    public int getTotalUsersCreated() {
        return User.instanceCount; // accessing protected static member
    }

    @Override
    public String toString() {
        return "Admin{" + super.toString() + ", fullAccess=" + hasFullAccess() + '}';
    }
}
