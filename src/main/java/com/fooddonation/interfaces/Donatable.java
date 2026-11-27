package com.fooddonation.interfaces;

/**
 * Donatable interface - marker + behavior interface for entities that can donate.
 */
public interface Donatable {

    /**
     * Check if the entity is eligible to donate.
     */
    boolean canDonate();

    /**
     * Get the type of donor (Individual, Organization, etc.)
     */
    String getDonorType();
}
