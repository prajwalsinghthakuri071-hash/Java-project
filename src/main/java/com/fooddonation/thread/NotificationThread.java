package com.fooddonation.thread;

import com.fooddonation.dao.NotificationDAO;
import com.fooddonation.factory.DAOFactory;
import com.fooddonation.model.Notification;

/**
 * Thread for sending notifications asynchronously.
 */
public class NotificationThread implements Runnable {

    private final int userId;
    private final String title;
    private final String message;

    /**
     * Constructor for notification thread.
     */
    public NotificationThread(int userId, String title, String message) {
        this.userId = userId;
        this.title = title;
        this.message = message;
    }

    /**
     * Run method - executed when thread starts.
     */
    @Override
    public void run() {
        Thread.currentThread().setName("NotificationThread-" + userId);
        System.out.println("[Thread " + Thread.currentThread().getName() + "] Sending notification...");

        try {
            // Simulate some processing delay
            Thread.sleep(100);

            // Save notification to database
            NotificationDAO notificationDAO = DAOFactory.getNotificationDAO();
            Notification notification = new Notification(userId, title, message);
            notificationDAO.insert(notification);

            System.out.println("[Thread " + Thread.currentThread().getName() +
                             "] Notification sent: " + title);

        } catch (InterruptedException e) {
            // Thread interruption handling
            Thread.currentThread().interrupt();
            System.err.println("[Thread] Notification thread interrupted: " + e.getMessage());
        } catch (Exception e) {
            // Threads and exceptions
            System.err.println("[Thread] Error sending notification: " + e.getMessage());
        }
    }
}
