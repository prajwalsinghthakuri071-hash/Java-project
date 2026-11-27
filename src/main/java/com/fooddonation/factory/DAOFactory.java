package com.fooddonation.factory;

import com.fooddonation.dao.*;

/**
 * Factory class for creating DAO instances.
 */
public class DAOFactory {

    // DAO type constants
    public static final String USER = "USER";
    public static final String DONATION = "DONATION";
    public static final String REQUEST = "REQUEST";
    public static final String NOTIFICATION = "NOTIFICATION";

    /**
     * Factory method to create DAO objects.
     *
     * @param daoType the type of DAO to create
     * @return a GenericDAO instance
     */
    @SuppressWarnings("unchecked")
    public static <T> GenericDAO<T> getDAO(String daoType) {
        if (daoType == null) {
            throw new IllegalArgumentException("DAO type cannot be null");
        }

        switch (daoType.toUpperCase()) {
            case USER:
                return (GenericDAO<T>) new UserDAO();
            case DONATION:
                return (GenericDAO<T>) new DonationDAO();
            case REQUEST:
                return (GenericDAO<T>) new DonationRequestDAO();
            case NOTIFICATION:
                return (GenericDAO<T>) new NotificationDAO();
            default:
                throw new IllegalArgumentException("Unknown DAO type: " + daoType);
        }
    }

    /**
     * Convenience method to get UserDAO.
     */
    public static UserDAO getUserDAO() {
        return new UserDAO();
    }

    /**
     * Convenience method to get DonationDAO.
     */
    public static DonationDAO getDonationDAO() {
        return new DonationDAO();
    }

    /**
     * Convenience method to get DonationRequestDAO.
     */
    public static DonationRequestDAO getDonationRequestDAO() {
        return new DonationRequestDAO();
    }

    /**
     * Convenience method to get NotificationDAO.
     */
    public static NotificationDAO getNotificationDAO() {
        return new NotificationDAO();
    }
}
