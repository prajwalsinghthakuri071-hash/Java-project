package com.fooddonation.model;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * Abstract base class for all users in the system.
 */
public abstract class User implements Serializable {

    private static final long serialVersionUID = 1L;

    // Private fields
    private int id;
    private String username;
    private String password;
    private String email;
    private String phone;
    private String fullName;
    private String address;
    private UserRole role;
    private String organizationName;
    private Timestamp createdAt;
    private boolean active;

    // Protected static counter for tracking instances
    protected static int instanceCount = 0;

    /**
     * Default constructor
     */
    public User() {
        instanceCount++;
        this.active = true;
        this.createdAt = new Timestamp(System.currentTimeMillis());
    }

    /**
     * Role-initializing constructor for subclasses (prevents this-escape)
     */
    protected User(UserRole role) {
        this();
        this.role = role;
    }

    /**
     * Parameterized constructor
     */
    public User(String username, String password, String email, String fullName, UserRole role) {
        this(); // calls default constructor
        this.username = username;
        this.password = password;
        this.email = email;
        this.fullName = fullName;
        this.role = role;
    }

    /**
     * Full constructor
     */
    public User(int id, String username, String password, String email, String phone,
                String fullName, String address, UserRole role, String organizationName,
                Timestamp createdAt, boolean active) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.email = email;
        this.phone = phone;
        this.fullName = fullName;
        this.address = address;
        this.role = role;
        this.organizationName = organizationName;
        this.createdAt = createdAt;
        this.active = active;
        instanceCount++;
    }

    /**
     * Abstract method - must be implemented by subclasses.
     */
    public abstract String getDashboardPath();

    /**
     * Abstract method for role-specific greeting.
     */
    public abstract String getWelcomeMessage();

    // ========== Getters and Setters ==========

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public final UserRole getRole() { return role; }
    public final void setRole(UserRole role) { this.role = role; }

    public String getOrganizationName() { return organizationName; }
    public void setOrganizationName(String organizationName) { this.organizationName = organizationName; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public final boolean isActive() { return active; }
    public final void setActive(boolean active) { this.active = active; }

    public static int getInstanceCount() { return instanceCount; }

    // ========== Object class method overrides ==========

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", fullName='" + fullName + '\'' +
                ", role=" + role +
                ", active=" + active +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        User other = (User) obj;
        return this.id == other.id && this.username.equals(other.username);
    }

    @Override
    public int hashCode() {
        int result = Integer.hashCode(id);
        result = 31 * result + (username != null ? username.hashCode() : 0);
        return result;
    }
}
