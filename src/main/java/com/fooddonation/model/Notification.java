package com.fooddonation.model;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * Notification model for user alerts.
 */
public class Notification implements Serializable {

    private static final long serialVersionUID = 7L;

    private int id;
    private int userId;
    private String title;
    private String message;
    private boolean read;
    private Timestamp createdAt;

    public Notification() {
        this.read = false;
        this.createdAt = new Timestamp(System.currentTimeMillis());
    }

    public Notification(int userId, String title, String message) {
        this();
        this.userId = userId;
        this.title = title;
        this.message = message;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Notification{id=" + id + ", title='" + title + "', read=" + read + '}';
    }
}
