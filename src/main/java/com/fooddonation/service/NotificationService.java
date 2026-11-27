package com.fooddonation.service;

import com.fooddonation.dao.NotificationDAO;
import com.fooddonation.exception.FoodDonationException;
import com.fooddonation.factory.DAOFactory;
import com.fooddonation.model.Notification;
import com.fooddonation.thread.NotificationThread;
import com.fooddonation.thread.ThreadPoolManager;

import java.util.List;

/**
 * Service for notification operations.
 */
public class NotificationService {

    private final NotificationDAO notificationDAO;

    public NotificationService() {
        this.notificationDAO = DAOFactory.getNotificationDAO();
    }

    /**
     * Send notification synchronously.
     */
    public void notify(int userId, String title, String message) throws FoodDonationException {
        Notification notification = new Notification(userId, title, message);
        notificationDAO.insert(notification);
    }

    /**
     * Send notification asynchronously using a thread.
     */
    public void notifyAsync(int userId, String title, String message) {
        // Create a NotificationThread
        NotificationThread notifThread = new NotificationThread(userId, title, message);

        // Submit to thread pool
        ThreadPoolManager.getInstance().submit(notifThread);
    }

    /**
     * Get notifications for a user.
     */
    public List<Notification> getUserNotifications(int userId) throws FoodDonationException {
        return notificationDAO.findByUserId(userId);
    }

    /**
     * Get unread count.
     */
    public int getUnreadCount(int userId) throws FoodDonationException {
        return notificationDAO.countUnread(userId);
    }

    /**
     * Mark all as read.
     */
    public void markAllRead(int userId) throws FoodDonationException {
        notificationDAO.markAllRead(userId);
    }
}
