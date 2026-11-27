package com.fooddonation.interfaces;

/**
 * Notifiable interface - for entities that can receive notifications.
 */
public interface Notifiable {

    /**
     * Send a notification to this entity.
     */
    void sendNotification(String title, String message);

    /**
     * Check if this entity should receive notifications.
     * Acts as a marker-style check.
     */
    boolean isNotifiable();
}
