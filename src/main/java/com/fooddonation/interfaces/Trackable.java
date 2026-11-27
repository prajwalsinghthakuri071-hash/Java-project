package com.fooddonation.interfaces;

import java.sql.Timestamp;

/**
 * Trackable interface - for entities that can be tracked.
 */
public interface Trackable {

    /**
     * Get a unique tracking identifier.
     */
    String getTrackingId();

    /**
     * Get the current status as a display string.
     */
    String getCurrentStatus();

    /**
     * Get the last update timestamp.
     */
    Timestamp getLastUpdated();
}
